package com.banking.core.security;

import com.banking.core.entity.Customer;
import com.banking.core.entity.User;
import com.banking.core.repository.CustomerRepository;
import com.banking.core.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticatedUserResolverTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private AuthenticatedUserResolver resolver;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getCurrentUserId_UsesAuthenticationEmail() {
        Authentication auth = new UsernamePasswordAuthenticationToken("officer@ubank.com", "pwd", Collections.emptyList());
        User user = User.builder().id(42L).email("officer@ubank.com").build();
        when(userRepository.findByEmail("officer@ubank.com")).thenReturn(Optional.of(user));

        assertEquals(42L, resolver.getCurrentUserId(auth));
        assertEquals("officer@ubank.com", resolver.getCurrentUsername(auth));
    }

    @Test
    void getCurrentCustomerId_FallsBackToSecurityContext() {
        Authentication auth = new UsernamePasswordAuthenticationToken("client@ubank.com", "pwd", Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(auth);

        Customer customer = Customer.builder().id(99L).email("client@ubank.com").build();
        when(customerRepository.findByEmail("client@ubank.com")).thenReturn(Optional.of(customer));

        assertEquals(99L, resolver.getCurrentCustomerId(null));
    }

    @Test
    void getCurrentUsername_WhenUnauthenticated_Throws() {
        assertThrows(IllegalStateException.class, () -> resolver.getCurrentUsername(null));
    }
}
