package com.travel.tourism.model;

/**
 * InternationalPackage - Demonstrates INHERITANCE (extends TravelPackage) and POLYMORPHISM.
 *
 * <p>Represents a foreign travel package. Overrides {@link #getPackageCategory()}
 * and maintains international-specific attributes such as visa guidelines and
 * currency details.</p>
 *
 * <p>OOP Concepts demonstrated:
 * <ul>
 *   <li><strong>INHERITANCE</strong> – Extends {@link TravelPackage}.</li>
 *   <li><strong>POLYMORPHISM</strong> – Overrides {@link #getPackageCategory()}.</li>
 *   <li><strong>ENCAPSULATION</strong> – Private fields with public accessors.</li>
 * </ul>
 * </p>
 *
 * @author Travel &amp; Tourism Management System
 * @version 1.0
 */
public class InternationalPackage extends TravelPackage {

    /** Visa guidelines and requirements. */
    private String visaRequirements;

    /** Accepted currencies or local currency information. */
    private String currencyInfo;

    /**
     * Default constructor setting package type to INTERNATIONAL.
     */
    public InternationalPackage() {
        super();
        setPackageType("INTERNATIONAL");
    }

    /**
     * Parameterized constructor.
     */
    public InternationalPackage(int id, String name, int destinationId, int hotelId,
                                int days, int nights, String mealPlan, String transportType,
                                String transportDetails, double pricePerPerson,
                                String placesCovered, String inclusions, String exclusions,
                                String itinerary, String cancellationPolicy,
                                String visaRequirements, String currencyInfo) {
        super(id, name, destinationId, hotelId, days, nights, mealPlan, transportType,
              transportDetails, pricePerPerson, placesCovered, inclusions, exclusions,
              itinerary, cancellationPolicy, "INTERNATIONAL");
        this.visaRequirements = visaRequirements;
        this.currencyInfo = currencyInfo;
    }

    /**
     * Polymorphic implementation of abstract method.
     *
     * @return "International Tour"
     */
    @Override
    public String getPackageCategory() {
        return "International Tour";
    }

    public String getVisaRequirements() {
        return visaRequirements;
    }

    public void setVisaRequirements(String visaRequirements) {
        this.visaRequirements = visaRequirements;
    }

    public String getCurrencyInfo() {
        return currencyInfo;
    }

    public void setCurrencyInfo(String currencyInfo) {
        this.currencyInfo = currencyInfo;
    }
}
