package com.banking.core.service.impl;

import com.banking.core.entity.Account;
import com.banking.core.entity.Customer;
import com.banking.core.entity.InterbankTransfer;

import java.math.BigDecimal;

public class TestXmlGeneration {
    public static void main(String[] args) {
        Iso20022Service service = new Iso20022Service();

        // Test pain.002
        String pain002 = service.generatePain002("MSG-ORIG-123", "ACCP", "Accepted");
        System.out.println("=== pain.002 ===");
        System.out.println(pain002);
        System.out.println();

        // Test pain.001
        Customer customer = Customer.builder().firstName("John").lastName("Doe").build();
        Account account = Account.builder().iban("TN591234567890").customer(customer).build();
        InterbankTransfer transfer = InterbankTransfer.builder()
                .fromIban("TN591234567890")
                .toIban("FR761234567890")
                .amount(new BigDecimal("100.00"))
                .currency("EUR")
                .referenceNumber("REF-123")
                .build();

        String pain001 = service.generatePain001(transfer, account);
        System.out.println("=== pain.001 ===");
        System.out.println(pain001);
    }
}
