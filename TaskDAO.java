package cbpApplication;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Task Data Access Object
 * COLLECTIONS: ArrayList, List interface
 */
public class TaskDAO {
    
    private Connection connection;

    public TaskDAO() {
        this.connection = DatabaseConnection.getConnection();
    }

    /**
     * Add a new task
     * JDBC: INSERT with PreparedStatement
     * EXCEPTION HANDLING: try-catch-finally
     */
    public boolean addTask(Task task, int userId) {
        String sql = "INSERT INTO tasks (user_id, title, description, priority, due_date, " +
                     "is_completed, completed_date) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setInt(1, userId);
            pstmt.setString(2, task.getTitle());
            pstmt.setString(3, task.getDescription());
            pstmt.setString(4, task.getPriority());
            
            if (task.getDueDate() != null) {
                pstmt.setDate(5, Date.valueOf(task.getDueDate()));
            } else {
                pstmt.setNull(5, Types.DATE);
            }
            
            pstmt.setBoolean(6, task.isCompleted());
            
            if (task.getCompletedDate() != null) {
                pstmt.setDate(7, Date.valueOf(task.getCompletedDate()));
            } else {
                pstmt.setNull(7, Types.DATE);
            }
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    task.setTaskId(rs.getInt(1));
                }
                System.out.println("✓ Task added successfully!");
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error adding task!");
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
     * Get all tasks for a user
     * JDBC: SELECT with ResultSet
     * COLLECTIONS: ArrayList to store multiple tasks
     */
    public List<Task> getAllTasks(int userId) {
        List<Task> tasks = new ArrayList<>();
        
        String sql = "SELECT * FROM tasks WHERE user_id = ? ORDER BY due_date, priority";
        
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            pstmt = connection.prepareStatement(sql);
            pstmt.setInt(1, userId);
            
            rs = pstmt.executeQuery();
            
            // LOOPING: Iterate through ResultSet
            while (rs.next()) {
                Task task = new Task(
                    rs.getInt("task_id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getString("priority"),
                    rs.getDate("due_date") != null ? 
                        rs.getDate("due_date").toLocalDate() : null,
                    rs.getBoolean("is_completed"),
                    rs.getDate("completed_date") != null ? 
                        rs.getDate("completed_date").toLocalDate() : null
                );
                tasks.add(task);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error retrieving tasks!");
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return tasks;
    }

    /**
     * Get all incomplete tasks for a user
     * COLLECTIONS: ArrayList usage
     */
    public List<Task> getIncompleteTasks(int userId) {
        List<Task> tasks = new ArrayList<>();
        
        String sql = "SELECT * FROM tasks WHERE user_id = ? AND is_completed = FALSE ORDER BY due_date, priority";
        
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            pstmt = connection.prepareStatement(sql);
            pstmt.setInt(1, userId);
            
            rs = pstmt.executeQuery();
            
            // LOOPING: Iterate through ResultSet
            while (rs.next()) {
                Task task = new Task(
                    rs.getInt("task_id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getString("priority"),
                    rs.getDate("due_date") != null ? 
                        rs.getDate("due_date").toLocalDate() : null,
                    rs.getBoolean("is_completed"),
                    rs.getDate("completed_date") != null ? 
                        rs.getDate("completed_date").toLocalDate() : null
                );
                tasks.add(task);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error retrieving incomplete tasks!");
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return tasks;
    }

    /**
     * Get tasks for a specific date
     * JDBC: SELECT with WHERE clause
     * COLLECTIONS: ArrayList
     */
    public List<Task> getTasksByDate(int userId, LocalDate date) {
        List<Task> tasks = new ArrayList<>();
        
        String sql = "SELECT * FROM tasks WHERE user_id = ? AND due_date = ? " +
                     "ORDER BY priority DESC";
        
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            pstmt = connection.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setDate(2, Date.valueOf(date));
            
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Task task = new Task(
                    rs.getInt("task_id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getString("priority"),
                    rs.getDate("due_date").toLocalDate(),
                    rs.getBoolean("is_completed"),
                    rs.getDate("completed_date") != null ? 
                        rs.getDate("completed_date").toLocalDate() : null
                );
                tasks.add(task);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error retrieving tasks by date!");
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return tasks;
    }

    /**
     * Update a task
     * JDBC: UPDATE statement
     */
    public boolean updateTask(Task task) {
        String sql = "UPDATE tasks SET title = ?, description = ?, priority = ?, " +
                     "due_date = ? WHERE task_id = ?";
        
        PreparedStatement pstmt = null;
        
        try {
            pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, task.getTitle());
            pstmt.setString(2, task.getDescription());
            pstmt.setString(3, task.getPriority());
            
            if (task.getDueDate() != null) {
                pstmt.setDate(4, Date.valueOf(task.getDueDate()));
            } else {
                pstmt.setNull(4, Types.DATE);
            }
            
            pstmt.setInt(5, task.getTaskId());
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("✓ Task updated successfully!");
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error updating task!");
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
     * Mark task as complete
     * JDBC: UPDATE with specific fields
     */
    public boolean markTaskComplete(int taskId, LocalDate completionDate) {
        String sql = "UPDATE tasks SET is_completed = ?, completed_date = ? WHERE task_id = ?";
        
        PreparedStatement pstmt = null;
        
        try {
            pstmt = connection.prepareStatement(sql);
            pstmt.setBoolean(1, true);
            pstmt.setDate(2, Date.valueOf(completionDate));
            pstmt.setInt(3, taskId);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("✓ Task marked as complete!");
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error marking task complete!");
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
     * Delete a task
     * JDBC: DELETE statement
     */
    public boolean deleteTask(int taskId) {
        String sql = "DELETE FROM tasks WHERE task_id = ?";
        
        PreparedStatement pstmt = null;
        
        try {
            pstmt = connection.prepareStatement(sql);
            pstmt.setInt(1, taskId);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("✓ Task deleted successfully!");
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error deleting task!");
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
     * Check if all high priority tasks are complete for a date
     * JDBC: Complex SELECT query
     * CONTROL STATEMENTS: Boolean logic
     */
    public boolean areAllHighPriorityTasksComplete(int userId, LocalDate date) {
        String sql = "SELECT COUNT(*) as total, " +
                     "SUM(CASE WHEN is_completed = 1 THEN 1 ELSE 0 END) as completed " +
                     "FROM tasks WHERE user_id = ? AND due_date = ? AND priority = 'HIGH'";
        
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            pstmt = connection.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setDate(2, Date.valueOf(date));
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                int total = rs.getInt("total");
                int completed = rs.getInt("completed");
                
                // CONTROL STATEMENT: Check if all high priority tasks are done
                return total > 0 && total == completed;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error checking task completion!");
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
}