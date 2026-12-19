package com.travel.tourism.model;

import java.time.LocalDateTime;
import java.util.Random;

import com.travel.tourism.exception.PaymentFailedException;

/**
 * Payment (Abstract Class) - Demonstrates ABSTRACTION, POLYMORPHISM, and INTERFACES.
 *
 * <p>Base abstract class representing a financial payment transaction linked to a
 * {@link Booking}. Implements the {@link Payable} interface contract. Concrete
 * subclasses ({@link UpiPayment}, {@link CardPayment}, {@link NetBankingPayment})
 * provide specific validation and processing rules.</p>
 *
 * <p>OOP Concepts demonstrated:
 * <ul>
 *   <li><strong>ABSTRACTION</strong> – Common state and partial implementation.</li>
 *   <li><strong>POLYMORPHISM</strong> – Contract implemented differently by subclasses.</li>
 *   <li><strong>ENCAPSULATION</strong> – Private fields with public getters/setters.</li>
 * </ul>
 * </p>
 *
 * @author Travel &amp; Tourism Management System
 * @version 1.0
 */
public abstract class Payment implements Payable {

    private int id;
    private int bookingId;
    private String method;
    private double amount;
    private String transactionId;
    private String status; // "SUCCESS", "FAILED", "PENDING"
    private LocalDateTime paymentDate;

    public Payment() {
        this.status = "PENDING";
        this.paymentDate = LocalDateTime.now();
    }

    public Payment(int bookingId, String method, double amount) {
        this();
        this.bookingId = bookingId;
        this.method = method;
        this.amount = amount;
    }

    public Payment(int id, int bookingId, String method, double amount,
                   String transactionId, String status, LocalDateTime paymentDate) {
        this.id = id;
        this.bookingId = bookingId;
        this.method = method;
        this.amount = amount;
        this.transactionId = transactionId;
        this.status = status;
        this.paymentDate = paymentDate;
    }

    /**
     * Utility method to generate a unique transaction ID.
     * Format: TXN + timestamp + 4-digit random number.
     *
     * @return unique transaction string
     */
    public static String generateTransactionId() {
        long timestamp = System.currentTimeMillis();
        int randomDigits = 1000 + new Random().nextInt(9000);
        return "TXN" + timestamp + randomDigits;
    }

    // Abstract methods inherited from Payable:
    @Override
    public abstract boolean validate() throws PaymentFailedException;

    @Override
    public abstract String processPayment() throws PaymentFailedException;

    @Override
    public abstract String getPaymentMethod();

    @Override
    public abstract String getPaymentDetails();

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    @Override
    public String toString() {
        return String.format("Payment[id=%d, bookingId=%d, method=%s, amount=₹%.2f, txn=%s, status=%s]",
                id, bookingId, method, amount, transactionId, status);
    }
}
