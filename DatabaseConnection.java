// Package para sa database utilities
package sis.database;

// Import necessary classes para sa database connection
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// DatabaseConnection class - singleton pattern para sa database connection
public class DatabaseConnection {
    // Database credentials - i-configure based sa setup mo
    private static final String URL = "jdbc:mysql://localhost:3306/student_information_system";  // Database URL
    private static final String USERNAME = "root";           // MySQL username (change if needed)
    private static final String PASSWORD = "leyn2906$";               // MySQL password (change if needed)
    
    // Singleton instance - isa lang connection sa buong system
    private static Connection connection = null;
    
    // Private constructor - para hindi ma-instantiate from outside
    private DatabaseConnection() {}
    
    // Method para makuha yung connection - singleton pattern
    // @return Connection object or null kung may error
    public static Connection getConnection() {
        try {
            // Check kung wala pang connection or closed na
            if (connection == null || connection.isClosed()) {
                // Load MySQL JDBC driver
                Class.forName("com.mysql.cj.jdbc.Driver");
                
                // Create new connection
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                
                // Print success message
                System.out.println("✅ Database connected successfully!");
            }
        } catch (ClassNotFoundException e) {
            // Driver not found error
            System.err.println("❌ MySQL JDBC Driver not found!");
            e.printStackTrace();
        } catch (SQLException e) {
            // Connection error
            System.err.println("❌ Database connection failed!");
            e.printStackTrace();
        }
        
        return connection;  // Return connection (null kung may error)
    }
    
    // Method para i-close yung connection
    public static void closeConnection() {
        try {
            // Check kung may connection at hindi pa closed
            if (connection != null && !connection.isClosed()) {
                connection.close();                          // Close connection
                System.out.println("✅ Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error closing database connection!");
            e.printStackTrace();
        }
    }
    
    // Method para i-test yung connection
    public static boolean testConnection() {
        Connection conn = getConnection();                   // Get connection
        return conn != null;                                 // Return true kung successful
    }
}
