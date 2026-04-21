package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * CREATIONAL PATTERN 1: SINGLETON
 *
 * Ensures only ONE database connection instance exists throughout the application.
 * Prevents multiple connections opening to SQLite (which can cause locking issues),
 * and provides a single controlled access point for all DAO/API calls.
 *
 * MVC Role: Shared infrastructure used by all Model-layer classes.
 */
public class DatabaseConnection {

    private static final String DB_URL = "jdbc:sqlite:museum.db";
    private static DatabaseConnection instance = null;
    private Connection connection;
    static {
    try {
        Class.forName("org.sqlite.JDBC");
        System.out.println("[SQLite] Driver loaded successfully.");
    } catch (ClassNotFoundException e) {
        throw new RuntimeException("SQLite JDBC driver not found", e);
    }
}

    // Private constructor - no one outside can create this
    private DatabaseConnection() {
        try {
            this.connection = DriverManager.getConnection(DB_URL);
            this.connection.createStatement().execute("PRAGMA foreign_keys = ON;");
            System.out.println("[Singleton] DatabaseConnection instance created.");
        } catch (SQLException e) {
            throw new RuntimeException("Failed to connect to database: " + e.getMessage());
        }
    }

    /**
     * Returns the single shared instance. Creates it if it doesn't exist yet.
     * Thread-safe via synchronized keyword.
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Returns the underlying JDBC Connection for use in prepared statements.
     * Re-opens the connection if it was closed.
     */
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                System.out.println("[Singleton] Re-opening closed connection.");
                connection = DriverManager.getConnection(DB_URL);
                connection.createStatement().execute("PRAGMA foreign_keys = ON;");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get DB connection: " + e.getMessage());
        }
        return connection;
    }

    /** Closes the connection - call on application shutdown. */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                instance = null;
                System.out.println("[Singleton] DatabaseConnection closed.");
            }
        } catch (SQLException e) {
            System.out.println("Error closing connection: " + e.getMessage());
        }
    }
}
