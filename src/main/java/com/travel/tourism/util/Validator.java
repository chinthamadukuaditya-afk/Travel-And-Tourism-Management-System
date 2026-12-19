package com.travel.tourism.util;

import com.travel.tourism.exception.InvalidInputException;

import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Validator - Comprehensive input validation utility class.
 *
 * <p><b>OOP Concept Demonstrated: Static Utility Methods & Single Responsibility Principle</b></p>
 * <p>This class has a single, focused responsibility: validating user input. It provides
 * a collection of static methods for common validation tasks such as email format checking,
 * password strength verification, phone number validation, and payment information validation.</p>
 *
 * <p>All methods are stateless and thread-safe, making them suitable for concurrent use
 * across the application. Validation logic is centralized here to avoid duplication and
 * ensure consistent validation rules throughout the system.</p>
 *
 * <p>Two styles of validation are provided:</p>
 * <ul>
 *   <li><b>Boolean validators</b> (e.g., {@code isValidEmail}) - return true/false,
 *       suitable for UI-level validation where the caller handles the error display</li>
 *   <li><b>Throwing validators</b> (e.g., {@code validateRequired}) - throw
 *       {@link InvalidInputException} with descriptive messages, suitable for
 *       service-layer validation</li>
 * </ul>
 *
 * @author Travel & Tourism Management System
 * @version 1.0
 */
public final class Validator {

