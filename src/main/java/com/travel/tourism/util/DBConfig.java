package com.travel.tourism.util;

/**
 * DBConfig - Centralized database configuration constants.
 *
 * <p><b>OOP Concept Demonstrated: Encapsulation & Centralized Configuration</b></p>
 * <p>This utility class encapsulates all database connection parameters in a single
 * location, following the Single Responsibility Principle. By centralizing the
 * configuration, changes to database connection details only need to be made in
 * one place, reducing the risk of inconsistencies across the application.</p>
 *
 * <p>The class uses static final fields to ensure:</p>
 * <ul>
 *   <li><b>Immutability</b> - configuration values cannot be changed at runtime</li>
 *   <li><b>Global access</b> - any class can reference these constants without instantiation</li>
 *   <li><b>Compile-time constants</b> - values are inlined by the compiler for performance</li>
 * </ul>
 *
 * <p>Configuration values:</p>
 * <ul>
 *   <li><b>URL</b>: JDBC connection URL pointing to the local MySQL instance</li>
 *   <li><b>USER</b>: Database username for authentication</li>
 *   <li><b>PASSWORD</b>: Database password for authentication</li>
 *   <li><b>DRIVER</b>: JDBC driver class name for MySQL Connector/J</li>
 * </ul>
 *
 * @author Travel & Tourism Management System
 * @version 1.0
 */
public final class DBConfig {

    /**
     * JDBC connection URL for the MySQL travel_tourism database.
     * <p>Points to a local MySQL server running on port 3306.
     * The {@code useSSL=false} and {@code allowPublicKeyRetrieval=true} parameters
     * are appended to avoid SSL and authentication plugin issues in development.</p>
     */
    public static final String URL = System.getProperty("db.url",
            System.getenv().getOrDefault("DB_URL",
                "jdbc:mysql://localhost:3306/travel_tourism?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"));

    public static final String USER = System.getProperty("db.user",
            System.getenv().getOrDefault("DB_USER", "root"));

    public static final String PASSWORD = System.getProperty("db.password",
            System.getenv().getOrDefault("DB_PASSWORD", "aditya0ever000"));

    /**
     * Fully qualified class name of the MySQL JDBC driver.
     * <p>Used to explicitly load the driver class if needed. Modern JDBC (4.0+)
     * auto-discovers drivers via ServiceLoader, but explicit loading ensures
     * compatibility with older setups.</p>
     */
    public static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    public static String getUrl() { return URL; }
    public static String getUser() { return USER; }
    public static String getPassword() { return PASSWORD; }
    public static String getDriver() { return DRIVER; }

    /**
     * Private constructor to prevent instantiation of this utility class.
     * <p>This enforces the utility class pattern - all members are static,
     * so there is no reason to create an instance of DBConfig.</p>
     *
     * @throws UnsupportedOperationException always, if called via reflection
     */
    private DBConfig() {
        throw new UnsupportedOperationException(
                "DBConfig is a utility class and cannot be instantiated.");
    }
}
