import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

String url = "jdbc:h2:file:./data/statistika";
String user = "sa";
String pass = "";
try (Connection conn = DriverManager.getConnection(url, user, pass);
     Statement stmt = conn.createStatement()) {
    String[] queries = new String[] {
        "SELECT COUNT(*) AS c FROM types_marchandise",
        "SELECT COUNT(*) AS c FROM codes_nsh",
        "SELECT COUNT(*) AS c FROM ports",
        "SELECT COUNT(*) AS c FROM utilisateurs"
    };
    for (String q : queries) {
        try (ResultSet rs = stmt.executeQuery(q)) {
            if (rs.next()) {
                System.out.println(q + " => " + rs.getInt("c"));
            }
        }
    }
}
