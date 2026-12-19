package com.travel.tourism.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.travel.tourism.exception.DatabaseException;
import com.travel.tourism.model.DomesticPackage;
import com.travel.tourism.model.InternationalPackage;
import com.travel.tourism.model.TravelPackage;
import com.travel.tourism.util.DBConnection;

/**
 * PackageDAO.java
 *
 * Demonstrates DAO (Data Access Object) design pattern — separates data
 * access logic from business logic.
 *
 * This class handles all database operations for travel packages, including
 * multi-table JOINs that combine package, destination, and hotel data into
 * rich domain objects. Polymorphism is used when mapping rows: the
 * {@code package_type} column determines whether a {@link DomesticPackage}
 * or an {@link InternationalPackage} is instantiated.
 *
 * OOP concepts demonstrated:
 *   - POLYMORPHISM: factory-style creation of DomesticPackage / InternationalPackage
 *   - ABSTRACTION: callers receive TravelPackage references, unaware of subtype
 *   - ENCAPSULATION: complex SQL joins are hidden behind simple method signatures
 *
 * @author Travel & Tourism Management System
 * @version 1.0
 */
public class PackageDAO {

    // ================================================================== //
    //  SQL CONSTANTS                                                      //
    // ================================================================== //

    /**
     * Base SELECT that joins packages with their destination and hotel.
     * This is reused by multiple query methods to stay DRY.
     */
    private static final String SQL_BASE_SELECT =
            "SELECT p.*, d.country, d.city, d.image_file_name, " +
            "h.name AS hotel_name, h.star_rating " +
            "FROM packages p " +
            "JOIN destinations d ON p.destination_id = d.id " +
            "JOIN hotels h ON p.hotel_id = h.id";

    /** Retrieve all packages, cheapest first. */
    private static final String SQL_FIND_ALL =
            SQL_BASE_SELECT + " ORDER BY p.price_per_person";

    /** Retrieve a single package by primary key. */
    private static final String SQL_FIND_BY_ID =
            SQL_BASE_SELECT + " WHERE p.id = ?";

    /** Retrieve distinct destination countries for the search filter. */
    private static final String SQL_ALL_COUNTRIES =
            "SELECT DISTINCT country FROM destinations ORDER BY country";

    // ================================================================== //
    //  PUBLIC QUERY METHODS                                               //
    // ================================================================== //

    /**
     * Returns every travel package in the database, ordered by ascending
     * price per person. Each package includes joined destination and hotel
     * information.
     *
     * @return an immutable-style list of {@link TravelPackage} objects
     * @throws DatabaseException if a SQL error occurs
     */
    public List<TravelPackage> findAll() {
        List<TravelPackage> packages = new ArrayList<>();

        try (PreparedStatement ps = getConnection().prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                packages.add(mapResultSetToPackage(rs));
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve all packages.", e);
        }
        return packages;
    }

