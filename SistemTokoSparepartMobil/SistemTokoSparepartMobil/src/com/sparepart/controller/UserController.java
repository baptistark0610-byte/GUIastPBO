package com.sparepart.controller;

import com.sparepart.config.DatabaseConnection;
import com.sparepart.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller CRUD manajemen akun pengguna (Admin & Petugas).
 */
public class UserController {

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT id_user, username, password, nama_lengkap, role FROM users ORDER BY id_user ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // Perulangan while untuk membaca seluruh baris ResultSet
            while (rs.next()) {
                list.add(new User(
                        rs.getInt("id_user"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("nama_lengkap"),
                        rs.getString("role")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error getAllUsers: " + e.getMessage());
        }
        return list;
    }

    public String tambahUser(User u) {
        if (!u.isValid()) {
            return u.getValidationMessage();
        }
        String sql = "INSERT INTO users (username, password, nama_lengkap, role) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getUsername().trim());
            ps.setString(2, u.getPassword().trim());
            ps.setString(3, u.getNama().trim());
            ps.setString(4, u.getRole());
            ps.executeUpdate();
            return "SUCCESS";
        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate")) {
                return "Username '" + u.getUsername() + "' sudah digunakan!";
            }
            return "Gagal menambah user: " + e.getMessage();
        }
    }

    public String updateUser(User u) {
        if (!u.isValid()) {
            return u.getValidationMessage();
        }
        String sql = "UPDATE users SET username = ?, password = ?, nama_lengkap = ?, role = ? WHERE id_user = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getUsername().trim());
            ps.setString(2, u.getPassword().trim());
            ps.setString(3, u.getNama().trim());
            ps.setString(4, u.getRole());
            ps.setInt(5, u.getId());
            ps.executeUpdate();
            return "SUCCESS";
        } catch (SQLException e) {
            return "Gagal memperbarui user: " + e.getMessage();
        }
    }

    public String hapusUser(int idUser) {
        String sql = "DELETE FROM users WHERE id_user = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            ps.executeUpdate();
            return "SUCCESS";
        } catch (SQLException e) {
            return "Gagal menghapus user (mungkin sudah memiliki riwayat transaksi): " + e.getMessage();
        }
    }
}
