package cbpApplication;

import java.time.LocalDate;

/**
 * User Entity Class with Password
 * OOP Concepts: Encapsulation, Constructors, Static, Control Statements
 */
public class User {
    // ENCAPSULATION: Private fields
    private int userId;
    private String username;
    private String password;
    private int currentStreak;
    private int lives;
    private int level;
    private LocalDate lastCompletionDate;

    // STATIC: Constants shared across all instances
    private static final int MAX_LIVES = 3;
    private static final int DAYS_FOR_LEVEL_UP = 21;

    // CONSTRUCTORS
    public User() {
        this.currentStreak = 0;
        this.lives = MAX_LIVES;
        this.level = 1;
    }

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.currentStreak = 0;
        this.lives = MAX_LIVES;
        this.level = 1;
    }

    public User(int userId, String username, String password, int currentStreak, 
                int lives, int level, LocalDate lastCompletionDate) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.currentStreak = currentStreak;
        this.lives = lives;
        this.level = level;
        this.lastCompletionDate = lastCompletionDate;
    }

    // BUSINESS LOGIC METHODS with CONTROL STATEMENTS
    
    /**
     * Increments streak and checks for level up
     * Uses: DECISION MAKING (if statements), OPERATORS (%, ==)
     */
    public void incrementStreak() {
        this.currentStreak++;
        
        // CONTROL STATEMENT: Check if level up is achieved
        if (this.currentStreak % DAYS_FOR_LEVEL_UP == 0) {
            this.level++;
            System.out.println("🎉 LEVEL UP! You are now Level " + this.level);
        }
    }

    /**
     * Reduces life and resets streak if all lives lost
     * Uses: DECISION MAKING, OPERATORS (<=)
     */
    public void loseLife() {
        this.lives--;
        
        // CONTROL STATEMENT: Check if all lives lost
        if (this.lives <= 0) {
            System.out.println("💔 All lives lost! Streak reset to 0.");
            this.currentStreak = 0;
            this.lives = MAX_LIVES; // Reset lives
        } else {
            System.out.println("❌ Life lost! Lives remaining: " + this.lives);
        }
    }

    /**
     * Restores one life (used when user recovers streak)
     * Uses: DECISION MAKING, OPERATORS (<)
     */
    public void restoreLife() {
        // CONTROL STATEMENT: Ensure lives don't exceed maximum
        if (this.lives < MAX_LIVES) {
            this.lives++;
        }
    }

    // ENCAPSULATION: Getters and Setters
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getCurrentStreak() {
        return currentStreak;
    }

    public void setCurrentStreak(int currentStreak) {
        this.currentStreak = currentStreak;
    }

    public int getLives() {
        return lives;
    }

    public void setLives(int lives) {
        this.lives = lives;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public LocalDate getLastCompletionDate() {
        return lastCompletionDate;
    }

    public void setLastCompletionDate(LocalDate lastCompletionDate) {
        this.lastCompletionDate = lastCompletionDate;
    }

    // STATIC METHOD: Accessing static constant
    public static int getMaxLives() {
        return MAX_LIVES;
    }

    public static int getDaysForLevelUp() {
        return DAYS_FOR_LEVEL_UP;
    }

    // METHOD OVERRIDING: Override toString()
    @Override
    public String toString() {
        return "User{" +
                "username='" + username + '\'' +
                ", streak=" + currentStreak +
                ", lives=" + lives +
                ", level=" + level +
                '}';
    }
}