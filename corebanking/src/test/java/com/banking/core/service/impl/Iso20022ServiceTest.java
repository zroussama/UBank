package com.banking.core.service.impl;

import com.banking.core.entity.Account;
import com.banking.core.entity.Customer;
import com.banking.core.entity.InterbankTransfer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class Iso20022ServiceTest {

    private final Iso20022Service iso20022Service = new Iso20022Service();

    @Test
    @DisplayName("Generate pain.001 - returns valid XML")
    void generatePain001_ValidData_ReturnsXml() {
        Customer customer = Customer.builder().firstName("John").lastName("Doe").build();
        Account account = Account.builder().iban("TN591234567890").customer(customer).build();
        InterbankTransfer transfer = InterbankTransfer.builder()
                .fromIban("TN591234567890")
                .toIban("FR761234567890")
                .amount(new BigDecimal("100.00"))
                .currency("EUR")
                .referenceNumber("REF-123")
                .build();

        String xml = iso20022Service.generatePain001(transfer, account);

        assertNotNull(xml);
        assertTrue(xml.contains("CstmrCdtTrfInitn"));
        assertTrue(xml.contains("GrpHdr"));
        assertTrue(xml.contains("John Doe"));
        assertTrue(xml.contains("100.00"));
    }

    @Test
    @DisplayName("Generate camt.053 - returns valid XML")
    void generateCamt053_ValidData_ReturnsXml() {
        Account account = Account.builder()
                .iban("TN591234567890")
                .currency("TND")
                .balance(new BigDecimal("5000.00"))
                .build();

        String xml = iso20022Service.generateCamt053(account, Collections.emptyList());

        assertNotNull(xml);
        assertTrue(xml.contains("BkToCstmrStmt"));
        assertTrue(xml.contains("TN591234567890"));
        assertTrue(xml.contains("5000.00"));
    }

    @Test
    @DisplayName("Generate pain.002 - returns valid XML")
    void generatePain002_ValidData_ReturnsXml() {
        String xml = iso20022Service.generatePain002("MSG-ORIG-123", "ACCP", "ACCP");

        assertNotNull(xml);
        assertTrue(xml.contains("CstmrPmtStsRpt"));
        assertTrue(xml.contains("MSG-ORIG-123"));
        assertTrue(xml.contains("ACCP"));
    }

    @Test
    @DisplayName("Validate pain.002 - valid XML passes")
    void validatePain002_ValidXml_Passes() {
        String xml = iso20022Service.generatePain002("MSG-ORIG-123", "ACCP", "ACCP");

        assertDoesNotThrow(() -> iso20022Service.validateXml(xml, "pain.002.001.03.xsd"));
    }
}
