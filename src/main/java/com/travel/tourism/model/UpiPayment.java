package com.travel.tourism.model;

import com.travel.tourism.exception.PaymentFailedException;
import com.travel.tourism.util.Validator;

/**
 * UpiPayment - Demonstrates POLYMORPHISM (subclass of Payment overriding validate/processPayment).
 *
 * <p>Handles Unified Payments Interface (UPI) transactions (e.g. Google Pay, PhonePe, Paytm).
 * Validates the VPA/UPI ID format before simulating gateway processing.</p>
 *
 * <p>OOP Concepts demonstrated:
 * <ul>
 *   <li><strong>INHERITANCE</strong> – Extends {@link Payment}.</li>
 *   <li><strong>POLYMORPHISM</strong> – Custom implementations of {@link #validate()} and {@link #processPayment()}.</li>
 *   <li><strong>ENCAPSULATION</strong> – Private {@code upiId} with getter/setter.</li>
 * </ul>
 * </p>
 *
 * @author Travel &amp; Tourism Management System
 * @version 1.0
 */
public class UpiPayment extends Payment {

    private String upiId;

    public UpiPayment() {
        super();
        setMethod("UPI");
    }

    public UpiPayment(int bookingId, double amount, String upiId) {
        super(bookingId, "UPI", amount);
        this.upiId = upiId;
    }

    public String getUpiId() {
        return upiId;
    }

    public void setUpiId(String upiId) {
        this.upiId = upiId;
    }

    @Override
    public boolean validate() throws PaymentFailedException {
        if (!Validator.isNotEmpty(upiId)) {
            throw new PaymentFailedException("UPI ID cannot be blank.");
        }
        if (!Validator.isValidUpiId(upiId)) {
            throw new PaymentFailedException("Invalid UPI ID format. Format should be username@bank (e.g., name@okhdfcbank).");
        }
        if (getAmount() <= 0) {
            throw new PaymentFailedException("Payment amount must be greater than zero.");
        }
        return true;
    }

    @Override
    public String processPayment() throws PaymentFailedException {
        validate();
        // Simulate gateway transaction
        String txnId = generateTransactionId();
        setTransactionId(txnId);
        setStatus("SUCCESS");
        return txnId;
    }

    @Override
    public String getPaymentMethod() {
        return "UPI";
    }

    @Override
    public String getPaymentDetails() {
        return "UPI ID: " + upiId;
    }
}
