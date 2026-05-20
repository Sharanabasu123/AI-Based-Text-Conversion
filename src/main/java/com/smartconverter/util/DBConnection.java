package com.smartconverter.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Utility class to manage MySQL database connections and schema initialization.
 */
public class DBConnection {
    // Database configuration
    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";
    private static final String DATABASE_NAME = "smartcontentdb";
    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/" + DATABASE_NAME + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "root123";

    private static volatile boolean schemaReady = false;

    /**
     * Gets a connection to the MySQL database.
     * Automatically creates the database and tables if they don't exist.
     *
     * @return Connection object or null if connection fails
     */
    public static Connection getConnection() {
        try {
            // Load JDBC Driver
            Class.forName(DRIVER_CLASS);
            
            // 1. Ensure database exists
            ensureDatabaseExists();

            // 2. Get connection to the specific database
            Connection connection = DriverManager.getConnection(JDBC_URL, USER, PASSWORD);
            
            // 3. Ensure tables exist
            ensureSchema(connection);
            
            return connection;
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC driver not found. Check mysql-connector-j in pom.xml: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Creates the database if it does not exist.
     */
    private static void ensureDatabaseExists() throws SQLException {
        try (Connection connection = DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DATABASE_NAME);
        }
    }

    /**
     * Initializes the database schema (tables) if not already initialized.
     */
    private static void ensureSchema(Connection connection) throws SQLException {
        if (schemaReady) {
            return;
        }

        synchronized (DBConnection.class) {
            if (schemaReady) {
                return;
            }

            try (Statement statement = connection.createStatement()) {
                // Users Table
                statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS users (" +
                                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                                "username VARCHAR(100) NOT NULL, " +
                                "password VARCHAR(255) NOT NULL, " +
                                "email VARCHAR(100) NOT NULL UNIQUE" +
                                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
                );

                // History Table
                statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS history (" +
                                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                                "user_id INT, " +
                                "project_name VARCHAR(150), " +
                                "output_type VARCHAR(30), " +
                                "script_language VARCHAR(30), " +
                                "input_text TEXT, " +
                                "generated_notes TEXT, " +
                                "generated_ppt_json TEXT, " +
                                "generated_script TEXT, " +
                                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                                "INDEX idx_history_user_id (user_id), " +
                                "CONSTRAINT fk_history_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
                                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
                );

                // Feedback Table
                statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS feedback (" +
                                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                                "user_id INT, " +
                                "rating VARCHAR(50) NOT NULL, " +
                                "message TEXT NOT NULL, " +
                                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                                "INDEX idx_feedback_user_id (user_id), " +
                                "CONSTRAINT fk_feedback_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
                                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
                );

                // Conversions Table
                statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS conversions (" +
                                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                                "user_id INT, " +
                                "conversion_type VARCHAR(50) NOT NULL, " +
                                "file_name VARCHAR(255), " +
                                "content_type VARCHAR(120), " +
                                "file_data LONGBLOB, " +
                                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                                "INDEX idx_conversions_user_id (user_id), " +
                                "CONSTRAINT fk_conversions_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
                                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
                );

                // Downloads Table
                statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS downloads (" +
                                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                                "user_id INT, " +
                                "file_name VARCHAR(255), " +
                                "download_count INT DEFAULT 1, " +
                                "last_downloaded TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                                "INDEX idx_downloads_user_id (user_id), " +
                                "CONSTRAINT fk_downloads_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
                                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
                );
            }
            schemaReady = true;
        }
    }
}
