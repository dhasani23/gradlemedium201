package com.gradlemedium201.configuration.security;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * Service responsible for encrypting and decrypting sensitive configuration values.
 * This class uses AES encryption algorithm by default and provides methods to
 * encrypt plain text values, decrypt encrypted values, and generate encryption keys.
 */
@Service
public class PropertyEncryptor {
    
    private static final Logger logger = LoggerFactory.getLogger(PropertyEncryptor.class);
    
    /**
     * Cipher instance for encryption/decryption operations
     */
    private Cipher cipher;
    
    /**
     * Secret key used for encryption and decryption
     */
    private SecretKey secretKey;
    
    /**
     * Encryption algorithm name
     */
    private String algorithm;
    
    /**
     * Default constructor initializing with AES algorithm
     */
    public PropertyEncryptor() {
        this("AES");
    }
    
    /**
     * Constructor with specific encryption algorithm
     * 
     * @param algorithm the encryption algorithm to use
     */
    public PropertyEncryptor(String algorithm) {
        this.algorithm = algorithm;
        try {
            this.cipher = Cipher.getInstance(algorithm);
            this.secretKey = generateSecretKey();
        } catch (Exception e) {
            logger.error("Failed to initialize PropertyEncryptor", e);
            throw new RuntimeException("Could not initialize encryption service", e);
        }
    }
    
    /**
     * Encrypts the given plain text string
     * 
     * @param plainText the text to encrypt
     * @return Base64 encoded encrypted string
     * @throws RuntimeException if encryption fails
     */
    public String encrypt(String plainText) {
        try {
            if (plainText == null || plainText.isEmpty()) {
                logger.warn("Attempting to encrypt null or empty string");
                return plainText;
            }
            
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            logger.error("Encryption failed", e);
            throw new RuntimeException("Failed to encrypt value", e);
        }
    }
    
    /**
     * Decrypts the given encrypted text string
     * 
     * @param encryptedText Base64 encoded encrypted string
     * @return decrypted plain text
     * @throws RuntimeException if decryption fails
     */
    public String decrypt(String encryptedText) {
        try {
            if (encryptedText == null || encryptedText.isEmpty()) {
                logger.warn("Attempting to decrypt null or empty string");
                return encryptedText;
            }
            
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            byte[] decodedBytes = Base64.getDecoder().decode(encryptedText);
            byte[] decryptedBytes = cipher.doFinal(decodedBytes);
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            logger.error("Decryption failed", e);
            throw new RuntimeException("Failed to decrypt value", e);
        }
    }
    
    /**
     * Generates a new secret key for encryption
     * 
     * @return the generated SecretKey
     * @throws NoSuchAlgorithmException if algorithm is not available
     */
    public SecretKey generateSecretKey() throws NoSuchAlgorithmException {
        KeyGenerator keyGenerator = KeyGenerator.getInstance(algorithm);
        keyGenerator.init(256); // Using 256-bit key size
        
        // FIXME: In production, consider using a secure key storage mechanism rather than generating a new key
        SecretKey key = keyGenerator.generateKey();
        logger.debug("Generated new secret key for algorithm: {}", algorithm);
        return key;
    }
    
    /**
     * Sets a specific secret key for encryption/decryption
     * 
     * @param encodedKey Base64 encoded key bytes
     */
    public void setSecretKey(String encodedKey) {
        try {
            byte[] decodedKey = Base64.getDecoder().decode(encodedKey);
            this.secretKey = new SecretKeySpec(decodedKey, algorithm);
            logger.info("Secret key set from external source");
        } catch (Exception e) {
            logger.error("Failed to set secret key", e);
            throw new RuntimeException("Could not set secret key", e);
        }
    }
    
    /**
     * Gets the current encryption algorithm
     * 
     * @return the algorithm name
     */
    public String getAlgorithm() {
        return algorithm;
    }
    
    /**
     * Gets the Base64 encoded representation of the current secret key
     * 
     * @return encoded secret key
     */
    public String getEncodedKey() {
        return Base64.getEncoder().encodeToString(secretKey.getEncoded());
    }
    
    /**
     * Checks if a text is likely encrypted (Base64 format check)
     * 
     * @param text the text to check
     * @return true if the text appears to be encrypted
     */
    public boolean isEncrypted(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        
        try {
            // TODO: Implement a more robust check for encrypted values
            Base64.getDecoder().decode(text);
            return text.length() >= 24 && !text.contains(" ");
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}