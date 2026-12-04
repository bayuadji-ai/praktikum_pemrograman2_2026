package Tugas4;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Koneksi {
    private static final String FILE = System.getProperty("db.config", "db.properties");

    private Koneksi() { }

    public static Connection buka() throws SQLException {
        Properties p = new Properties();
        try (InputStream in = new FileInputStream(FILE)) {
            p.load(in);
        } catch (IOException e) {
            throw new SQLException("File konfigurasi " + FILE + " tidak ditemukan.", "08001", e);
        }
        return DriverManager.getConnection(
                p.getProperty("db.url"),
                p.getProperty("db.user"),
                p.getProperty("db.password", ""));
    }
}