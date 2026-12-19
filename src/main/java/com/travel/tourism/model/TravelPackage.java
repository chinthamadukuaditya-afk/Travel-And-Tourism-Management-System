package com.travel.tourism.model;

/**
 * TravelPackage (Abstract Class) - Demonstrates ABSTRACTION, INHERITANCE (abstract base),
 * and INTERFACES (implements Bookable, PriceCalculable).
 *
 * <p>Represents an abstract travel package that combines a destination, hotel,
 * meal plan, transport, and itinerary into a bookable product. This class
 * implements the {@link Bookable} and {@link PriceCalculable} interfaces,
 * providing default pricing logic including group discounts and tax
 * calculations.</p>
 *
 * <p>Concrete subclasses ({@link DomesticPackage}, {@link InternationalPackage})
 * must implement {@link #getPackageCategory()} to identify the package type,
 * and may override discount logic for type-specific pricing.</p>
 *
 * <p>OOP Concepts demonstrated:
 * <ul>
 *   <li><strong>ABSTRACTION</strong> – Cannot be instantiated directly; abstract
 *       method {@code getPackageCategory()} must be implemented by subclasses.</li>
 *   <li><strong>INHERITANCE</strong> – Serves as the base class for domestic
 *       and international package types.</li>
 *   <li><strong>INTERFACES</strong> – Implements {@link Bookable} and
 *       {@link PriceCalculable} contracts.</li>
 *   <li><strong>ENCAPSULATION</strong> – All fields are private with controlled
 *       access through getters and setters.</li>
 * </ul>
 * </p>
 *
 * @author Travel &amp; Tourism Management System
 * @version 1.0
 */
public abstract class TravelPackage implements Bookable, PriceCalculable {

    // ──────────────────────────────────────────────
    // Private Fields (ENCAPSULATION)
    // ──────────────────────────────────────────────

    /** Unique identifier for the travel package. */
    private int id;

    /** Display name of the travel package. */
    private String name;

    /** Foreign key linking to the destination. */
    private int destinationId;

    /** Foreign key linking to the hotel. */
    private int hotelId;

    /** Number of days in the package. */
    private int days;

    /** Number of nights in the package. */
    private int nights;

    /** Meal plan type (e.g., "Breakfast Only", "Full Board", "All Inclusive"). */
    private String mealPlan;

    /** Type of transport (e.g., "Flight", "Train", "Bus", "Self-arranged"). */
    private String transportType;

    /** Additional transport details (e.g., airline name, train number). */
    private String transportDetails;

    /** Price per person in the local currency (INR). */
    private double pricePerPerson;

    /** Comma-separated list of places/cities covered in the package. */
    private String placesCovered;

    /** What is included in the package (e.g., "Airport transfers, Sightseeing"). */
    private String inclusions;

    /** What is NOT included (e.g., "Personal expenses, Travel insurance"). */
    private String exclusions;

    /** Day-by-day itinerary description. */
    private String itinerary;

    /** Cancellation policy text. */
    private String cancellationPolicy;

    /** Package classification: "DOMESTIC" or "INTERNATIONAL". */
    private String packageType;

    // ──────────────────────────────────────────────
    // Transient / Display Fields
    // (populated from JOINs, not stored in packages table directly)
    // ──────────────────────────────────────────────

    /** Destination country name (populated via JOIN). */
    private String destinationCountry;

    /** Destination city name (populated via JOIN). */
    private String destinationCity;

    /** Hotel name (populated via JOIN). */
    private String hotelName;

    /** Hotel star rating (populated via JOIN). */
    private int hotelStarRating;

    /** Destination image filename (populated via JOIN). */
    private String destinationImageFile;

    // ──────────────────────────────────────────────
    // Tax rate constant
    // ──────────────────────────────────────────────

    /** GST rate applied to travel packages (5%). */
    private static final double TAX_RATE = 0.05;

    // ──────────────────────────────────────────────
    // Constructors
    // ──────────────────────────────────────────────

    /**
     * Default no-argument constructor.
     */
    public TravelPackage() {
        // Default constructor
    }

