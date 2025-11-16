package util;
import java.sql.*;

public class DatabaseConnector {    
    private static final String DB_URL = "jdbc:mysql://localhost:3306/elearning";
    private static final String USER = "root";
    private static final String PASS = "Nishwith@90143";
    public static Connection getConnection() throws Exception {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC Driver not found. Add it to your classpath.");
            e.printStackTrace();
            throw new SQLException("JDBC Driver not found", e);
        }
        
        return DriverManager.getConnection(DB_URL, USER, PASS);
    }
}
