import java.sql.*;

public class TestDB {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306";
        String user = "root";   // your MySQL username
        String pass = "Chaithu@1754";   // your MySQL password

        try {
            // Load MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Connect to MySQL
            Connection conn = DriverManager.getConnection(url, user, pass);
            System.out.println("MySQL Connected Successfully!");

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
