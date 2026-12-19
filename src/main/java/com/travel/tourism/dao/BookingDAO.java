package com.travel.tourism.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.travel.tourism.exception.DatabaseException;
import com.travel.tourism.model.Booking;
import com.travel.tourism.util.DBConnection;

/**
 * BookingDAO.java
 *
 * Demonstrates DAO (Data Access Object) design pattern — separates data
 * access logic from business logic.
 *
 * This class handles all CRUD operations on the {@code bookings} table.
 * Queries join with {@code packages}, {@code destinations}, and
 * {@code payments} to return rich {@link Booking} objects whose transient
 * display fields (package name, destination, payment status) are already
 * populated — eliminating N+1 query problems in the UI layer.
 *
 * OOP concepts demonstrated:
 *   - ABSTRACTION: callers work with Booking POJOs, not SQL
 *   - ENCAPSULATION: join logic and column mapping are hidden
 *   - SEPARATION OF CONCERNS: persistence is isolated from UI and services
 *
 * @author Travel & Tourism Management System
 * @version 1.0
 */
public class BookingDAO {

    // ================================================================== //
    //  SQL CONSTANTS                                                      //
    // ================================================================== //

    /** Insert a new booking and return the generated primary key. */
    private static final String SQL_INSERT_BOOKING =
            "INSERT INTO bookings (user_id, package_id, travelers, travel_date, " +
            "total_price, status, booking_date) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?)";

    /** Update just the status column of a booking. */
    private static final String SQL_UPDATE_STATUS =
            "UPDATE bookings SET status = ? WHERE id = ?";

    /**
     * Rich SELECT that joins bookings with packages, destinations, and
     * payments so that the returned Booking objects are display-ready.
     * COALESCE ensures a fallback value when no payment row exists.
     */
    private static final String SQL_RICH_SELECT =
            "SELECT b.*, p.name AS package_name, " +
            "CONCAT(d.city, ', ', d.country) AS destination_name, " +
            "COALESCE(pay.status, 'NOT_PAID') AS payment_status " +
            "FROM bookings b " +
            "JOIN packages p ON b.package_id = p.id " +
            "JOIN destinations d ON p.destination_id = d.id " +
            "LEFT JOIN payments pay ON b.id = pay.booking_id " +
            "WHERE b.user_id = ? " +
            "ORDER BY b.booking_date DESC";

    /** Rich SELECT for a single booking by its primary key. */
    private static final String SQL_RICH_SELECT_BY_ID =
            "SELECT b.*, p.name AS package_name, " +
            "CONCAT(d.city, ', ', d.country) AS destination_name, " +
            "COALESCE(pay.status, 'NOT_PAID') AS payment_status " +
            "FROM bookings b " +
            "JOIN packages p ON b.package_id = p.id " +
            "JOIN destinations d ON p.destination_id = d.id " +
            "LEFT JOIN payments pay ON b.id = pay.booking_id " +
            "WHERE b.id = ?";

    /**
     * Same as the rich SELECT but filtered to bookings with a
     * PENDING_PAYMENT status — used on the payment screen.
     */
    private static final String SQL_PENDING_PAYMENT =
            "SELECT b.*, p.name AS package_name, " +
            "CONCAT(d.city, ', ', d.country) AS destination_name, " +
            "COALESCE(pay.status, 'NOT_PAID') AS payment_status " +
            "FROM bookings b " +
            "JOIN packages p ON b.package_id = p.id " +
            "JOIN destinations d ON p.destination_id = d.id " +
            "LEFT JOIN payments pay ON b.id = pay.booking_id " +
            "WHERE b.user_id = ? AND b.status = 'PENDING_PAYMENT' " +
            "ORDER BY b.booking_date DESC";

    // ================================================================== //
    //  PUBLIC MUTATION METHODS                                            //
    // ================================================================== //

