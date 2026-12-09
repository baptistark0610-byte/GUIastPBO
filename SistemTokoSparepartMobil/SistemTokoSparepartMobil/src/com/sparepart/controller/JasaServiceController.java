package com.sparepart.controller;

import com.sparepart.config.DatabaseConnection;
import com.sparepart.model.JasaService;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller CRUD Master Data Jasa Service.
 */
public class JasaServiceController {

    public List<JasaService> getAllJasa() {
        List<JasaService> list = new ArrayList<>();
        String sql = "SELECT id_jasa, kode_jasa, nama_jasa, kategori, biaya_jasa FROM jasa_service ORDER BY kode_jasa ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new JasaService(
                        rs.getInt("id_jasa"),
                        rs.getString("kode_jasa"),
                        rs.getString("nama_jasa"),
                        rs.getString("kategori"),
                        rs.getDouble("biaya_jasa")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error getAllJasa: " + e.getMessage());
        }
        return list;
    }

    public List<JasaService> cariJasa(String keyword) {
        List<JasaService> hasil = new ArrayList<>();
        String key = (keyword == null) ? "" : keyword.trim().toLowerCase();
        for (JasaService j : getAllJasa()) {
            if (key.isEmpty()
                    || j.getKode().toLowerCase().contains(key)
                    || j.getNama().toLowerCase().contains(key)
                    || j.getKategori().toLowerCase().contains(key)) {
                hasil.add(j);
            }
        }
        return hasil;
    }

    public String tambahJasa(JasaService j) {
        if (!j.isValid()) {
            return j.getValidationMessage();
        }
        String sql = "INSERT INTO jasa_service (kode_jasa, nama_jasa, kategori, biaya_jasa) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, j.getKode().trim().toUpperCase());
            ps.setString(2, j.getNama().trim());
            ps.setString(3, j.getKategori().trim());
            ps.setDouble(4, j.getHarga());
            ps.executeUpdate();
            return "SUCCESS";
        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate")) {
                return "Kode jasa '" + j.getKode().toUpperCase() + "' sudah ada!";
            }
            return "Gagal menambah jasa service: " + e.getMessage();
        }
    }

    public String updateJasa(JasaService j) {
        if (!j.isValid()) {
            return j.getValidationMessage();
        }
        String sql = "UPDATE jasa_service SET kode_jasa = ?, nama_jasa = ?, kategori = ?, biaya_jasa = ? WHERE id_jasa = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, j.getKode().trim().toUpperCase());
            ps.setString(2, j.getNama().trim());
            ps.setString(3, j.getKategori().trim());
            ps.setDouble(4, j.getHarga());
            ps.setInt(5, j.getId());
            ps.executeUpdate();
            return "SUCCESS";
        } catch (SQLException e) {
            return "Gagal mengubah jasa service: " + e.getMessage();
        }
    }

    public String hapusJasa(int idJasa) {
        String sql = "DELETE FROM jasa_service WHERE id_jasa = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idJasa);
            ps.executeUpdate();
            return "SUCCESS";
        } catch (SQLException e) {
            return "Gagal menghapus jasa service: " + e.getMessage();
        }
    }
}
