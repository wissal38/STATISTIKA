import java.sql.*;

public class query_db {
    public static void main(String[] args) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:h2:./data/statistika", "sa", "");
            
            // Count total rows
            Statement stmt1 = conn.createStatement();
            ResultSet rs1 = stmt1.executeQuery("SELECT COUNT(*) as total FROM escales");
            if (rs1.next()) {
                System.out.println("Total rows in escales: " + rs1.getLong("total"));
            }
            
            // Count rows for TNRAD port
            Statement stmt2 = conn.createStatement();
            ResultSet rs2 = stmt2.executeQuery("SELECT COUNT(*) FROM escales WHERE port_num = 'TNRAD'");
            if (rs2.next()) {
                System.out.println("Rows with port_num = 'TNRAD': " + rs2.getLong(1));
            }
            
            // Check for duplicates by business key
            Statement stmt3 = conn.createStatement();
            ResultSet rs3 = stmt3.executeQuery("SELECT pr_code, pr_an, port_num, dd_arr_rade, COUNT(*) as cnt FROM escales WHERE port_num = 'TNRAD' GROUP BY pr_code, pr_an, port_num, dd_arr_rade HAVING COUNT(*) > 1 LIMIT 10");
            System.out.println("Duplicate rows by business key (pr_code|pr_an|port_num|dd_arr_rade):");
            while (rs3.next()) {
                System.out.println("  " + rs3.getString("pr_code") + "|" + rs3.getString("pr_an") + "|" + rs3.getString("port_num") + "|" + rs3.getString("dd_arr_rade") + " count: " + rs3.getInt("cnt"));
            }
            
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
