package com.travel.tourism.exception;

/**
 * DatabaseException - Custom unchecked exception for database operation failures.
 *
 * <p><b>OOP Concept Demonstrated: Custom Exceptions (Inheritance & Polymorphism)</b></p>
 * <p>This class extends {@link RuntimeException} to create a domain-specific unchecked exception
 * that represents database operation failures in the Travel & Tourism Management System.
 * By extending RuntimeException (unchecked), database errors can propagate through the
 * call stack without requiring explicit throws declarations, which is appropriate since
 * database failures are typically unrecoverable at the point of occurrence and should be
 * handled at a higher level (e.g., the UI layer).</p>
 *
 * <p>Use cases include:</p>
 * <ul>
 *   <li>Connection failures to MySQL database</li>
 *   <li>SQL syntax or constraint violation errors</li>
 *   <li>Transaction rollback failures</li>
 *   <li>Result set processing errors</li>
 *   <li>Connection pool exhaustion</li>
 * </ul>
 *
 * @author Travel & Tourism Management System
 * @version 1.0
 */
public class DatabaseException extends RuntimeException {

    /**
     * Serial version UID for serialization compatibility.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new DatabaseException with a default error message.
     * <p>The default message indicates that a database operation has failed.</p>
     */
    public DatabaseException() {
        super("A database error occurred. Please try again later.");
    }

    /**
     * Constructs a new DatabaseException with the specified detail message.
     *
     * @param message the detail message explaining the database failure
     */
    public DatabaseException(String message) {
        super(message);
    }

    /**
     * Constructs a new DatabaseException with the specified detail message and cause.
     * <p>This constructor is the most commonly used, wrapping the original SQLException
     * with a user-friendly message while preserving the root cause for logging.</p>
     *
     * @param message the detail message explaining the database failure
     * @param cause   the underlying throwable (typically a SQLException) that caused this exception
     */
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
