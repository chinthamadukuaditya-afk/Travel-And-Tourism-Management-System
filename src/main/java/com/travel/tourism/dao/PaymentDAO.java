package com.travel.tourism.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.travel.tourism.exception.DatabaseException;
import com.travel.tourism.model.CardPayment;
import com.travel.tourism.model.NetBankingPayment;
import com.travel.tourism.model.Payment;
import com.travel.tourism.model.UpiPayment;
import com.travel.tourism.util.DBConnection;

/**
 * PaymentDAO.java
 *
 * Demonstrates DAO (Data Access Object) design pattern — separates data
 * access logic from business logic.
 *
 * This class handles persistence for the {@code payments} table. When reading
 * payment records back from the database, the {@code method} column is used
 * as a discriminator to instantiate the correct {@link Payment} subclass
 * ({@link UpiPayment}, {@link CardPayment}, or {@link NetBankingPayment}),
 * demonstrating POLYMORPHISM at the data-access layer.
 *
 * OOP concepts demonstrated:
 *   - POLYMORPHISM: correct Payment subclass created based on method column
 *   - ABSTRACTION: callers work with the Payment base type
 *   - ENCAPSULATION: SQL and mapping logic are hidden from the service layer
 *
 * @author Travel & Tourism Management System
 * @version 1.0
 */
public class PaymentDAO {

    // ================================================================== //
    //  SQL CONSTANTS                                                      //
    // ================================================================== //

    /** Insert a new payment record and return the auto-generated key. */
    private static final String SQL_INSERT_PAYMENT =
            "INSERT INTO payments (booking_id, method, amount, transaction_id, status, payment_date) " +
            "VALUES (?, ?, ?, ?, ?, NOW())";

    /**
     * Retrieve all payments for a user by joining through the bookings
     * table on user_id. Newest payments first.
     */
    private static final String SQL_FIND_BY_USER_ID =
            "SELECT pay.* FROM payments pay " +
            "JOIN bookings b ON pay.booking_id = b.id " +
            "WHERE b.user_id = ? " +
            "ORDER BY pay.payment_date DESC";

    /**
     * Retrieve the most recent payment for a specific booking.
     * LIMIT 1 ensures we get only the latest if multiple attempts exist.
     */
    private static final String SQL_FIND_BY_BOOKING_ID =
            "SELECT * FROM payments WHERE booking_id = ? ORDER BY payment_date DESC LIMIT 1";

    // ================================================================== //
    //  PUBLIC MUTATION METHODS                                            //
    // ================================================================== //

    /**
     * Inserts a new payment record into the database. The {@code payment_date}
     * is set to the current server time via MySQL's {@code NOW()} function.
     *
     * @param bookingId     the associated booking id
     * @param method        the payment method (e.g. "UPI", "CARD", "NET_BANKING")
     * @param amount        the payment amount
     * @param transactionId a unique transaction reference string
     * @param status        the payment status (e.g. "SUCCESS", "FAILED")
     * @return the auto-generated payment id, or {@code -1} if the insert failed
     * @throws DatabaseException if a SQL error occurs
     */
    public int insertPayment(int bookingId, String method, double amount,
                             String transactionId, String status) {

        try (PreparedStatement ps = getConnection().prepareStatement(
                SQL_INSERT_PAYMENT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, bookingId);
            ps.setString(2, method);
            ps.setDouble(3, amount);
            ps.setString(4, transactionId);
            ps.setString(5, status);

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to insert payment for booking id: " + bookingId, e);
        }
        return -1;
    }

    public int insert(Payment payment) {
        if (payment == null) return -1;
        return insertPayment(payment.getBookingId(), payment.getMethod(),
                payment.getAmount(), payment.getTransactionId(), payment.getStatus());
    }

    // ================================================================== //
    //  PUBLIC QUERY METHODS                                               //
    // ================================================================== //

    /**
     * Returns all payments associated with a user (via the bookings table),
     * ordered newest first. Each row is mapped to the appropriate
     * {@link Payment} subclass based on the {@code method} column.
     *
     * @param userId the user's id
     * @return list of {@link Payment} objects (may be empty, never null)
     * @throws DatabaseException if a SQL error occurs
     */
    public List<Payment> findByUserId(int userId) {
        List<Payment> payments = new ArrayList<>();

        try (PreparedStatement ps = getConnection().prepareStatement(SQL_FIND_BY_USER_ID)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    payments.add(mapResultSetToPayment(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to find payments for user id: " + userId, e);
        }
        return payments;
    }

    /**
     * Finds the most recent payment for a given booking. Returns {@code null}
     * if no payment has been made for that booking yet.
     *
     * @param bookingId the booking id
     * @return the latest {@link Payment} for the booking, or {@code null}
     * @throws DatabaseException if a SQL error occurs
     */
    public Payment findByBookingId(int bookingId) {
        try (PreparedStatement ps = getConnection().prepareStatement(SQL_FIND_BY_BOOKING_ID)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPayment(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to find payment for booking id: " + bookingId, e);
        }
        return null;
    }

    // ================================================================== //
    //  PRIVATE HELPERS                                                    //
    // ================================================================== //

    /**
     * Maps the current row of a {@link ResultSet} to the appropriate
     * {@link Payment} subclass based on the {@code method} column:
     * <ul>
     *   <li>{@code "UPI"}         → {@link UpiPayment}</li>
     *   <li>{@code "CARD"}        → {@link CardPayment}</li>
     *   <li>{@code "NET_BANKING"} → {@link NetBankingPayment}</li>
     * </ul>
     *
     * Common fields (id, bookingId, method, amount, transactionId, status,
     * paymentDate) are populated on whichever subclass is created.
     *
     * @param rs a ResultSet positioned on a valid row
     * @return a concrete {@link Payment} subclass instance
     * @throws SQLException if a column cannot be read
     */
    private Payment mapResultSetToPayment(ResultSet rs) throws SQLException {
        String method = rs.getString("method");

        // Polymorphic instantiation based on the payment method discriminator
        Payment payment;
        switch (method != null ? method.toUpperCase() : "") {
            case "UPI":
                payment = new UpiPayment();
                break;
            case "CARD":
                payment = new CardPayment();
                break;
            case "NET_BANKING":
                payment = new NetBankingPayment();
                break;
            default:
                // Fallback: create a UpiPayment as a safe default
                // (should not happen with well-formed data)
                payment = new UpiPayment();
                break;
        }

        // --- Populate common fields --- //
        payment.setId(rs.getInt("id"));
        payment.setBookingId(rs.getInt("booking_id"));
        payment.setMethod(method);
        payment.setAmount(rs.getDouble("amount"));
        payment.setTransactionId(rs.getString("transaction_id"));
        payment.setStatus(rs.getString("status"));
        java.sql.Timestamp ts = rs.getTimestamp("payment_date");
        payment.setPaymentDate(ts != null ? ts.toLocalDateTime() : java.time.LocalDateTime.now());

        return payment;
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
