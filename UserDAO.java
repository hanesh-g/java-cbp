package cbpApplication;

import java.sql.*;
import java.time.LocalDate;

/**
 * User Data Access Object with Password Authentication
 */
public class UserDAO {
    
    private Connection connection;

    public UserDAO() {
        this.connection = DatabaseConnection.getConnection();
    }

    /**
     * Create a new user with password
     * EXCEPTION HANDLING: try-catch-finally
     */
    public boolean createUser(User user) {
        String sql = "INSERT INTO users (username, password, current_streak, lives, level, last_completion_date) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setInt(3, user.getCurrentStreak());
            pstmt.setInt(4, user.getLives());
            pstmt.setInt(5, user.getLevel());
            
            if (user.getLastCompletionDate() != null) {
                pstmt.setDate(6, Date.valueOf(user.getLastCompletionDate()));
            } else {
                pstmt.setNull(6, Types.DATE);
            }
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    user.setUserId(rs.getInt(1));
                }
                System.out.println("✓ User created successfully!");
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error creating user!");
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    /**
     * Authenticate user with username and password
     */
    public User authenticateUser(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        User user = null;
        
        try {
            pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                user = new User(
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getInt("current_streak"),
                    rs.getInt("lives"),
                    rs.getInt("level"),
                    rs.getDate("last_completion_date") != null ? 
                        rs.getDate("last_completion_date").toLocalDate() : null
                );
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error authenticating user!");
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return user;
    }

    /**
     * Find user by username only (for registration check)
     */
    public User findUserByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        User user = null;
        
        try {
            pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, username);
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                user = new User(
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getInt("current_streak"),
                    rs.getInt("lives"),
                    rs.getInt("level"),
                    rs.getDate("last_completion_date") != null ? 
                        rs.getDate("last_completion_date").toLocalDate() : null
                );
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error finding user!");
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return user;
    }

    /**
     * Update user information
     */
    public boolean updateUser(User user) {
        String sql = "UPDATE users SET current_streak = ?, lives = ?, " +
                     "level = ?, last_completion_date = ? WHERE user_id = ?";
        
        PreparedStatement pstmt = null;
        
        try {
            pstmt = connection.prepareStatement(sql);
            pstmt.setInt(1, user.getCurrentStreak());
            pstmt.setInt(2, user.getLives());
            pstmt.setInt(3, user.getLevel());
            
            if (user.getLastCompletionDate() != null) {
                pstmt.setDate(4, Date.valueOf(user.getLastCompletionDate()));
            } else {
                pstmt.setNull(4, Types.DATE);
            }
            
            pstmt.setInt(5, user.getUserId());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error updating user!");
            e.printStackTrace();
        } finally {
            try {
                if (pstmt != null) pstmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    /**
     * Display user statistics
     * STRING HANDLING: String operations for formatted output
     */
    public void displayUserStats(User user) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("📊 USER STATISTICS");
        System.out.println("=".repeat(50));
        System.out.println("Username: " + user.getUsername());
        System.out.println("🔥 Current Streak: " + user.getCurrentStreak() + " days");
        System.out.println("❤️  Lives Remaining: " + user.getLives() + "/" + User.getMaxLives());
        System.out.println("⭐ Current Level: " + user.getLevel());
        
        int daysToNextLevel = User.getDaysForLevelUp() - 
                              (user.getCurrentStreak() % User.getDaysForLevelUp());
        System.out.println("🎯 Days to Level " + (user.getLevel() + 1) + ": " + daysToNextLevel);
        
        System.out.println("=".repeat(50) + "\n");
    }
}