    /**
     * Parameterized constructor that initializes core package fields.
     *
     * @param id                the unique identifier
     * @param name              the package name
     * @param destinationId     the destination ID
     * @param hotelId           the hotel ID
     * @param days              the number of days
     * @param nights            the number of nights
     * @param mealPlan          the meal plan type
     * @param transportType     the transport type
     * @param transportDetails  additional transport details
     * @param pricePerPerson    the price per person
     * @param placesCovered     the places covered
     * @param inclusions        what is included
     * @param exclusions        what is excluded
     * @param itinerary         the day-by-day itinerary
     * @param cancellationPolicy the cancellation policy
     * @param packageType       "DOMESTIC" or "INTERNATIONAL"
     */
    public TravelPackage(int id, String name, int destinationId, int hotelId,
                         int days, int nights, String mealPlan, String transportType,
                         String transportDetails, double pricePerPerson,
                         String placesCovered, String inclusions, String exclusions,
                         String itinerary, String cancellationPolicy, String packageType) {
        this.id = id;
        this.name = name;
        this.destinationId = destinationId;
        this.hotelId = hotelId;
        this.days = days;
        this.nights = nights;
        this.mealPlan = mealPlan;
        this.transportType = transportType;
        this.transportDetails = transportDetails;
        this.pricePerPerson = pricePerPerson;
        this.placesCovered = placesCovered;
        this.inclusions = inclusions;
        this.exclusions = exclusions;
        this.itinerary = itinerary;
        this.cancellationPolicy = cancellationPolicy;
        this.packageType = packageType;
    }

    // ──────────────────────────────────────────────
    // Abstract Method (ABSTRACTION)
    // ──────────────────────────────────────────────

    /**
     * Returns the category label for this package. Subclasses must provide
     * their own implementation (e.g., "Domestic Tour - India",
     * "International Tour").
     *
     * @return a human-readable package category string
     */
    public abstract String getPackageCategory();

    // ──────────────────────────────────────────────
    // Bookable Interface Implementations
    // ──────────────────────────────────────────────

    /**
     * Checks if this package is currently available for booking.
     * By default, all packages in the system are considered available.
     *
     * @return {@code true} always (packages are available by default)
     */
    @Override
    public boolean isAvailable() {
        return true;
    }

    /**
     * Returns a formatted summary of this package's booking details, including
     * the package name, destination, duration, hotel, meal plan, and transport.
     *
     * @return a multi-line string containing the booking details
     */
    @Override
    public String getBookingDetails() {
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════\n");
        sb.append("       BOOKING DETAILS\n");
        sb.append("═══════════════════════════════════════\n");
        sb.append(String.format("  Package     : %s\n", name));
        sb.append(String.format("  Category    : %s\n", getPackageCategory()));
        sb.append(String.format("  Destination : %s, %s\n",
                destinationCity != null ? destinationCity : "N/A",
                destinationCountry != null ? destinationCountry : "N/A"));
        sb.append(String.format("  Duration    : %d Days / %d Nights\n", days, nights));
        sb.append(String.format("  Hotel       : %s\n", hotelName != null ? hotelName : "N/A"));
        sb.append(String.format("  Meal Plan   : %s\n", mealPlan != null ? mealPlan : "N/A"));
        sb.append(String.format("  Transport   : %s\n", transportType != null ? transportType : "N/A"));
        sb.append(String.format("  Price/Person: ₹%.2f\n", pricePerPerson));
        sb.append("═══════════════════════════════════════");
        return sb.toString();
    }

    /**
     * Calculates the total price for the given number of travelers, applying
     * group discounts and GST tax.
     *
     * <p>Formula:
     * <pre>
     *   grossTotal   = pricePerPerson × travelers
     *   discount     = calculateDiscount(travelers)
     *   subtotal     = grossTotal − discount
     *   tax          = calculateTax(subtotal)
     *   totalPrice   = subtotal + tax
     * </pre>
     * </p>
     *
     * @param travelers the number of travelers
     * @return the total price after discount and tax
     */
    @Override
    public double calculateTotalPrice(int travelers) {
        double grossTotal = pricePerPerson * travelers;
        double discount = calculateDiscount(travelers);
        double subtotal = grossTotal - discount;
        double tax = calculateTax(subtotal);
        return subtotal + tax;
    }

    // ──────────────────────────────────────────────
    // PriceCalculable Interface Implementations
    // ──────────────────────────────────────────────

    /**
     * Returns the base price per person.
     *
     * @return the price per person
     */
    @Override
    public double getBasePrice() {
        return pricePerPerson;
    }

