package com.sparepart.view;

import com.sparepart.controller.JasaServiceController;
import com.sparepart.controller.PelangganController;
import com.sparepart.controller.SparepartController;
import com.sparepart.controller.TransaksiController;
import com.sparepart.controller.TransaksiController.PromoResult;
import com.sparepart.model.DetailTransaksi;
import com.sparepart.model.ItemTransaksi;
import com.sparepart.model.JasaService;
import com.sparepart.model.Kendaraan;
import com.sparepart.model.Pelanggan;
import com.sparepart.model.Sparepart;
import com.sparepart.model.TransaksiService;
import com.sparepart.model.User;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Dashboard Khusus Role PETUGAS / KASIR:
 * 1. Transaksi Penjualan Sparepart & Jasa Service (Kombinasi item, Auto-Promo 3 hari >=5 item, Stok berkurang otomatis)
 * 2. Registrasi Pelanggan & Kendaraan Baru (Didaftarkan sekali)
 * 3. Riwayat Transaksi & Cetak Ulang Nota
 */
public class PetugasDashboardView extends JFrame {

    private final User currentUser;
    private final PelangganController pelangganController = new PelangganController();
    private final SparepartController sparepartController = new SparepartController();
    private final JasaServiceController jasaController = new JasaServiceController();
    private final TransaksiController transaksiController = new TransaksiController();
    private final NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));

    // Keranjang transaksi aktif menggunakan ArrayList
    private final List<DetailTransaksi> keranjang = new ArrayList<>();

    // Komponen Tab Kasir
    private JTextField txtCariKendaraan, txtTanggalTransaksi, txtQtySparepart, txtQtyJasa;
    private JComboBox<Kendaraan> cmbKendaraan;
    private JComboBox<Sparepart> cmbSparepart;
    private JComboBox<JasaService> cmbJasa;
    private DefaultTableModel modelKeranjang;
    private JTable tblKeranjang;
    private JLabel lblInfoPelanggan, lblStatusPromo, lblSubtotal, lblDiskon, lblTotalBayar;

    // Komponen Tab Registrasi Pelanggan & Kendaraan
    private JTextField txtNamaPelanggan, txtNoHp, txtAlamat, txtTglLahir;
    private JComboBox<Pelanggan> cmbPemilikKendaraan;
    private JTextField txtNoPolisi, txtMerkMobil, txtTipeMobil, txtTahunMobil;
    private DefaultTableModel modelPelanggan, modelKendaraan;
    private JTable tblPelanggan, tblKendaraan;

    // Komponen Tab Riwayat
    private DefaultTableModel modelRiwayatTrx, modelRiwayatDetail;
    private JTable tblRiwayatTrx, tblRiwayatDetail;

    public PetugasDashboardView(User currentUser) {
        this.currentUser = currentUser;
        initComponents();
        refreshMasterDropdowns();
        loadPelangganDanKendaraan();
        loadRiwayatTransaksi();
        hitungRingkasanDanPromo();
    }

    private void initComponents() {
        setTitle("Dashboard PETUGAS / KASIR - Sistem Toko Sparepart & Service Mobil");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 740);
        setLocationRelativeTo(null);

        // Top Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(20, 90, 68));
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel lblHeader = new JLabel("KASIR & LAYANAN SERVICE | Petugas: " + currentUser.getNama() + " [Role: PETUGAS]");
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setFont(new Font("SansSerif", Font.BOLD, 15));

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBackground(new Color(192, 57, 43));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginView().setVisible(true);
        });

        topBar.add(lblHeader, BorderLayout.WEST);
        topBar.add(btnLogout, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.addTab("1. Kasir Transaksi (Sparepart & Jasa)", buildKasirPanel());
        tabs.addTab("2. Registrasi Pelanggan & Kendaraan", buildRegistrasiPanel());
        tabs.addTab("3. Riwayat Transaksi & Nota", buildRiwayatPanel());

        add(topBar, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    // ==================== TAB 1: KASIR TRANSAKSI ====================
    private JPanel buildKasirPanel() {
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        // Panel Atas: Pilih Pelanggan/Kendaraan + Tambah Sparepart & Jasa
        JPanel topContainer = new JPanel(new GridLayout(1, 2, 12, 8));

        // Kiri Atas: Identitas Pelanggan & Tanggal Transaksi
        JPanel panelPelanggan = new JPanel(new GridBagLayout());
        panelPelanggan.setBorder(BorderFactory.createTitledBorder("A. Pilih Kendaraan / Pelanggan Terdaftar"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtCariKendaraan = new JTextField(14);
        JButton btnFilterKendaraan = new JButton("Filter");
        JPanel filterRow = new JPanel(new BorderLayout(5, 0));
        filterRow.add(txtCariKendaraan, BorderLayout.CENTER);
        filterRow.add(btnFilterKendaraan, BorderLayout.EAST);

        cmbKendaraan = new JComboBox<>();
        txtTanggalTransaksi = new JTextField(LocalDate.now().toString(), 12);
        lblInfoPelanggan = new JLabel("Silakan pilih kendaraan pelanggan...");
        lblInfoPelanggan.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblInfoPelanggan.setForeground(new Color(24, 90, 157));

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        panelPelanggan.add(new JLabel("Cari No.Pol / Nama:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        panelPelanggan.add(filterRow, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        panelPelanggan.add(new JLabel("Kendaraan:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        panelPelanggan.add(cmbKendaraan, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        panelPelanggan.add(new JLabel("Tgl Transaksi (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        panelPelanggan.add(txtTanggalTransaksi, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panelPelanggan.add(lblInfoPelanggan, gbc);

        // Kanan Atas: Tambah Item (Sparepart & Jasa Service)
        JPanel panelItem = new JPanel(new GridBagLayout());
        panelItem.setBorder(BorderFactory.createTitledBorder("B. Tambah Item ke Nota (Kombinasi Sparepart & Jasa)"));
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(5, 6, 5, 6);
        gbc2.fill = GridBagConstraints.HORIZONTAL;

        cmbSparepart = new JComboBox<>();
        txtQtySparepart = new JTextField("1", 4);
        JButton btnTambahPart = new JButton("+ Tambah Sparepart");
        btnTambahPart.setBackground(new Color(41, 128, 185));
        btnTambahPart.setForeground(Color.WHITE);

        cmbJasa = new JComboBox<>();
        txtQtyJasa = new JTextField("1", 4);
        JButton btnTambahJasa = new JButton("+ Tambah Jasa");
        btnTambahJasa.setBackground(new Color(39, 174, 96));
        btnTambahJasa.setForeground(Color.WHITE);

        gbc2.gridx = 0; gbc2.gridy = 0; gbc2.weightx = 0.15;
        panelItem.add(new JLabel("Sparepart:"), gbc2);
        gbc2.gridx = 1; gbc2.weightx = 0.55;
        panelItem.add(cmbSparepart, gbc2);
        gbc2.gridx = 2; gbc2.weightx = 0.1;
        panelItem.add(txtQtySparepart, gbc2);
        gbc2.gridx = 3; gbc2.weightx = 0.2;
        panelItem.add(btnTambahPart, gbc2);

        gbc2.gridx = 0; gbc2.gridy = 1; gbc2.weightx = 0.15;
        panelItem.add(new JLabel("Jasa Service:"), gbc2);
        gbc2.gridx = 1; gbc2.weightx = 0.55;
        panelItem.add(cmbJasa, gbc2);
        gbc2.gridx = 2; gbc2.weightx = 0.1;
        panelItem.add(txtQtyJasa, gbc2);
        gbc2.gridx = 3; gbc2.weightx = 0.2;
        panelItem.add(btnTambahJasa, gbc2);

        JButton btnRefreshKatalog = new JButton("Muat Ulang Daftar Sparepart/Jasa");
        gbc2.gridx = 0; gbc2.gridy = 2; gbc2.gridwidth = 4;
        panelItem.add(btnRefreshKatalog, gbc2);

        topContainer.add(panelPelanggan);
        topContainer.add(panelItem);

        // Tengah: Tabel Keranjang Nota
        modelKeranjang = new DefaultTableModel(new String[]{
            "No", "Jenis", "Kode", "Nama Item", "Qty", "Harga Satuan (Rp)", "Subtotal (Rp)", "Keterangan Promo"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblKeranjang = new JTable(modelKeranjang);
        tblKeranjang.setRowHeight(25);

        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.setBorder(BorderFactory.createTitledBorder("C. Daftar Item dalam Nota Transaksi"));
        centerPanel.add(new JScrollPane(tblKeranjang), BorderLayout.CENTER);

        JPanel cartActionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnHapusItem = new JButton("Hapus Item Terpilih");
        JButton btnResetKeranjang = new JButton("Kosongkan Nota");
        JButton btnCekPromo = new JButton("Hitung & Cek Promo Otomatis");
        cartActionPanel.add(btnHapusItem);
        cartActionPanel.add(btnResetKeranjang);
        cartActionPanel.add(btnCekPromo);
        centerPanel.add(cartActionPanel, BorderLayout.SOUTH);

        // Bawah: Ringkasan Total, Promo & Tombol Simpan Transaksi
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 210, 220)),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        bottomPanel.setBackground(new Color(246, 249, 252));

        JPanel promoBox = new JPanel(new GridLayout(2, 1, 4, 4));
        promoBox.setOpaque(false);
        JLabel lblAturanPromo = new JLabel("Aturan Promo: Gratis 1 item (maks. Rp 50.000) jika belanja/service >= 5 item dalam 3 hari berturut-turut.");
        lblAturanPromo.setFont(new Font("SansSerif", Font.ITALIC, 11));
        lblStatusPromo = new JLabel("Status Promo: -");
        lblStatusPromo.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblStatusPromo.setForeground(new Color(180, 83, 9));
        promoBox.add(lblAturanPromo);
        promoBox.add(lblStatusPromo);

        JPanel totalBox = new JPanel(new GridLayout(3, 2, 12, 4));
        totalBox.setOpaque(false);
        lblSubtotal = new JLabel("Rp 0");
        lblDiskon = new JLabel("- Rp 0");
        lblTotalBayar = new JLabel("Rp 0");
        lblTotalBayar.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTotalBayar.setForeground(new Color(20, 90, 68));

        totalBox.add(new JLabel("Subtotal:")); totalBox.add(lblSubtotal);
        totalBox.add(new JLabel("Potongan Promo:")); totalBox.add(lblDiskon);
        totalBox.add(new JLabel("TOTAL BAYAR:")); totalBox.add(lblTotalBayar);

        JButton btnSimpanTransaksi = new JButton("SIMPAN & CETAK NOTA");
        btnSimpanTransaksi.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnSimpanTransaksi.setBackground(new Color(20, 90, 68));
        btnSimpanTransaksi.setForeground(Color.WHITE);
        btnSimpanTransaksi.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel rightPay = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightPay.setOpaque(false);
        rightPay.add(totalBox);
        rightPay.add(btnSimpanTransaksi);

        bottomPanel.add(promoBox, BorderLayout.CENTER);
        bottomPanel.add(rightPay, BorderLayout.EAST);

        // Event Listeners Kasir
        btnFilterKendaraan.addActionListener(e -> {
            String key = txtCariKendaraan.getText();
            cmbKendaraan.removeAllItems();
            for (Kendaraan k : pelangganController.cariKendaraan(key)) {
                cmbKendaraan.addItem(k);
            }
            hitungRingkasanDanPromo();
        });

        cmbKendaraan.addActionListener(e -> hitungRingkasanDanPromo());
        btnRefreshKatalog.addActionListener(e -> refreshMasterDropdowns());

        btnTambahPart.addActionListener(e -> {
            Sparepart sp = (Sparepart) cmbSparepart.getSelectedItem();
            if (sp == null) {
                JOptionPane.showMessageDialog(this, "Data sparepart kosong!");
                return;
            }
            int qty;
            try {
                qty = Integer.parseInt(txtQtySparepart.getText().trim());
                if (qty <= 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Qty sparepart harus angka minimal 1!", "Validasi Qty", JOptionPane.WARNING_MESSAGE);
                return;
            }
            tambahKeKeranjang(sp, qty);
            txtQtySparepart.setText("1");
        });

        btnTambahJasa.addActionListener(e -> {
            JasaService js = (JasaService) cmbJasa.getSelectedItem();
            if (js == null) {
                JOptionPane.showMessageDialog(this, "Data jasa service kosong!");
                return;
            }
            int qty;
            try {
                qty = Integer.parseInt(txtQtyJasa.getText().trim());
                if (qty <= 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Qty jasa harus angka minimal 1!", "Validasi Qty", JOptionPane.WARNING_MESSAGE);
                return;
            }
            tambahKeKeranjang(js, qty);
            txtQtyJasa.setText("1");
        });

        btnHapusItem.addActionListener(e -> {
            int row = tblKeranjang.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih item di tabel nota yang ingin dihapus!");
                return;
            }
            keranjang.remove(row);
            hitungRingkasanDanPromo();
        });

        btnResetKeranjang.addActionListener(e -> {
            keranjang.clear();
            hitungRingkasanDanPromo();
        });

        btnCekPromo.addActionListener(e -> hitungRingkasanDanPromo());

        btnSimpanTransaksi.addActionListener(e -> prosesSimpanTransaksi());

        main.add(topContainer, BorderLayout.NORTH);
        main.add(centerPanel, BorderLayout.CENTER);
        main.add(bottomPanel, BorderLayout.SOUTH);
        return main;
    }

    /**
     * Menambahkan ItemTransaksi (Polymorphism: Sparepart atau JasaService) ke keranjang.
     */
    private void tambahKeKeranjang(ItemTransaksi item, int qty) {
        // Cek apakah item yang sama sudah ada di keranjang menggunakan loop for
        DetailTransaksi existing = null;
        for (DetailTransaksi d : keranjang) {
            if (d.getJenisItem().equals(item.getJenisItem())) {
                if ("SPAREPART".equals(item.getJenisItem()) && d.getIdSparepart() != null && d.getIdSparepart() == item.getId()) {
                    existing = d;
                    break;
                } else if ("JASA".equals(item.getJenisItem()) && d.getIdJasa() != null && d.getIdJasa() == item.getId()) {
                    existing = d;
                    break;
                }
            }
        }

        int totalQtyBaru = qty + (existing != null ? existing.getQty() : 0);

        // Validasi stok jika item merupakan Sparepart
        if (item instanceof Sparepart) {
            Sparepart sp = (Sparepart) item;
            if (totalQtyBaru > sp.getStok()) {
                JOptionPane.showMessageDialog(this,
                        "Stok sparepart '" + sp.getNama() + "' tidak mencukupi!
Stok tersedia: " + sp.getStok() + ", total diminta: " + totalQtyBaru,
                        "Validasi Stok", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        if (existing != null) {
            existing.setQty(totalQtyBaru);
        } else {
            keranjang.add(new DetailTransaksi(item, qty));
        }

        hitungRingkasanDanPromo();
    }

    private LocalDate parseTanggalTransaksi() {
        try {
            return LocalDate.parse(txtTanggalTransaksi.getText().trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private void hitungRingkasanDanPromo() {
        Kendaraan kend = (Kendaraan) cmbKendaraan.getSelectedItem();
        LocalDate tgl = parseTanggalTransaksi();
        if (tgl == null) {
            tgl = LocalDate.now();
        }

        int idPelanggan = (kend != null) ? kend.getIdPelanggan() : 0;
        if (kend != null) {
            int histori3Hari = transaksiController.getJumlahItemHistori3Hari(idPelanggan, tgl);
            lblInfoPelanggan.setText("Pelanggan: " + kend.getNamaPelanggan()
                    + " | Histori 3 hari terakhir: " + histori3Hari + " item");
        } else {
            lblInfoPelanggan.setText("Belum ada kendaraan dipilih.");
        }

        PromoResult promo = transaksiController.evaluasiPromo(idPelanggan, tgl, keranjang);

        double subtotal = 0;
        modelKeranjang.setRowCount(0);
        for (int i = 0; i < keranjang.size(); i++) {
            DetailTransaksi d = keranjang.get(i);
            subtotal += d.getSubtotalItem();
            modelKeranjang.addRow(new Object[]{
                (i + 1),
                d.getJenisItem(),
                d.getKodeItem() != null ? d.getKodeItem() : "-",
                d.getNamaItem(),
                d.getQty(),
                nf.format(d.getHargaSatuan()),
                nf.format(d.getSubtotalItem()),
                d.isFreePromo() ? "GRATIS 1 ITEM PROMO (-Rp " + nf.format(d.getHargaSatuan()) + ")" : "-"
            });
        }

        double diskon = promo.getDiskonPromo();
        double totalBayar = Math.max(0, subtotal - diskon);

        lblSubtotal.setText("Rp " + nf.format(subtotal));
        lblDiskon.setText("- Rp " + nf.format(diskon));
        lblTotalBayar.setText("Rp " + nf.format(totalBayar));
        lblStatusPromo.setText("Status Promo: " + promo.getKeterangan());
        lblStatusPromo.setForeground(promo.isApplied() ? new Color(22, 130, 62) : new Color(180, 83, 9));
    }

    private void prosesSimpanTransaksi() {
        Kendaraan kend = (Kendaraan) cmbKendaraan.getSelectedItem();
        if (kend == null) {
            JOptionPane.showMessageDialog(this, "Pilih kendaraan pelanggan terlebih dahulu!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate tgl = parseTanggalTransaksi();
        if (tgl == null) {
            JOptionPane.showMessageDialog(this, "Format Tanggal Transaksi harus YYYY-MM-DD (contoh: 2026-12-06)!", "Validasi Tanggal", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nota masih kosong! Tambahkan minimal 1 sparepart atau jasa service.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        PromoResult promo = transaksiController.evaluasiPromo(kend.getIdPelanggan(), tgl, keranjang);
        double subtotal = 0;
        for (DetailTransaksi d : keranjang) {
            subtotal += d.getSubtotalItem();
        }
        double diskon = promo.getDiskonPromo();
        double totalBayar = Math.max(0, subtotal - diskon);

        TransaksiService trx = new TransaksiService();
        trx.setNoNota(transaksiController.generateNoNota(tgl));
        trx.setIdKendaraan(kend.getIdKendaraan());
        trx.setInfoKendaraan(kend.getNoPolisi() + " - " + kend.getMerkMobil() + " " + kend.getTipeMobil());
        trx.setNamaPelanggan(kend.getNamaPelanggan());
        trx.setIdUser(currentUser.getId());
        trx.setNamaPetugas(currentUser.getNama());
        trx.setTanggalTransaksi(tgl);
        trx.setSubtotal(subtotal);
        trx.setDiskonPromo(diskon);
        trx.setTotalBayar(totalBayar);
        trx.setKeteranganPromo(promo.getKeterangan());
        trx.setDaftarDetail(new ArrayList<>(keranjang));

        String res = transaksiController.simpanTransaksi(trx);
        if ("SUCCESS".equals(res)) {
            JOptionPane.showMessageDialog(this,
                    "Transaksi berhasil disimpan!
No. Nota: " + trx.getNoNota() + "
Stok sparepart telah diperbarui otomatis.",
                    "Transaksi Sukses", JOptionPane.INFORMATION_MESSAGE);

            new NotaDialog(this, trx).setVisible(true);

            keranjang.clear();
            refreshMasterDropdowns();
            loadRiwayatTransaksi();
            hitungRingkasanDanPromo();
        } else {
            JOptionPane.showMessageDialog(this, res, "Transaksi Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==================== TAB 2: REGISTRASI PELANGGAN & KENDARAAN ====================
    private JPanel buildRegistrasiPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 12, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Kiri: Registrasi Pelanggan Baru
        JPanel left = new JPanel(new BorderLayout(8, 8));
        left.setBorder(BorderFactory.createTitledBorder("1. Registrasi Pelanggan Baru (Sekali Daftar)"));

        JPanel formP = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNamaPelanggan = new JTextField(16);
        txtNoHp = new JTextField(16);
        txtAlamat = new JTextField(16);
        txtTglLahir = new JTextField(16);

        gbc.gridx = 0; gbc.gridy = 0; formP.add(new JLabel("Nama Lengkap*:"), gbc);
        gbc.gridx = 1; formP.add(txtNamaPelanggan, gbc);
        gbc.gridx = 0; gbc.gridy = 1; formP.add(new JLabel("No. HP*:"), gbc);
        gbc.gridx = 1; formP.add(txtNoHp, gbc);
        gbc.gridx = 0; gbc.gridy = 2; formP.add(new JLabel("Alamat*:"), gbc);
        gbc.gridx = 1; formP.add(txtAlamat, gbc);
        gbc.gridx = 0; gbc.gridy = 3; formP.add(new JLabel("Tgl Lahir (YYYY-MM-DD / opsional):"), gbc);
        gbc.gridx = 1; formP.add(txtTglLahir, gbc);

        JButton btnDaftarPelanggan = new JButton("Simpan Pelanggan Baru");
        btnDaftarPelanggan.setBackground(new Color(24, 90, 157));
        btnDaftarPelanggan.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        formP.add(btnDaftarPelanggan, gbc);

        modelPelanggan = new DefaultTableModel(new String[]{"ID", "Nama Pelanggan", "No. HP", "Alamat", "Tgl Lahir"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPelanggan = new JTable(modelPelanggan);
        tblPelanggan.setRowHeight(23);

        btnDaftarPelanggan.addActionListener(e -> {
            LocalDate tglLahir = null;
            if (!txtTglLahir.getText().trim().isEmpty()) {
                try {
                    tglLahir = LocalDate.parse(txtTglLahir.getText().trim());
                } catch (DateTimeParseException ex) {
                    JOptionPane.showMessageDialog(this, "Format tanggal lahir harus YYYY-MM-DD (contoh: 1998-05-14) atau kosongkan!", "Validasi", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
            Pelanggan p = new Pelanggan(0, txtNamaPelanggan.getText(), txtNoHp.getText(), txtAlamat.getText(), tglLahir);
            String res = pelangganController.tambahPelanggan(p);
            if ("SUCCESS".equals(res)) {
                JOptionPane.showMessageDialog(this, "Pelanggan berhasil didaftarkan! Sekarang dapat digunakan berkali-kali di transaksi.");
                txtNamaPelanggan.setText("");
                txtNoHp.setText("");
                txtAlamat.setText("");
                txtTglLahir.setText("");
                loadPelangganDanKendaraan();
            } else {
                JOptionPane.showMessageDialog(this, res, "Validasi", JOptionPane.WARNING_MESSAGE);
            }
        });

        left.add(formP, BorderLayout.NORTH);
        left.add(new JScrollPane(tblPelanggan), BorderLayout.CENTER);

        // Kanan: Tambah Kendaraan Pelanggan
        JPanel right = new JPanel(new BorderLayout(8, 8));
        right.setBorder(BorderFactory.createTitledBorder("2. Tambah Kendaraan untuk Pelanggan"));

        JPanel formK = new JPanel(new GridBagLayout());
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(5, 6, 5, 6);
        gbc2.fill = GridBagConstraints.HORIZONTAL;

        cmbPemilikKendaraan = new JComboBox<>();
        txtNoPolisi = new JTextField(15);
        txtMerkMobil = new JTextField(15);
        txtTipeMobil = new JTextField(15);
        txtTahunMobil = new JTextField(8);

        gbc2.gridx = 0; gbc2.gridy = 0; formK.add(new JLabel("Pilih Pemilik*:"), gbc2);
        gbc2.gridx = 1; formK.add(cmbPemilikKendaraan, gbc2);
        gbc2.gridx = 0; gbc2.gridy = 1; formK.add(new JLabel("No. Polisi*:"), gbc2);
        gbc2.gridx = 1; formK.add(txtNoPolisi, gbc2);
        gbc2.gridx = 0; gbc2.gridy = 2; formK.add(new JLabel("Merk Mobil*:"), gbc2);
        gbc2.gridx = 1; formK.add(txtMerkMobil, gbc2);
        gbc2.gridx = 0; gbc2.gridy = 3; formK.add(new JLabel("Tipe Mobil & Tahun*:"), gbc2);
        JPanel panelTipeTahun = new JPanel(new GridLayout(1, 2, 5, 0));
        panelTipeTahun.add(txtTipeMobil);
        panelTipeTahun.add(txtTahunMobil);
        gbc2.gridx = 1; formK.add(panelTipeTahun, gbc2);

        JButton btnDaftarKendaraan = new JButton("Simpan Kendaraan Baru");
        btnDaftarKendaraan.setBackground(new Color(20, 90, 68));
        btnDaftarKendaraan.setForeground(Color.WHITE);
        gbc2.gridx = 0; gbc2.gridy = 4; gbc2.gridwidth = 2;
        formK.add(btnDaftarKendaraan, gbc2);

        modelKendaraan = new DefaultTableModel(new String[]{"ID", "No. Polisi", "Merk & Tipe", "Tahun", "Pemilik"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblKendaraan = new JTable(modelKendaraan);
        tblKendaraan.setRowHeight(23);

        btnDaftarKendaraan.addActionListener(e -> {
            Pelanggan pemilik = (Pelanggan) cmbPemilikKendaraan.getSelectedItem();
            if (pemilik == null) {
                JOptionPane.showMessageDialog(this, "Daftarkan pelanggan terlebih dahulu!");
                return;
            }
            int tahun;
            try {
                tahun = Integer.parseInt(txtTahunMobil.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Tahun mobil harus angka (contoh: 2022)!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Kendaraan k = new Kendaraan(0, pemilik.getId(), txtNoPolisi.getText(), txtMerkMobil.getText(), txtTipeMobil.getText(), tahun);
            String res = pelangganController.tambahKendaraan(k);
            if ("SUCCESS".equals(res)) {
                JOptionPane.showMessageDialog(this, "Kendaraan berhasil ditambahkan!");
                txtNoPolisi.setText("");
                txtMerkMobil.setText("");
                txtTipeMobil.setText("");
                txtTahunMobil.setText("");
                loadPelangganDanKendaraan();
                refreshMasterDropdowns();
            } else {
                JOptionPane.showMessageDialog(this, res, "Validasi", JOptionPane.WARNING_MESSAGE);
            }
        });

        right.add(formK, BorderLayout.NORTH);
        right.add(new JScrollPane(tblKendaraan), BorderLayout.CENTER);

        panel.add(left);
        panel.add(right);
        return panel;
    }

    // ==================== TAB 3: RIWAYAT TRANSAKSI ====================
    private JPanel buildRiwayatPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRefresh = new JButton("Refresh Riwayat");
        JButton btnCetakUlang = new JButton("Lihat / Cetak Ulang Nota Terpilih");
        top.add(btnRefresh);
        top.add(btnCetakUlang);

        modelRiwayatTrx = new DefaultTableModel(new String[]{
            "ID", "No. Nota", "Tanggal", "Pelanggan", "Kendaraan", "Petugas", "Subtotal", "Diskon Promo", "Total Bayar", "Keterangan Promo"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblRiwayatTrx = new JTable(modelRiwayatTrx);
        tblRiwayatTrx.setRowHeight(24);

        modelRiwayatDetail = new DefaultTableModel(new String[]{
            "Jenis", "Nama Item", "Qty", "Harga Satuan", "Subtotal Item", "Status Promo"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblRiwayatDetail = new JTable(modelRiwayatDetail);
        tblRiwayatDetail.setRowHeight(23);

        tblRiwayatTrx.getSelectionModel().addListSelectionListener(e -> {
            int row = tblRiwayatTrx.getSelectedRow();
            if (row >= 0) {
                int idTrx = Integer.parseInt(modelRiwayatTrx.getValueAt(row, 0).toString());
                loadDetailRiwayat(idTrx);
            }
        });

        btnRefresh.addActionListener(e -> loadRiwayatTransaksi());
        btnCetakUlang.addActionListener(e -> {
            int row = tblRiwayatTrx.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih salah satu transaksi pada tabel di atas!");
                return;
            }
            int idTrx = Integer.parseInt(modelRiwayatTrx.getValueAt(row, 0).toString());
            List<TransaksiService> semua = transaksiController.getAllTransaksi();
            for (TransaksiService ts : semua) {
                if (ts.getIdTransaksi() == idTrx) {
                    ts.setDaftarDetail(transaksiController.getDetailByTransaksi(idTrx));
                    new NotaDialog(this, ts).setVisible(true);
                    break;
                }
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(tblRiwayatTrx),
                new JScrollPane(tblRiwayatDetail));
        split.setDividerLocation(330);

        panel.add(top, BorderLayout.NORTH);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private void refreshMasterDropdowns() {
        Kendaraan selectedK = (Kendaraan) cmbKendaraan.getSelectedItem();
        cmbKendaraan.removeAllItems();
        for (Kendaraan k : pelangganController.getAllKendaraan()) {
            cmbKendaraan.addItem(k);
            if (selectedK != null && k.getIdKendaraan() == selectedK.getIdKendaraan()) {
                cmbKendaraan.setSelectedItem(k);
            }
        }

        cmbSparepart.removeAllItems();
        for (Sparepart s : sparepartController.getAllSparepart()) {
            cmbSparepart.addItem(s);
        }

        cmbJasa.removeAllItems();
        for (JasaService j : jasaController.getAllJasa()) {
            cmbJasa.addItem(j);
        }
    }

    private void loadPelangganDanKendaraan() {
        modelPelanggan.setRowCount(0);
        cmbPemilikKendaraan.removeAllItems();
        for (Pelanggan p : pelangganController.getAllPelanggan()) {
            modelPelanggan.addRow(new Object[]{
                p.getId(), p.getNama(), p.getNoHp(), p.getAlamat(),
                p.getTanggalLahir() != null ? p.getTanggalLahir().toString() : "-"
            });
            cmbPemilikKendaraan.addItem(p);
        }

        modelKendaraan.setRowCount(0);
        for (Kendaraan k : pelangganController.getAllKendaraan()) {
            modelKendaraan.addRow(new Object[]{
                k.getIdKendaraan(), k.getNoPolisi(), k.getMerkMobil() + " " + k.getTipeMobil(),
                k.getTahun(), k.getNamaPelanggan()
            });
        }
    }

    private void loadRiwayatTransaksi() {
        modelRiwayatTrx.setRowCount(0);
        modelRiwayatDetail.setRowCount(0);
        for (TransaksiService ts : transaksiController.getAllTransaksi()) {
            modelRiwayatTrx.addRow(new Object[]{
                ts.getIdTransaksi(),
                ts.getNoNota(),
                ts.getTanggalTransaksi(),
                ts.getNamaPelanggan(),
                ts.getInfoKendaraan(),
                ts.getNamaPetugas(),
                "Rp " + nf.format(ts.getSubtotal()),
                "Rp " + nf.format(ts.getDiskonPromo()),
                "Rp " + nf.format(ts.getTotalBayar()),
                ts.getKeteranganPromo()
            });
        }
    }

    private void loadDetailRiwayat(int idTrx) {
        modelRiwayatDetail.setRowCount(0);
        for (DetailTransaksi d : transaksiController.getDetailByTransaksi(idTrx)) {
            modelRiwayatDetail.addRow(new Object[]{
                d.getJenisItem(),
                d.getNamaItem(),
                d.getQty(),
                "Rp " + nf.format(d.getHargaSatuan()),
                "Rp " + nf.format(d.getSubtotalItem()),
                d.isFreePromo() ? "GRATIS PROMO (1x)" : "-"
            });
        }
    }
}
