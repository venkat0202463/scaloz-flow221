import java.sql.*;

public class CheckCols {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/flow_db";
        String user = "postgres";
        String password = "root";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {

            ResultSet rs = stmt.executeQuery("SELECT id, column_name, order_index FROM board_columns WHERE project_id = 1 ORDER BY order_index ASC");
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id") + " - " + rs.getString("column_name") + " (order=" + rs.getInt("order_index") + ")");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
