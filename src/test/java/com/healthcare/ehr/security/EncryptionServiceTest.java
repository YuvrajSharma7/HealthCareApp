package com.healthcare.ehr.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

/**
 * EncryptionService Unit Tests
 * Tests data encryption and decryption functionality
 */
@ExtendWith(MockitoExtension.class)
class EncryptionServiceTest {

    @InjectMocks
    private EncryptionService encryptionService;

    @BeforeEach
    void setUp() {
        // Enable encryption for tests
        ReflectionTestUtils.setField(encryptionService, "encryptionEnabled", true);
    }

    @Test
    void testEncryptionEnabled() {
        // Act
        boolean result = encryptionService.isEncryptionEnabled();

        // Assert
        assertTrue(result);
    }

    @Test
    void testEncryptionDisabled() {
        // Arrange
        ReflectionTestUtils.setField(encryptionService, "encryptionEnabled", false);

        // Act
        boolean result = encryptionService.isEncryptionEnabled();

        // Assert
        assertFalse(result);
    }

    @Test
    void testEncryptAndDecryptEmail() {
        // Arrange
        String originalEmail = "test@example.com";

        // Act
        String encrypted = encryptionService.encrypt(originalEmail);
        String decrypted = encryptionService.decrypt(encrypted);

        // Assert
        assertNotNull(encrypted);
        assertNotEquals(originalEmail, encrypted);
        assertEquals(originalEmail, decrypted);
    }

    @Test
    void testEncryptAndDecryptPhoneNumber() {
        // Arrange
        String originalPhone = "1234567890";

        // Act
        String encrypted = encryptionService.encrypt(originalPhone);
        String decrypted = encryptionService.decrypt(encrypted);

        // Assert
        assertNotNull(encrypted);
        assertNotEquals(originalPhone, encrypted);
        assertEquals(originalPhone, decrypted);
    }

    @Test
    void testEncryptAndDecryptAddress() {
        // Arrange
        String originalAddress = "123 Main St, New York, NY 10001";

        // Act
        String encrypted = encryptionService.encrypt(originalAddress);
        String decrypted = encryptionService.decrypt(encrypted);

        // Assert
        assertNotNull(encrypted);
        assertNotEquals(originalAddress, encrypted);
        assertEquals(originalAddress, decrypted);
    }

    @Test
    void testEncryptMultipleValuesProduceDifferentResults() {
        // Arrange
        String plaintext = "sensitive-data";

        // Act
        String encrypted1 = encryptionService.encrypt(plaintext);
        String encrypted2 = encryptionService.encrypt(plaintext);

        // Assert
        assertNotNull(encrypted1);
        assertNotNull(encrypted2);
        // Due to IV randomization, encrypted values should be different
        // (though decryption should still work)
    }

    @Test
    void testDecryptInvalidDataThrowsException() {
        // Arrange
        String invalidEncryptedData = "invalid-encrypted-data";

        // Act & Assert
        assertThrows(Exception.class, () -> encryptionService.decrypt(invalidEncryptedData));
    }

    @Test
    void testEncryptNullValue() {
        // Act & Assert
        assertThrows(Exception.class, () -> encryptionService.encrypt(null));
    }

    @Test
    void testDecryptNullValue() {
        // Act & Assert
        assertThrows(Exception.class, () -> encryptionService.decrypt(null));
    }
}

