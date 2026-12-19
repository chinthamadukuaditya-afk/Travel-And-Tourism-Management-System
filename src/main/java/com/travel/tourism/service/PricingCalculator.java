package com.travel.tourism.service;

import com.travel.tourism.model.TravelPackage;

import java.text.DecimalFormat;

/**
 * Demonstrates SERVICE LAYER pattern and ENCAPSULATION of pricing logic.
 *
 * <p>This class centralises every pricing calculation in the application:
 * base totals, group discounts, domestic bonuses, GST tax, room allocation,
 * and formatted price breakdowns. By concentrating these rules in one place,
 * any future changes to pricing policy (e.g., adjusted tax rates, new discount
 * tiers) only need to be made here.</p>
 *
 * <p>OOP Concepts Demonstrated:</p>
 * <ul>
 *   <li><b>Encapsulation</b> – Pricing constants and calculation algorithms are
 *       private/internal; callers get results through clean public methods.</li>
 *   <li><b>Single Responsibility Principle</b> – This class does one thing:
 *       compute prices. It has no knowledge of the database, UI, or network.</li>
 *   <li><b>Information Hiding</b> – Discount tiers, tax rates, and room-allocation
 *       logic are hidden behind descriptive method names.</li>
 * </ul>
 *
 * @author Travel & Tourism Management System
 * @version 1.0
 */
public class PricingCalculator {

    // ─── Pricing Constants ──────────────────────────────────────────────

    /** Goods and Services Tax rate (5%). */
    private static final double TAX_RATE = 0.05;

    /** 5% discount for small groups (4–6 travelers). */
    private static final double SMALL_GROUP_DISCOUNT = 0.05;

    /** 10% discount for large groups (7+ travelers). */
    private static final double LARGE_GROUP_DISCOUNT = 0.10;

    /** Additional 2% discount for domestic travel packages. */
    private static final double DOMESTIC_EXTRA_DISCOUNT = 0.02;

    // =====================================================================
    //  ROOM CALCULATION
    // =====================================================================

    /**
     * Calculates the number of rooms needed based on double-occupancy.
     *
     * <p>Each room accommodates up to 2 travelers. A solo traveler still
     * requires one room.</p>
     *
     * @param travelers the number of travelers
     * @return the minimum number of rooms needed
     */
    public int calculateRoomsNeeded(int travelers) {
        return (int) Math.ceil(travelers / 2.0);
    }

    // =====================================================================
    //  DISCOUNT CALCULATION
    // =====================================================================

    /**
     * Determines the total discount rate applicable to a booking.
     *
     * <p>Discount tiers:</p>
     * <table>
     *   <tr><th>Travelers</th><th>Base Discount</th></tr>
     *   <tr><td>1–3</td><td>0%</td></tr>
     *   <tr><td>4–6</td><td>5%</td></tr>
     *   <tr><td>7+</td><td>10%</td></tr>
     * </table>
     *
     * <p>An additional 2% is applied for domestic packages (type = "Domestic").</p>
     *
     * @param pkg       the travel package
     * @param travelers the number of travelers
     * @return the combined discount rate as a decimal (e.g., 0.07 for 7%)
     */
    public double calculateDiscount(TravelPackage pkg, int travelers) {
        double discount = 0.0;

        // Determine base group discount
        if (travelers >= 7) {
            discount = LARGE_GROUP_DISCOUNT;
        } else if (travelers >= 4) {
            discount = SMALL_GROUP_DISCOUNT;
        }

        // Add extra discount for domestic packages
        if (pkg != null && pkg.getType() != null
                && pkg.getType().equalsIgnoreCase("Domestic")) {
            discount += DOMESTIC_EXTRA_DISCOUNT;
        }

        return discount;
    }

    // =====================================================================
    //  GROUP LABEL
    // =====================================================================

    /**
     * Returns a human-readable label describing the group composition.
     *
     * <p>Examples:</p>
     * <ul>
     *   <li>1 → "Solo Traveler"</li>
     *   <li>2 → "Couple"</li>
     *   <li>3 → "Family (3)"</li>
     *   <li>5 → "Family (5)"</li>
     *   <li>8 → "Group (8)"</li>
     * </ul>
     *
     * @param travelers the number of travelers
     * @return a descriptive label string
     */
    public String getGroupLabel(int travelers) {
        if (travelers == 1) {
            return "Solo Traveler";
        } else if (travelers == 2) {
            return "Couple";
        } else if (travelers == 3) {
            return "Family (3)";
        } else if (travelers <= 6) {
            return "Family (" + travelers + ")";
        } else {
            return "Group (" + travelers + ")";
        }
    }

