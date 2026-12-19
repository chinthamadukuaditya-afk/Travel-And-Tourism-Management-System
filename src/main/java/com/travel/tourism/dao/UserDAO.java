package com.travel.tourism.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.travel.tourism.exception.DatabaseException;
import com.travel.tourism.model.Customer;
import com.travel.tourism.util.DBConnection;

/**
 * UserDAO.java
 *
 * Demonstrates DAO (Data Access Object) design pattern — separates data
 * access logic from business logic.
 *
 * This class is the sole gateway between the application and the {@code users}
 * table. Every SQL statement uses a {@link PreparedStatement} to guard against
 * SQL-injection attacks. Resources are managed with try-with-resources to
 * guarantee cleanup even when exceptions occur.
 *
 * OOP concepts demonstrated:
 *   - ABSTRACTION: callers work with {@link Customer} objects, not SQL
 *   - ENCAPSULATION: SQL details are hidden behind clean method signatures
 *   - SEPARATION OF CONCERNS: persistence logic lives here, not in UI or service
 *
 * @author Travel & Tourism Management System
 * @version 1.0
 */
public class UserDAO {

    // ================================================================== //
    //  SQL CONSTANTS                                                      //
    // ================================================================== //

    /** Select a user by their email address. */
    private static final String SQL_FIND_BY_EMAIL =
            "SELECT * FROM users WHERE email = ?";

    /** Select a user by their primary key. */
    private static final String SQL_FIND_BY_ID =
            "SELECT * FROM users WHERE id = ?";

    /** Insert a new user record — auto-generated keys are returned. */
    private static final String SQL_INSERT_USER =
            "INSERT INTO users (name, email, password, salt, phone, address, city, country, member_since) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    /** Update profile fields (password is updated separately). */
    private static final String SQL_UPDATE_USER =
            "UPDATE users SET name = ?, phone = ?, address = ?, city = ?, country = ? WHERE id = ?";

    /** Update the password hash and salt for a given user. */
    private static final String SQL_UPDATE_PASSWORD =
            "UPDATE users SET password = ?, salt = ? WHERE id = ?";

    /** Check whether an email address is already registered. */
    private static final String SQL_EMAIL_EXISTS =
            "SELECT COUNT(*) FROM users WHERE email = ?";

    // ================================================================== //
    //  PUBLIC QUERY METHODS                                               //
    // ================================================================== //

    /**
     * Looks up a user by email address.
     *
     * @param email the email to search for (case-sensitive in MySQL default collation)
     * @return the matching {@link Customer}, or {@code null} if not found
     * @throws DatabaseException if a SQL error occurs
     */
    public Customer findByEmail(String email) {
        try (PreparedStatement ps = getConnection().prepareStatement(SQL_FIND_BY_EMAIL)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCustomer(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find user by email: " + email, e);
        }
        return null;
    }

    /**
     * Looks up a user by their numeric primary key.
     *
     * @param id the user id
     * @return the matching {@link Customer}, or {@code null} if not found
     * @throws DatabaseException if a SQL error occurs
     */
    public Customer findById(int id) {
        try (PreparedStatement ps = getConnection().prepareStatement(SQL_FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCustomer(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find user by id: " + id, e);
        }
        return null;
    }

    // ================================================================== //
    //  PUBLIC MUTATION METHODS                                            //
    // ================================================================== //

    /**
     * Inserts a new user into the database. On success the generated primary
     * key is set back onto the supplied {@link Customer} object.
     *
     * @param customer the customer to persist (id field will be populated)
     * @return {@code true} if exactly one row was inserted
     * @throws DatabaseException if a SQL error occurs
     */
    public boolean insertUser(Customer customer) {
        try (PreparedStatement ps = getConnection().prepareStatement(
                SQL_INSERT_USER, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, customer.getName());
            ps.setString(2, customer.getEmail());
            ps.setString(3, customer.getPassword());
            ps.setString(4, customer.getSalt());
            ps.setString(5, customer.getPhone());
            ps.setString(6, customer.getAddress());
            ps.setString(7, customer.getCity());
            ps.setString(8, customer.getCountry());
            ps.setDate(9, customer.getMemberSince() != null ? java.sql.Date.valueOf(customer.getMemberSince()) : java.sql.Date.valueOf(java.time.LocalDate.now()));

            int rowsAffected = ps.executeUpdate();

            // Retrieve and set the auto-generated primary key
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        customer.setId(generatedKeys.getInt(1));
                    }
                }
            }
            return rowsAffected > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to insert user: " + customer.getEmail(), e);
        }
    }

