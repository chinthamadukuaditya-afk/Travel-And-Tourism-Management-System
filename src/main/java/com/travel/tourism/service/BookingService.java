package com.travel.tourism.service;

import com.travel.tourism.dao.BookingDAO;
import com.travel.tourism.dao.PackageDAO;
import com.travel.tourism.dao.PaymentDAO;
import com.travel.tourism.exception.InvalidInputException;
import com.travel.tourism.exception.PaymentFailedException;
import com.travel.tourism.model.Booking;
import com.travel.tourism.model.Payment;
import com.travel.tourism.model.TravelPackage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Demonstrates SERVICE LAYER pattern - encapsulates booking business logic.
 *
 * <p>This service class orchestrates the complete booking lifecycle: creation,
 * cancellation, and payment processing. It enforces all business rules such as
 * travel-date validation, traveler-count limits, and payment verification
 * before allowing state transitions on bookings.</p>
 *
 * <p>OOP Concepts Demonstrated:</p>
 * <ul>
 *   <li><b>Encapsulation</b> – Booking workflow details (pricing, status transitions,
 *       payment processing) are hidden behind clean method signatures.</li>
 *   <li><b>Composition</b> – Collaborates with BookingDAO, PackageDAO, PaymentDAO,
 *       and PricingCalculator via composition rather than inheritance.</li>
 *   <li><b>Single Responsibility Principle</b> – Focuses exclusively on booking
 *       operations, delegating data access and pricing to specialised classes.</li>
 *   <li><b>Polymorphism</b> – The {@code processPayment} method works with any
 *       {@link Payment} subclass (CreditCardPayment, UPIPayment, NetBankingPayment)
 *       via the common Payment interface.</li>
 * </ul>
 *
 * @author Travel & Tourism Management System
 * @version 1.0
 */
public class BookingService {

    // ─── Data Access Objects ────────────────────────────────────────────
    /** DAO for booking CRUD operations. */
    private BookingDAO bookingDAO = new BookingDAO();

    /** DAO for retrieving travel package information. */
    private PackageDAO packageDAO = new PackageDAO();

    /** DAO for payment record persistence. */
    private PaymentDAO paymentDAO = new PaymentDAO();

    // ─── Business Logic Helpers ─────────────────────────────────────────
    /** Calculator used to compute pricing, discounts, and taxes. */
    private PricingCalculator pricingCalculator = new PricingCalculator();

    // =====================================================================
    //  BOOKING CREATION
    // =====================================================================

    /**
     * Creates a new booking for a customer.
     *
     * <p>Workflow:</p>
     * <ol>
     *   <li>Validate the number of travelers (1–10).</li>
     *   <li>Validate that the travel date is in the future.</li>
     *   <li>Retrieve the selected travel package.</li>
     *   <li>Calculate the grand total (base price × travelers − discounts + tax).</li>
     *   <li>Persist the booking with status {@code PENDING_PAYMENT}.</li>
     * </ol>
     *
     * @param userId     the ID of the customer making the booking
     * @param packageId  the ID of the selected travel package
     * @param travelers  the number of travelers (1–10)
     * @param travelDate the desired date of travel (must be in the future)
     * @return the newly created {@link Booking} with its generated ID
     * @throws InvalidInputException if any validation rule is violated
     */
    public Booking createBooking(int userId, int packageId, int travelers,
                                 LocalDate travelDate) throws InvalidInputException {

        // ── Step 1: Validate traveler count ────────────────────────────
        if (travelers < 1 || travelers > 10) {
            throw new InvalidInputException(
                    "Number of travelers must be between 1 and 10");
        }

        // ── Step 2: Validate travel date is in the future ──────────────
        if (travelDate == null || !travelDate.isAfter(LocalDate.now())) {
            throw new InvalidInputException(
                    "Travel date must be in the future");
        }

        // ── Step 3: Retrieve the travel package ────────────────────────
        TravelPackage pkg = packageDAO.findById(packageId);
        if (pkg == null) {
            throw new InvalidInputException(
                    "Selected travel package not found");
        }

        // ── Step 4: Calculate pricing ──────────────────────────────────
        double totalPrice = pricingCalculator.calculateGrandTotal(pkg, travelers);

        // ── Step 5: Build and persist the booking ──────────────────────
        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setPackageId(packageId);
        booking.setTravelers(travelers);
        booking.setTravelDate(travelDate);
        booking.setTotalPrice(totalPrice);
        booking.setStatus("PENDING_PAYMENT");
        booking.setBookingDate(LocalDateTime.now());

        // Insert into database and capture the auto-generated ID
        int generatedId = bookingDAO.insert(booking);
        booking.setId(generatedId);

        return booking;
    }

