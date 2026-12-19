package com.travel.tourism.exception;

/**
 * InvalidLoginException - Custom checked exception for authentication failures.
 *
 * <p><b>OOP Concept Demonstrated: Custom Exceptions (Inheritance & Polymorphism)</b></p>
 * <p>This class extends {@link Exception} to create a domain-specific checked exception
 * that represents login/authentication failures in the Travel & Tourism Management System.
 * By extending Exception (checked), callers are forced to handle authentication errors
 * explicitly, enforcing robust error handling throughout the application.</p>
 *
 * <p>Use cases include:</p>
 * <ul>
 *   <li>Invalid username or password during login</li>
 *   <li>Account locked or disabled</li>
 *   <li>Session expiration</li>
 *   <li>Unauthorized access attempts</li>
 * </ul>
 *
 * @author Travel & Tourism Management System
 * @version 1.0
 */
public class InvalidLoginException extends Exception {

    /**
     * Serial version UID for serialization compatibility.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new InvalidLoginException with a default error message.
     * <p>The default message indicates that the provided login credentials are invalid.</p>
     */
    public InvalidLoginException() {
        super("Invalid login credentials. Please check your username and password.");
    }

    /**
     * Constructs a new InvalidLoginException with the specified detail message.
     *
     * @param message the detail message explaining the cause of the login failure
     */
    public InvalidLoginException(String message) {
        super(message);
    }

    /**
     * Constructs a new InvalidLoginException with the specified detail message and cause.
     * <p>This constructor is useful when the login failure is caused by an underlying
     * exception (e.g., a database connectivity issue during authentication).</p>
     *
     * @param message the detail message explaining the cause of the login failure
     * @param cause   the underlying throwable that caused this exception
     */
    public InvalidLoginException(String message, Throwable cause) {
        super(message, cause);
    }
}
