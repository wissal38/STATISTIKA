package com.ommp.statistika.tools;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class H2EscalesQuery {
    public static void main(String[] args) throws Exception {
        String url = "jdbc:h2:file:./data/statistika;DB_CLOSE_DELAY=-1;FILE_LOCK=NO";
        try (Connection conn = DriverManager.getConnection(url, "sa", "")) {
            try (Statement stmt = conn.createStatement()) {
                try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS total, MIN(dd_arr_rade) AS min_date, MAX(dd_arr_rade) AS max_date FROM escales")) {
                    if (rs.next()) {
                        System.out.println("TOTAL=" + rs.getLong("total") + ", MIN=" + rs.getString("min_date") + ", MAX=" + rs.getString("max_date"));
                    }
                }
                try (ResultSet rs = stmt.executeQuery("SELECT COLUMN_NAME, DATA_TYPE FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME='ESCALES' ORDER BY ORDINAL_POSITION")) {
                    System.out.println("--- ESCALES TABLE COLUMNS ---");
                    while (rs.next()) {
                        System.out.println(rs.getString("COLUMN_NAME") + " | " + rs.getString("DATA_TYPE"));
                    }
                }
                try (ResultSet rs = stmt.executeQuery("SELECT * FROM escales ORDER BY id DESC LIMIT 10")) {
                    System.out.println("--- LATEST 10 ESCALLES FULL ROW ---");
                    java.sql.ResultSetMetaData meta = rs.getMetaData();
                    int colCount = meta.getColumnCount();
                    while (rs.next()) {
                        StringBuilder row = new StringBuilder();
                        for (int i = 1; i <= colCount; i++) {
                            row.append(meta.getColumnName(i)).append("=").append(rs.getString(i));
                            if (i < colCount) {
                                row.append(" | ");
                            }
                        }
                        System.out.println(row);
                    }
                }
            }
        }
    }
}
