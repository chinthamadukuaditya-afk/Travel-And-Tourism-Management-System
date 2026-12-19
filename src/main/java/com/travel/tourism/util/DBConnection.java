package com.travel.tourism.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import com.travel.tourism.exception.DatabaseException;

/**
 * DBConnection.java
 *
 * Demonstrates SINGLETON design pattern and ENCAPSULATION.
 *
 * This class manages a single shared database connection for the entire
 * application. The Singleton pattern ensures that only one instance of
 * DBConnection exists at any time, preventing resource waste from multiple
 * redundant connections. Encapsulation is demonstrated by keeping the
 * Connection object and the constructor private, exposing only controlled
 * access through public methods.
 *
 * Thread-safety is achieved via:
 *   - volatile instance field (prevents instruction reordering)
 *   - synchronized getInstance() method (prevents race conditions)
 *
 * @author Travel & Tourism Management System
 * @version 1.0
 */
public class DBConnection {

    /** Volatile ensures visibility of the instance across threads. */
    private static volatile DBConnection instance;

    /** The underlying JDBC connection — kept private (ENCAPSULATION). */
    private Connection connection;

    // ------------------------------------------------------------------ //
    //  PRIVATE CONSTRUCTOR — prevents external instantiation (SINGLETON)  //
    // ------------------------------------------------------------------ //

    /**
     * Private constructor that establishes a connection to the MySQL database
     * using credentials defined in {@link DBConfig}.
     *
     * @throws DatabaseException if the JDBC driver cannot be loaded or the
     *                           connection cannot be established
     */
    private DBConnection() {
        try {
            // Explicitly load the MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Create the connection using centralized configuration values
            this.connection = DriverManager.getConnection(
                    DBConfig.getUrl(),
                    DBConfig.getUser(),
                    DBConfig.getPassword()
            );
        } catch (ClassNotFoundException e) {
            throw new DatabaseException(
                    "MySQL JDBC driver not found. Please ensure mysql-connector-java is on the classpath.", e);
        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to establish database connection to " + DBConfig.getUrl(), e);
        }
    }

    // ------------------------------------------------------------------ //
    //  PUBLIC SINGLETON ACCESSOR                                          //
    // ------------------------------------------------------------------ //

    /**
     * Returns the single shared instance of DBConnection, creating it on
     * first access. The method is synchronized to prevent two threads from
     * creating separate instances simultaneously.
     *
     * @return the singleton DBConnection instance
     * @throws DatabaseException if the connection cannot be created
     */
    public static synchronized DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    // ------------------------------------------------------------------ //
    //  CONNECTION ACCESS                                                   //
    // ------------------------------------------------------------------ //

    /**
     * Returns the active JDBC {@link Connection}. If the connection has been
     * closed or is null, a fresh connection is transparently created so that
     * callers never receive a stale handle.
     *
     * @return a live {@link Connection} to the travel_tourism database
     * @throws DatabaseException if reconnection fails
     */
    public Connection getConnection() {
        try {
            // Recreate the connection if it was closed or never opened
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(
                        DBConfig.getUrl(),
                        DBConfig.getUser(),
                        DBConfig.getPassword()
                );
            }
        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to obtain database connection.", e);
        }
        return connection;
    }

    // ------------------------------------------------------------------ //
    //  CLEANUP                                                            //
    // ------------------------------------------------------------------ //

    /**
     * Closes the underlying JDBC connection and nullifies the singleton
     * instance so that a future call to {@link #getInstance()} will create
     * a brand-new connection. Intended to be called during application
     * shutdown.
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to close database connection.", e);
        } finally {
            connection = null;
            instance = null;
        }
    }
}
