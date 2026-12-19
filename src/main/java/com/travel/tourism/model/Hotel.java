package com.travel.tourism.model;

/**
 * Hotel Model - Demonstrates ENCAPSULATION with private fields and public accessors.
 *
 * <p>Represents a hotel associated with a travel destination. Each hotel has
 * a star rating, room type classification, and is linked to a specific
 * destination via {@code destinationId}.</p>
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
public class Hotel {

    // ──────────────────────────────────────────────
    // Private Fields (ENCAPSULATION)
    // ──────────────────────────────────────────────

    /** Unique identifier for the hotel. */
    private int id;

    /** Name of the hotel. */
    private String name;

    /** Star rating of the hotel (1 to 5). */
    private int starRating;

    /** Room type offered (e.g., "Deluxe", "Standard", "Suite"). */
    private String roomType;

    /** Foreign key linking this hotel to its destination. */
    private int destinationId;

    // ──────────────────────────────────────────────
    // Constructors
    // ──────────────────────────────────────────────

    /**
     * Default no-argument constructor.
     */
    public Hotel() {
        // Default constructor
    }

    /**
     * Parameterized constructor that initializes all fields.
     *
     * @param id            the unique identifier
     * @param name          the hotel name
     * @param starRating    the star rating (1–5)
     * @param roomType      the room type classification
     * @param destinationId the ID of the associated destination
     */
    public Hotel(int id, String name, int starRating, String roomType, int destinationId) {
        this.id = id;
        this.name = name;
        this.starRating = starRating;
        this.roomType = roomType;
        this.destinationId = destinationId;
    }

    // ──────────────────────────────────────────────
    // Getters and Setters (ENCAPSULATION)
    // ──────────────────────────────────────────────

    /**
     * Gets the unique identifier of this hotel.
     *
     * @return the hotel ID
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the unique identifier of this hotel.
     *
     * @param id the hotel ID to set
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Gets the name of this hotel.
     *
     * @return the hotel name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of this hotel.
     *
     * @param name the hotel name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the star rating of this hotel.
     *
     * @return the star rating (1–5)
     */
    public int getStarRating() {
        return starRating;
    }

    /**
     * Sets the star rating of this hotel.
     *
     * @param starRating the star rating to set (1–5)
     */
    public void setStarRating(int starRating) {
        this.starRating = starRating;
    }

    /**
     * Gets the room type of this hotel.
     *
     * @return the room type
     */
    public String getRoomType() {
        return roomType;
    }

    /**
     * Sets the room type of this hotel.
     *
     * @param roomType the room type to set
     */
    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    /**
     * Gets the destination ID associated with this hotel.
     *
     * @return the destination ID
     */
    public int getDestinationId() {
        return destinationId;
    }

    /**
     * Sets the destination ID associated with this hotel.
     *
     * @param destinationId the destination ID to set
     */
    public void setDestinationId(int destinationId) {
        this.destinationId = destinationId;
    }

    // ──────────────────────────────────────────────
    // Star Rating Display
    // ──────────────────────────────────────────────

    /**
     * Returns the star rating as a visual string of filled star characters (★).
     * For example, a 4-star hotel returns "★★★★".
     *
     * @return a string of filled star (★) characters representing the rating
     */
    public String getStarRatingDisplay() {
        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < starRating; i++) {
            stars.append("★");
        }
        return stars.toString();
    }

    // ──────────────────────────────────────────────
    // toString Override
    // ──────────────────────────────────────────────

    /**
     * Returns a string representation of this hotel.
     *
     * @return a formatted string describing the hotel
     */
    @Override
    public String toString() {
        return String.format("Hotel{id=%d, name='%s', starRating=%d (%s), roomType='%s', destinationId=%d}",
                id, name, starRating, getStarRatingDisplay(), roomType, destinationId);
    }
}
