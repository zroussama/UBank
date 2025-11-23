package com.banking.core.service;

import com.banking.core.entity.Customer;
import java.util.List;

public interface ICustomerService {
    Customer createCustomer(String firstName, String lastName, String email);

    Customer getCustomer(Long id);

    List<Customer> getAllCustomers();
}
