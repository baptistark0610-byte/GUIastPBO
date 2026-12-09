package com.sparepart.controller;

import com.sparepart.config.DatabaseConnection;
import com.sparepart.model.Kendaraan;
import com.sparepart.model.Pelanggan;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller untuk mengelola registrasi Pelanggan (sekali daftar) dan Kendaraan.
 */
public class PelangganController {

    public List<Pelanggan> getAllPelanggan() {
        List<Pelanggan> list = new ArrayList<>();
        String sql = "SELECT id_pelanggan, nama_pelanggan, no_hp, alamat, tanggal_lahir FROM pelanggan ORDER BY nama_pelanggan ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Date sqlDate = rs.getDate("tanggal_lahir");
                LocalDate tglLahir = (sqlDate != null) ? sqlDate.toLocalDate() : null;
                list.add(new Pelanggan(
                        rs.getInt("id_pelanggan"),
                        rs.getString("nama_pelanggan"),
                        rs.getString("no_hp"),
                        rs.getString("alamat"),
                        tglLahir
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error getAllPelanggan: " + e.getMessage());
        }
        return list;
    }

    public String tambahPelanggan(Pelanggan p) {
        if (!p.isValid()) {
            return p.getValidationMessage();
        }

        String sql = "INSERT INTO pelanggan (nama_pelanggan, no_hp, alamat, tanggal_lahir) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getNama().trim());
            ps.setString(2, p.getNoHp().trim());
            ps.setString(3, p.getAlamat().trim());
            if (p.getTanggalLahir() != null) {
                ps.setDate(4, Date.valueOf(p.getTanggalLahir()));
            } else {
                ps.setNull(4, Types.DATE);
            }

            ps.executeUpdate();
            return "SUCCESS";
        } catch (SQLException e) {
            return "Gagal mendaftarkan pelanggan: " + e.getMessage();
        }
    }

    public String updatePelanggan(Pelanggan p) {
        if (!p.isValid()) {
            return p.getValidationMessage();
        }

        String sql = "UPDATE pelanggan SET nama_pelanggan = ?, no_hp = ?, alamat = ?, tanggal_lahir = ? WHERE id_pelanggan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getNama().trim());
            ps.setString(2, p.getNoHp().trim());
            ps.setString(3, p.getAlamat().trim());
            if (p.getTanggalLahir() != null) {
                ps.setDate(4, Date.valueOf(p.getTanggalLahir()));
            } else {
                ps.setNull(4, Types.DATE);
            }
            ps.setInt(5, p.getId());

            ps.executeUpdate();
            return "SUCCESS";
        } catch (SQLException e) {
            return "Gagal memperbarui data pelanggan: " + e.getMessage();
        }
    }

    public String hapusPelanggan(int idPelanggan) {
        String sql = "DELETE FROM pelanggan WHERE id_pelanggan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPelanggan);
            ps.executeUpdate();
            return "SUCCESS";
        } catch (SQLException e) {
            return "Gagal menghapus pelanggan (masih memiliki data kendaraan/transaksi): " + e.getMessage();
        }
    }

    public List<Kendaraan> getAllKendaraan() {
        List<Kendaraan> list = new ArrayList<>();
        String sql = "SELECT k.id_kendaraan, k.id_pelanggan, p.nama_pelanggan, k.no_polisi, k.merk_mobil, k.tipe_mobil, k.tahun "
                   + "FROM kendaraan k INNER JOIN pelanggan p ON k.id_pelanggan = p.id_pelanggan "
                   + "ORDER BY k.no_polisi ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Kendaraan k = new Kendaraan(
                        rs.getInt("id_kendaraan"),
                        rs.getInt("id_pelanggan"),
                        rs.getString("no_polisi"),
                        rs.getString("merk_mobil"),
                        rs.getString("tipe_mobil"),
                        rs.getInt("tahun")
                );
                k.setNamaPelanggan(rs.getString("nama_pelanggan"));
                list.add(k);
            }
        } catch (SQLException e) {
            System.err.println("Error getAllKendaraan: " + e.getMessage());
        }
        return list;
    }

    public List<Kendaraan> cariKendaraan(String keyword) {
        List<Kendaraan> hasil = new ArrayList<>();
        List<Kendaraan> semua = getAllKendaraan();
        String key = (keyword == null) ? "" : keyword.trim().toLowerCase();

        // Menggunakan perulangan for untuk filtering daftar kendaraan
        for (Kendaraan k : semua) {
            if (key.isEmpty()
                    || k.getNoPolisi().toLowerCase().contains(key)
                    || k.getNamaPelanggan().toLowerCase().contains(key)
                    || k.getMerkMobil().toLowerCase().contains(key)
                    || k.getTipeMobil().toLowerCase().contains(key)) {
                hasil.add(k);
            }
        }
        return hasil;
    }

    public String tambahKendaraan(Kendaraan k) {
        if (!k.isValid()) {
            return k.getValidationMessage();
        }

        String sql = "INSERT INTO kendaraan (id_pelanggan, no_polisi, merk_mobil, tipe_mobil, tahun) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, k.getIdPelanggan());
            ps.setString(2, k.getNoPolisi().trim().toUpperCase());
            ps.setString(3, k.getMerkMobil().trim());
            ps.setString(4, k.getTipeMobil().trim());
            ps.setInt(5, k.getTahun());

            ps.executeUpdate();
            return "SUCCESS";
        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate")) {
                return "Nomor Polisi '" + k.getNoPolisi().toUpperCase() + "' sudah terdaftar!";
            }
            return "Gagal mendaftarkan kendaraan: " + e.getMessage();
        }
    }

    public String hapusKendaraan(int idKendaraan) {
        String sql = "DELETE FROM kendaraan WHERE id_kendaraan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKendaraan);
            ps.executeUpdate();
            return "SUCCESS";
        } catch (SQLException e) {
            return "Gagal menghapus kendaraan (sudah tercatat di transaksi): " + e.getMessage();
        }
    }
}
