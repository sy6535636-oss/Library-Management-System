package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

	private static final String URL = "jdbc:mysql://127.0.0.1:3306/library_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "suraj@1245";   

    private static Connection connection = null;

    
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                System.out.println("[DB] Connected successfully.");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("[DB] Driver not found! Add mysql-connector.jar to build path.");
        } catch (SQLException e) {
            System.err.println("[DB] Connection failed: " + e.getMessage());
        }
        return connection;
    }

    
    public static void closeConnection() {
        if (connection != null) {
            try { connection.close(); connection = null; }
            catch (SQLException e) { System.err.println("[DB] Close error: " + e.getMessage()); }
        }
    }
}
