package com.f1merchandise.util;

import com.f1merchandise.config.ConfigLoader;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton database connection manager.
 * Provides database connections using JDBC DriverManager.
 */
public final class DatabaseConnection {

    private static DatabaseConnection instance;

    private final String databaseUrl;
    private final String username;
    private final String password;

    /**
     * Private constructor to prevent instantiation.
     * Loads database configuration from ConfigLoader.
     */
    private DatabaseConnection() {
        ConfigLoader config = ConfigLoader.getInstance();
        this.databaseUrl = config.get("db.url");
        this.username = config.get("db.username");
        this.password = config.get("db.password");

        // Load MySQL JDBC driver
        try {
            Class.forName(config.getOrDefault("db.driver", "com.mysql.cj.jdbc.Driver"));
            System.out.println("MySQL JDBC Driver loaded successfully");
        } catch (ClassNotFoundException exception) {
            throw new RuntimeException("MySQL JDBC Driver not found", exception);
        }

        // Test connection
        testConnection();
    }

    /**
     * Gets the singleton instance of DatabaseConnection.
     *
     * @return the DatabaseConnection instance
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Gets a new database connection.
     * Caller is responsible for closing the connection using try-with-resources.
     *
     * @return a new Connection to the database
     * @throws SQLException if a database access error occurs
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(databaseUrl, username, password);
    }

    /**
     * Tests the database connection on startup.
     */
    private void testConnection() {
        try (Connection connection = getConnection()) {
            if (connection.isValid(5)) {
                System.out.println("Database connection established successfully to: " + databaseUrl);
            }
        } catch (SQLException exception) {
            System.err.println("Warning: Could not establish database connection: " + exception.getMessage());
            // Don't throw exception here - allow app to start and handle connection errors later
        }
    }
}
