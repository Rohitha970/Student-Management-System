package database;
import java.sql.*;

public class DBConnection {
    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            // REPLACE "your_password" with your actual MySQL password
            return DriverManager.getConnection("jdbc:mysql://localhost:3306/student_db", "root", "25Preethi2006");
        } catch (Exception e) {
            System.out.println("Database Connection Failed: " + e.getMessage());
            return null;
        }
    }
}