    // =====================================================================
    //  BOOKING CANCELLATION
    // =====================================================================

    /**
     * Cancels an existing booking.
     *
     * <p>Business rules enforced:</p>
     * <ul>
     *   <li>The booking must exist in the database.</li>
     *   <li>The travel date must still be in the future (past trips cannot be cancelled).</li>
     *   <li>The booking must not already be in {@code CANCELLED} status.</li>
     * </ul>
     *
     * @param bookingId the ID of the booking to cancel
     * @return {@code true} if the cancellation was successful
     * @throws InvalidInputException if the booking cannot be cancelled
     */
    public boolean cancelBooking(int bookingId) throws InvalidInputException {
        // Step 1 – Retrieve the booking
        Booking booking = bookingDAO.findById(bookingId);
        if (booking == null) {
            throw new InvalidInputException("Booking not found");
        }

        // Step 2 – Ensure the travel date is in the future
        if (!booking.getTravelDate().isAfter(LocalDate.now())) {
            throw new InvalidInputException(
                    "Cannot cancel a booking for a past or current travel date");
        }

        // Step 3 – Ensure the booking is not already cancelled
        if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
            throw new InvalidInputException("This booking is already cancelled");
        }

        // Step 4 – Update status to CANCELLED
        return bookingDAO.updateStatus(bookingId, "CANCELLED");
    }

    // =====================================================================
    //  PAYMENT PROCESSING
    // =====================================================================

    /**
     * Processes a payment for a booking.
     *
     * <p>This method demonstrates <b>polymorphism</b> – the {@link Payment}
     * parameter can be any concrete subclass (CreditCardPayment, UPIPayment,
     * NetBankingPayment). The method calls {@code validate()} and
     * {@code processPayment()} which are implemented differently by each
     * subclass, yet this method doesn't need to know the specific type.</p>
     *
     * <p>Workflow:</p>
     * <ol>
     *   <li>Validate the payment details (card number, UPI ID, etc.).</li>
     *   <li>Process the payment and obtain a transaction ID.</li>
     *   <li>Persist the payment record in the database.</li>
     *   <li>Update the booking status to {@code CONFIRMED}.</li>
     * </ol>
     *
     * @param bookingId the ID of the booking being paid for
     * @param payment   the {@link Payment} object (any concrete subclass)
     * @return the unique transaction ID generated by the payment processor
     * @throws PaymentFailedException if validation or processing fails
     */
    public String processPayment(int bookingId, Payment payment)
            throws PaymentFailedException {

        // Step 1 – Validate the payment details (polymorphic call)
        payment.validate();

        // Step 2 – Process the payment (polymorphic call – returns txn ID)
        String transactionId = payment.processPayment();

        // Step 3 – Persist the payment record
        payment.setBookingId(bookingId);
        payment.setTransactionId(transactionId);
        paymentDAO.insert(payment);

        // Step 4 – Update the booking status to CONFIRMED
        bookingDAO.updateStatus(bookingId, "CONFIRMED");

        return transactionId;
    }

    // =====================================================================
    //  QUERY METHODS (delegated to DAOs)
    // =====================================================================

    /**
     * Retrieves all bookings for a specific user.
     *
     * @param userId the customer's database ID
     * @return a list of {@link Booking} objects (may be empty, never null)
     */
    public List<Booking> getUserBookings(int userId) {
        return bookingDAO.findByUserId(userId);
    }

    /**
     * Retrieves only bookings with status {@code PENDING_PAYMENT} for a user.
     *
     * <p>This is used by the payment screen to show bookings that still
     * need to be paid for.</p>
     *
     * @param userId the customer's database ID
     * @return a list of pending-payment {@link Booking} objects
     */
    public List<Booking> getPendingPaymentBookings(int userId) {
        return bookingDAO.findPendingPaymentByUserId(userId);
    }

    /**
     * Retrieves all payment records for a specific user.
     *
     * @param userId the customer's database ID
     * @return a list of {@link Payment} objects (may be empty, never null)
     */
    public List<Payment> getUserPayments(int userId) {
        return paymentDAO.findByUserId(userId);
    }
}