    /**
     * Precompiled regex pattern for email validation.
     * <p>Matches standard email formats like "user@domain.com". The pattern allows
     * alphanumeric characters, dots, underscores, percent signs, plus signs, and
     * hyphens in the local part, followed by @ and a valid domain with at least
     * one dot and a 2-7 character TLD.</p>
     */
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,7}$"
    );

    /**
     * Precompiled regex pattern for phone number validation.
     * <p>Matches exactly 10 digits, which is the standard format for phone
     * numbers in many countries (without country code).</p>
     */
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^[0-9]{10}$"
    );

    /**
     * Precompiled regex pattern for UPI ID validation.
     * <p>Matches the format "username@bankhandle" where the username can contain
     * alphanumeric characters, dots, underscores, and hyphens, and the bank handle
     * is alphanumeric.</p>
     */
    private static final Pattern UPI_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._-]+@[A-Za-z0-9]+$"
    );

    /**
     * Precompiled regex pattern for CVV validation.
     * <p>Matches exactly 3 digits (standard CVV format for most card types).</p>
     */
    private static final Pattern CVV_PATTERN = Pattern.compile(
            "^[0-9]{3}$"
    );

    /**
     * Minimum required password length.
     */
    private static final int MIN_PASSWORD_LENGTH = 6;

    /**
     * Private constructor to prevent instantiation of this utility class.
     *
     * @throws UnsupportedOperationException always, if called via reflection
     */
    private Validator() {
        throw new UnsupportedOperationException(
                "Validator is a utility class and cannot be instantiated.");
    }

    /**
     * Validates whether the given string is a properly formatted email address.
     * <p>Checks against a standard email regex pattern. Does not verify that the
     * email address actually exists or can receive mail.</p>
     *
     * @param email the email string to validate
     * @return {@code true} if the email matches the expected format, {@code false} otherwise
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validates whether the given password meets minimum strength requirements.
     * <p>Currently requires a minimum length of {@value #MIN_PASSWORD_LENGTH} characters.
     * The password must not be null or blank.</p>
     *
     * @param password the password string to validate
     * @return {@code true} if the password meets the minimum requirements, {@code false} otherwise
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.isBlank()) {
            return false;
        }
        return password.length() >= MIN_PASSWORD_LENGTH;
    }

    /**
     * Validates whether the given string is a valid 10-digit phone number.
     * <p>Accepts exactly 10 numeric digits without any separators, spaces,
     * or country code prefix.</p>
     *
     * @param phone the phone number string to validate
     * @return {@code true} if the phone number is exactly 10 digits, {@code false} otherwise
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return false;
        }
        return PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    /**
     * Checks whether a string is not null and not blank (contains at least one non-whitespace character).
     *
     * @param value the string to check
     * @return {@code true} if the string is non-null and contains non-whitespace characters
     */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.isBlank();
    }

    /**
     * Checks if a person name is valid (non-empty, at least 2 characters).
     */
    public static boolean isValidName(String name) {
        return name != null && name.trim().length() >= 2;
    }

    /**
     * Validates a credit/debit card number using the Luhn algorithm (Mod 10).
     * <p>The Luhn algorithm is a checksum formula used to validate identification numbers
     * such as credit card numbers. It works by:</p>
     * <ol>
     *   <li>Starting from the rightmost digit (check digit), double every second digit</li>
     *   <li>If doubling results in a number greater than 9, subtract 9</li>
     *   <li>Sum all the digits</li>
     *   <li>If the total modulo 10 is 0, the number is valid</li>
     * </ol>
     *
     * <p>Also validates that the card number is between 13 and 19 digits long,
     * which covers all major card types (Visa, MasterCard, Amex, etc.).</p>
     *
     * @param cardNumber the card number string to validate (may contain spaces or dashes)
     * @return {@code true} if the card number passes the Luhn check, {@code false} otherwise
     */
    public static boolean isValidCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.isBlank()) {
            return false;
        }

        // Remove spaces and dashes for flexibility
        String sanitized = cardNumber.replaceAll("[\\s-]", "");

        // Card numbers are typically between 13 and 19 digits
        if (!sanitized.matches("^[0-9]{13,19}$")) {
            return false;
        }

        // Luhn Algorithm (Mod 10 check)
        int sum = 0;
        boolean alternate = false;

        // Process digits from right to left
        for (int i = sanitized.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(sanitized.charAt(i));

            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9; // Equivalent to summing the two digits of the product
                }
            }

            sum += digit;
            alternate = !alternate;
        }

        // Valid if total sum is divisible by 10
        return (sum % 10) == 0;
    }

    /**
     * Validates whether the given string is a valid UPI (Unified Payments Interface) ID.
     * <p>A valid UPI ID follows the format "username@bankhandle", for example
     * "john.doe@okicici" or "user123@ybl".</p>
     *
     * @param upiId the UPI ID string to validate
     * @return {@code true} if the UPI ID matches the expected format, {@code false} otherwise
     */
    public static boolean isValidUpiId(String upiId) {
        if (upiId == null || upiId.isBlank()) {
            return false;
        }
        return UPI_PATTERN.matcher(upiId.trim()).matches();
    }

    /**
     * Validates whether the given string is a valid 3-digit CVV (Card Verification Value).
     *
     * @param cvv the CVV string to validate
     * @return {@code true} if the CVV is exactly 3 numeric digits, {@code false} otherwise
     */
    public static boolean isValidCvv(String cvv) {
        if (cvv == null || cvv.isBlank()) {
            return false;
        }
        return CVV_PATTERN.matcher(cvv.trim()).matches();
    }

    /**
     * Validates whether the given card expiry month and year represent a date that has not passed.
     * <p>Compares the expiry date against the current date. A card is considered valid
     * if its expiry month/year is the current month or any future month.</p>
     *
     * @param month the expiry month (1-12)
     * @param year  the expiry year (full 4-digit year, e.g., 2025)
     * @return {@code true} if the expiry date is in the current month or future, {@code false} otherwise
     */
    public static boolean isValidExpiryDate(int month, int year) {
        // Validate month range
        if (month < 1 || month > 12) {
            return false;
        }

        // Validate year is reasonable (not more than 20 years in the future)
        LocalDate now = LocalDate.now();
        int currentYear = now.getYear();
        if (year < currentYear || year > currentYear + 20) {
            return false;
        }

        // Check if the card has expired
        // A card is valid through the last day of the expiry month
        if (year == currentYear) {
            return month >= now.getMonthValue();
        }

        // If the year is in the future, the card is valid regardless of month
        return true;
    }

    /**
     * Validates that a required field is not empty, throwing an exception if it is.
     * <p>This is a "throwing validator" designed for service-layer validation where
     * invalid input should halt processing immediately with a descriptive error message.</p>
     *
     * @param value     the value to validate
     * @param fieldName the human-readable field name to include in the error message
     * @throws InvalidInputException if the value is null or blank
     */
    public static void validateRequired(String value, String fieldName)
            throws InvalidInputException {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException(fieldName + " is required and cannot be empty.");
        }
    }
}
