package app.backend.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Koneksi JDBC murni ke PostgreSQL */
public class Db {
    // Atur via ENV atau ganti nilai default di bawah
    private static final String URL  = "jdbc:postgresql://localhost:5432/apotek_sehat_sentosa";
    private static final String USER = "postgres";
    private static final String PASS = "postgres";

    public static Connection getConnection() throws SQLException {
        // Driver org.postgresql.Driver akan auto-load sejak JDBC 4 jika ada di classpath
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
