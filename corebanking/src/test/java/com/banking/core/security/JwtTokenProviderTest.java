package com.banking.core.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;
    private final String testSecret = "mySecretKeyForJWTTokenGenerationThatIsAtLeast256BitsLong";
    private final long testExpiration = 86400000L; // 24 hours

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider(testSecret, testExpiration);
    }

    @Test
    void createToken_Success() {
        // Act
        String token = jwtTokenProvider.createToken("test@ubank.com", "USER");

        // Assert
        assertNotNull(token);
        assertTrue(token.length() > 0);
    }

    @Test
    void getEmailFromToken_Success() {
        // Arrange
        String token = jwtTokenProvider.createToken("test@ubank.com", "USER");

        // Act
        String email = jwtTokenProvider.getEmailFromToken(token);

        // Assert
        assertEquals("test@ubank.com", email);
    }

    @Test
    void getRoleFromToken_Success() {
        // Arrange
        String token = jwtTokenProvider.createToken("test@ubank.com", "ADMIN");

        // Act
        String role = jwtTokenProvider.getRoleFromToken(token);

        // Assert
        assertEquals("ADMIN", role);
    }

    @Test
    void validateToken_ValidToken_ReturnsTrue() {
        // Arrange
        String token = jwtTokenProvider.createToken("test@ubank.com", "USER");

        // Act
        boolean isValid = jwtTokenProvider.validateToken(token);

        // Assert
        assertTrue(isValid);
    }

    @Test
    void validateToken_InvalidToken_ReturnsFalse() {
        // Arrange
        String invalidToken = "invalid.jwt.token";

        // Act
        boolean isValid = jwtTokenProvider.validateToken(invalidToken);

        // Assert
        assertFalse(isValid);
    }

    @Test
    void validateToken_ExpiredToken_ReturnsFalse() {
        // Arrange - Create provider with 1ms expiration
        JwtTokenProvider shortLivedProvider = new JwtTokenProvider(testSecret, 1L);
        String token = shortLivedProvider.createToken("test@ubank.com", "USER");

        // Wait for token to expire
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Act
        boolean isValid = shortLivedProvider.validateToken(token);

        // Assert
        assertFalse(isValid);
    }
}