    // =====================================================================
    //  PRICE COMPONENTS
    // =====================================================================

    /**
     * Calculates the base total before any discounts or taxes.
     *
     * @param pkg       the travel package (provides pricePerPerson)
     * @param travelers the number of travelers
     * @return pricePerPerson × travelers
     */
    public double calculateBaseTotal(TravelPackage pkg, int travelers) {
        return pkg.getPricePerPerson() * travelers;
    }

    /**
     * Calculates the monetary discount amount.
     *
     * @param pkg       the travel package
     * @param travelers the number of travelers
     * @return the discount amount in currency units
     */
    public double calculateDiscountAmount(TravelPackage pkg, int travelers) {
        double baseTotal = calculateBaseTotal(pkg, travelers);
        double discountRate = calculateDiscount(pkg, travelers);
        return baseTotal * discountRate;
    }

    /**
     * Calculates the GST tax on the amount after discount.
     *
     * @param amountAfterDiscount the subtotal (base − discount)
     * @return the tax amount (amountAfterDiscount × TAX_RATE)
     */
    public double calculateTaxAmount(double amountAfterDiscount) {
        return amountAfterDiscount * TAX_RATE;
    }

    /**
     * Calculates the grand total: base − discount + tax.
     *
     * @param pkg       the travel package
     * @param travelers the number of travelers
     * @return the final amount payable
     */
    public double calculateGrandTotal(TravelPackage pkg, int travelers) {
        double baseTotal = calculateBaseTotal(pkg, travelers);
        double discountAmount = calculateDiscountAmount(pkg, travelers);
        double subtotal = baseTotal - discountAmount;
        double tax = calculateTaxAmount(subtotal);
        return subtotal + tax;
    }

    // =====================================================================
    //  FORMATTED PRICE BREAKDOWN
    // =====================================================================

    /**
     * Produces a multi-line, human-readable price breakdown string.
     *
     * <p>Example output:</p>
     * <pre>
     * Base Price: ₹15,000.00 × 4 travelers = ₹60,000.00
     * Rooms Needed: 2 (based on 2 per room)
     * Group Type: Family (4)
     * Discount (5%): -₹3,000.00
     * Subtotal: ₹57,000.00
     * Tax (5% GST): +₹2,850.00
     * Grand Total: ₹59,850.00
     * </pre>
     *
     * @param pkg       the travel package
     * @param travelers the number of travelers
     * @return the formatted breakdown string
     */
    public String getPriceBreakdown(TravelPackage pkg, int travelers) {
        double baseTotal = calculateBaseTotal(pkg, travelers);
        double discountRate = calculateDiscount(pkg, travelers);
        double discountAmount = calculateDiscountAmount(pkg, travelers);
        double subtotal = baseTotal - discountAmount;
        double taxAmount = calculateTaxAmount(subtotal);
        double grandTotal = subtotal + taxAmount;
        int rooms = calculateRoomsNeeded(travelers);
        String groupLabel = getGroupLabel(travelers);

        // Convert discount rate to a percentage string (e.g., "5%")
        int discountPercent = (int) Math.round(discountRate * 100);

        StringBuilder sb = new StringBuilder();
        sb.append("Base Price: ")
          .append(formatCurrency(pkg.getPricePerPerson()))
          .append(" × ").append(travelers)
          .append(" travelers = ")
          .append(formatCurrency(baseTotal))
          .append("\n");

        sb.append("Rooms Needed: ")
          .append(rooms)
          .append(" (based on 2 per room)")
          .append("\n");

        sb.append("Group Type: ")
          .append(groupLabel)
          .append("\n");

        sb.append("Discount (")
          .append(discountPercent)
          .append("%): -")
          .append(formatCurrency(discountAmount))
          .append("\n");

        sb.append("Subtotal: ")
          .append(formatCurrency(subtotal))
          .append("\n");

        sb.append("Tax (5% GST): +")
          .append(formatCurrency(taxAmount))
          .append("\n");

        sb.append("Grand Total: ")
          .append(formatCurrency(grandTotal));

        return sb.toString();
    }

