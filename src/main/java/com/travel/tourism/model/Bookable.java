package com.travel.tourism.model;

/**
 * Bookable Interface - Demonstrates INTERFACES (OOP concept).
 *
 * <p>Defines the contract for any entity that can be booked within the
 * Travel &amp; Tourism Management System. Classes implementing this interface
 * must provide availability checks, booking detail summaries, and total
 * price calculations based on the number of travelers.</p>
 *
 * @author Travel &amp; Tourism Management System
 * @version 1.0
 */
public interface Bookable {

    /**
     * Checks whether this bookable entity is currently available for booking.
     *
     * @return {@code true} if the entity is available, {@code false} otherwise
     */
    boolean isAvailable();

    /**
     * Returns a human-readable summary of the booking details, including
     * the package name, destination, duration, and other relevant information.
     *
     * @return a formatted string containing the booking details
     */
    String getBookingDetails();

    /**
     * Calculates the total price for a given number of travelers, applying
     * any applicable discounts and taxes.
     *
     * @param travelers the number of travelers for this booking
     * @return the total price including discounts and taxes
     */
    double calculateTotalPrice(int travelers);
}
