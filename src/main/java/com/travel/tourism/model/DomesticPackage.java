package com.travel.tourism.model;

/**
 * DomesticPackage - Demonstrates INHERITANCE (extends TravelPackage) and POLYMORPHISM.
 *
 * <p>Represents a travel package within India. Overrides the abstract method
 * {@link #getPackageCategory()} and provides domestic-specific attributes and
 * customized discount handling.</p>
 *
 * <p>OOP Concepts demonstrated:
 * <ul>
 *   <li><strong>INHERITANCE</strong> – Extends {@link TravelPackage}.</li>
 *   <li><strong>POLYMORPHISM</strong> – Overrides {@link #getPackageCategory()} and {@link #calculateDiscount(int)}.</li>
 *   <li><strong>ENCAPSULATION</strong> – Private fields with public getters/setters.</li>
 * </ul>
 * </p>
 *
 * @author Travel &amp; Tourism Management System
 * @version 1.0
 */
public class DomesticPackage extends TravelPackage {

    /** State permit or inner-line permit info if required. */
    private String statePermitInfo;

    /**
     * Default constructor setting package type to DOMESTIC.
     */
    public DomesticPackage() {
        super();
        setPackageType("DOMESTIC");
    }

    /**
     * Parameterized constructor.
     */
    public DomesticPackage(int id, String name, int destinationId, int hotelId,
                           int days, int nights, String mealPlan, String transportType,
                           String transportDetails, double pricePerPerson,
                           String placesCovered, String inclusions, String exclusions,
                           String itinerary, String cancellationPolicy, String statePermitInfo) {
        super(id, name, destinationId, hotelId, days, nights, mealPlan, transportType,
              transportDetails, pricePerPerson, placesCovered, inclusions, exclusions,
              itinerary, cancellationPolicy, "DOMESTIC");
        this.statePermitInfo = statePermitInfo;
    }

    /**
     * Polymorphic implementation of abstract method.
     *
     * @return "Domestic Tour - India"
     */
    @Override
    public String getPackageCategory() {
        return "Domestic Tour - India";
    }

    /**
     * Domestic packages offer an additional 2% domestic tourism discount.
     * Demonstrates POLYMORPHISM.
     *
     * @param travelers number of travelers
     * @return discount rate
     */
    @Override
    public double calculateDiscount(int travelers) {
        double grossTotal = getPricePerPerson() * travelers;
        double baseRate;
        if (travelers >= 7) {
            baseRate = 0.10;
        } else if (travelers >= 4) {
            baseRate = 0.05;
        } else {
            baseRate = 0.0;
        }
        double domesticRate = baseRate + 0.02; // Additional 2% domestic promotion
        return grossTotal * domesticRate;
    }

    public double getDiscountRate(int travelers) {
        double baseRate = travelers >= 7 ? 0.10 : travelers >= 4 ? 0.05 : 0.0;
        return baseRate + 0.02;
    }

    public String getStatePermitInfo() {
        return statePermitInfo;
    }

    public void setStatePermitInfo(String statePermitInfo) {
        this.statePermitInfo = statePermitInfo;
    }
}
