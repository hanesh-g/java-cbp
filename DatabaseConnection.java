package cbpApplication;

import java.sql.*;

/**
 * Database Connection Class using Singleton Pattern
 * JDBC Concepts: DriverManager, Connection, Statement, SQL Operations
 */
public class DatabaseConnection {
    
    private static final String DB_URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "streakup_db";
    private static final String USER = "root";
    private static final String PASS = "H@ne7188"; // Change to your MySQL password
    
    private static Connection connection = null;

    // ENCAPSULATION: Private constructor
    private DatabaseConnection() {}

    // STATIC METHOD: Returns singleton database connection
    public static Connection getConnection() {
        try {
            // JDBC: Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // CONTROL STATEMENT: Check if connection exists and is valid
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(
                    DB_URL + DB_NAME + "?useSSL=false&serverTimezone=UTC", 
                    USER, 
                    PASS
                );
                System.out.println("✓ Database connection established successfully!");
            }
            
        } catch (ClassNotFoundException e) {
            // EXCEPTION HANDLING: Handle driver not found
            System.err.println("❌ MySQL JDBC Driver not found!");
            e.printStackTrace();
        } catch (SQLException e) {
            // EXCEPTION HANDLING: Handle SQL errors
            System.err.println("❌ Database connection failed!");
            e.printStackTrace();
        }
        return connection;
    }

    /**
     * Initialize database with tables
     * EXCEPTION HANDLING: try-catch-finally
     */
    public static void initializeDatabase() {
        Connection conn = null;
        Statement stmt = null;
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(
                DB_URL + "?useSSL=false&serverTimezone=UTC", 
                USER, 
                PASS
            );
            
            stmt = conn.createStatement();
            
            // Create database
            String createDB = "CREATE DATABASE IF NOT EXISTS " + DB_NAME;
            stmt.executeUpdate(createDB);
            System.out.println("✓ Database created/verified successfully!");
            
            stmt.close();
            conn.close();
            
            // Reconnect to specific database
            conn = DriverManager.getConnection(
                DB_URL + DB_NAME + "?useSSL=false&serverTimezone=UTC", 
                USER, 
                PASS
            );
            stmt = conn.createStatement();
            
            // Create users table with password
            String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                "user_id INT PRIMARY KEY AUTO_INCREMENT," +
                "username VARCHAR(50) UNIQUE NOT NULL," +
                "password VARCHAR(100) NOT NULL," +
                "current_streak INT DEFAULT 0," +
                "lives INT DEFAULT 3," +
                "level INT DEFAULT 1," +
                "last_completion_date DATE" +
                ")";
            stmt.executeUpdate(createUsersTable);
            
            // Create tasks table
            String createTasksTable = "CREATE TABLE IF NOT EXISTS tasks (" +
                "task_id INT PRIMARY KEY AUTO_INCREMENT," +
                "user_id INT NOT NULL," +
                "title VARCHAR(200) NOT NULL," +
                "description TEXT," +
                "priority ENUM('HIGH', 'MEDIUM', 'LOW') NOT NULL," +
                "due_date DATE," +
                "is_completed BOOLEAN DEFAULT FALSE," +
                "completed_date DATE," +
                "FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE" +
                ")";
            stmt.executeUpdate(createTasksTable);
            
            System.out.println("✓ Tables created/verified successfully!");
            
            // ADD THIS: Check if password column exists and add it if missing
            addPasswordColumnIfMissing(conn);
            
        } catch (ClassNotFoundException e) {
            System.err.println("❌ MySQL JDBC Driver not found!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("❌ Database initialization failed!");
            e.printStackTrace();
        } finally {
            // FINALLY: Resource cleanup
            try {
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * NEW METHOD: Add password column to users table if it doesn't exist
     * EXCEPTION HANDLING: try-catch for column addition
     */
    private static void addPasswordColumnIfMissing(Connection conn) {
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            stmt = conn.createStatement();
            
            // Check if password column exists
            String checkColumnSQL = "SELECT COUNT(*) FROM information_schema.COLUMNS " +
                                   "WHERE TABLE_SCHEMA = '" + DB_NAME + "' " +
                                   "AND TABLE_NAME = 'users' " +
                                   "AND COLUMN_NAME = 'password'";
            
            rs = stmt.executeQuery(checkColumnSQL);
            if (rs.next() && rs.getInt(1) == 0) {
                // Password column doesn't exist, so add it
                System.out.println("⚠️  Adding missing 'password' column to users table...");
                
                String addColumnSQL = "ALTER TABLE users ADD COLUMN password VARCHAR(100) NOT NULL AFTER username";
                stmt.executeUpdate(addColumnSQL);
                
                // Set default password for existing users
                String updatePasswordsSQL = "UPDATE users SET password = 'default123' WHERE password IS NULL OR password = ''";
                stmt.executeUpdate(updatePasswordsSQL);
                
                System.out.println("✓ Password column added successfully!");
                System.out.println("⚠️  Note: Existing users have been given default password 'default123'");
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error adding password column!");
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✓ Database connection closed successfully!");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error closing database connection!");
            e.printStackTrace();
        }
    }
}