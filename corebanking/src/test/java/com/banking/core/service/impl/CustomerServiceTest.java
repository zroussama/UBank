package com.banking.core.service.impl;

import com.banking.core.entity.Customer;
import com.banking.core.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        testCustomer = Customer.builder()
                .firstName("Ahmed")
                .lastName("Ben Salem")
                .email("ahmed@example.com")
                .build();
        testCustomer.setId(1L);
    }

    @Test
    void createCustomer_Success() {
        // Arrange
        when(customerRepository.findByEmail("ahmed@example.com")).thenReturn(Optional.empty());
        when(customerRepository.save(any(Customer.class))).thenReturn(testCustomer);

        // Act
        Customer result = customerService.createCustomer("Ahmed", "Ben Salem", "ahmed@example.com");

        // Assert
        assertNotNull(result);
        assertEquals("Ahmed", result.getFirstName());
        assertEquals("Ben Salem", result.getLastName());
        assertEquals("ahmed@example.com", result.getEmail());
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    void createCustomer_DuplicateEmail_ThrowsException() {
        // Arrange
        when(customerRepository.findByEmail("ahmed@example.com")).thenReturn(Optional.of(testCustomer));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            customerService.createCustomer("Ahmed", "Ben Salem", "ahmed@example.com");
        });
        assertTrue(exception.getMessage().contains("already exists"));
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void getCustomer_Found() {
        // Arrange
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));

        // Act
        Customer result = customerService.getCustomer(1L);

        // Assert
        assertNotNull(result);
        assertEquals("Ahmed", result.getFirstName());
        assertEquals(1L, result.getId());
    }

    @Test
    void getCustomer_NotFound_ThrowsException() {
        // Arrange
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            customerService.getCustomer(999L);
        });
        assertTrue(exception.getMessage().contains("not found"));
    }

    @Test
    void getAllCustomers_Success() {
        // Arrange
        Customer customer2 = Customer.builder()
                .firstName("Mohamed")
                .lastName("Ben Ali")
                .email("mohamed@example.com")
                .build();
        when(customerRepository.findAll()).thenReturn(Arrays.asList(testCustomer, customer2));

        // Act
        List<Customer> results = customerService.getAllCustomers();

        // Assert
        assertNotNull(results);
        assertEquals(2, results.size());
        verify(customerRepository, times(1)).findAll();
    }

    @Test
    void getAllCustomers_EmptyList() {
        // Arrange
        when(customerRepository.findAll()).thenReturn(Arrays.asList());

        // Act
        List<Customer> results = customerService.getAllCustomers();

        // Assert
        assertNotNull(results);
        assertTrue(results.isEmpty());
    }
}
