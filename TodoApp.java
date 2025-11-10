package cbpApplication;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Main Application Class - Console Interface
 * OOP Concepts: Encapsulation, Abstraction, Control Statements, Exception Handling
 */
public class TodoApp {
    
    // ENCAPSULATION: Private fields
    private Scanner scanner;
    private UserDAO userDAO;
    private TaskDAO taskDAO;
    private GamificationService gamificationService;
    private User currentUser;
    
    // STATIC: Date formatter (shared across instances)
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // CONSTRUCTOR
    public TodoApp() {
        // I/O STREAMS: Scanner for reading console input
        this.scanner = new Scanner(System.in);
        this.userDAO = new UserDAO();
        this.taskDAO = new TaskDAO();
        this.gamificationService = new GamificationService(userDAO, taskDAO);
    }

    /**
     * Main entry point
     * EXCEPTION HANDLING: try-catch-finally
     * CONTROL STATEMENTS: Method calls
     */
    public static void main(String[] args) {
        // JDBC: Initialize database
        DatabaseConnection.initializeDatabase();
        
        TodoApp app = new TodoApp();
        
        try {
            // Start application
            app.run();
        } finally {
            // FINALLY: Always cleanup
            app.cleanup();
        }
    }

    /**
     * Main application loop
     * CONTROL STATEMENTS: while loop, switch-case
     */
    public void run() {
        displayWelcomeBanner();
        
        // User login/registration
        if (!handleUserAuthentication()) {
            System.out.println("Exiting application...");
            return;
        }
        
        // Display risk warning if needed
        gamificationService.displayRiskWarning(currentUser);
        
        boolean running = true;
        
        // LOOPING: Main application loop
        while (running) {
            displayMainMenu();
            
            try {
                // I/O STREAMS: Read user input
                int choice = Integer.parseInt(scanner.nextLine());
                
                // CONTROL STATEMENT: Switch-case for menu selection
                switch (choice) {
                    case 1:
                        addTask();
                        break;
                    case 2:
                        viewTasks();
                        break;
                    case 3:
                        viewTodayTasks();
                        break;
                    case 4:
                        markTaskComplete();
                        break;
                    case 5:
                        editTask();
                        break;
                    case 6:
                        deleteTask();
                        break;
                    case 7:
                        processEndOfDay();
                        break;
                    case 8:
                        viewStatistics();
                        break;
                    case 9:
                        System.out.println("\n👋 Goodbye! Keep up the great work!");
                        running = false;
                        break;
                    default:
                        System.out.println("❌ Invalid choice! Please try again.");
                }
                
            } catch (NumberFormatException e) {
                // EXCEPTION HANDLING: Handle invalid number input
                System.out.println("❌ Invalid input! Please enter a number.");
            } catch (Exception e) {
                // EXCEPTION HANDLING: Catch-all for unexpected errors
                System.out.println("❌ An error occurred: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    /**
     * Display welcome banner
     * STRING HANDLING: String operations
     */
    private void displayWelcomeBanner() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("🎮 HABIT TRACKER - Gamified Task Management System");
        System.out.println("=".repeat(60));
        System.out.println("Build streaks. Level up. Achieve your goals!");
        System.out.println("=".repeat(60) + "\n");
    }

    /**
     * Handle user login/registration
     * CONTROL STATEMENTS: if-else, while loop
     * EXCEPTION HANDLING: Input validation
     */
    private boolean handleUserAuthentication() {
        System.out.println("🔐 LOGIN / REGISTRATION");
        System.out.println("1. Login with username and password");
        System.out.println("2. Create new account");
        System.out.println("3. Exit");
        System.out.print("Enter choice: ");
        
        try {
            int choice = Integer.parseInt(scanner.nextLine());
            
            // CONTROL STATEMENT: Switch for login options
            switch (choice) {
                case 1:
                    return handleLogin();
                case 2:
                    return handleRegistration();
                case 3:
                    return false;
                default:
                    System.out.println("Invalid choice!");
                    return handleUserAuthentication();
            }
            
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid input!");
            return handleUserAuthentication();
        }
    }

    /**
     * Handle user login
     * CONTROL STATEMENTS: if-else
     */
    private boolean handleLogin() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();
        
        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();
        
        // STRING HANDLING: String validation
        if (username.isEmpty() || password.isEmpty()) {
            System.out.println("❌ Username and password cannot be empty!");
            return handleUserAuthentication();
        }
        
        currentUser = userDAO.authenticateUser(username, password);
        
        // CONTROL STATEMENT: Check if user exists
        if (currentUser == null) {
            System.out.println("❌ Invalid username or password! Please try again.");
            return handleUserAuthentication();
        }
        
        System.out.println("✓ Welcome back, " + username + "!");
        userDAO.displayUserStats(currentUser);
        return true;
    }

    /**
     * Handle user registration
     * CONTROL STATEMENTS: if-else
     * STRING HANDLING: String validation
     */
    private boolean handleRegistration() {
        System.out.print("Enter new username: ");
        String username = scanner.nextLine().trim();
        
        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();
        
        System.out.print("Confirm password: ");
        String confirmPassword = scanner.nextLine().trim();
        
        // STRING HANDLING: Validation
        if (username.isEmpty() || password.isEmpty()) {
            System.out.println("❌ Username and password cannot be empty!");
            return handleUserAuthentication();
        }
        
        // CONTROL STATEMENT: Password validation
        if (!password.equals(confirmPassword)) {
            System.out.println("❌ Passwords do not match!");
            return handleUserAuthentication();
        }
        
        if (password.length() < 4) {
            System.out.println("❌ Password must be at least 4 characters long!");
            return handleUserAuthentication();
        }
        
        // Check if username already exists
        User existing = userDAO.findUserByUsername(username);
        
        // CONTROL STATEMENT
        if (existing != null) {
            System.out.println("❌ Username already exists! Please choose another.");
            return handleUserAuthentication();
        }
        
        // Create new user
        currentUser = new User(username, password);
        
        if (userDAO.createUser(currentUser)) {
            System.out.println("✓ Account created successfully!");
            System.out.println("✓ You start with " + User.getMaxLives() + " lives!");
            System.out.println("✓ Complete high priority tasks daily to build streaks!");
            return true;
        }
        
        System.out.println("❌ Failed to create account!");
        return handleUserAuthentication();
    }

    /**
     * Display main menu
     * STRING HANDLING: Multi-line strings
     */
    private void displayMainMenu() {
        System.out.println("\n" + "═".repeat(60));
        System.out.println("📋 MAIN MENU");
        System.out.println("═".repeat(60));
        System.out.println("1. ➕ Add New Task");
        System.out.println("2. 📝 View All Tasks");
        System.out.println("3. 📅 View Today's Tasks");
        System.out.println("4. ✅ Mark Task as Complete");
        System.out.println("5. ✏️  Edit Task");
        System.out.println("6. 🗑️  Delete Task");
        System.out.println("7. 🎮 Process End of Day");
        System.out.println("8. 📊 View Statistics & Progress");
        System.out.println("9. 🚪 Exit");
        System.out.println("═".repeat(60));
        System.out.print("Enter your choice: ");
    }

    /**
     * Add new task
     * EXCEPTION HANDLING: try-catch
     * STRING HANDLING: String operations
     * CONTROL STATEMENTS: if-else
     */
    private void addTask() {
        System.out.println("\n➕ ADD NEW TASK");
        System.out.println("-".repeat(60));
        
        try {
            // Get task title
            System.out.print("Enter task title: ");
            String title = scanner.nextLine().trim();
            
            // STRING HANDLING: Validation
            if (title.isEmpty()) {
                System.out.println("❌ Task title cannot be empty!");
                return;
            }
            
            // Get description
            System.out.print("Enter description (optional, press Enter to skip): ");
            String description = scanner.nextLine().trim();
            
            // Get priority
            String priority = getPriorityInput();
            
            // Get due date
            LocalDate dueDate = getDueDateInput();
            
            // Create task object
            Task task = new Task(title, description, priority, dueDate);
            
            // Save to database
            if (taskDAO.addTask(task, currentUser.getUserId())) {
                System.out.println("✓ Task added successfully!");
            }
            
        } catch (Exception e) {
            // EXCEPTION HANDLING
            System.out.println("❌ Error adding task: " + e.getMessage());
        }
    }

    /**
     * Get priority input with validation
     * CONTROL STATEMENTS: while loop, switch-case
     * EXCEPTION HANDLING: try-catch
     */
    private String getPriorityInput() {
        // LOOPING: Repeat until valid input
        while (true) {
            System.out.println("\nSelect Priority:");
            System.out.println("1. HIGH");
            System.out.println("2. MEDIUM");
            System.out.println("3. LOW");
            System.out.print("Enter choice (1-3): ");
            
            try {
                int choice = Integer.parseInt(scanner.nextLine());
                
                // CONTROL STATEMENT: Switch-case
                switch (choice) {
                    case 1: return "HIGH";
                    case 2: return "MEDIUM";
                    case 3: return "LOW";
                    default:
                        System.out.println("❌ Invalid choice! Please enter 1, 2, or 3.");
                }
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid input! Please enter a number.");
            }
        }
    }

    /**
     * Get due date input with validation
     * EXCEPTION HANDLING: DateTimeParseException
     * STRING HANDLING: Date formatting
     */
    private LocalDate getDueDateInput() {
        System.out.print("Enter due date (yyyy-MM-dd) or press Enter for no due date: ");
        String dateStr = scanner.nextLine().trim();
        
        // CONTROL STATEMENT: Check if empty
        if (dateStr.isEmpty()) {
            return null;
        }
        
        try {
            // TYPE CONVERSION: String to LocalDate
            LocalDate dueDate = LocalDate.parse(dateStr, DATE_FORMATTER);
            
            // CONTROL STATEMENT: Validate date is not in past
            if (dueDate.isBefore(LocalDate.now())) {
                System.out.println("⚠️  Warning: Due date is in the past!");
            }
            
            return dueDate;
            
        } catch (DateTimeParseException e) {
            // EXCEPTION HANDLING: Invalid date format
            System.out.println("❌ Invalid date format! Using no due date.");
            return null;
        }
    }

    /**
     * View all tasks
     * COLLECTIONS: List iteration
     * LOOPING: for-each loop
     */
    private void viewTasks() {
        System.out.println("\n📝 ALL TASKS");
        System.out.println("=".repeat(60));
        
        // COLLECTIONS: Get list of tasks
        List<Task> tasks = taskDAO.getAllTasks(currentUser.getUserId());
        
        // CONTROL STATEMENT: Check if tasks exist
        if (tasks.isEmpty()) {
            System.out.println("No tasks found. Add some tasks to get started!");
            return;
        }
        
        // LOOPING: For-each loop (enhanced for loop)
        int index = 1;
        for (Task task : tasks) {
            displayTaskDetails(task, index++);
        }
        
        System.out.println("=".repeat(60));
    }

    /**
     * View today's tasks
     * COLLECTIONS: List
     */
    private void viewTodayTasks() {
        LocalDate today = LocalDate.now();
        System.out.println("\n📅 TODAY'S TASKS (" + today + ")");
        System.out.println("=".repeat(60));
        
        List<Task> tasks = taskDAO.getTasksByDate(currentUser.getUserId(), today);
        
        if (tasks.isEmpty()) {
            System.out.println("No tasks for today!");
            return;
        }
        
        int index = 1;
        // LOOPING: For-each loop
        for (Task task : tasks) {
            displayTaskDetails(task, index++);
        }
        
        System.out.println("=".repeat(60));
    }

    /**
     * Display task details
     * STRING HANDLING: Formatting, concatenation
     * CONTROL STATEMENTS: if-else
     */
    private void displayTaskDetails(Task task, int index) {
        String status = task.isCompleted() ? "✅" : "❌";
        String priority = getPriorityEmoji(task.getPriority());
        
        System.out.println("\n" + index + ". " + status + " " + task.getTitle());
        System.out.println("   📋 Task ID: " + task.getTaskId());
        System.out.println("   Priority: " + priority + " " + task.getPriority());
        
        // CONTROL STATEMENT: Check if description exists
        if (task.getDescription() != null && !task.getDescription().isEmpty()) {
            System.out.println("   Description: " + task.getDescription());
        }
        
        if (task.getDueDate() != null) {
            System.out.println("   Due Date: " + task.getDueDate());
        }
        
        if (task.isCompleted() && task.getCompletedDate() != null) {
            System.out.println("   Completed: " + task.getCompletedDate());
        }
    }

    /**
     * Get priority emoji
     * CONTROL STATEMENT: Switch expression
     * STRING HANDLING: String return
     */
    private String getPriorityEmoji(String priority) {
        // CONTROL STATEMENT: Switch
        switch (priority) {
            case "HIGH":
                return "🔴";
            case "MEDIUM":
                return "🟡";
            case "LOW":
                return "🟢";
            default:
                return "⚪";
        }
    }

    /**
     * Mark task as complete - UPDATED TO SHOW ONLY INCOMPLETE TASKS
     * EXCEPTION HANDLING: try-catch
     * CONTROL STATEMENTS: if-else
     */
    private void markTaskComplete() {
        System.out.println("\n✅ MARK TASK AS COMPLETE");
        System.out.println("-".repeat(60));
        
        // Get only incomplete tasks
        List<Task> incompleteTasks = taskDAO.getIncompleteTasks(currentUser.getUserId());
        
        // CONTROL STATEMENT: Check if there are incomplete tasks
        if (incompleteTasks.isEmpty()) {
            System.out.println("No incomplete tasks found to mark as complete!");
            System.out.println("All tasks are already completed! 🎉");
            return;
        }
        
        // Display incomplete tasks
        System.out.println("📝 INCOMPLETE TASKS AVAILABLE FOR COMPLETION:");
        System.out.println("=".repeat(60));
        int index = 1;
        for (Task task : incompleteTasks) {
            displayTaskDetails(task, index++);
        }
        System.out.println("=".repeat(60));
        
        try {
            System.out.print("\nEnter Task ID to mark as complete: ");
            int taskId = Integer.parseInt(scanner.nextLine());
            
            // Find the task in incomplete tasks list
            Task taskToComplete = null;
            for (Task task : incompleteTasks) {
                if (task.getTaskId() == taskId) {
                    taskToComplete = task;
                    break;
                }
            }
            
            if (taskToComplete == null) {
                System.out.println("❌ Task not found or task is already completed!");
                System.out.println("You can only mark incomplete tasks as complete.");
                return;
            }
            
            System.out.print("Are you sure you want to mark task: \"" + taskToComplete.getTitle() + "\" as complete? (y/n): ");
            String confirm = scanner.nextLine().trim();
            
            if (confirm.equalsIgnoreCase("y")) {
                LocalDate completionDate = LocalDate.now();
                
                if (taskDAO.markTaskComplete(taskId, completionDate)) {
                    System.out.println("✓ Task marked as complete!");
                    System.out.println("🎉 Great job! You completed: " + taskToComplete.getTitle());
                } else {
                    System.out.println("❌ Failed to mark task as complete!");
                }
            } else {
                System.out.println("Task completion cancelled.");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid task ID! Please enter a valid number.");
        }
    }

    /**
     * Edit task - UPDATED TO SHOW ONLY INCOMPLETE TASKS
     */
    private void editTask() {
        System.out.println("\n✏️  EDIT TASK");
        System.out.println("-".repeat(60));
        
        // Get only incomplete tasks
        List<Task> incompleteTasks = taskDAO.getIncompleteTasks(currentUser.getUserId());
        
        // CONTROL STATEMENT: Check if there are incomplete tasks
        if (incompleteTasks.isEmpty()) {
            System.out.println("No incomplete tasks found to edit!");
            System.out.println("You can only edit tasks that are not completed.");
            return;
        }
        
        // Display incomplete tasks
        System.out.println("📝 INCOMPLETE TASKS AVAILABLE FOR EDITING:");
        System.out.println("=".repeat(60));
        int index = 1;
        for (Task task : incompleteTasks) {
            displayTaskDetails(task, index++);
        }
        System.out.println("=".repeat(60));
        
        try {
            System.out.print("\nEnter Task ID to edit: ");
            int taskId = Integer.parseInt(scanner.nextLine());
            
            // Find the task in incomplete tasks list
            Task taskToEdit = null;
            for (Task task : incompleteTasks) {
                if (task.getTaskId() == taskId) {
                    taskToEdit = task;
                    break;
                }
            }
            
            if (taskToEdit == null) {
                System.out.println("❌ Task not found or task is already completed!");
                System.out.println("You can only edit incomplete tasks.");
                return;
            }
            
            System.out.println("Current task: " + taskToEdit.getTitle());
            System.out.print("Enter new title (or press Enter to keep current): ");
            String newTitle = scanner.nextLine().trim();
            
            if (!newTitle.isEmpty()) {
                taskToEdit.setTitle(newTitle);
            }
            
            System.out.print("Enter new description (or press Enter to keep current): ");
            String newDesc = scanner.nextLine().trim();
            
            if (!newDesc.isEmpty()) {
                taskToEdit.setDescription(newDesc);
            }
            
            System.out.print("Update priority? (y/n): ");
            if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
                taskToEdit.setPriority(getPriorityInput());
            }
            
            System.out.print("Update due date? (y/n): ");
            if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
                taskToEdit.setDueDate(getDueDateInput());
            }
            
            if (taskDAO.updateTask(taskToEdit)) {
                System.out.println("✓ Task updated successfully!");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid task ID! Please enter a valid number.");
        }
    }

    /**
     * Delete task - UPDATED TO SHOW ONLY INCOMPLETE TASKS
     */
    private void deleteTask() {
        System.out.println("\n🗑️  DELETE TASK");
        System.out.println("-".repeat(60));
        
        // Get only incomplete tasks
        List<Task> incompleteTasks = taskDAO.getIncompleteTasks(currentUser.getUserId());
        
        // CONTROL STATEMENT: Check if there are incomplete tasks
        if (incompleteTasks.isEmpty()) {
            System.out.println("No incomplete tasks found to delete!");
            System.out.println("You can only delete tasks that are not completed.");
            return;
        }
        
        // Display incomplete tasks
        System.out.println("📝 INCOMPLETE TASKS AVAILABLE FOR DELETION:");
        System.out.println("=".repeat(60));
        int index = 1;
        for (Task task : incompleteTasks) {
            displayTaskDetails(task, index++);
        }
        System.out.println("=".repeat(60));
        
        try {
            System.out.print("\nEnter Task ID to delete: ");
            int taskId = Integer.parseInt(scanner.nextLine());
            
            // Find the task in incomplete tasks list
            Task taskToDelete = null;
            for (Task task : incompleteTasks) {
                if (task.getTaskId() == taskId) {
                    taskToDelete = task;
                    break;
                }
            }
            
            if (taskToDelete == null) {
                System.out.println("❌ Task not found or task is already completed!");
                System.out.println("You can only delete incomplete tasks.");
                return;
            }
            
            System.out.print("Are you sure you want to delete task: \"" + taskToDelete.getTitle() + "\"? (y/n): ");
            String confirm = scanner.nextLine().trim();
            
            if (confirm.equalsIgnoreCase("y")) {
                if (taskDAO.deleteTask(taskId)) {
                    System.out.println("✓ Task deleted successfully!");
                } else {
                    System.out.println("❌ Failed to delete task!");
                }
            } else {
                System.out.println("Deletion cancelled.");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid task ID! Please enter a valid number.");
        }
    }

    /**
     * Process end of day
     */
    private void processEndOfDay() {
        System.out.println("\n🎮 PROCESS END OF DAY");
        System.out.println("-".repeat(60));
        
        System.out.print("Enter date to process (yyyy-MM-dd) or press Enter for today: ");
        String dateStr = scanner.nextLine().trim();
        
        LocalDate dateToProcess;
        
        if (dateStr.isEmpty()) {
            dateToProcess = LocalDate.now();
        } else {
            try {
                dateToProcess = LocalDate.parse(dateStr, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                System.out.println("❌ Invalid date format! Using today.");
                dateToProcess = LocalDate.now();
            }
        }
        
        gamificationService.processEndOfDay(currentUser, dateToProcess);
        gamificationService.displayProgress(currentUser);
    }

    /**
     * View statistics
     */
    private void viewStatistics() {
        userDAO.displayUserStats(currentUser);
        gamificationService.displayProgress(currentUser);
    }

    /**
     * Cleanup resources
     * FINALLY: Resource cleanup
     */
    private void cleanup() {
        // I/O STREAMS: Close scanner
        if (scanner != null) {
            scanner.close();
        }
        
        // JDBC: Close database connection
        DatabaseConnection.closeConnection();
    }
}