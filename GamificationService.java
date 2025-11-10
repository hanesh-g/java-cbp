package cbpApplication;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Gamification Service - Handles game logic
 * OOP Concepts: Abstraction, Encapsulation, Control Statements
 */
public class GamificationService {
    
    private UserDAO userDAO;
    private TaskDAO taskDAO;

    // CONSTRUCTOR: Dependency injection pattern
    public GamificationService(UserDAO userDAO, TaskDAO taskDAO) {
        this.userDAO = userDAO;
        this.taskDAO = taskDAO;
    }

    /**
     * Process end of day - check completion and update streaks
     * CONTROL STATEMENTS: Complex if-else logic
     * OPERATORS: Logical AND (&&), comparison operators
     */
    public void processEndOfDay(User user, LocalDate date) {
        System.out.println("\n🎮 Processing day completion for " + date + "...");
        
        // Check if all high priority tasks are complete
        boolean allHighPriorityComplete = taskDAO.areAllHighPriorityTasksComplete(
            user.getUserId(), date
        );
        
        // CONTROL STATEMENT: Main game logic
        if (allHighPriorityComplete) {
            // SUCCESS: All high priority tasks completed
            handleSuccessfulDay(user, date);
        } else {
            // FAILURE: Not all high priority tasks completed
            handleFailedDay(user, date);
        }
        
        // Update user in database
        userDAO.updateUser(user);
    }

    /**
     * Handle successful day completion
     * ABSTRACTION: Encapsulates success logic
     * CONTROL STATEMENTS: if-else
     */
    private void handleSuccessfulDay(User user, LocalDate date) {
        LocalDate lastCompletion = user.getLastCompletionDate();
        
        // CONTROL STATEMENT: Check if this is consecutive day
        if (lastCompletion == null || isConsecutiveDay(lastCompletion, date)) {
            // Increment streak
            user.incrementStreak();
            System.out.println("🔥 Streak increased to " + user.getCurrentStreak() + " days!");
            
            // CONTROL STATEMENT: Restore life if user had lost some
            if (user.getLives() < User.getMaxLives()) {
                user.restoreLife();
                System.out.println("❤️  Life restored! Lives: " + user.getLives());
            }
        } else {
            // CONTROL STATEMENT: Not consecutive, check gap
            long daysBetween = ChronoUnit.DAYS.between(lastCompletion, date);
            
            if (daysBetween > 1) {
                System.out.println("⚠️  Gap detected! Streak would have been broken.");
                // In this case, streak continues but no increment
            }
        }
        
        // Update last completion date
        user.setLastCompletionDate(date);
    }

    /**
     * Handle failed day
     * ABSTRACTION: Encapsulates failure logic
     */
    private void handleFailedDay(User user, LocalDate date) {
        System.out.println("❌ Not all high priority tasks completed!");
        
        // Lose a life
        user.loseLife();
        
        // Update last completion date to track failures
        user.setLastCompletionDate(date);
    }

    /**
     * Check if two dates are consecutive
     * CONTROL STATEMENT: Comparison
     * OPERATORS: Arithmetic (ChronoUnit.DAYS.between)
     */
    private boolean isConsecutiveDay(LocalDate lastDate, LocalDate currentDate) {
        // OPERATORS: Calculate days between dates
        long daysBetween = ChronoUnit.DAYS.between(lastDate, currentDate);
        
        // CONTROL STATEMENT: Return boolean comparison
        return daysBetween == 1;
    }

    /**
     * Get motivational message based on streak
     * CONTROL STATEMENTS: if-else chain
     * STRING HANDLING: Concatenation
     */
    public String getMotivationalMessage(int streak) {
        // CONTROL STATEMENTS: Multiple if-else conditions
        if (streak == 0) {
            return "🌟 Start your journey today!";
        } else if (streak < 7) {
            return "💪 Keep going! You're building momentum!";
        } else if (streak < 14) {
            return "🔥 One week down! You're on fire!";
        } else if (streak < 21) {
            return "⚡ Two weeks strong! Level up is near!";
        } else if (streak == 21) {
            return "🎉 CONGRATULATIONS! 21-day milestone achieved!";
        } else if (streak < 30) {
            return "🌟 You're a habit master! Keep it up!";
        } else {
            return "🏆 LEGENDARY! " + streak + " days and counting!";
        }
    }

    /**
     * Display game progress
     * ABSTRACTION: Complex display logic
     * OPERATORS: Modulo (%), arithmetic
     */
    public void displayProgress(User user) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("🎮 GAME PROGRESS");
        System.out.println("=".repeat(60));
        
        // Display streak with visual representation
        System.out.println("🔥 Current Streak: " + user.getCurrentStreak() + " days");
        
        // OPERATORS: Modulo to calculate progress
        int daysInCurrentLevel = user.getCurrentStreak() % User.getDaysForLevelUp();
        int daysToNextLevel = User.getDaysForLevelUp() - daysInCurrentLevel;
        
        System.out.println("📊 Progress to Level " + (user.getLevel() + 1) + ": " + 
                           daysInCurrentLevel + "/" + User.getDaysForLevelUp() + " days");
        
        // Visual progress bar
        displayProgressBar(daysInCurrentLevel, User.getDaysForLevelUp());
        
        System.out.println("🎯 Days until next level: " + daysToNextLevel);
        
        // Display lives with visual hearts
        System.out.print("❤️  Lives: ");
        // LOOPING: for loop
        for (int i = 0; i < user.getLives(); i++) {
            System.out.print("❤️ ");
        }
        // LOOPING: Display empty hearts
        for (int i = user.getLives(); i < User.getMaxLives(); i++) {
            System.out.print("🖤 ");
        }
        System.out.println("(" + user.getLives() + "/" + User.getMaxLives() + ")");
        
        // Display motivational message
        System.out.println("\n" + getMotivationalMessage(user.getCurrentStreak()));
        System.out.println("=".repeat(60) + "\n");
    }

    /**
     * Display visual progress bar
     * LOOPING: for loops
     * STRING HANDLING: String concatenation
     */
    private void displayProgressBar(int current, int total) {
        int barLength = 30;
        // OPERATORS: Division for percentage calculation
        int filledLength = (int) ((double) current / total * barLength);
        
        System.out.print("     [");
        
        // LOOPING: Display filled portion
        for (int i = 0; i < filledLength; i++) {
            System.out.print("█");
        }
        
        // LOOPING: Display empty portion
        for (int i = filledLength; i < barLength; i++) {
            System.out.print("░");
        }
        
        System.out.println("] " + current + "/" + total);
    }

    /**
     * Display warning if user is at risk
     * CONTROL STATEMENTS: if statement
     */
    public void displayRiskWarning(User user) {
        // CONTROL STATEMENT: Check if lives are low
        if (user.getLives() <= 1) {
            System.out.println("\n" + "⚠️ ".repeat(20));
            System.out.println("⚠️  WARNING: You're at risk of losing your streak!");
            System.out.println("⚠️  Complete your high priority tasks today!");
            System.out.println("⚠️ ".repeat(20) + "\n");
        }
    }
}