    /**
     * Updates the profile fields of an existing user. Does NOT change the
     * password — use {@link #updatePassword} for that.
     *
     * @param customer the customer with updated profile fields
     * @return {@code true} if exactly one row was updated
     * @throws DatabaseException if a SQL error occurs
     */
    public boolean updateUser(Customer customer) {
        try (PreparedStatement ps = getConnection().prepareStatement(SQL_UPDATE_USER)) {

            ps.setString(1, customer.getName());
            ps.setString(2, customer.getPhone());
            ps.setString(3, customer.getAddress());
            ps.setString(4, customer.getCity());
            ps.setString(5, customer.getCountry());
            ps.setInt(6, customer.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to update user id: " + customer.getId(), e);
        }
    }

    /**
     * Updates the password hash and salt for a given user. This is kept
     * separate from {@link #updateUser} so that profile edits never
     * accidentally overwrite the password.
     *
     * @param userId         the id of the user
     * @param hashedPassword the new SHA-256 hashed password
     * @param salt           the new random salt
     * @return {@code true} if exactly one row was updated
     * @throws DatabaseException if a SQL error occurs
     */
    public boolean updatePassword(int userId, String hashedPassword, String salt) {
        try (PreparedStatement ps = getConnection().prepareStatement(SQL_UPDATE_PASSWORD)) {

            ps.setString(1, hashedPassword);
            ps.setString(2, salt);
            ps.setInt(3, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to update password for user id: " + userId, e);
        }
    }

    /**
     * Checks whether an email address is already registered in the database.
     *
     * @param email the email to check
     * @return {@code true} if at least one user with that email exists
     * @throws DatabaseException if a SQL error occurs
     */
    public boolean emailExists(String email) {
        try (PreparedStatement ps = getConnection().prepareStatement(SQL_EMAIL_EXISTS)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to check email existence: " + email, e);
        }
        return false;
    }

    // ================================================================== //
    //  PRIVATE HELPERS                                                    //
    // ================================================================== //

    /**
     * Maps the current row of a {@link ResultSet} to a {@link Customer}
     * object. This centralizes the column→field mapping so that every
     * query method stays DRY.
     *
     * @param rs a ResultSet positioned on a valid row
     * @return a fully-populated {@link Customer}
     * @throws SQLException if a column cannot be read
     */
    private Customer mapResultSetToCustomer(ResultSet rs) throws SQLException {
        Customer customer = new Customer();
        customer.setId(rs.getInt("id"));
        customer.setName(rs.getString("name"));
        customer.setEmail(rs.getString("email"));
        customer.setPhone(rs.getString("phone"));
        customer.setPassword(rs.getString("password"));
        customer.setSalt(rs.getString("salt"));
        customer.setAddress(rs.getString("address"));
        customer.setCity(rs.getString("city"));
        customer.setCountry(rs.getString("country"));
        java.sql.Date mDate = rs.getDate("member_since");
        customer.setMemberSince(mDate != null ? mDate.toLocalDate() : java.time.LocalDate.now());
        return customer;
    }

    public int insert(Customer customer) {
        insertUser(customer);
        return customer.getId();
    }

    public boolean update(Customer customer) {
        return updateUser(customer);
    }

    /**
     * Convenience method to obtain the active database connection from
     * the singleton {@link DBConnection}.
     *
     * @return a live JDBC {@link Connection}
     */
    private Connection getConnection() {
        return DBConnection.getInstance().getConnection();
    }
}
