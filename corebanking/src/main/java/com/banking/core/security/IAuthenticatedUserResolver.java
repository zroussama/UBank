package com.banking.core.security;

import org.springframework.security.core.Authentication;

/**
 * Resolves identity details for the currently authenticated principal.
 */
public interface IAuthenticatedUserResolver {

    /**
     * Returns the authenticated username (email), falling back to {@code SecurityContextHolder}.
     */
    String getCurrentUsername(Authentication authentication);

    /**
     * Returns the persistent {@code User} ID for the authenticated principal.
     */
    Long getCurrentUserId(Authentication authentication);

    /**
     * Returns the persistent {@code Customer} ID for the authenticated principal.
     */
    Long getCurrentCustomerId(Authentication authentication);
}