    /**
     * Inserts a new booking into the database and returns the auto-generated
     * primary key.
     *
     * @param booking the {@link Booking} to persist
     * @return the generated booking id, or {@code -1} if the insert failed
     * @throws DatabaseException if a SQL error occurs
     */
    public int insertBooking(Booking booking) {
        try (PreparedStatement ps = getConnection().prepareStatement(
                SQL_INSERT_BOOKING, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, booking.getUserId());
            ps.setInt(2, booking.getPackageId());
            ps.setInt(3, booking.getTravelers());
            ps.setDate(4, booking.getTravelDate() != null ? java.sql.Date.valueOf(booking.getTravelDate()) : java.sql.Date.valueOf(java.time.LocalDate.now()));
            ps.setDouble(5, booking.getTotalPrice());
            ps.setString(6, booking.getStatus());
            ps.setTimestamp(7, booking.getBookingDate() != null ? java.sql.Timestamp.valueOf(booking.getBookingDate()) : java.sql.Timestamp.valueOf(java.time.LocalDateTime.now()));

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int generatedId = generatedKeys.getInt(1);
                        booking.setId(generatedId);
                        return generatedId;
                    }
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to insert booking for user id: " + booking.getUserId(), e);
        }
        return -1;
    }

    /**
     * Updates the status of an existing booking (e.g. from PENDING_PAYMENT
     * to CONFIRMED, or to CANCELLED).
     *
     * @param bookingId the booking id
     * @param status    the new status string
     * @return {@code true} if exactly one row was updated
     * @throws DatabaseException if a SQL error occurs
     */
    public boolean updateBookingStatus(int bookingId, String status) {
        try (PreparedStatement ps = getConnection().prepareStatement(SQL_UPDATE_STATUS)) {

            ps.setString(1, status);
            ps.setInt(2, bookingId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to update status for booking id: " + bookingId, e);
        }
    }

    // ================================================================== //
    //  PUBLIC QUERY METHODS                                               //
    // ================================================================== //

    /**
     * Returns all bookings for a given user, enriched with package name,
     * destination, and payment status via JOINs. Results are ordered by
     * booking date descending (newest first).
     *
     * @param userId the user's id
     * @return list of {@link Booking} objects (may be empty, never null)
     * @throws DatabaseException if a SQL error occurs
     */
    public List<Booking> findByUserId(int userId) {
        List<Booking> bookings = new ArrayList<>();

        try (PreparedStatement ps = getConnection().prepareStatement(SQL_RICH_SELECT)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapResultSetToBooking(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find bookings for user id: " + userId, e);
        }
        return bookings;
    }

    /**
     * Finds a single booking by its primary key, enriched with join data.
     *
     * @param id the booking id
     * @return the matching {@link Booking}, or {@code null} if not found
     * @throws DatabaseException if a SQL error occurs
     */
    public Booking findById(int id) {
        try (PreparedStatement ps = getConnection().prepareStatement(SQL_RICH_SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToBooking(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find booking by id: " + id, e);
        }
        return null;
    }

    /**
     * Returns bookings for a user that are still awaiting payment. This
     * powers the "Pay Now" workflow in the UI.
     *
     * @param userId the user's id
     * @return list of pending-payment {@link Booking} objects
     * @throws DatabaseException if a SQL error occurs
     */
    public List<Booking> findPendingPaymentByUserId(int userId) {
        List<Booking> bookings = new ArrayList<>();

        try (PreparedStatement ps = getConnection().prepareStatement(SQL_PENDING_PAYMENT)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapResultSetToBooking(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to find pending-payment bookings for user id: " + userId, e);
        }
        return bookings;
    }

    // ================================================================== //
    //  PRIVATE HELPERS                                                    //
    // ================================================================== //

    /**
     * Maps the current row of a {@link ResultSet} to a {@link Booking}
     * object, including the transient display fields populated by JOINs
     * (packageName, destinationName, paymentStatus).
     *
     * @param rs a ResultSet positioned on a valid row
     * @return a fully-populated {@link Booking}
     * @throws SQLException if a column cannot be read
     */
    private Booking mapResultSetToBooking(ResultSet rs) throws SQLException {
        Booking booking = new Booking();

        // --- Core booking fields --- //
        booking.setId(rs.getInt("id"));
        booking.setUserId(rs.getInt("user_id"));
        booking.setPackageId(rs.getInt("package_id"));
        booking.setTravelers(rs.getInt("travelers"));
        java.sql.Date tDate = rs.getDate("travel_date");
        booking.setTravelDate(tDate != null ? tDate.toLocalDate() : null);
        booking.setTotalPrice(rs.getDouble("total_price"));
        booking.setStatus(rs.getString("status"));
        java.sql.Timestamp bDate = rs.getTimestamp("booking_date");
        booking.setBookingDate(bDate != null ? bDate.toLocalDateTime() : null);

        // --- Transient display fields from JOINed tables --- //
        booking.setPackageName(rs.getString("package_name"));
        booking.setDestinationName(rs.getString("destination_name"));
        booking.setPaymentStatus(rs.getString("payment_status"));

        return booking;
    }

    public int insert(Booking booking) {
        return insertBooking(booking);
    }

    public boolean updateStatus(int bookingId, String status) {
        return updateBookingStatus(bookingId, status);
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
