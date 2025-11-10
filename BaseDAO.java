package cbpApplication;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Abstract Base Class for all DAO classes
 * OOP Concepts: ABSTRACTION, INHERITANCE
 */
public abstract class BaseDAO {
    protected Connection connection;
    
    // CONSTRUCTOR
    public BaseDAO() {
        this.connection = DatabaseConnection.getConnection();
    }
    
    // ABSTRACT METHOD: Must be implemented by subclasses
    public abstract void initializeTable() throws SQLException;
    
    // CONCRETE METHOD: Shared by all DAO classes
    protected void closeResources(AutoCloseable... resources) {
        for (AutoCloseable resource : resources) {
            if (resource != null) {
                try {
                    resource.close();
                } catch (Exception e) {
                    System.err.println("Error closing resource: " + e.getMessage());
                }
            }
        }
    }
    
    // CONCRETE METHOD: Common validation
    protected boolean isValidId(int id) {
        return id > 0;
    }
}