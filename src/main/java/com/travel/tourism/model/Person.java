package com.travel.tourism.model;

/**
 * Person (Abstract Class) - Demonstrates ABSTRACTION and INHERITANCE (abstract base class).
 *
 * <p>Serves as the abstract base class for all person entities in the Travel
 * &amp; Tourism Management System. Encapsulates common attributes such as
 * name, email, and phone number. Subclasses must implement the
 * {@link #getRole()} method to identify their specific role in the system
 * (e.g., Customer, Admin).</p>
 *
 * <p>OOP Concepts demonstrated:
 * <ul>
 *   <li><strong>ABSTRACTION</strong> – Cannot be instantiated directly; forces
 *       subclasses to provide role-specific behaviour via {@code getRole()}.</li>
 *   <li><strong>INHERITANCE</strong> – Provides a reusable base for Customer
 *       and other person types.</li>
 *   <li><strong>ENCAPSULATION</strong> – All fields are private with controlled
 *       access through getters and setters.</li>
 * </ul>
 * </p>
 *
 * @author Travel &amp; Tourism Management System
 * @version 1.0
 */
public abstract class Person {

    // ──────────────────────────────────────────────
    // Private Fields (ENCAPSULATION)
    // ──────────────────────────────────────────────

    /** Unique identifier for the person in the database. */
    private int id;

    /** Full name of the person. */
    private String name;

    /** Email address used for login and communication. */
    private String email;

    /** Contact phone number. */
    private String phone;

    // ──────────────────────────────────────────────
    // Constructors
    // ──────────────────────────────────────────────

    /**
     * Default no-argument constructor.
     * Required for frameworks and serialization utilities.
     */
    public Person() {
        // Default constructor – fields are initialized to their defaults
    }

    /**
     * Parameterized constructor that initializes all fields.
     *
     * @param id    the unique identifier
     * @param name  the full name
     * @param email the email address
     * @param phone the phone number
     */
    public Person(int id, String name, String email, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    // ──────────────────────────────────────────────
    // Abstract Method (ABSTRACTION)
    // ──────────────────────────────────────────────

    /**
     * Returns the role of this person within the system.
     * Each concrete subclass must provide its own implementation
     * (e.g., "CUSTOMER", "ADMIN").
     *
     * @return a string representing the person's role
     */
    public abstract String getRole();

    // ──────────────────────────────────────────────
    // Getters and Setters (ENCAPSULATION)
    // ──────────────────────────────────────────────

    /**
     * Gets the unique identifier of this person.
     *
     * @return the person ID
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the unique identifier of this person.
     *
     * @param id the person ID to set
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Gets the full name of this person.
     *
     * @return the person's name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the full name of this person.
     *
     * @param name the name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the email address of this person.
     *
     * @return the email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the email address of this person.
     *
     * @param email the email address to set
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Gets the phone number of this person.
     *
     * @return the phone number
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Sets the phone number of this person.
     *
     * @param phone the phone number to set
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    // ──────────────────────────────────────────────
    // toString Override
    // ──────────────────────────────────────────────

    /**
     * Returns a string representation of this person including all fields
     * and the role determined by the concrete subclass.
     *
     * @return a formatted string describing the person
     */
    @Override
    public String toString() {
        return String.format("Person{id=%d, name='%s', email='%s', phone='%s', role='%s'}",
                id, name, email, phone, getRole());
    }
}
