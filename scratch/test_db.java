import java.sql.*;
import java.util.*;

public class TestDB {
    public static void main(String[] args) {
        String URL = "jdbc:mysql://localhost:3306/attendance_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
        String USER = "root";
        String PASSWORD = "@$#&aYon2025!";
        
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT DISTINCT DATE_FORMAT(attendance_date, '%M %Y') as month_year " +
                         "FROM attendance ORDER BY attendance_date DESC";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                System.out.println(rs.getString("month_year"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
