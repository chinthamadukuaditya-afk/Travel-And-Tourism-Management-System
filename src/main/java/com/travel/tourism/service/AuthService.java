package com.travel.tourism.service;

import com.travel.tourism.dao.UserDAO;
import com.travel.tourism.exception.DatabaseException;
import com.travel.tourism.exception.InvalidInputException;
import com.travel.tourism.exception.InvalidLoginException;
import com.travel.tourism.model.Customer;
import com.travel.tourism.util.PasswordUtil;
import com.travel.tourism.util.Validator;

import java.time.LocalDate;

/**
 * Demonstrates SERVICE LAYER pattern - encapsulates authentication business logic.
 *
 * <p>This class acts as the single point of entry for all authentication-related
 * operations including user login, registration, profile updates, and password
 * changes. It coordinates between the DAO layer (data access) and the utility
 * layer (validation, hashing) to enforce business rules before any database
 * interaction occurs.</p>
 *
 * <p>OOP Concepts Demonstrated:</p>
 * <ul>
 *   <li><b>Encapsulation</b> – All authentication logic is hidden behind clean public methods;
 *       callers never interact with DAOs or hashing utilities directly.</li>
 *   <li><b>Single Responsibility Principle</b> – This service handles only authentication
 *       concerns, delegating persistence to UserDAO and security to PasswordUtil.</li>
 *   <li><b>Separation of Concerns</b> – UI code calls service methods and catches
 *       well-defined exceptions; it never constructs SQL or manipulates hashes.</li>
 * </ul>
 *
 * @author Travel & Tourism Management System
 * @version 1.0
 */
public class AuthService {

    // ─── Data Access Object for user/customer persistence ───────────────
    /** DAO used for all customer CRUD operations against the database. */
    private UserDAO userDAO = new UserDAO();

    // =====================================================================
    //  LOGIN
    // =====================================================================

    /**
     * Authenticates a customer using their email and password.
     *
     * <p>Workflow:</p>
     * <ol>
     *   <li>Validate that email and password are provided (non-null, non-blank).</li>
     *   <li>Look up the customer by email through the DAO layer.</li>
     *   <li>Verify the supplied password against the stored hash using
     *       the customer's unique salt.</li>
     * </ol>
     *
     * @param email    the customer's email address
     * @param password the plaintext password entered by the user
     * @return the authenticated {@link Customer} object
     * @throws InvalidLoginException if credentials are missing, the email is
     *                               not found, or the password does not match
     */
    public Customer login(String email, String password) throws InvalidLoginException {
        // Step 1 – Validate that both fields are provided
        if (email == null || email.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            throw new InvalidLoginException("Email and password are required");
        }

        // Step 2 – Attempt to find the customer by email
        Customer customer = userDAO.findByEmail(email.trim());
        if (customer == null) {
            throw new InvalidLoginException("No account found with this email");
        }

        // Step 3 – Verify the supplied password against the stored hash & salt
        boolean passwordMatches = PasswordUtil.verifyPassword(
                password, customer.getSalt(), customer.getPassword());

        if (!passwordMatches) {
            throw new InvalidLoginException("Incorrect password");
        }

        // Authentication successful – return the fully-populated customer
        return customer;
    }

    // =====================================================================
    //  REGISTRATION
    // =====================================================================

    /**
     * Registers a new customer in the system.
     *
     * <p>Workflow:</p>
     * <ol>
     *   <li>Validate all input fields (name, email format, password strength,
     *       phone format, and non-empty address/city/country).</li>
     *   <li>Ensure the email is not already taken.</li>
     *   <li>Generate a cryptographic salt and hash the password.</li>
     *   <li>Persist the new customer via the DAO layer.</li>
     * </ol>
     *
     * @param name     full name of the customer
     * @param email    unique email address
     * @param password plaintext password (min 6 characters)
     * @param phone    contact phone number
     * @param address  street address
     * @param city     city of residence
     * @param country  country of residence
     * @return the newly created {@link Customer} with its generated ID
     * @throws InvalidInputException if any validation check fails
     * @throws DatabaseException     if a database error occurs during insertion
     */
    public Customer register(Customer customer) throws InvalidInputException, DatabaseException {
        if (customer == null) {
            throw new InvalidInputException("Customer details cannot be null");
        }
        return register(customer.getName(), customer.getEmail(), customer.getPassword(),
                customer.getPhone(), customer.getAddress(), customer.getCity(), customer.getCountry());
    }

