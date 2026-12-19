package com.travel.tourism.model;

/**
 * PriceCalculable Interface - Demonstrates INTERFACES (OOP concept).
 *
 * <p>Defines the contract for any entity whose price can be calculated with
 * support for base pricing, group discounts, tax computation, and a
 * detailed price breakdown. This interface enforces a consistent pricing
 * strategy across all travel packages in the system.</p>
 *
 * @author Travel &amp; Tourism Management System
 * @version 1.0
 */
public interface PriceCalculable {

    /**
     * Returns the base price per person before any discounts or taxes.
     *
     * @return the base price per person
     */
    double getBasePrice();

    /**
     * Calculates the applicable discount based on the number of travelers.
     * Larger groups typically receive higher discounts.
     *
     * @param travelers the number of travelers in the booking
     * @return the discount amount (as a monetary value, not a percentage)
     */
    double calculateDiscount(int travelers);

    /**
     * Calculates the tax on a given monetary amount. The tax rate is
     * determined by the implementing class (e.g., GST at 5%).
     *
     * @param amount the amount on which to calculate tax
     * @return the tax amount
     */
    double calculateTax(double amount);

    /**
     * Generates a human-readable price breakdown string showing the base
     * price, discount, subtotal, tax, and final total for the given
     * number of travelers.
     *
     * @param travelers the number of travelers
     * @return a formatted multi-line string with the complete price breakdown
     */
    String getPriceBreakdown(int travelers);
}
