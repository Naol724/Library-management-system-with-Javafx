package libysystems.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // === CHANGE THESE VALUES ACCORDING TO YOUR SETUP ===
    private static final String HOST = "localhost";
    private static final String PORT = "5432";
    private static final String DB_NAME = "library_db";
    private static final String USER = "postgres";           // ← your PostgreSQL username
    private static final String PASSWORD = "1234";           // ← your actual password

    private static final String URL = "jdbc:postgresql://" + HOST + ":" + PORT + "/" + DB_NAME;

    // Single connection instance (singleton pattern)
    private static Connection connection = null;

    /**
     * Returns a valid connection to the PostgreSQL database.
     * Re-establishes the connection if it is null or closed.
     */
    public static Connection getConnection() {
        try {
            // Check if connection is null or already closed
            if (connection == null || connection.isClosed()) {
                // Load driver (helps in some environments)
                Class.forName("org.postgresql.Driver");
                System.out.println("PostgreSQL Driver class loaded OK");

                // Create new connection
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Successfully connected (or re-connected) to PostgreSQL database: " + DB_NAME);
            }
        } catch (ClassNotFoundException e) {
            System.err.println("PostgreSQL JDBC Driver class NOT found in classpath!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            e.printStackTrace();
        }
        return connection;
    }

    /**
     * Closes the database connection (call this only when the application is shutting down).
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Database connection closed successfully.");
                connection = null;
            } catch (SQLException e) {
                System.err.println("Error while closing connection: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}