    /**
     * Finds a single travel package by its primary key.
     *
     * @param id the package id
     * @return the matching {@link TravelPackage}, or {@code null} if not found
     * @throws DatabaseException if a SQL error occurs
     */
    public TravelPackage findById(int id) {
        try (PreparedStatement ps = getConnection().prepareStatement(SQL_FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPackage(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find package by id: " + id, e);
        }
        return null;
    }

    /**
     * Searches for packages that match the supplied filter criteria. Each
     * filter is optional — pass {@code null}, an empty string, {@code "All"},
     * or {@code 0} to skip a filter.
     *
     * <p>The WHERE clause and parameter list are built dynamically so that
     * only the active filters appear in the query, keeping the SQL efficient
     * and the PreparedStatement parameter indices correct.</p>
     *
     * @param country     destination country filter (ignored if null/empty/"All")
     * @param packageType package type filter, e.g. "DOMESTIC" or "INTERNATIONAL"
     *                    (ignored if null/empty/"All")
     * @param maxBudget   maximum price per person (ignored if &le; 0)
     * @return a list of matching {@link TravelPackage} objects
     * @throws DatabaseException if a SQL error occurs
     */
    public List<TravelPackage> searchPackages(String country, String packageType, double maxBudget) {
        List<TravelPackage> packages = new ArrayList<>();

        // ----- Build the dynamic WHERE clause ----- //
        StringBuilder sql = new StringBuilder(SQL_BASE_SELECT);
        List<Object> parameters = new ArrayList<>();
        List<String> conditions = new ArrayList<>();

        // Filter by destination country
        if (country != null && !country.trim().isEmpty() && !"All".equalsIgnoreCase(country.trim())) {
            conditions.add("d.country = ?");
            parameters.add(country.trim());
        }

        // Filter by package type (DOMESTIC / INTERNATIONAL)
        if (packageType != null && !packageType.trim().isEmpty() && !"All".equalsIgnoreCase(packageType.trim())) {
            conditions.add("p.package_type = ?");
            parameters.add(packageType.trim());
        }

        // Filter by maximum budget
        if (maxBudget > 0) {
            conditions.add("p.price_per_person <= ?");
            parameters.add(maxBudget);
        }

        // Append conditions if any exist
        if (!conditions.isEmpty()) {
            sql.append(" WHERE ");
            sql.append(String.join(" AND ", conditions));
        }

        sql.append(" ORDER BY p.price_per_person");

        // ----- Execute the dynamically-built query ----- //
        try (PreparedStatement ps = getConnection().prepareStatement(sql.toString())) {

            // Bind each parameter at its correct 1-based index
            for (int i = 0; i < parameters.size(); i++) {
                Object param = parameters.get(i);
                if (param instanceof String) {
                    ps.setString(i + 1, (String) param);
                } else if (param instanceof Double) {
                    ps.setDouble(i + 1, (Double) param);
                }
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    packages.add(mapResultSetToPackage(rs));
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to search packages.", e);
        }
        return packages;
    }

    /**
     * Returns a sorted list of all distinct destination countries. This is
     * used to populate filter drop-downs in the UI.
     *
     * @return list of country names
     * @throws DatabaseException if a SQL error occurs
     */
    public List<String> getAllCountries() {
        List<String> countries = new ArrayList<>();

        try (PreparedStatement ps = getConnection().prepareStatement(SQL_ALL_COUNTRIES);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                countries.add(rs.getString("country"));
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve countries list.", e);
        }
        return countries;
    }

    // ================================================================== //
    //  PRIVATE HELPERS                                                    //
    // ================================================================== //

    /**
     * Maps the current row of a {@link ResultSet} to either a
     * {@link DomesticPackage} or an {@link InternationalPackage} based on
     * the {@code package_type} column. This is a miniature Factory pattern
     * inside the DAO — the caller works with the abstract
     * {@link TravelPackage} type and never needs to know the concrete class.
     *
     * <p>Transient display fields (destinationCountry, destinationCity,
     * hotelName, hotelStarRating, destinationImageFile) are populated from
     * the joined columns so that the UI layer can render them without
     * additional queries.</p>
     *
     * @param rs a ResultSet positioned on a valid row
     * @return a concrete {@link TravelPackage} subclass
     * @throws SQLException if a column cannot be read
     */
    private TravelPackage mapResultSetToPackage(ResultSet rs) throws SQLException {
        String packageType = rs.getString("package_type");

        // Polymorphic instantiation based on the discriminator column
        TravelPackage pkg;
        if ("DOMESTIC".equalsIgnoreCase(packageType)) {
            pkg = new DomesticPackage();
        } else {
            pkg = new InternationalPackage();
        }

        // --- Core package fields --- //
        pkg.setId(rs.getInt("id"));
        pkg.setName(rs.getString("name"));
        pkg.setDestinationId(rs.getInt("destination_id"));
        pkg.setHotelId(rs.getInt("hotel_id"));
        pkg.setDays(rs.getInt("days"));
        pkg.setNights(rs.getInt("nights"));
        pkg.setMealPlan(rs.getString("meal_plan"));
        pkg.setTransportType(rs.getString("transport_type"));
        pkg.setTransportDetails(rs.getString("transport_details"));
        pkg.setPricePerPerson(rs.getDouble("price_per_person"));
        pkg.setPlacesCovered(rs.getString("places_covered"));
        pkg.setInclusions(rs.getString("inclusions"));
        pkg.setExclusions(rs.getString("exclusions"));
        pkg.setItinerary(rs.getString("itinerary"));
        pkg.setCancellationPolicy(rs.getString("cancellation_policy"));
        pkg.setPackageType(packageType);

        // --- Transient display fields from JOINed tables --- //
        pkg.setDestinationCountry(rs.getString("country"));
        pkg.setDestinationCity(rs.getString("city"));
        pkg.setDestinationImageFile(rs.getString("image_file_name"));
        pkg.setHotelName(rs.getString("hotel_name"));
        pkg.setHotelStarRating(rs.getInt("star_rating"));

        return pkg;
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