    /**
     * Calculates the discount based on group size:
     * <ul>
     *   <li>1–3 travelers: no discount (0%)</li>
     *   <li>4–6 travelers: 5% discount on gross total</li>
     *   <li>7+ travelers: 10% discount on gross total</li>
     * </ul>
     *
     * @param travelers the number of travelers
     * @return the discount amount in currency
     */
    @Override
    public double calculateDiscount(int travelers) {
        double grossTotal = pricePerPerson * travelers;
        double discountRate;

        if (travelers >= 7) {
            discountRate = 0.10; // 10% for groups of 7+
        } else if (travelers >= 4) {
            discountRate = 0.05; // 5% for groups of 4-6
        } else {
            discountRate = 0.0;  // No discount for 1-3
        }

        return grossTotal * discountRate;
    }

    public double getDiscountRate(int travelers) {
        if (travelers >= 7) return 0.10;
        if (travelers >= 4) return 0.05;
        return 0.0;
    }

    /**
     * Calculates the GST tax (5%) on the given amount.
     *
     * @param amount the amount on which to compute tax
     * @return the tax amount
     */
    @Override
    public double calculateTax(double amount) {
        return amount * TAX_RATE;
    }

    /**
     * Generates a detailed price breakdown string showing base price,
     * gross total, discount, subtotal, tax, and final total.
     *
     * @param travelers the number of travelers
     * @return a formatted multi-line price breakdown
     */
    @Override
    public String getPriceBreakdown(int travelers) {
        double grossTotal = pricePerPerson * travelers;
        double discount = calculateDiscount(travelers);
        double subtotal = grossTotal - discount;
        double tax = calculateTax(subtotal);
        double total = subtotal + tax;

        // Determine the discount rate for display
        String discountLabel;
        if (travelers >= 7) {
            discountLabel = "10%";
        } else if (travelers >= 4) {
            discountLabel = "5%";
        } else {
            discountLabel = "0%";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("───────────────────────────────────────\n");
        sb.append("           PRICE BREAKDOWN\n");
        sb.append("───────────────────────────────────────\n");
        sb.append(String.format("  Base Price / Person : ₹%,.2f\n", pricePerPerson));
        sb.append(String.format("  No. of Travelers    : %d\n", travelers));
        sb.append(String.format("  Gross Total         : ₹%,.2f\n", grossTotal));
        sb.append(String.format("  Group Discount (%s) : - ₹%,.2f\n", discountLabel, discount));
        sb.append(String.format("  Subtotal            : ₹%,.2f\n", subtotal));
        sb.append(String.format("  GST (5%%)            : + ₹%,.2f\n", tax));
        sb.append("───────────────────────────────────────\n");
        sb.append(String.format("  TOTAL PAYABLE       : ₹%,.2f\n", total));
        sb.append("───────────────────────────────────────");
        return sb.toString();
    }

    // ──────────────────────────────────────────────
    // Getters and Setters (ENCAPSULATION)
    // ──────────────────────────────────────────────

    /** Gets the package ID. @return the ID */
    public int getId() { return id; }

    /** Sets the package ID. @param id the ID to set */
    public void setId(int id) { this.id = id; }

    /** Gets the package name. @return the name */
    public String getName() { return name; }

    public String getPackageName() { return name; }

    /** Sets the package name. @param name the name to set */
    public void setName(String name) { this.name = name; }

    /** Gets the destination ID. @return the destination ID */
    public int getDestinationId() { return destinationId; }

    /** Sets the destination ID. @param destinationId the destination ID to set */
    public void setDestinationId(int destinationId) { this.destinationId = destinationId; }

    /** Gets the hotel ID. @return the hotel ID */
    public int getHotelId() { return hotelId; }

    /** Sets the hotel ID. @param hotelId the hotel ID to set */
    public void setHotelId(int hotelId) { this.hotelId = hotelId; }

    /** Gets the number of days. @return the days */
    public int getDays() { return days; }

    /** Sets the number of days. @param days the days to set */
    public void setDays(int days) { this.days = days; }

    /** Gets the number of nights. @return the nights */
    public int getNights() { return nights; }

    /** Sets the number of nights. @param nights the nights to set */
    public void setNights(int nights) { this.nights = nights; }

    /** Gets the meal plan. @return the meal plan */
    public String getMealPlan() { return mealPlan; }

    /** Sets the meal plan. @param mealPlan the meal plan to set */
    public void setMealPlan(String mealPlan) { this.mealPlan = mealPlan; }

    /** Gets the transport type. @return the transport type */
    public String getTransportType() { return transportType; }

    /** Sets the transport type. @param transportType the transport type to set */
    public void setTransportType(String transportType) { this.transportType = transportType; }

    /** Gets the transport details. @return the transport details */
    public String getTransportDetails() { return transportDetails; }

    /** Sets the transport details. @param transportDetails the transport details to set */
    public void setTransportDetails(String transportDetails) { this.transportDetails = transportDetails; }

    /** Gets the price per person. @return the price per person */
    public double getPricePerPerson() { return pricePerPerson; }

    /** Sets the price per person. @param pricePerPerson the price to set */
    public void setPricePerPerson(double pricePerPerson) { this.pricePerPerson = pricePerPerson; }

    /** Gets the places covered. @return the places covered */
    public String getPlacesCovered() { return placesCovered; }

    /** Sets the places covered. @param placesCovered the places to set */
    public void setPlacesCovered(String placesCovered) { this.placesCovered = placesCovered; }

    /** Gets the inclusions. @return the inclusions */
    public String getInclusions() { return inclusions; }

    /** Sets the inclusions. @param inclusions the inclusions to set */
    public void setInclusions(String inclusions) { this.inclusions = inclusions; }

    /** Gets the exclusions. @return the exclusions */
    public String getExclusions() { return exclusions; }

    /** Sets the exclusions. @param exclusions the exclusions to set */
    public void setExclusions(String exclusions) { this.exclusions = exclusions; }

    /** Gets the itinerary. @return the itinerary */
    public String getItinerary() { return itinerary; }

    /** Sets the itinerary. @param itinerary the itinerary to set */
    public void setItinerary(String itinerary) { this.itinerary = itinerary; }

    /** Gets the cancellation policy. @return the cancellation policy */
    public String getCancellationPolicy() { return cancellationPolicy; }

    /** Sets the cancellation policy. @param cancellationPolicy the policy to set */
    public void setCancellationPolicy(String cancellationPolicy) { this.cancellationPolicy = cancellationPolicy; }

    /** Gets the package type. @return "DOMESTIC" or "INTERNATIONAL" */
    public String getPackageType() { return packageType; }

    public String getType() { return packageType; }

    /** Sets the package type. @param packageType "DOMESTIC" or "INTERNATIONAL" */
    public void setPackageType(String packageType) { this.packageType = packageType; }

    // ── Transient / Display Field Getters & Setters ──

    /** Gets the destination country (from JOIN). @return the country */
    public String getDestinationCountry() { return destinationCountry; }

    /** Sets the destination country. @param destinationCountry the country to set */
    public void setDestinationCountry(String destinationCountry) { this.destinationCountry = destinationCountry; }

    /** Gets the destination city (from JOIN). @return the city */
    public String getDestinationCity() { return destinationCity; }

    /** Sets the destination city. @param destinationCity the city to set */
    public void setDestinationCity(String destinationCity) { this.destinationCity = destinationCity; }

    /** Gets the hotel name (from JOIN). @return the hotel name */
    public String getHotelName() { return hotelName; }

    /** Sets the hotel name. @param hotelName the hotel name to set */
    public void setHotelName(String hotelName) { this.hotelName = hotelName; }

    /** Gets the hotel star rating (from JOIN). @return the star rating */
    public int getHotelStarRating() { return hotelStarRating; }

    public int getHotelRating() { return hotelStarRating; }

    /** Sets the hotel star rating. @param hotelStarRating the star rating to set */
    public void setHotelStarRating(int hotelStarRating) { this.hotelStarRating = hotelStarRating; }

    /** Gets the destination image filename (from JOIN). @return the image filename */
    public String getDestinationImageFile() { return destinationImageFile; }

    /** Sets the destination image filename. @param destinationImageFile the filename to set */
    public void setDestinationImageFile(String destinationImageFile) { this.destinationImageFile = destinationImageFile; }

    // ──────────────────────────────────────────────
    // toString Override
    // ──────────────────────────────────────────────

    /**
     * Returns a string representation of this travel package.
     *
     * @return a formatted string describing the package
     */
    @Override
    public String toString() {
        return String.format(
                "TravelPackage{id=%d, name='%s', destination='%s, %s', " +
                "duration='%dD/%dN', hotel='%s', pricePerPerson=₹%.2f, type='%s', category='%s'}",
                id, name,
                destinationCity != null ? destinationCity : "N/A",
                destinationCountry != null ? destinationCountry : "N/A",
                days, nights,
                hotelName != null ? hotelName : "N/A",
                pricePerPerson, packageType, getPackageCategory());
    }
}
