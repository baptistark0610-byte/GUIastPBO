package com.sparepart.controller;

import com.sparepart.config.DatabaseConnection;
import com.sparepart.model.DetailTransaksi;
import com.sparepart.model.TransaksiService;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Controller utama untuk logika Transaksi Penjualan Sparepart & Jasa Service,
 * perhitungan Promo Otomatis, pengurangan stok otomatis, dan riwayat transaksi.
 */
public class TransaksiController {

    public static final double BATAS_MAKSIMAL_FREE_ITEM = 50000.0;
    public static final int MINIMAL_ITEM_PROMO = 5;
    public static final int RENTANG_HARI_BERTURUT = 3;

    /**
     * Objek hasil evaluasi promo otomatis.
     */
    public static class PromoResult {
        private final boolean eligible;
        private final boolean applied;
        private final int totalItem3Hari;
        private final double diskonPromo;
        private final String keterangan;

        public PromoResult(boolean eligible, boolean applied, int totalItem3Hari, double diskonPromo, String keterangan) {
            this.eligible = eligible;
            this.applied = applied;
            this.totalItem3Hari = totalItem3Hari;
            this.diskonPromo = diskonPromo;
            this.keterangan = keterangan;
        }

        public boolean isEligible() {
            return eligible;
        }

        public boolean isApplied() {
            return applied;
        }

        public int getTotalItem3Hari() {
            return totalItem3Hari;
        }

        public double getDiskonPromo() {
            return diskonPromo;
        }

        public String getKeterangan() {
            return keterangan;
        }
    }

