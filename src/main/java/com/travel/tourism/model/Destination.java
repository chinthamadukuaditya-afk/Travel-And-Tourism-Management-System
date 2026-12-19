package com.travel.tourism.model;

/**
 * Destination Model - Demonstrates ENCAPSULATION with private fields and public accessors.
 *
 * <p>Represents a travel destination within the Travel &amp; Tourism Management
 * System. Each destination is identified by a country and city, and may
 * include a textual description and an associated image file for display
 * in the UI.</p>
 *
 * <p>OOP Concepts demonstrated:
 * <ul>
 *   <li><strong>ENCAPSULATION</strong> – All fields are private; access is
 *       controlled exclusively through getter and setter methods.</li>
 * </ul>
 * </p>
 *
 * @author Travel &amp; Tourism Management System
 * @version 1.0
 */
public class Destination {

    // ──────────────────────────────────────────────
    // Private Fields (ENCAPSULATION)
    // ──────────────────────────────────────────────

    /** Unique identifier for the destination. */
    private int id;

    /** Country where the destination is located. */
    private String country;

    /** City name of the destination. */
    private String city;

    /** Detailed description of the destination for display. */
    private String description;

    /** Filename of the destination image stored in resources. */
    private String imageFileName;

    // ──────────────────────────────────────────────
    // Constructors
    // ──────────────────────────────────────────────

    /**
     * Default no-argument constructor.
     */
    public Destination() {
        // Default constructor
    }

    /**
     * Parameterized constructor that initializes all fields.
     *
     * @param id            the unique identifier
     * @param country       the country name
     * @param city          the city name
     * @param description   a detailed description of the destination
     * @param imageFileName the filename of the destination image
     */
    public Destination(int id, String country, String city, String description, String imageFileName) {
        this.id = id;
        this.country = country;
        this.city = city;
        this.description = description;
        this.imageFileName = imageFileName;
    }

    // ──────────────────────────────────────────────
    // Getters and Setters (ENCAPSULATION)
    // ──────────────────────────────────────────────

    /**
     * Gets the unique identifier of this destination.
     *
     * @return the destination ID
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the unique identifier of this destination.
     *
     * @param id the destination ID to set
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Gets the country of this destination.
     *
     * @return the country name
     */
    public String getCountry() {
        return country;
    }

    /**
     * Sets the country of this destination.
     *
     * @param country the country name to set
     */
    public void setCountry(String country) {
        this.country = country;
    }

    /**
     * Gets the city of this destination.
     *
     * @return the city name
     */
    public String getCity() {
        return city;
    }

    /**
     * Sets the city of this destination.
     *
     * @param city the city name to set
     */
    public void setCity(String city) {
        this.city = city;
    }

    /**
     * Gets the description of this destination.
     *
     * @return the destination description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description of this destination.
     *
     * @param description the description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Gets the image filename associated with this destination.
     *
     * @return the image filename
     */
    public String getImageFileName() {
        return imageFileName;
    }

    /**
     * Sets the image filename associated with this destination.
     *
     * @param imageFileName the image filename to set
     */
    public void setImageFileName(String imageFileName) {
        this.imageFileName = imageFileName;
    }

    // ──────────────────────────────────────────────
    // toString Override
    // ──────────────────────────────────────────────

    /**
     * Returns a string representation of this destination.
     *
     * @return a formatted string describing the destination
     */
    @Override
    public String toString() {
        return String.format("Destination{id=%d, country='%s', city='%s', description='%s', imageFileName='%s'}",
                id, country, city, description, imageFileName);
    }
}
