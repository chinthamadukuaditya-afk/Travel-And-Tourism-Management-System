package com.travel.tourism.model;

import com.travel.tourism.exception.PaymentFailedException;

/**
 * Payable Interface - Demonstrates INTERFACES and ABSTRACTION (OOP concepts).
 *
 * <p>Defines the contract for any payment method within the Travel &amp; Tourism
 * Management System. Implementing classes must provide validation logic,
 * payment processing, and descriptive information about the payment method.
 * All payment operations may throw {@link PaymentFailedException} if the
 * payment cannot be completed successfully.</p>
 *
 * @author Travel &amp; Tourism Management System
 * @version 1.0
 */
public interface Payable {

    /**
     * Validates the payment information (e.g., card number, UPI ID, bank name)
     * before processing. This method should be called before
     * {@link #processPayment()} to ensure data integrity.
     *
     * @return {@code true} if the payment information is valid
     * @throws PaymentFailedException if validation fails due to invalid data
     */
    boolean validate() throws PaymentFailedException;

    /**
     * Processes the payment and returns a unique transaction identifier.
     * This method simulates a real payment gateway interaction.
     *
     * @return the unique transaction ID for the completed payment
     * @throws PaymentFailedException if the payment processing fails
     */
    String processPayment() throws PaymentFailedException;

    /**
     * Returns the name of the payment method (e.g., "UPI", "CARD", "NET_BANKING").
     *
     * @return the payment method name
     */
    String getPaymentMethod();

    /**
     * Returns a human-readable description of the payment details,
     * with sensitive information masked where appropriate.
     *
     * @return a string describing the payment details
     */
    String getPaymentDetails();
}
