package com.travel.tourism.exception;

/**
 * InvalidInputException - Custom checked exception for input validation failures.
 *
 * <p><b>OOP Concept Demonstrated: Custom Exceptions (Inheritance & Polymorphism)</b></p>
 * <p>This class extends {@link Exception} to create a domain-specific checked exception
 * that represents input validation failures in the Travel & Tourism Management System.
 * By extending Exception (checked), callers are forced to handle validation errors
 * explicitly, ensuring user input is always properly validated before processing.</p>
 *
 * <p>Use cases include:</p>
 * <ul>
 *   <li>Empty or null required fields</li>
 *   <li>Invalid email format</li>
 *   <li>Password not meeting complexity requirements</li>
 *   <li>Invalid phone number format</li>
 *   <li>Date range validation failures</li>
 *   <li>Numeric input out of valid range</li>
 * </ul>
 *
 * @author Travel & Tourism Management System
 * @version 1.0
 */
public class InvalidInputException extends Exception {

    /**
     * Serial version UID for serialization compatibility.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new InvalidInputException with a default error message.
     * <p>The default message indicates that the provided input is invalid.</p>
     */
    public InvalidInputException() {
        super("Invalid input provided. Please check your entries and try again.");
    }

    /**
     * Constructs a new InvalidInputException with the specified detail message.
     *
     * @param message the detail message explaining which input is invalid and why
     */
    public InvalidInputException(String message) {
        super(message);
    }

    /**
     * Constructs a new InvalidInputException with the specified detail message and cause.
     * <p>This constructor is useful when the validation failure is caused by an underlying
     * exception (e.g., a NumberFormatException when parsing numeric input).</p>
     *
     * @param message the detail message explaining which input is invalid and why
     * @param cause   the underlying throwable that caused this exception
     */
    public InvalidInputException(String message, Throwable cause) {
        super(message, cause);
    }
}