    // =====================================================================
    //  CURRENCY FORMATTING (Indian Numbering System)
    // =====================================================================

    /**
     * Formats a monetary amount using the Indian numbering system.
     *
     * <p>The Indian system groups digits as follows:
     * <b>##,##,##,##0.00</b>. For example:</p>
     * <ul>
     *   <li>1000 → ₹1,000.00</li>
     *   <li>100000 → ₹1,00,000.00</li>
     *   <li>1234567.89 → ₹12,34,567.89</li>
     * </ul>
     *
     * <p>Since Java's {@link DecimalFormat} does not natively support the
     * Indian grouping pattern, this method manually inserts commas after
     * formatting the decimal portion.</p>
     *
     * @param amount the monetary amount to format
     * @return the formatted string prefixed with ₹
     */
    public static String formatCurrency(double amount) {
        // Step 1 – Format with exactly 2 decimal places
        DecimalFormat decimalFormat = new DecimalFormat("0.00");
        String formatted = decimalFormat.format(amount);

        // Step 2 – Split into integer and decimal parts
        String[] parts = formatted.split("\\.");
        String integerPart = parts[0];
        String decimalPart = parts[1];

        // Handle negative numbers
        boolean isNegative = false;
        if (integerPart.startsWith("-")) {
            isNegative = true;
            integerPart = integerPart.substring(1);
        }

        // Step 3 – Apply Indian numbering grouping
        // The last 3 digits form the first group; every subsequent group is 2 digits
        StringBuilder indianFormatted = new StringBuilder();
        int length = integerPart.length();

        if (length <= 3) {
            // No grouping needed for numbers with 3 or fewer digits
            indianFormatted.append(integerPart);
        } else {
            // Append last 3 digits
            String lastThree = integerPart.substring(length - 3);
            String remaining = integerPart.substring(0, length - 3);

            // Group the remaining digits in pairs from right to left
            StringBuilder remainingGrouped = new StringBuilder();
            int remLen = remaining.length();
            int pos = remLen;

            while (pos > 0) {
                int start = Math.max(pos - 2, 0);
                if (remainingGrouped.length() > 0) {
                    remainingGrouped.insert(0, ",");
                }
                remainingGrouped.insert(0, remaining.substring(start, pos));
                pos = start;
            }

            indianFormatted.append(remainingGrouped)
                           .append(",")
                           .append(lastThree);
        }

        // Step 4 – Assemble the final formatted string
        StringBuilder result = new StringBuilder();
        result.append("₹");
        if (isNegative) {
            result.append("-");
        }
        result.append(indianFormatted)
              .append(".")
              .append(decimalPart);

        return result.toString();
    }

    public static double calculateTotal(TravelPackage pkg, int travelers) {
        return new PricingCalculator().calculateGrandTotal(pkg, travelers);
    }

    public static double getDiscountPercentage(TravelPackage pkg, int travelers) {
        return new PricingCalculator().calculateDiscount(pkg, travelers) * 100.0;
    }

    public static java.util.Map<String, Object> getPriceBreakdownMap(TravelPackage pkg, int travelers) {
        PricingCalculator calc = new PricingCalculator();
        double baseTotal = calc.calculateBaseTotal(pkg, travelers);
        int rooms = calc.calculateRoomsNeeded(travelers);
        String groupType = calc.getGroupLabel(travelers);
        double discountRate = calc.calculateDiscount(pkg, travelers);
        double discountAmt = calc.calculateDiscountAmount(pkg, travelers);
        double subtotal = baseTotal - discountAmt;
        double tax = calc.calculateTaxAmount(subtotal);
        double grandTotal = calc.calculateGrandTotal(pkg, travelers);

        java.util.Map<String, Object> map = new java.util.HashMap<>();
        map.put("subtotal", baseTotal);
        map.put("roomsNeeded", rooms);
        map.put("groupType", groupType);
        map.put("discountAmount", discountAmt);
        map.put("discountPercentage", (int) Math.round(discountRate * 100));
        map.put("tax", tax);
        map.put("grandTotal", grandTotal);
        return map;
    }
}
