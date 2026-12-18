package Tugas6.dao;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Pengelola koneksi: satu-satunya kelas yang tahu cara membuka koneksi ke MySQL. */
public final class Koneksi {
    private final String file;

    public Koneksi() {
        this(System.getProperty("db.config", "db.properties"));
    }

    public Koneksi(String file) {
        this.file = file;
    }

    public Connection buka() throws SQLException {
        Properties p = new Properties();
        try (InputStream in = new FileInputStream(file)) {
            p.load(in);
        } catch (IOException e) {
            throw new SQLException("File konfigurasi " + file + " tidak ditemukan.", "08001", e);
        }
        return DriverManager.getConnection(
                p.getProperty("db.url"),
                p.getProperty("db.user"),
                p.getProperty("db.password", ""));
    }
}