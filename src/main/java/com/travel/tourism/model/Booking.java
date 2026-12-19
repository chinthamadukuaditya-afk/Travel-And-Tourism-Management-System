package com.travel.tourism.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Booking Model - Demonstrates ENCAPSULATION with private fields and public accessors.
 *
 * <p>Represents a booking made by a customer for a specific travel package.
 * Tracks the number of travelers, travel date, total price, and booking
 * status. Transient display fields are populated from JOIN queries for
 * UI rendering purposes.</p>
 *
 * <p>OOP Concepts demonstrated:
 * <ul>
 *   <li><strong>ENCAPSULATION</strong> – All fields are private with controlled
 *       access through getters and setters.</li>
 * </ul>
 * </p>
 *
 * @author Travel &amp; Tourism Management System
 * @version 1.0
 */
public class Booking {

    // ──────────────────────────────────────────────
    // Private Fields (ENCAPSULATION)
    // ──────────────────────────────────────────────

    /** Unique identifier for the booking. */
    private int id;

    /** Foreign key linking to the user (customer) who made the booking. */
    private int userId;

    /** Foreign key linking to the booked travel package. */
    private int packageId;

    /** Number of travelers in this booking. */
    private int travelers;

    /** Planned date of travel. */
    private LocalDate travelDate;

    /** Total computed price for this booking (after discount and tax). */
    private double totalPrice;

    /**
     * Current status of the booking.
     * Possible values: "CONFIRMED", "PENDING_PAYMENT", "CANCELLED".
     */
    private String status;

    /** Timestamp when the booking was created. */
    private LocalDateTime bookingDate;

    // ──────────────────────────────────────────────
    // Transient / Display Fields
    // (populated from JOINs for UI display)
    // ──────────────────────────────────────────────

    /** Package name (populated via JOIN). */
    private String packageName;

    /** Destination name / label (populated via JOIN, e.g., "Paris, France"). */
    private String destinationName;

    /** Payment status label for display (e.g., "Paid", "Pending"). */
    private String paymentStatus;

    // ──────────────────────────────────────────────
    // Constructors
    // ──────────────────────────────────────────────

    /**
     * Default no-argument constructor.
     * Initializes booking status to "PENDING_PAYMENT" and booking date to now.
     */
    public Booking() {
        this.status = "PENDING_PAYMENT";
        this.bookingDate = LocalDateTime.now();
    }

    /**
     * Parameterized constructor that initializes all core booking fields.
     *
     * @param id          the unique booking identifier
     * @param userId      the customer ID
     * @param packageId   the travel package ID
     * @param travelers   the number of travelers
     * @param travelDate  the planned travel date
     * @param totalPrice  the total price for the booking
     * @param status      the booking status
     * @param bookingDate the timestamp when the booking was created
     */
    public Booking(int id, int userId, int packageId, int travelers,
                   LocalDate travelDate, double totalPrice, String status,
                   LocalDateTime bookingDate) {
        this.id = id;
        this.userId = userId;
        this.packageId = packageId;
        this.travelers = travelers;
        this.travelDate = travelDate;
        this.totalPrice = totalPrice;
        this.status = status;
        this.bookingDate = bookingDate;
    }

    // ──────────────────────────────────────────────
    // Getters and Setters (ENCAPSULATION)
    // ──────────────────────────────────────────────

    /**
     * Gets the booking ID.
     *
     * @return the booking ID
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the booking ID.
     *
     * @param id the booking ID to set
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Gets the user (customer) ID.
     *
     * @return the user ID
     */
    public int getUserId() {
        return userId;
    }

    /**
     * Sets the user (customer) ID.
     *
     * @param userId the user ID to set
     */
    public void setUserId(int userId) {
        this.userId = userId;
    }

    /**
     * Gets the travel package ID.
     *
     * @return the package ID
     */
    public int getPackageId() {
        return packageId;
    }

    /**
     * Sets the travel package ID.
     *
     * @param packageId the package ID to set
     */
    public void setPackageId(int packageId) {
        this.packageId = packageId;
    }

    /**
     * Gets the number of travelers.
     *
     * @return the number of travelers
     */
    public int getTravelers() {
        return travelers;
    }

    public int getNumTravelers() {
        return travelers;
    }

    /**
     * Sets the number of travelers.
     *
     * @param travelers the number of travelers to set
     */
    public void setTravelers(int travelers) {
        this.travelers = travelers;
    }

    public void setNumTravelers(int travelers) {
        this.travelers = travelers;
    }

    /**
     * Gets the planned travel date.
     *
     * @return the travel date
     */
    public LocalDate getTravelDate() {
        return travelDate;
    }

    /**
     * Sets the planned travel date.
     *
     * @param travelDate the travel date to set
     */
    public void setTravelDate(LocalDate travelDate) {
        this.travelDate = travelDate;
    }

    /**
     * Gets the total price for this booking.
     *
     * @return the total price
     */
    public double getTotalPrice() {
        return totalPrice;
    }

    /**
     * Sets the total price for this booking.
     *
     * @param totalPrice the total price to set
     */
    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    /**
     * Gets the booking status.
     *
     * @return the status ("CONFIRMED", "PENDING_PAYMENT", or "CANCELLED")
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the booking status.
     *
     * @param status the status to set
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Gets the booking creation timestamp.
     *
     * @return the booking date/time
     */
    public LocalDateTime getBookingDate() {
        return bookingDate;
    }

    /**
     * Sets the booking creation timestamp.
     *
     * @param bookingDate the booking date/time to set
     */
    public void setBookingDate(LocalDateTime bookingDate) {
        this.bookingDate = bookingDate;
    }

    // ── Transient / Display Field Getters & Setters ──

    /**
     * Gets the package name (display field).
     *
     * @return the package name
     */
    public String getPackageName() {
        return packageName;
    }

    /**
     * Sets the package name (display field).
     *
     * @param packageName the package name to set
     */
    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    /**
     * Gets the destination name (display field).
     *
     * @return the destination name
     */
    public String getDestinationName() {
        return destinationName;
    }

    /**
     * Sets the destination name (display field).
     *
     * @param destinationName the destination name to set
     */
    public void setDestinationName(String destinationName) {
        this.destinationName = destinationName;
    }

    /**
     * Gets the payment status (display field).
     *
     * @return the payment status label
     */
    public String getPaymentStatus() {
        return paymentStatus;
    }

    /**
     * Sets the payment status (display field).
     *
     * @param paymentStatus the payment status to set
     */
    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    // ──────────────────────────────────────────────
    // toString Override
    // ──────────────────────────────────────────────

    /**
     * Returns a string representation of this booking.
     *
     * @return a formatted string describing the booking
     */
    @Override
    public String toString() {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");

        String travelDateStr = (travelDate != null) ? travelDate.format(dateFormatter) : "N/A";
        String bookingDateStr = (bookingDate != null) ? bookingDate.format(dateTimeFormatter) : "N/A";

        return String.format(
                "Booking{id=%d, userId=%d, packageId=%d, packageName='%s', " +
                "destination='%s', travelers=%d, travelDate='%s', " +
                "totalPrice=₹%.2f, status='%s', bookingDate='%s', paymentStatus='%s'}",
                id, userId, packageId,
                packageName != null ? packageName : "N/A",
                destinationName != null ? destinationName : "N/A",
                travelers, travelDateStr,
                totalPrice, status, bookingDateStr,
                paymentStatus != null ? paymentStatus : "N/A");
    }
}
