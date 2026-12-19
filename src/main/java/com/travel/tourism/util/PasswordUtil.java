package com.travel.tourism.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * PasswordUtil - Secure password hashing and verification utility.
 *
 * <p><b>OOP Concept Demonstrated: Utility Class Pattern & Encapsulation of Security Logic</b></p>
 * <p>This class encapsulates all password security operations behind a clean, static API.
 * It follows the Single Responsibility Principle by focusing solely on password-related
 * cryptographic operations. The internal implementation details (salt generation algorithm,
 * hashing mechanism, hex encoding) are hidden from callers, demonstrating encapsulation.</p>
 *
 * <p>Security approach:</p>
 * <ul>
 *   <li><b>SHA-256 hashing</b> - industry-standard cryptographic hash function</li>
 *   <li><b>Random salt</b> - 16-byte cryptographically secure random salt per password,
 *       preventing rainbow table attacks and ensuring identical passwords produce
 *       different hashes</li>
 *   <li><b>Salt prepending</b> - salt is prepended to the password before hashing,
 *       so the hash is: SHA-256(salt + password)</li>
 * </ul>
 *
 * <p>Usage example:</p>
 * <pre>{@code
 *     // During registration
 *     String salt = PasswordUtil.generateSalt();
 *     String hashedPassword = PasswordUtil.hashPassword("myPassword123", salt);
 *     // Store salt and hashedPassword in the database
 *
 *     // During login
 *     boolean isValid = PasswordUtil.verifyPassword("myPassword123", storedSalt, storedHash);
 * }</pre>
 *
 * @author Travel & Tourism Management System
 * @version 1.0
 */
public final class PasswordUtil {

    /**
     * The hashing algorithm used for password hashing.
     */
    private static final String HASH_ALGORITHM = "SHA-256";

    /**
     * The length of the salt in bytes (16 bytes = 128 bits).
     */
    private static final int SALT_LENGTH = 16;

    /**
     * Cryptographically secure random number generator instance.
     * <p>SecureRandom is thread-safe and provides high-quality randomness
     * suitable for cryptographic key generation and salt creation.</p>
     */
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    /**
     * Private constructor to prevent instantiation of this utility class.
     *
     * @throws UnsupportedOperationException always, if called via reflection
     */
    private PasswordUtil() {
        throw new UnsupportedOperationException(
                "PasswordUtil is a utility class and cannot be instantiated.");
    }

    /**
     * Generates a cryptographically secure random salt.
     * <p>The salt is a 16-byte (128-bit) random value encoded as a hexadecimal string.
     * Each password should have its own unique salt, which is stored alongside the
     * hashed password in the database.</p>
     *
     * @return a 32-character hexadecimal string representing the 16-byte random salt
     */
    public static String generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        SECURE_RANDOM.nextBytes(salt);
        return toHex(salt);
    }

    /**
     * Hashes a password using SHA-256 with the provided salt.
     * <p>The hashing process concatenates the salt and password (salt + password),
     * then applies the SHA-256 algorithm to produce a fixed-length 256-bit hash.
     * The result is returned as a 64-character hexadecimal string.</p>
     *
     * @param password the plaintext password to hash
     * @param salt     the hexadecimal salt string to prepend to the password
     * @return a 64-character hexadecimal string representing the SHA-256 hash
     * @throws RuntimeException if the SHA-256 algorithm is not available (should never happen
     *                          on standard JVMs as SHA-256 is a required algorithm)
     */
    public static String hashPassword(String password, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);

            // Combine salt and password: hash(salt + password)
            String saltedPassword = salt + password;
            byte[] hashBytes = digest.digest(
                    saltedPassword.getBytes(StandardCharsets.UTF_8)
            );

            return toHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed to be available in all Java implementations
            // per the Java Security Standard Algorithm Names specification
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Verifies a plaintext password against a stored hash and salt.
     * <p>This method re-hashes the provided password with the stored salt and
     * compares the result to the stored hash. It uses constant-time comparison
     * to prevent timing attacks.</p>
     *
     * @param password       the plaintext password to verify
     * @param salt           the hexadecimal salt that was used when the password was originally hashed
     * @param hashedPassword the stored hexadecimal hash to compare against
     * @return {@code true} if the password matches the stored hash, {@code false} otherwise
     */
    public static boolean verifyPassword(String password, String salt, String hashedPassword) {
        // Guard against null inputs
        if (password == null || salt == null || hashedPassword == null) {
            return false;
        }

        // Hash the provided password with the stored salt
        String computedHash = hashPassword(password, salt);

        // Use constant-time comparison to prevent timing attacks
        return constantTimeEquals(computedHash, hashedPassword);
    }

    /**
     * Converts a byte array to its hexadecimal string representation.
     * <p>Each byte is converted to a two-character lowercase hexadecimal value.
     * For example, the byte 0xFF becomes "ff", and 0x0A becomes "0a".</p>
     *
     * @param bytes the byte array to convert
     * @return a lowercase hexadecimal string representation of the byte array
     */
    public static String toHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            // Convert each byte to a 2-character hex string with leading zero if needed
            String hex = Integer.toHexString(0xFF & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    /**
     * Performs a constant-time string comparison to prevent timing attacks.
     * <p>In a timing attack, an attacker measures how long a comparison takes to
     * determine how many characters match. This method always compares all characters
     * regardless of where the first mismatch occurs, making timing analysis useless.</p>
     *
     * @param a the first string to compare
     * @param b the second string to compare
     * @return {@code true} if both strings are equal, {@code false} otherwise
     */
    private static boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) {
            return false;
        }

        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            // XOR each character pair; any difference sets bits in result
            result |= a.charAt(i) ^ b.charAt(i);
        }
        // result is 0 only if all characters matched
        return result == 0;
    }
}
