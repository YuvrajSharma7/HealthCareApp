package com.healthcare.ehr.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

/**
 * Data Encryption Service for securing sensitive patient information
 */
@Slf4j
@Component
public class EncryptionService {

    private static final String ALGORITHM = "AES";
    private static final int KEY_SIZE = 256;

    @Value("${app.security.enableEncryption:true}")
    private boolean encryptionEnabled;

    @Value("${jwt.secret}")
    private String encryptionKey;

    /**
     * Encrypt sensitive data
     */
    public String encrypt(String plainText) {
        if (!encryptionEnabled || plainText == null) {
            return plainText;
        }

        try {
            SecretKey secretKey = generateKey();
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);

            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes());
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            log.error("Error encrypting data: {}", e.getMessage());
            throw new RuntimeException("Encryption failed", e);
        }
    }

    /**
     * Decrypt sensitive data
     */
    public String decrypt(String encryptedText) {
        if (!encryptionEnabled || encryptedText == null) {
            return encryptedText;
        }

        try {
            SecretKey secretKey = generateKey();
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey);

            byte[] decodedBytes = Base64.getDecoder().decode(encryptedText);
            byte[] decryptedBytes = cipher.doFinal(decodedBytes);
            return new String(decryptedBytes);
        } catch (Exception e) {
            log.error("Error decrypting data: {}", e.getMessage());
            throw new RuntimeException("Decryption failed", e);
        }
    }

    /**
     * Generate encryption key from the application secret
     */
    private SecretKey generateKey() {
        try {
            // Use first 32 bytes of the jwt secret as encryption key
            String keyString = encryptionKey.substring(0, Math.min(encryptionKey.length(), 32));
            byte[] decodedKey = Base64.getDecoder().decode(Base64.getEncoder().encodeToString(keyString.getBytes()));
            return new SecretKeySpec(decodedKey, 0, decodedKey.length, ALGORITHM);
        } catch (Exception e) {
            log.error("Error generating encryption key: {}", e.getMessage());
            throw new RuntimeException("Key generation failed", e);
        }
    }

    /**
     * Check if encryption is enabled
     */
    public boolean isEncryptionEnabled() {
        return encryptionEnabled;
    }
}

