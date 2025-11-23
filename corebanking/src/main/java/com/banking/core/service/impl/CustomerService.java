package com.banking.core.service.impl;

import com.banking.core.entity.Customer;
import com.banking.core.repository.CustomerRepository;
import com.banking.core.service.ICustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService implements ICustomerService {

    private final CustomerRepository customerRepository;

    @Override
    public Customer createCustomer(String firstName, String lastName, String email) {
        if (customerRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Customer with email " + email + " already exists");
        }
        Customer customer = Customer.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .build();
        return customerRepository.save(customer);
    }

    @Override
    public Customer getCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
    }

    @Override
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
}
