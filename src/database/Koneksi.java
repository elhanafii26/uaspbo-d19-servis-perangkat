package database;

import exception.PenyimpananException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Mengatur koneksi JDBC ke MySQL. Nilai bawaan cocok untuk XAMPP (user root, tanpa password). */
public class Koneksi {
    private final String url;
    private final String user;
    private final String password;

    public Koneksi() {
        this(System.getProperty("db.url", "jdbc:mysql://localhost:3306/servis_perangkat?useSSL=false&allowPublicKeyRetrieval=true"),
             System.getProperty("db.user", "root"),
             System.getProperty("db.password", ""));
    }

    public Koneksi(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public Connection buka() {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new PenyimpananException("Tidak dapat terhubung ke database (" + url + "): " + e.getMessage(), e);
        }
    }
}
