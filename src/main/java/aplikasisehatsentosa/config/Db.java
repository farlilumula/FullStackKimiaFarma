package aplikasisehatsentosa.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Db {
    // Atur via ENV atau ganti nilai default di bawah
    private static final String URL  = System.getenv().getOrDefault("PG_URL",  "jdbc:postgresql://localhost:5432/apotek_sehat_sentosa");
    private static final String USER = System.getenv().getOrDefault("PG_USER", "postgres");
    private static final String PASS = System.getenv().getOrDefault("PG_PASS", "root");

    public static Connection getConnection() throws SQLException {
        // Driver org.postgresql.Driver akan auto-load sejak JDBC 4 jika ada di classpath
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
