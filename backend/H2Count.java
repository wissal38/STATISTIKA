import java.sql.*;
public class H2Count {
    public static void main(String[] args) throws Exception {
        String url = "jdbc:h2:file:./data/statistika";
        String user = "sa";
        String pass = "";
        try (Connection c = DriverManager.getConnection(url, user, pass);
             Statement s = c.createStatement()) {
            String[] queries = {
                "SELECT COUNT(*) AS c FROM types_marchandise",
                "SELECT COUNT(*) AS c FROM codes_nsh",
                "SELECT COUNT(*) AS c FROM ports",
                "SELECT COUNT(*) AS c FROM utilisateurs"
            };
            for (String q : queries) {
                try (ResultSet rs = s.executeQuery(q)) {
                    while (rs.next()) {
                        System.out.println(q + " => " + rs.getInt("c"));
                    }
                }
            }
        }
    }
}