    public Customer register(String name, String email, String password,
                             String phone, String address, String city,
                             String country)
            throws InvalidInputException, DatabaseException {

        // ── Step 1: Validate each field ────────────────────────────────
        if (!Validator.isValidName(name)) {
            throw new InvalidInputException("Name must be 2-100 characters and contain only letters and spaces");
        }
        if (!Validator.isValidEmail(email)) {
            throw new InvalidInputException("Please enter a valid email address");
        }
        if (!Validator.isValidPassword(password)) {
            throw new InvalidInputException("Password must be at least 6 characters long");
        }
        if (!Validator.isValidPhone(phone)) {
            throw new InvalidInputException("Please enter a valid phone number (10-15 digits)");
        }
        if (!Validator.isNotEmpty(address)) {
            throw new InvalidInputException("Address is required");
        }
        if (!Validator.isNotEmpty(city)) {
            throw new InvalidInputException("City is required");
        }
        if (!Validator.isNotEmpty(country)) {
            throw new InvalidInputException("Country is required");
        }

        // ── Step 2: Check for duplicate email ──────────────────────────
        Customer existing = userDAO.findByEmail(email.trim());
        if (existing != null) {
            throw new InvalidInputException("Email already registered");
        }

        // ── Step 3: Generate salt and hash the password ────────────────
        String salt = PasswordUtil.generateSalt();
        String hashedPassword = PasswordUtil.hashPassword(password, salt);

        // ── Step 4: Build the Customer model object ────────────────────
        Customer customer = new Customer();
        customer.setName(name.trim());
        customer.setEmail(email.trim().toLowerCase());
        customer.setPassword(hashedPassword);
        customer.setSalt(salt);
        customer.setPhone(phone.trim());
        customer.setAddress(address.trim());
        customer.setCity(city.trim());
        customer.setCountry(country.trim());
        customer.setMemberSince(LocalDate.now());

        // ── Step 5: Persist to database and capture generated ID ───────
        int generatedId = userDAO.insert(customer);
        customer.setId(generatedId);

        return customer;
    }

    // =====================================================================
    //  PROFILE UPDATE
    // =====================================================================

    /**
     * Updates the profile information of an existing customer.
     *
     * <p>Re-validates mutable fields (name, email, phone, address, city, country)
     * before delegating to the DAO for persistence.</p>
     *
     * @param customer the {@link Customer} object containing updated fields
     * @return {@code true} if the update was successful
     * @throws InvalidInputException if any field fails validation
     */
    public boolean updateProfile(Customer customer) throws InvalidInputException {
        // Validate fields before updating
        if (!Validator.isValidName(customer.getName())) {
            throw new InvalidInputException("Name must be 2-100 characters and contain only letters and spaces");
        }
        if (!Validator.isValidEmail(customer.getEmail())) {
            throw new InvalidInputException("Please enter a valid email address");
        }
        if (!Validator.isValidPhone(customer.getPhone())) {
            throw new InvalidInputException("Please enter a valid phone number (10-15 digits)");
        }
        if (!Validator.isNotEmpty(customer.getAddress())) {
            throw new InvalidInputException("Address is required");
        }
        if (!Validator.isNotEmpty(customer.getCity())) {
            throw new InvalidInputException("City is required");
        }
        if (!Validator.isNotEmpty(customer.getCountry())) {
            throw new InvalidInputException("Country is required");
        }

        // Delegate the actual update to the DAO layer
        return userDAO.update(customer);
    }

    // =====================================================================
    //  PASSWORD CHANGE
    // =====================================================================

    /**
     * Changes the password for the specified user.
     *
     * <p>Workflow:</p>
     * <ol>
     *   <li>Retrieve the user by ID to obtain their current salt and hash.</li>
     *   <li>Verify that the supplied old password matches the stored hash.</li>
     *   <li>Validate the new password meets minimum requirements (≥ 6 chars).</li>
     *   <li>Generate a fresh salt and hash the new password.</li>
     *   <li>Persist the updated credentials via the DAO.</li>
     * </ol>
     *
     * @param userId      the database ID of the user
     * @param oldPassword the current plaintext password (for verification)
     * @param newPassword the new plaintext password to set
     * @return {@code true} if the password was changed successfully
     * @throws InvalidLoginException if the old password is incorrect or user not found
     * @throws InvalidInputException if the new password does not meet requirements
     */
    public boolean changePassword(int userId, String oldPassword, String newPassword)
            throws InvalidLoginException, InvalidInputException {

        // Step 1 – Retrieve the current user record
        Customer customer = userDAO.findById(userId);
        if (customer == null) {
            throw new InvalidLoginException("User account not found");
        }

        // Step 2 – Verify the old (current) password
        boolean oldPasswordValid = PasswordUtil.verifyPassword(
                oldPassword, customer.getSalt(), customer.getPassword());
        if (!oldPasswordValid) {
            throw new InvalidLoginException("Incorrect password");
        }

        // Step 3 – Validate new password length
        if (newPassword == null || newPassword.length() < 6) {
            throw new InvalidInputException("New password must be at least 6 characters long");
        }

        // Step 4 – Generate a new salt and hash the new password
        String newSalt = PasswordUtil.generateSalt();
        String newHashedPassword = PasswordUtil.hashPassword(newPassword, newSalt);

        // Step 5 – Persist the new credentials
        customer.setSalt(newSalt);
        customer.setPassword(newHashedPassword);
        return userDAO.updatePassword(userId, newHashedPassword, newSalt);
    }
}
