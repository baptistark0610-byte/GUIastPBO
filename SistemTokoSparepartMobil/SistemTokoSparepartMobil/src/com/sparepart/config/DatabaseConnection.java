package com.sparepart.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Konfigurasi koneksi JDBC ke database MySQL (XAMPP).
 */
public class DatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/db_toko_sparepart?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Default password XAMPP kosong

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL JDBC (mysql-connector-j) tidak ditemukan di classpath!", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Gagal terhubung ke MySQL: " + e.getMessage());
            return false;
        }
    }
}
