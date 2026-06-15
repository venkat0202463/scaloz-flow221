import java.sql.*;

public class AddUAT {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/flow_db";
        String user = "postgres";
        String password = "root";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {

            String sql = "INSERT INTO board_columns (project_id, column_name, order_index, tenant_id) " +
                         "SELECT p.id, 'UAT', " +
                         "  COALESCE((SELECT MAX(order_index) + 1 FROM board_columns bc WHERE bc.project_id = p.id), 4), " +
                         "  NULL " +
                         "FROM projects p " +
                         "WHERE NOT EXISTS (SELECT 1 FROM board_columns bc2 WHERE bc2.project_id = p.id AND UPPER(bc2.column_name) = 'UAT')";

            int updated = stmt.executeUpdate(sql);
            System.out.println("Rows updated: " + updated);

            ResultSet rs = stmt.executeQuery("SELECT project_id, column_name, order_index FROM board_columns WHERE column_name = 'UAT'");
            while (rs.next()) {
                System.out.println("Project " + rs.getInt("project_id") + " has UAT at index " + rs.getInt("order_index"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
