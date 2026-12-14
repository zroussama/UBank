
From an attacker’s perspective, this configuration has several major entry points that put a core banking system at serious risk, even if SonarQube shows zero active security issues (static analysis checks for known anti-patterns like CSRF, not your business logic).

If I were targeting this application, here is the exact attack surface I would exploit:

1. Unauthenticated SOAP Endpoints (/ws/**) — Critical Risk
Java
.requestMatchers("/ws/**").permitAll()
The Attack: You left the entire /ws/** path wide open. While exposing /ws/transactions.wsdl might be intentional for service discovery, permitting all traffic to /ws/** means anyone on the internet can send raw SOAP XML payloads to execute transactions without a JWT.

The Fix: Restrict /ws/** to .authenticated() (or enforce WS-Security / mutual TLS at the gateway/interceptor level), and only leave the WSDL schema public if strictly necessary:

Java
.requestMatchers("/ws/transactions.wsdl").permitAll()
.requestMatchers("/ws/**").authenticated()
2. Exposed API Blueprint (/v3/api-docs/** & /swagger-ui/**) — High Risk
Java
.requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
The Attack: In a production banking environment, public Swagger UI is a reconnaissance gift. It gives an attacker every endpoint path, HTTP method, DTO schema, validation rule, and parameter type without needing to fuzz or guess.

The Fix: Disable Swagger in production via application-prod.yml (springdoc.api-docs.enabled=false and springdoc.swagger-ui.enabled=false), or lock those routes behind an internal admin role (hasRole("ADMIN")).

3. Open Auth Namespace (/api/auth/**) — Medium-High Risk
Java
.requestMatchers("/api/auth/**").permitAll()
The Attack: While /api/auth/login and /api/auth/register need to be public, wildcards (/**) often accidentally expose sensitive management endpoints if added later (e.g., /api/auth/revoke-all, /api/auth/debug, or internal token introspection). Furthermore, without rate limiting or account lockout at the filter/gateway level, /api/auth/login is wide open to credential stuffing and brute-force attacks.

The Fix: Explicitly list only the exact public routes (/api/auth/login, /api/auth/refresh) rather than using a wildcard, and enforce rate limiting (e.g., Bucket4j or API Gateway throttling).

4. Missing HTTP Security Headers & CORS Policy — Medium Risk
The Attack: Spring Security enables several default headers, except you haven't explicitly configured a strict Content-Security-Policy (CSP), Permissions-Policy, or explicit CORS rules. If a browser client interacts with this API, a permissive or missing CORS configuration could allow unauthorized origins to read responses if misconfigured downstream, and missing CSP leaves any rendered views vulnerable to XSS token theft (which matters since your JWTs are stored client-side rather than in HttpOnly cookies).

The Fix: Explicitly configure .cors(...) with a strict allowlist of trusted frontend domains, and harden .headers(...) (HSTS, frameOptions().deny(), and a strict CSP).

5. Default BCrypt Cost Factor — Low-Medium Risk
Java
return new BCryptPasswordEncoder();
The Attack: new BCryptPasswordEncoder() defaults to a strength (cost factor) of 10. On modern GPU rigs, cost 10 is fast enough to crack weak passwords if your database is ever dumped.

The Fix: Bump the strength to 12 (new BCryptPasswordEncoder(12))—it adds ~250–300ms per login, which is imperceptible to users but increases cracking costs by 4x.

What You Got Right
Disabling CSRF with STATELESS sessions: Your reasoning in the Javadoc is spot-on. As long as your frontend sends the token strictly via the Authorization: Bearer header (and never falls back to cookies), disabling CSRF is standard and safe.

Filter Ordering: Placing JwtAuthenticationFilter directly before UsernamePasswordAuthenticationFilter is the clean, idiomatic Spring Security pattern.

 Where would you like to harden this next? 

 Rewrite SecurityConfig with hardened rules and headers 

 Review JwtAuthenticationFilter for token vulnerabilities 

 Implement WS-Security for the SOAP endpoints