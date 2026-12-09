package com.sparepart.controller;

import com.sparepart.config.DatabaseConnection;
import com.sparepart.model.Sparepart;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller CRUD Master Data Sparepart.
 */
public class SparepartController {

    public List<Sparepart> getAllSparepart() {
        List<Sparepart> list = new ArrayList<>();
        String sql = "SELECT id_sparepart, kode_part, nama_sparepart, merk, harga, stok FROM sparepart ORDER BY kode_part ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Sparepart(
                        rs.getInt("id_sparepart"),
                        rs.getString("kode_part"),
                        rs.getString("nama_sparepart"),
                        rs.getString("merk"),
                        rs.getDouble("harga"),
                        rs.getInt("stok")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error getAllSparepart: " + e.getMessage());
        }
        return list;
    }

    // Method Overloading 1: cari berdasarkan keyword
    public List<Sparepart> cariSparepart(String keyword) {
        List<Sparepart> hasil = new ArrayList<>();
        String key = (keyword == null) ? "" : keyword.trim().toLowerCase();
        for (Sparepart s : getAllSparepart()) {
            if (key.isEmpty()
                    || s.getKode().toLowerCase().contains(key)
                    || s.getNama().toLowerCase().contains(key)
                    || s.getMerk().toLowerCase().contains(key)) {
                hasil.add(s);
            }
        }
        return hasil;
    }

    // Method Overloading 2: cari berdasarkan ID
    public Sparepart cariSparepart(int idSparepart) {
        String sql = "SELECT id_sparepart, kode_part, nama_sparepart, merk, harga, stok FROM sparepart WHERE id_sparepart = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSparepart);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Sparepart(
                            rs.getInt("id_sparepart"),
                            rs.getString("kode_part"),
                            rs.getString("nama_sparepart"),
                            rs.getString("merk"),
                            rs.getDouble("harga"),
                            rs.getInt("stok")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error cariSparepart(id): " + e.getMessage());
        }
        return null;
    }

    public String tambahSparepart(Sparepart s) {
        if (!s.isValid()) {
            return s.getValidationMessage();
        }
        String sql = "INSERT INTO sparepart (kode_part, nama_sparepart, merk, harga, stok) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getKode().trim().toUpperCase());
            ps.setString(2, s.getNama().trim());
            ps.setString(3, s.getMerk().trim());
            ps.setDouble(4, s.getHarga());
            ps.setInt(5, s.getStok());
            ps.executeUpdate();
            return "SUCCESS";
        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate")) {
                return "Kode sparepart '" + s.getKode().toUpperCase() + "' sudah ada!";
            }
            return "Gagal menambah sparepart: " + e.getMessage();
        }
    }

    public String updateSparepart(Sparepart s) {
        if (!s.isValid()) {
            return s.getValidationMessage();
        }
        String sql = "UPDATE sparepart SET kode_part = ?, nama_sparepart = ?, merk = ?, harga = ?, stok = ? WHERE id_sparepart = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getKode().trim().toUpperCase());
            ps.setString(2, s.getNama().trim());
            ps.setString(3, s.getMerk().trim());
            ps.setDouble(4, s.getHarga());
            ps.setInt(5, s.getStok());
            ps.setInt(6, s.getId());
            ps.executeUpdate();
            return "SUCCESS";
        } catch (SQLException e) {
            return "Gagal mengubah sparepart: " + e.getMessage();
        }
    }

    public String hapusSparepart(int idSparepart) {
        String sql = "DELETE FROM sparepart WHERE id_sparepart = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSparepart);
            ps.executeUpdate();
            return "SUCCESS";
        } catch (SQLException e) {
            return "Gagal menghapus sparepart: " + e.getMessage();
        }
    }
}
