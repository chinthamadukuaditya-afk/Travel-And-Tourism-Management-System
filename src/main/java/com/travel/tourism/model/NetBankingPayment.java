package com.travel.tourism.model;

import com.travel.tourism.exception.PaymentFailedException;
import com.travel.tourism.util.Validator;

/**
 * NetBankingPayment - Demonstrates POLYMORPHISM (subclass of Payment).
 *
 * <p>Handles internet banking transactions across supported domestic/international banks.
 * Validates selected bank institution and simulates instant netbanking transfer.</p>
 *
 * <p>OOP Concepts demonstrated:
 * <ul>
 *   <li><strong>INHERITANCE</strong> – Extends {@link Payment}.</li>
 *   <li><strong>POLYMORPHISM</strong> – Custom implementations of {@link #validate()} and {@link #processPayment()}.</li>
 *   <li><strong>ENCAPSULATION</strong> – Private {@code bankName} field.</li>
 * </ul>
 * </p>
 *
 * @author Travel &amp; Tourism Management System
 * @version 1.0
 */
public class NetBankingPayment extends Payment {

    private String bankName;

    public NetBankingPayment() {
        super();
        setMethod("NET_BANKING");
    }

    public NetBankingPayment(int bookingId, double amount, String bankName) {
        super(bookingId, "NET_BANKING", amount);
        this.bankName = bankName;
    }

    @Override
    public boolean validate() throws PaymentFailedException {
        if (!Validator.isNotEmpty(bankName) || "Select Bank".equalsIgnoreCase(bankName.trim())) {
            throw new PaymentFailedException("Please select a valid banking institution.");
        }
        if (getAmount() <= 0) {
            throw new PaymentFailedException("Payment amount must be greater than zero.");
        }
        return true;
    }

    @Override
    public String processPayment() throws PaymentFailedException {
        validate();
        String txnId = generateTransactionId();
        setTransactionId(txnId);
        setStatus("SUCCESS");
        return txnId;
    }

    @Override
    public String getPaymentMethod() {
        return "NET_BANKING";
    }

    @Override
    public String getPaymentDetails() {
        return "Net Banking - " + bankName;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }
}
