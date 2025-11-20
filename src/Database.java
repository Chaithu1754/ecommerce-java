import java.sql.*;

public class Database {
    private static final String URL = "jdbc:mysql://localhost:3306/ecommerce_demo?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";          // change if different
    private static final String PASS = "1234";          // <<--- put your MySQL password here

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL driver not found. Put the connector jar in libs/ and add to classpath.");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
