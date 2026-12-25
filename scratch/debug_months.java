import java.sql.*;
import java.util.*;

public class DebugMonths {
    public static void main(String[] args) {
        String URL = "jdbc:mysql://localhost:3306/attendance_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
        String USER = "root";
        String PASSWORD = "@$#&aYon2025!";
        
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT DISTINCT DATE_FORMAT(attendance_date, '%M %Y') as month_year " +
                         "FROM attendance ORDER BY attendance_date DESC";
            System.out.println("Running SQL: " + sql);
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            boolean found = false;
            while (rs.next()) {
                System.out.println("Found month: '" + rs.getString("month_year") + "'");
                found = true;
            }
            if (!found) System.out.println("No months found in attendance table.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
