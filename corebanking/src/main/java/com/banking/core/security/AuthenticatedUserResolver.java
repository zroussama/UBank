package com.banking.core.security;

import com.banking.core.repository.CustomerRepository;
import com.banking.core.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Default {@link IAuthenticatedUserResolver} backed by Spring Security and user/customer repositories.
 */
@Component
@RequiredArgsConstructor
public class AuthenticatedUserResolver implements IAuthenticatedUserResolver {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;

    @Override
    public String getCurrentUsername(Authentication authentication) {
        return resolveEmail(authentication);
    }

    @Override
    public Long getCurrentUserId(Authentication authentication) {
        String email = resolveEmail(authentication);
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found: " + email))
                .getId();
    }

    @Override
    public Long getCurrentCustomerId(Authentication authentication) {
        String email = resolveEmail(authentication);
        return customerRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Authenticated customer not found: " + email))
                .getId();
    }

    private String resolveEmail(Authentication authentication) {
        Authentication effectiveAuth = authentication != null
                ? authentication
                : SecurityContextHolder.getContext().getAuthentication();

        if (effectiveAuth == null
                || !effectiveAuth.isAuthenticated()
                || effectiveAuth instanceof AnonymousAuthenticationToken
                || effectiveAuth.getName() == null
                || effectiveAuth.getName().isBlank()) {
            throw new IllegalStateException("No authenticated user found in security context");
        }
        return effectiveAuth.getName();
    }
}
