package com.travel.tourism.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Customer Model - Demonstrates INHERITANCE (extends Person) and ENCAPSULATION.
 *
 * <p>Represents a registered customer in the Travel &amp; Tourism Management
 * System. Inherits common person attributes (id, name, email, phone) from
 * {@link Person} and adds customer-specific fields such as password
 * credentials, address details, and membership date.</p>
 *
 * <p>OOP Concepts demonstrated:
 * <ul>
 *   <li><strong>INHERITANCE</strong> – Extends {@link Person}, reusing its
 *       fields and behaviour while adding customer-specific attributes.</li>
 *   <li><strong>ENCAPSULATION</strong> – All additional fields are private
 *       with controlled access through getters and setters.</li>
 *   <li><strong>POLYMORPHISM</strong> – Overrides the abstract method
 *       {@link Person#getRole()} to return "CUSTOMER".</li>
 * </ul>
 * </p>
 *
 * @author Travel &amp; Tourism Management System
 * @version 1.0
 */
public class Customer extends Person {

    // ──────────────────────────────────────────────
    // Private Fields (ENCAPSULATION)
    // ──────────────────────────────────────────────

    /** Hashed password (SHA-256) for authentication. */
    private String password;

    /** Random salt used during password hashing to prevent rainbow-table attacks. */
    private String salt;

    /** Street address of the customer. */
    private String address;

    /** City of residence. */
    private String city;

    /** Country of residence. */
    private String country;

    /** Date when the customer registered / became a member. */
    private LocalDate memberSince;

    // ──────────────────────────────────────────────
    // Constructors
    // ──────────────────────────────────────────────

    /**
     * Default no-argument constructor.
     * Sets {@code memberSince} to today's date by default.
     */
    public Customer() {
        super();
        this.memberSince = LocalDate.now();
    }

    /**
     * Full parameterized constructor that initializes all fields including
     * those inherited from {@link Person}.
     *
     * @param id          the unique identifier
     * @param name        the full name
     * @param email       the email address
     * @param phone       the phone number
     * @param password    the hashed password
     * @param salt        the password salt
     * @param address     the street address
     * @param city        the city of residence
     * @param country     the country of residence
     * @param memberSince the membership registration date
     */
    public Customer(int id, String name, String email, String phone,
                    String password, String salt, String address,
                    String city, String country, LocalDate memberSince) {
        super(id, name, email, phone);
        this.password = password;
        this.salt = salt;
        this.address = address;
        this.city = city;
        this.country = country;
        this.memberSince = memberSince;
    }

    // ──────────────────────────────────────────────
    // Abstract Method Implementation (POLYMORPHISM)
    // ──────────────────────────────────────────────

    /**
     * Returns the role of this person as "CUSTOMER".
     *
     * @return the string "CUSTOMER"
     */
    @Override
    public String getRole() {
        return "CUSTOMER";
    }

    // ──────────────────────────────────────────────
    // Getters and Setters (ENCAPSULATION)
    // ──────────────────────────────────────────────

    /**
     * Gets the hashed password.
     *
     * @return the hashed password string
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets the hashed password.
     *
     * @param password the hashed password to set
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Gets the password salt.
     *
     * @return the salt string
     */
    public String getSalt() {
        return salt;
    }

    /**
     * Sets the password salt.
     *
     * @param salt the salt to set
     */
    public void setSalt(String salt) {
        this.salt = salt;
    }

    /**
     * Gets the street address of the customer.
     *
     * @return the address
     */
    public String getAddress() {
        return address;
    }

    /**
     * Sets the street address of the customer.
     *
     * @param address the address to set
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * Gets the city of residence.
     *
     * @return the city name
     */
    public String getCity() {
        return city;
    }

    /**
     * Sets the city of residence.
     *
     * @param city the city name to set
     */
    public void setCity(String city) {
        this.city = city;
    }

    /**
     * Gets the country of residence.
     *
     * @return the country name
     */
    public String getCountry() {
        return country;
    }

    /**
     * Sets the country of residence.
     *
     * @param country the country name to set
     */
    public void setCountry(String country) {
        this.country = country;
    }

    /**
     * Gets the membership registration date.
     *
     * @return the date the customer registered
     */
    public LocalDate getMemberSince() {
        return memberSince;
    }

    public LocalDate getCreatedAt() {
        return memberSince;
    }

    /**
     * Sets the membership registration date.
     *
     * @param memberSince the registration date to set
     */
    public void setMemberSince(LocalDate memberSince) {
        this.memberSince = memberSince;
    }

    // ──────────────────────────────────────────────
    // toString Override
    // ──────────────────────────────────────────────

    /**
     * Returns a string representation of this customer, including inherited
     * person fields and customer-specific attributes. Password and salt are
     * intentionally excluded for security.
     *
     * @return a formatted string describing the customer
     */
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
        String memberDate = (memberSince != null) ? memberSince.format(formatter) : "N/A";
        return String.format(
                "Customer{id=%d, name='%s', email='%s', phone='%s', " +
                "address='%s', city='%s', country='%s', memberSince='%s', role='%s'}",
                getId(), getName(), getEmail(), getPhone(),
                address, city, country, memberDate, getRole());
    }
}
