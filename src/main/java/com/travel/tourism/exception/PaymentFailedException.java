package com.travel.tourism.exception;

/**
 * PaymentFailedException - Custom checked exception for payment processing failures.
 *
 * <p><b>OOP Concept Demonstrated: Custom Exceptions (Inheritance & Polymorphism)</b></p>
 * <p>This class extends {@link Exception} to create a domain-specific checked exception
 * that represents payment processing failures in the Travel & Tourism Management System.
 * By extending Exception (checked), callers are forced to handle payment errors
 * explicitly, ensuring financial transactions are never silently lost.</p>
 *
 * <p>Use cases include:</p>
 * <ul>
 *   <li>Invalid card number or expired card</li>
 *   <li>Insufficient funds</li>
 *   <li>Payment gateway timeout or rejection</li>
 *   <li>Invalid UPI ID or CVV</li>
 *   <li>Transaction processing errors</li>
 * </ul>
 *
 * @author Travel & Tourism Management System
 * @version 1.0
 */
public class PaymentFailedException extends Exception {

    /**
     * Serial version UID for serialization compatibility.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new PaymentFailedException with a default error message.
     * <p>The default message indicates that payment processing has failed.</p>
     */
    public PaymentFailedException() {
        super("Payment processing failed. Please try again or use a different payment method.");
    }

    /**
     * Constructs a new PaymentFailedException with the specified detail message.
     *
     * @param message the detail message explaining the cause of the payment failure
     */
    public PaymentFailedException(String message) {
        super(message);
    }

    /**
     * Constructs a new PaymentFailedException with the specified detail message and cause.
     * <p>This constructor is useful when the payment failure is caused by an underlying
     * exception (e.g., a network timeout while communicating with the payment gateway).</p>
     *
     * @param message the detail message explaining the cause of the payment failure
     * @param cause   the underlying throwable that caused this exception
     */
    public PaymentFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
