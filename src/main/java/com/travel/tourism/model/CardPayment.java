package com.travel.tourism.model;

import com.travel.tourism.exception.PaymentFailedException;
import com.travel.tourism.util.Validator;

/**
 * CardPayment - Demonstrates POLYMORPHISM (subclass of Payment).
 *
 * <p>Handles Credit and Debit card transactions. Uses the Luhn algorithm
 * to validate card numbers, checks expiration date, and CVV before simulating
 * payment gateway authorization.</p>
 *
 * <p>OOP Concepts demonstrated:
 * <ul>
 *   <li><strong>INHERITANCE</strong> – Extends {@link Payment}.</li>
 *   <li><strong>POLYMORPHISM</strong> – Custom validation and processing logic.</li>
 *   <li><strong>ENCAPSULATION</strong> – Private card details with safe masked output.</li>
 * </ul>
 * </p>
 *
 * @author Travel &amp; Tourism Management System
 * @version 1.0
 */
public class CardPayment extends Payment {

    private String cardNumber;
    private String cardHolderName;
    private int expiryMonth;
    private int expiryYear;
    private String cvv;

    public CardPayment() {
        super();
        setMethod("CARD");
    }

    public CardPayment(int bookingId, double amount, String cardNumber,
                       String cardHolderName, int expiryMonth, int expiryYear, String cvv) {
        super(bookingId, "CARD", amount);
        this.cardNumber = cardNumber;
        this.cardHolderName = cardHolderName;
        this.expiryMonth = expiryMonth;
        this.expiryYear = expiryYear;
        this.cvv = cvv;
    }

    @Override
    public boolean validate() throws PaymentFailedException {
        if (!Validator.isNotEmpty(cardHolderName)) {
            throw new PaymentFailedException("Cardholder name is required.");
        }
        if (!Validator.isValidCardNumber(cardNumber)) {
            throw new PaymentFailedException("Invalid card number. Please check the digits and try again.");
        }
        if (!Validator.isValidExpiryDate(expiryMonth, expiryYear)) {
            throw new PaymentFailedException("Card has expired or invalid expiry date provided.");
        }
        if (!Validator.isValidCvv(cvv)) {
            throw new PaymentFailedException("Invalid CVV. Please provide a 3-digit CVV.");
        }
        if (getAmount() <= 0) {
            throw new PaymentFailedException("Payment amount must be greater than zero.");
        }
        return true;
    }

    @Override
    public String processPayment() throws PaymentFailedException {
        validate();
        // Simulate payment authorization
        String txnId = generateTransactionId();
        setTransactionId(txnId);
        setStatus("SUCCESS");
        return txnId;
    }

    @Override
    public String getPaymentMethod() {
        return "CARD";
    }

    @Override
    public String getPaymentDetails() {
        String cleanNumber = cardNumber != null ? cardNumber.replaceAll("\\s+", "") : "";
        String lastFour = cleanNumber.length() >= 4 ? cleanNumber.substring(cleanNumber.length() - 4) : "****";
        return String.format("Card ending in %s (%s)", lastFour, cardHolderName);
    }

    // Getters and Setters
    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getCardHolderName() { return cardHolderName; }
    public void setCardHolderName(String cardHolderName) { this.cardHolderName = cardHolderName; }

    public int getExpiryMonth() { return expiryMonth; }
    public void setExpiryMonth(int expiryMonth) { this.expiryMonth = expiryMonth; }

    public int getExpiryYear() { return expiryYear; }
    public void setExpiryYear(int expiryYear) { this.expiryYear = expiryYear; }

    public String getCvv() { return cvv; }
    public void setCvv(String cvv) { this.cvv = cvv; }
}