    /**
     * Membuat nomor nota unik berdasarkan tanggal transaksi.
     */
    public String generateNoNota(LocalDate tanggal) {
        String datePart = tanggal.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "NOTA-" + datePart + "-";
        int nextSeq = 1;

        String sql = "SELECT COUNT(*) AS total FROM transaksi_service WHERE no_nota LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    nextSeq = rs.getInt("total") + 1;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error generateNoNota: " + e.getMessage());
        }
        return String.format("%s%04d", prefix, nextSeq);
    }

    /**
     * Menghitung jumlah item (sparepart & jasa) yang sudah dibeli/diservice pelanggan
     * dalam rentang 3 hari berturut-turut [tanggalTransaksi - 2 hari, tanggalTransaksi].
     */
    public int getJumlahItemHistori3Hari(int idPelanggan, LocalDate tanggalTransaksi) {
        LocalDate startDate = tanggalTransaksi.minusDays(RENTANG_HARI_BERTURUT - 1);
        int totalQty = 0;

        String sql = "SELECT COALESCE(SUM(dt.qty), 0) AS total_item "
                   + "FROM detail_transaksi dt "
                   + "INNER JOIN transaksi_service ts ON dt.id_transaksi = ts.id_transaksi "
                   + "INNER JOIN kendaraan k ON ts.id_kendaraan = k.id_kendaraan "
                   + "WHERE k.id_pelanggan = ? AND ts.tanggal_transaksi BETWEEN ? AND ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPelanggan);
            ps.setDate(2, Date.valueOf(startDate));
            ps.setDate(3, Date.valueOf(tanggalTransaksi));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    totalQty = rs.getInt("total_item");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getJumlahItemHistori3Hari: " + e.getMessage());
        }
        return totalQty;
    }

    /**
     * Mengecek apakah pelanggan sudah mengklaim promo pada rentang 3 hari terakhir.
     */
    public boolean sudahKlaimPromo3Hari(int idPelanggan, LocalDate tanggalTransaksi) {
        LocalDate startDate = tanggalTransaksi.minusDays(RENTANG_HARI_BERTURUT - 1);
        String sql = "SELECT COUNT(*) AS jml "
                   + "FROM transaksi_service ts "
                   + "INNER JOIN kendaraan k ON ts.id_kendaraan = k.id_kendaraan "
                   + "WHERE k.id_pelanggan = ? AND ts.diskon_promo > 0 "
                   + "AND ts.tanggal_transaksi BETWEEN ? AND ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPelanggan);
            ps.setDate(2, Date.valueOf(startDate));
            ps.setDate(3, Date.valueOf(tanggalTransaksi));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("jml") > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error sudahKlaimPromo3Hari: " + e.getMessage());
        }
        return false;
    }

    /**
     * ATURAN BISNIS / PROMO OTOMATIS:
     * Free 1 item dengan maksimal nilai Rp 50.000 jika pelanggan melakukan service atau
     * pembelian sebanyak >= 5 item dalam 3 hari berturut-turut.
     */
    public PromoResult evaluasiPromo(int idPelanggan, LocalDate tanggalTransaksi, List<DetailTransaksi> keranjang) {
        // Reset status promo di semua item keranjang terlebih dahulu
        for (DetailTransaksi d : keranjang) {
            d.setFreePromo(false);
        }

        int qtyKeranjang = 0;
        for (DetailTransaksi d : keranjang) {
            qtyKeranjang += d.getQty();
        }

        int qtyHistori = (idPelanggan > 0) ? getJumlahItemHistori3Hari(idPelanggan, tanggalTransaksi) : 0;
        int totalItem3Hari = qtyHistori + qtyKeranjang;

        if (idPelanggan <= 0) {
            return new PromoResult(false, false, qtyKeranjang, 0,
                    "Pilih kendaraan/pelanggan untuk mengecek kelayakan promo 3 hari berturut-turut.");
        }

        if (sudahKlaimPromo3Hari(idPelanggan, tanggalTransaksi)) {
            return new PromoResult(false, false, totalItem3Hari, 0,
                    "Promo periode 3 hari ini sudah diklaim sebelumnya (Total item 3 hari: " + totalItem3Hari + ").");
        }

        if (totalItem3Hari >= MINIMAL_ITEM_PROMO) {
            // Cari 1 item di keranjang dengan harga satuan <= Rp 50.000 (pilih yang nilainya paling tinggi agar menguntungkan pelanggan)
            DetailTransaksi kandidatFree = null;
            for (int i = 0; i < keranjang.size(); i++) {
                DetailTransaksi item = keranjang.get(i);
                if (item.getHargaSatuan() <= BATAS_MAKSIMAL_FREE_ITEM) {
                    if (kandidatFree == null || item.getHargaSatuan() > kandidatFree.getHargaSatuan()) {
                        kandidatFree = item;
                    }
                }
            }

            if (kandidatFree != null) {
                kandidatFree.setFreePromo(true);
                double diskon = kandidatFree.getHargaSatuan();
                NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
                String ket = "PROMO AKTIF (" + totalItem3Hari + " item dlm 3 hari): GRATIS 1x "
                        + kandidatFree.getNamaItem() + " (-Rp " + nf.format(diskon) + ")";
                return new PromoResult(true, true, totalItem3Hari, diskon, ket);
            } else {
                String ket = "Syarat >= 5 item dalam 3 hari terpenuhi (" + totalItem3Hari
                        + " item), tambahkan 1 item seharga <= Rp 50.000 untuk klaim GRATIS!";
                return new PromoResult(true, false, totalItem3Hari, 0, ket);
            }
        }

        String ket = "Akumulasi 3 hari berturut-turut: " + totalItem3Hari + "/5 item "
                + "(Histori: " + qtyHistori + ", Keranjang: " + qtyKeranjang + ")";
        return new PromoResult(false, false, totalItem3Hari, 0, ket);
    }

    /**
     * Menyimpan transaksi ke database secara atomik (Header + Detail + Pengurangan Stok Sparepart).
     */
    public String simpanTransaksi(TransaksiService trx) {
        if (trx.getIdKendaraan() <= 0) {
            return "Kendaraan / Pelanggan wajib dipilih!";
        }
        if (trx.getTanggalTransaksi() == null) {
            return "Tanggal transaksi tidak valid!";
        }
        if (trx.getDaftarDetail() == null || trx.getDaftarDetail().isEmpty()) {
            return "Keranjang transaksi masih kosong! Tambahkan minimal 1 sparepart atau jasa service.";
        }

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Mulai SQL Transaction

            // 1. Validasi stok terkini di database untuk setiap item SPAREPART
            String sqlCekStok = "SELECT nama_sparepart, stok FROM sparepart WHERE id_sparepart = ? FOR UPDATE";
            try (PreparedStatement psCek = conn.prepareStatement(sqlCekStok)) {
                for (DetailTransaksi d : trx.getDaftarDetail()) {
                    if ("SPAREPART".equals(d.getJenisItem()) && d.getIdSparepart() != null) {
                        psCek.setInt(1, d.getIdSparepart());
                        try (ResultSet rs = psCek.executeQuery()) {
                            if (rs.next()) {
                                int stokDb = rs.getInt("stok");
                                String namaDb = rs.getString("nama_sparepart");
                                if (stokDb < d.getQty()) {
                                    conn.rollback();
                                    return "Stok sparepart '" + namaDb + "' tidak mencukupi! Sisa stok: " + stokDb;
                                }
                            } else {
                                conn.rollback();
                                return "Data sparepart tidak ditemukan di database!";
                            }
                        }
                    }
                }
            }

            // 2. Insert ke tabel transaksi_service
            String sqlHeader = "INSERT INTO transaksi_service "
                    + "(no_nota, id_kendaraan, id_user, tanggal_transaksi, subtotal, diskon_promo, total_bayar, keterangan_promo) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            int idTransaksiBaru = 0;

            try (PreparedStatement psHeader = conn.prepareStatement(sqlHeader, Statement.RETURN_GENERATED_KEYS)) {
                psHeader.setString(1, trx.getNoNota());
                psHeader.setInt(2, trx.getIdKendaraan());
                psHeader.setInt(3, trx.getIdUser());
                psHeader.setDate(4, Date.valueOf(trx.getTanggalTransaksi()));
                psHeader.setDouble(5, trx.getSubtotal());
                psHeader.setDouble(6, trx.getDiskonPromo());
                psHeader.setDouble(7, trx.getTotalBayar());
                psHeader.setString(8, trx.getKeteranganPromo());
                psHeader.executeUpdate();

                try (ResultSet keys = psHeader.getGeneratedKeys()) {
                    if (keys.next()) {
                        idTransaksiBaru = keys.getInt(1);
                        trx.setIdTransaksi(idTransaksiBaru);
                    }
                }
            }

            // 3. Insert ke detail_transaksi & kurangi stok sparepart secara otomatis
            String sqlDetail = "INSERT INTO detail_transaksi "
                    + "(id_transaksi, jenis_item, id_sparepart, id_jasa, nama_item, qty, harga_satuan, subtotal_item, is_free_promo) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            String sqlKurangiStok = "UPDATE sparepart SET stok = stok - ? WHERE id_sparepart = ?";

            try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
                 PreparedStatement psStok = conn.prepareStatement(sqlKurangiStok)) {

                for (DetailTransaksi d : trx.getDaftarDetail()) {
                    psDetail.setInt(1, idTransaksiBaru);
                    psDetail.setString(2, d.getJenisItem());
                    if (d.getIdSparepart() != null) {
                        psDetail.setInt(3, d.getIdSparepart());
                    } else {
                        psDetail.setNull(3, Types.INTEGER);
                    }
                    if (d.getIdJasa() != null) {
                        psDetail.setInt(4, d.getIdJasa());
                    } else {
                        psDetail.setNull(4, Types.INTEGER);
                    }
                    psDetail.setString(5, d.getNamaItem());
                    psDetail.setInt(6, d.getQty());
                    psDetail.setDouble(7, d.getHargaSatuan());
                    psDetail.setDouble(8, d.getSubtotalItem());
                    psDetail.setBoolean(9, d.isFreePromo());
                    psDetail.executeUpdate();

                    // Kurangi stok jika item adalah SPAREPART
                    if ("SPAREPART".equals(d.getJenisItem()) && d.getIdSparepart() != null) {
                        psStok.setInt(1, d.getQty());
                        psStok.setInt(2, d.getIdSparepart());
                        psStok.executeUpdate();
                    }
                }
            }

            conn.commit();
            return "SUCCESS";

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Rollback error: " + ex.getMessage());
                }
            }
            return "Gagal menyimpan transaksi: " + e.getMessage();
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Close connection error: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Mengambil seluruh riwayat transaksi beserta data relasi Kendaraan, Pelanggan, dan Petugas.
     */
    public List<TransaksiService> getAllTransaksi() {
        List<TransaksiService> list = new ArrayList<>();
        String sql = "SELECT ts.id_transaksi, ts.no_nota, ts.id_kendaraan, k.no_polisi, k.merk_mobil, k.tipe_mobil, "
                   + "p.nama_pelanggan, ts.id_user, u.nama_lengkap AS nama_petugas, ts.tanggal_transaksi, "
                   + "ts.subtotal, ts.diskon_promo, ts.total_bayar, ts.keterangan_promo "
                   + "FROM transaksi_service ts "
                   + "INNER JOIN kendaraan k ON ts.id_kendaraan = k.id_kendaraan "
                   + "INNER JOIN pelanggan p ON k.id_pelanggan = p.id_pelanggan "
                   + "INNER JOIN users u ON ts.id_user = u.id_user "
                   + "ORDER BY ts.tanggal_transaksi DESC, ts.id_transaksi DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                TransaksiService ts = new TransaksiService();
                ts.setIdTransaksi(rs.getInt("id_transaksi"));
                ts.setNoNota(rs.getString("no_nota"));
                ts.setIdKendaraan(rs.getInt("id_kendaraan"));
                ts.setInfoKendaraan(rs.getString("no_polisi") + " - " + rs.getString("merk_mobil") + " " + rs.getString("tipe_mobil"));
                ts.setNamaPelanggan(rs.getString("nama_pelanggan"));
                ts.setIdUser(rs.getInt("id_user"));
                ts.setNamaPetugas(rs.getString("nama_petugas"));
                ts.setTanggalTransaksi(rs.getDate("tanggal_transaksi").toLocalDate());
                ts.setSubtotal(rs.getDouble("subtotal"));
                ts.setDiskonPromo(rs.getDouble("diskon_promo"));
                ts.setTotalBayar(rs.getDouble("total_bayar"));
                ts.setKeteranganPromo(rs.getString("keterangan_promo"));
                list.add(ts);
            }
        } catch (SQLException e) {
            System.err.println("Error getAllTransaksi: " + e.getMessage());
        }
        return list;
    }

    /**
     * Mengambil rincian item untuk satu nomor transaksi.
     */
    public List<DetailTransaksi> getDetailByTransaksi(int idTransaksi) {
        List<DetailTransaksi> list = new ArrayList<>();
        String sql = "SELECT id_detail, id_transaksi, jenis_item, id_sparepart, id_jasa, nama_item, qty, harga_satuan, subtotal_item, is_free_promo "
                   + "FROM detail_transaksi WHERE id_transaksi = ? ORDER BY id_detail ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTransaksi);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetailTransaksi d = new DetailTransaksi();
                    d.setIdDetail(rs.getInt("id_detail"));
                    d.setIdTransaksi(rs.getInt("id_transaksi"));
                    d.setJenisItem(rs.getString("jenis_item"));
                    int idSp = rs.getInt("id_sparepart");
                    d.setIdSparepart(rs.wasNull() ? null : idSp);
                    int idJs = rs.getInt("id_jasa");
                    d.setIdJasa(rs.wasNull() ? null : idJs);
                    d.setNamaItem(rs.getString("nama_item"));
                    d.setQty(rs.getInt("qty"));
                    d.setHargaSatuan(rs.getDouble("harga_satuan"));
                    d.setSubtotalItem(rs.getDouble("subtotal_item"));
                    d.setFreePromo(rs.getBoolean("is_free_promo"));
                    list.add(d);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getDetailByTransaksi: " + e.getMessage());
        }
        return list;
    }
}
