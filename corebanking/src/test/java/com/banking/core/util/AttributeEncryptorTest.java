package com.banking.core.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AttributeEncryptorTest {

    private final AttributeEncryptor encryptor = new AttributeEncryptor("secret-key-12345");

    @Test
    void encryptAndDecrypt_RoundTrip_ReturnsOriginalValue() {
        String plain = "4111111111111111";

        String encrypted1 = encryptor.convertToDatabaseColumn(plain);
        String encrypted2 = encryptor.convertToDatabaseColumn(plain);

        assertNotNull(encrypted1);
        assertNotEquals(plain, encrypted1);
        assertNotEquals(encrypted1, encrypted2);
        assertEquals(plain, encryptor.convertToEntityAttribute(encrypted1));
        assertEquals(plain, encryptor.convertToEntityAttribute(encrypted2));
    }

    @Test
    void encryptAndDecrypt_Null_ReturnsNull() {
        assertNull(encryptor.convertToDatabaseColumn(null));
        assertNull(encryptor.convertToEntityAttribute(null));
    }
}
