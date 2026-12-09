package com.sparepart.view;

import com.sparepart.controller.JasaServiceController;
import com.sparepart.controller.PelangganController;
import com.sparepart.controller.SparepartController;
import com.sparepart.controller.TransaksiController;
import com.sparepart.controller.UserController;
import com.sparepart.model.DetailTransaksi;
import com.sparepart.model.JasaService;
import com.sparepart.model.Kendaraan;
import com.sparepart.model.Pelanggan;
import com.sparepart.model.Sparepart;
import com.sparepart.model.TransaksiService;
import com.sparepart.model.User;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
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
 * Dashboard Khusus Role ADMIN:
 * Menu Master Sparepart, Master Jasa Service, Data Pelanggan & Kendaraan,
 * Manajemen User/Petugas, dan Laporan Transaksi.
 */
public class AdminDashboardView extends JFrame {

    private final User currentUser;
    private final SparepartController sparepartController = new SparepartController();
    private final JasaServiceController jasaController = new JasaServiceController();
    private final PelangganController pelangganController = new PelangganController();
    private final UserController userController = new UserController();
    private final TransaksiController transaksiController = new TransaksiController();
    private final NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));

    // Komponen Tab Sparepart
    private JTextField txtIdSparepart, txtKodePart, txtNamaPart, txtMerkPart, txtHargaPart, txtStokPart, txtCariPart;
    private DefaultTableModel modelSparepart;
    private JTable tblSparepart;

    // Komponen Tab Jasa Service
    private JTextField txtIdJasa, txtKodeJasa, txtNamaJasa, txtKategoriJasa, txtBiayaJasa, txtCariJasa;
    private DefaultTableModel modelJasa;
    private JTable tblJasa;

    // Komponen Tab Pelanggan & Kendaraan
    private JTextField txtNamaPelanggan, txtNoHp, txtAlamat, txtTglLahir;
    private JComboBox<Pelanggan> cmbPemilikKendaraan;
    private JTextField txtNoPolisi, txtMerkMobil, txtTipeMobil, txtTahunMobil;
    private DefaultTableModel modelPelanggan, modelKendaraan;
    private JTable tblPelanggan, tblKendaraan;

    // Komponen Tab User
    private JTextField txtIdUser, txtUsername, txtPassword, txtNamaUser;
    private JComboBox<String> cmbRoleUser;
    private DefaultTableModel modelUser;
    private JTable tblUser;

    // Komponen Tab Laporan Transaksi
    private DefaultTableModel modelLaporanTrx, modelLaporanDetail;
    private JTable tblLaporanTrx, tblLaporanDetail;
    private JLabel lblTotalOmzet;

    public AdminDashboardView(User currentUser) {
        this.currentUser = currentUser;
        initComponents();
        loadAllData();
    }

    private void initComponents() {
        setTitle("Dashboard ADMIN - Sistem Toko Sparepart & Service Mobil");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 720);
        setLocationRelativeTo(null);

        // Top Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(24, 54, 97));
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel lblHeader = new JLabel("PANEL ADMINISTRATOR | " + currentUser.getNama() + " [Role: ADMIN]");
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

        // TabbedPane Menu Admin
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.addTab("1. Kelola Sparepart", buildSparepartPanel());
        tabs.addTab("2. Kelola Jasa Service", buildJasaPanel());
        tabs.addTab("3. Data Pelanggan & Kendaraan", buildPelangganKendaraanPanel());
        tabs.addTab("4. Kelola Akun Petugas/Admin", buildUserPanel());
        tabs.addTab("5. Laporan & Riwayat Transaksi", buildLaporanPanel());

        add(topBar, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    // ==================== TAB 1: KELOLA SPAREPART ====================
    private JPanel buildSparepartPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Form Master Data Sparepart"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtIdSparepart = new JTextField(5);
        txtIdSparepart.setEditable(false);
        txtKodePart = new JTextField(12);
        txtNamaPart = new JTextField(20);
        txtMerkPart = new JTextField(14);
        txtHargaPart = new JTextField(12);
        txtStokPart = new JTextField(8);

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1; form.add(txtIdSparepart, gbc);
        gbc.gridx = 2; form.add(new JLabel("Kode Part:"), gbc);
        gbc.gridx = 3; form.add(txtKodePart, gbc);
        gbc.gridx = 4; form.add(new JLabel("Nama Sparepart:"), gbc);
        gbc.gridx = 5; form.add(txtNamaPart, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Merk:"), gbc);
        gbc.gridx = 1; form.add(txtMerkPart, gbc);
        gbc.gridx = 2; form.add(new JLabel("Harga (Rp):"), gbc);
        gbc.gridx = 3; form.add(txtHargaPart, gbc);
        gbc.gridx = 4; form.add(new JLabel("Stok:"), gbc);
        gbc.gridx = 5; form.add(txtStokPart, gbc);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambah = new JButton("Simpan Baru");
        JButton btnUpdate = new JButton("Update Data");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset Form");
        txtCariPart = new JTextField(18);
        JButton btnCari = new JButton("Cari");

        btnBar.add(btnTambah);
        btnBar.add(btnUpdate);
        btnBar.add(btnHapus);
        btnBar.add(btnReset);
        btnBar.add(new JLabel("   Cari Kode/Nama:"));
        btnBar.add(txtCariPart);
        btnBar.add(btnCari);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 6;
        form.add(btnBar, gbc);

        modelSparepart = new DefaultTableModel(new String[]{"ID", "Kode Part", "Nama Sparepart", "Merk", "Harga (Rp)", "Stok"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblSparepart = new JTable(modelSparepart);
        tblSparepart.setRowHeight(24);

        tblSparepart.getSelectionModel().addListSelectionListener(e -> {
            int row = tblSparepart.getSelectedRow();
            if (row >= 0) {
                txtIdSparepart.setText(modelSparepart.getValueAt(row, 0).toString());
                txtKodePart.setText(modelSparepart.getValueAt(row, 1).toString());
                txtNamaPart.setText(modelSparepart.getValueAt(row, 2).toString());
                txtMerkPart.setText(modelSparepart.getValueAt(row, 3).toString());
                txtHargaPart.setText(modelSparepart.getValueAt(row, 4).toString().replace(".", "").replace(",", ""));
                txtStokPart.setText(modelSparepart.getValueAt(row, 5).toString());
            }
        });

        btnTambah.addActionListener(e -> {
            Sparepart s = ambilInputSparepart(false);
            if (s == null) return;
            String res = sparepartController.tambahSparepart(s);
            if ("SUCCESS".equals(res)) {
                JOptionPane.showMessageDialog(this, "Sparepart berhasil ditambahkan!");
                resetFormSparepart();
                loadSparepartTable("");
            } else {
                JOptionPane.showMessageDialog(this, res, "Validasi", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnUpdate.addActionListener(e -> {
            Sparepart s = ambilInputSparepart(true);
            if (s == null) return;
            String res = sparepartController.updateSparepart(s);
            if ("SUCCESS".equals(res)) {
                JOptionPane.showMessageDialog(this, "Sparepart berhasil diperbarui!");
                resetFormSparepart();
                loadSparepartTable("");
            } else {
                JOptionPane.showMessageDialog(this, res, "Validasi", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnHapus.addActionListener(e -> {
            if (txtIdSparepart.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih sparepart di tabel terlebih dahulu!");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Yakin hapus sparepart ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                String res = sparepartController.hapusSparepart(Integer.parseInt(txtIdSparepart.getText()));
                if ("SUCCESS".equals(res)) {
                    resetFormSparepart();
                    loadSparepartTable("");
                } else {
                    JOptionPane.showMessageDialog(this, res, "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnReset.addActionListener(e -> resetFormSparepart());
        btnCari.addActionListener(e -> loadSparepartTable(txtCariPart.getText()));

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblSparepart), BorderLayout.CENTER);
        return panel;
    }

    private Sparepart ambilInputSparepart(boolean butuhId) {
        int id = 0;
        if (butuhId) {
            if (txtIdSparepart.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih data sparepart dari tabel terlebih dahulu!");
                return null;
            }
            id = Integer.parseInt(txtIdSparepart.getText());
        }
        double harga;
        int stok;
        try {
            harga = Double.parseDouble(txtHargaPart.getText().trim());
            stok = Integer.parseInt(txtStokPart.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga dan Stok harus berupa angka yang valid!", "Validasi Angka", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return new Sparepart(id, txtKodePart.getText(), txtNamaPart.getText(), txtMerkPart.getText(), harga, stok);
    }

    private void resetFormSparepart() {
        txtIdSparepart.setText("");
        txtKodePart.setText("");
        txtNamaPart.setText("");
        txtMerkPart.setText("");
        txtHargaPart.setText("");
        txtStokPart.setText("");
        tblSparepart.clearSelection();
    }

    private void loadSparepartTable(String keyword) {
        modelSparepart.setRowCount(0);
        List<Sparepart> list = sparepartController.cariSparepart(keyword);
        for (Sparepart s : list) {
            modelSparepart.addRow(new Object[]{
                s.getId(), s.getKode(), s.getNama(), s.getMerk(), nf.format(s.getHarga()), s.getStok()
            });
        }
    }

    // ==================== TAB 2: KELOLA JASA SERVICE ====================
    private JPanel buildJasaPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Form Master Data Jasa Service"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtIdJasa = new JTextField(5);
        txtIdJasa.setEditable(false);
        txtKodeJasa = new JTextField(12);
        txtNamaJasa = new JTextField(22);
        txtKategoriJasa = new JTextField(16);
        txtBiayaJasa = new JTextField(12);

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1; form.add(txtIdJasa, gbc);
        gbc.gridx = 2; form.add(new JLabel("Kode Jasa:"), gbc);
        gbc.gridx = 3; form.add(txtKodeJasa, gbc);
        gbc.gridx = 4; form.add(new JLabel("Nama Jasa:"), gbc);
        gbc.gridx = 5; form.add(txtNamaJasa, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Kategori:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; form.add(txtKategoriJasa, gbc);
        gbc.gridwidth = 1;
        gbc.gridx = 3; form.add(new JLabel("Biaya Jasa (Rp):"), gbc);
        gbc.gridx = 4; form.add(txtBiayaJasa, gbc);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambah = new JButton("Simpan Baru");
        JButton btnUpdate = new JButton("Update Data");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset Form");
        txtCariJasa = new JTextField(18);
        JButton btnCari = new JButton("Cari");

        btnBar.add(btnTambah);
        btnBar.add(btnUpdate);
        btnBar.add(btnHapus);
        btnBar.add(btnReset);
        btnBar.add(new JLabel("   Cari Jasa:"));
        btnBar.add(txtCariJasa);
        btnBar.add(btnCari);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 6;
        form.add(btnBar, gbc);

        modelJasa = new DefaultTableModel(new String[]{"ID", "Kode Jasa", "Nama Jasa Service", "Kategori", "Biaya Jasa (Rp)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblJasa = new JTable(modelJasa);
        tblJasa.setRowHeight(24);

        tblJasa.getSelectionModel().addListSelectionListener(e -> {
            int row = tblJasa.getSelectedRow();
            if (row >= 0) {
                txtIdJasa.setText(modelJasa.getValueAt(row, 0).toString());
                txtKodeJasa.setText(modelJasa.getValueAt(row, 1).toString());
                txtNamaJasa.setText(modelJasa.getValueAt(row, 2).toString());
                txtKategoriJasa.setText(modelJasa.getValueAt(row, 3).toString());
                txtBiayaJasa.setText(modelJasa.getValueAt(row, 4).toString().replace(".", "").replace(",", ""));
            }
        });

        btnTambah.addActionListener(e -> {
            JasaService j = ambilInputJasa(false);
            if (j == null) return;
            String res = jasaController.tambahJasa(j);
            if ("SUCCESS".equals(res)) {
                JOptionPane.showMessageDialog(this, "Jasa service berhasil ditambahkan!");
                resetFormJasa();
                loadJasaTable("");
            } else {
                JOptionPane.showMessageDialog(this, res, "Validasi", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnUpdate.addActionListener(e -> {
            JasaService j = ambilInputJasa(true);
            if (j == null) return;
            String res = jasaController.updateJasa(j);
            if ("SUCCESS".equals(res)) {
                JOptionPane.showMessageDialog(this, "Jasa service berhasil diperbarui!");
                resetFormJasa();
                loadJasaTable("");
            } else {
                JOptionPane.showMessageDialog(this, res, "Validasi", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnHapus.addActionListener(e -> {
            if (txtIdJasa.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih jasa di tabel terlebih dahulu!");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Yakin hapus jasa service ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                String res = jasaController.hapusJasa(Integer.parseInt(txtIdJasa.getText()));
                if ("SUCCESS".equals(res)) {
                    resetFormJasa();
                    loadJasaTable("");
                } else {
                    JOptionPane.showMessageDialog(this, res, "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnReset.addActionListener(e -> resetFormJasa());
        btnCari.addActionListener(e -> loadJasaTable(txtCariJasa.getText()));

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblJasa), BorderLayout.CENTER);
        return panel;
    }

    private JasaService ambilInputJasa(boolean butuhId) {
        int id = 0;
        if (butuhId) {
            if (txtIdJasa.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih jasa dari tabel terlebih dahulu!");
                return null;
            }
            id = Integer.parseInt(txtIdJasa.getText());
        }
        double biaya;
        try {
            biaya = Double.parseDouble(txtBiayaJasa.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Biaya jasa harus berupa angka!", "Validasi Angka", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return new JasaService(id, txtKodeJasa.getText(), txtNamaJasa.getText(), txtKategoriJasa.getText(), biaya);
    }

    private void resetFormJasa() {
        txtIdJasa.setText("");
        txtKodeJasa.setText("");
        txtNamaJasa.setText("");
        txtKategoriJasa.setText("");
        txtBiayaJasa.setText("");
        tblJasa.clearSelection();
    }

    private void loadJasaTable(String keyword) {
        modelJasa.setRowCount(0);
        for (JasaService j : jasaController.cariJasa(keyword)) {
            modelJasa.addRow(new Object[]{
                j.getId(), j.getKode(), j.getNama(), j.getKategori(), nf.format(j.getHarga())
            });
        }
    }

    // ==================== TAB 3: PELANGGAN & KENDARAAN ====================
    private JPanel buildPelangganKendaraanPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 12, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Kiri: Pelanggan
        JPanel left = new JPanel(new BorderLayout(8, 8));
        left.setBorder(BorderFactory.createTitledBorder("Data Pelanggan (Didaftarkan Sekali)"));

        JPanel formP = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNamaPelanggan = new JTextField(16);
        txtNoHp = new JTextField(16);
        txtAlamat = new JTextField(16);
        txtTglLahir = new JTextField(16);

        gbc.gridx = 0; gbc.gridy = 0; formP.add(new JLabel("Nama Pelanggan:"), gbc);
        gbc.gridx = 1; formP.add(txtNamaPelanggan, gbc);
        gbc.gridx = 0; gbc.gridy = 1; formP.add(new JLabel("No. HP:"), gbc);
        gbc.gridx = 1; formP.add(txtNoHp, gbc);
        gbc.gridx = 0; gbc.gridy = 2; formP.add(new JLabel("Alamat:"), gbc);
        gbc.gridx = 1; formP.add(txtAlamat, gbc);
        gbc.gridx = 0; gbc.gridy = 3; formP.add(new JLabel("Tgl Lahir (YYYY-MM-DD / opsional):"), gbc);
        gbc.gridx = 1; formP.add(txtTglLahir, gbc);

        JButton btnTambahPelanggan = new JButton("Daftarkan Pelanggan");
        JButton btnHapusPelanggan = new JButton("Hapus Pelanggan");
        JPanel pBtn = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pBtn.add(btnTambahPelanggan);
        pBtn.add(btnHapusPelanggan);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        formP.add(pBtn, gbc);

        modelPelanggan = new DefaultTableModel(new String[]{"ID", "Nama", "No. HP", "Alamat", "Tgl Lahir"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPelanggan = new JTable(modelPelanggan);
        tblPelanggan.setRowHeight(23);

        btnTambahPelanggan.addActionListener(e -> {
            LocalDate tglLahir = null;
            if (!txtTglLahir.getText().trim().isEmpty()) {
                try {
                    tglLahir = LocalDate.parse(txtTglLahir.getText().trim());
                } catch (DateTimeParseException ex) {
                    JOptionPane.showMessageDialog(this, "Format tanggal lahir harus YYYY-MM-DD (contoh: 1999-08-17) atau kosongkan!", "Validasi Tanggal", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
            Pelanggan p = new Pelanggan(0, txtNamaPelanggan.getText(), txtNoHp.getText(), txtAlamat.getText(), tglLahir);
            String res = pelangganController.tambahPelanggan(p);
            if ("SUCCESS".equals(res)) {
                JOptionPane.showMessageDialog(this, "Pelanggan berhasil didaftarkan!");
                txtNamaPelanggan.setText("");
                txtNoHp.setText("");
                txtAlamat.setText("");
                txtTglLahir.setText("");
                loadPelangganDanKendaraan();
            } else {
                JOptionPane.showMessageDialog(this, res, "Validasi", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnHapusPelanggan.addActionListener(e -> {
            int row = tblPelanggan.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih baris pelanggan terlebih dahulu!");
                return;
            }
            int id = Integer.parseInt(modelPelanggan.getValueAt(row, 0).toString());
            if (JOptionPane.showConfirmDialog(this, "Hapus pelanggan beserta kendaraannya?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                String res = pelangganController.hapusPelanggan(id);
                if ("SUCCESS".equals(res)) {
                    loadPelangganDanKendaraan();
                } else {
                    JOptionPane.showMessageDialog(this, res, "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        left.add(formP, BorderLayout.NORTH);
        left.add(new JScrollPane(tblPelanggan), BorderLayout.CENTER);

        // Kanan: Kendaraan
        JPanel right = new JPanel(new BorderLayout(8, 8));
        right.setBorder(BorderFactory.createTitledBorder("Data Kendaraan Pelanggan"));

        JPanel formK = new JPanel(new GridBagLayout());
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(4, 6, 4, 6);
        gbc2.fill = GridBagConstraints.HORIZONTAL;

        cmbPemilikKendaraan = new JComboBox<>();
        txtNoPolisi = new JTextField(15);
        txtMerkMobil = new JTextField(15);
        txtTipeMobil = new JTextField(15);
        txtTahunMobil = new JTextField(8);

        gbc2.gridx = 0; gbc2.gridy = 0; formK.add(new JLabel("Pemilik:"), gbc2);
        gbc2.gridx = 1; formK.add(cmbPemilikKendaraan, gbc2);
        gbc2.gridx = 0; gbc2.gridy = 1; formK.add(new JLabel("No. Polisi:"), gbc2);
        gbc2.gridx = 1; formK.add(txtNoPolisi, gbc2);
        gbc2.gridx = 0; gbc2.gridy = 2; formK.add(new JLabel("Merk Mobil:"), gbc2);
        gbc2.gridx = 1; formK.add(txtMerkMobil, gbc2);
        gbc2.gridx = 0; gbc2.gridy = 3; formK.add(new JLabel("Tipe & Tahun:"), gbc2);
        JPanel tipeTahun = new JPanel(new GridLayout(1, 2, 5, 0));
        tipeTahun.add(txtTipeMobil);
        tipeTahun.add(txtTahunMobil);
        gbc2.gridx = 1; formK.add(tipeTahun, gbc2);

        JButton btnTambahKendaraan = new JButton("Tambah Kendaraan");
        JButton btnHapusKendaraan = new JButton("Hapus Kendaraan");
        JPanel kBtn = new JPanel(new FlowLayout(FlowLayout.LEFT));
        kBtn.add(btnTambahKendaraan);
        kBtn.add(btnHapusKendaraan);
        gbc2.gridx = 0; gbc2.gridy = 4; gbc2.gridwidth = 2;
        formK.add(kBtn, gbc2);

        modelKendaraan = new DefaultTableModel(new String[]{"ID", "No. Polisi", "Merk & Tipe", "Tahun", "Pemilik"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblKendaraan = new JTable(modelKendaraan);
        tblKendaraan.setRowHeight(23);

        btnTambahKendaraan.addActionListener(e -> {
            Pelanggan pemilik = (Pelanggan) cmbPemilikKendaraan.getSelectedItem();
            if (pemilik == null) {
                JOptionPane.showMessageDialog(this, "Daftarkan pelanggan terlebih dahulu!");
                return;
            }
            int tahun;
            try {
                tahun = Integer.parseInt(txtTahunMobil.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Tahun kendaraan harus angka (contoh: 2021)!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Kendaraan k = new Kendaraan(0, pemilik.getId(), txtNoPolisi.getText(), txtMerkMobil.getText(), txtTipeMobil.getText(), tahun);
            String res = pelangganController.tambahKendaraan(k);
            if ("SUCCESS".equals(res)) {
                JOptionPane.showMessageDialog(this, "Kendaraan berhasil didaftarkan!");
                txtNoPolisi.setText("");
                txtMerkMobil.setText("");
                txtTipeMobil.setText("");
                txtTahunMobil.setText("");
                loadPelangganDanKendaraan();
            } else {
                JOptionPane.showMessageDialog(this, res, "Validasi", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnHapusKendaraan.addActionListener(e -> {
            int row = tblKendaraan.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih baris kendaraan terlebih dahulu!");
                return;
            }
            int id = Integer.parseInt(modelKendaraan.getValueAt(row, 0).toString());
            if (JOptionPane.showConfirmDialog(this, "Yakin hapus kendaraan ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                String res = pelangganController.hapusKendaraan(id);
                if ("SUCCESS".equals(res)) {
                    loadPelangganDanKendaraan();
                } else {
                    JOptionPane.showMessageDialog(this, res, "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        right.add(formK, BorderLayout.NORTH);
        right.add(new JScrollPane(tblKendaraan), BorderLayout.CENTER);

        panel.add(left);
        panel.add(right);
        return panel;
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

    // ==================== TAB 4: KELOLA USER ====================
    private JPanel buildUserPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        form.setBorder(BorderFactory.createTitledBorder("Manajemen Akun Login (Admin & Petugas)"));

        txtIdUser = new JTextField(4);
        txtIdUser.setEditable(false);
        txtUsername = new JTextField(12);
        txtPassword = new JTextField(12);
        txtNamaUser = new JTextField(16);
        cmbRoleUser = new JComboBox<>(new String[]{"PETUGAS", "ADMIN"});

        JButton btnTambah = new JButton("Tambah Akun");
        JButton btnUpdate = new JButton("Update Akun");
        JButton btnHapus = new JButton("Hapus Akun");

        form.add(new JLabel("ID:")); form.add(txtIdUser);
        form.add(new JLabel("Username:")); form.add(txtUsername);
        form.add(new JLabel("Password:")); form.add(txtPassword);
        form.add(new JLabel("Nama:")); form.add(txtNamaUser);
        form.add(new JLabel("Role:")); form.add(cmbRoleUser);
        form.add(btnTambah);
        form.add(btnUpdate);
        form.add(btnHapus);

        modelUser = new DefaultTableModel(new String[]{"ID", "Username", "Password", "Nama Lengkap", "Role"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblUser = new JTable(modelUser);
        tblUser.setRowHeight(24);

        tblUser.getSelectionModel().addListSelectionListener(e -> {
            int row = tblUser.getSelectedRow();
            if (row >= 0) {
                txtIdUser.setText(modelUser.getValueAt(row, 0).toString());
                txtUsername.setText(modelUser.getValueAt(row, 1).toString());
                txtPassword.setText(modelUser.getValueAt(row, 2).toString());
                txtNamaUser.setText(modelUser.getValueAt(row, 3).toString());
                cmbRoleUser.setSelectedItem(modelUser.getValueAt(row, 4).toString());
            }
        });

        btnTambah.addActionListener(e -> {
            User u = new User(0, txtUsername.getText(), txtPassword.getText(), txtNamaUser.getText(), (String) cmbRoleUser.getSelectedItem());
            String res = userController.tambahUser(u);
            if ("SUCCESS".equals(res)) {
                JOptionPane.showMessageDialog(this, "Akun user berhasil ditambahkan!");
                loadUserTable();
            } else {
                JOptionPane.showMessageDialog(this, res, "Validasi", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnUpdate.addActionListener(e -> {
            if (txtIdUser.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih user di tabel terlebih dahulu!");
                return;
            }
            User u = new User(Integer.parseInt(txtIdUser.getText()), txtUsername.getText(), txtPassword.getText(), txtNamaUser.getText(), (String) cmbRoleUser.getSelectedItem());
            String res = userController.updateUser(u);
            if ("SUCCESS".equals(res)) {
                JOptionPane.showMessageDialog(this, "Akun user berhasil diperbarui!");
                loadUserTable();
            } else {
                JOptionPane.showMessageDialog(this, res, "Validasi", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnHapus.addActionListener(e -> {
            if (txtIdUser.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih user di tabel terlebih dahulu!");
                return;
            }
            int id = Integer.parseInt(txtIdUser.getText());
            if (id == currentUser.getId()) {
                JOptionPane.showMessageDialog(this, "Tidak dapat menghapus akun yang sedang login!");
                return;
            }
            String res = userController.hapusUser(id);
            if ("SUCCESS".equals(res)) {
                loadUserTable();
            } else {
                JOptionPane.showMessageDialog(this, res, "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblUser), BorderLayout.CENTER);
        return panel;
    }

    private void loadUserTable() {
        modelUser.setRowCount(0);
        for (User u : userController.getAllUsers()) {
            modelUser.addRow(new Object[]{u.getId(), u.getUsername(), u.getPassword(), u.getNama(), u.getRole()});
        }
    }

    // ==================== TAB 5: LAPORAN TRANSAKSI ====================
    private JPanel buildLaporanPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new BorderLayout());
        lblTotalOmzet = new JLabel("Total Pendapatan Bersih: Rp 0");
        lblTotalOmzet.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblTotalOmzet.setForeground(new Color(24, 90, 157));
        JButton btnRefresh = new JButton("Refresh Laporan");
        btnRefresh.addActionListener(e -> loadLaporanTransaksi());
        top.add(lblTotalOmzet, BorderLayout.WEST);
        top.add(btnRefresh, BorderLayout.EAST);

        modelLaporanTrx = new DefaultTableModel(new String[]{
            "ID", "No. Nota", "Tanggal", "Pelanggan", "Kendaraan", "Petugas", "Subtotal", "Diskon Promo", "Total Bayar", "Keterangan Promo"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblLaporanTrx = new JTable(modelLaporanTrx);
        tblLaporanTrx.setRowHeight(24);

        modelLaporanDetail = new DefaultTableModel(new String[]{
            "Jenis", "Nama Item", "Qty", "Harga Satuan", "Subtotal Item", "Status Promo"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblLaporanDetail = new JTable(modelLaporanDetail);
        tblLaporanDetail.setRowHeight(23);

        tblLaporanTrx.getSelectionModel().addListSelectionListener(e -> {
            int row = tblLaporanTrx.getSelectedRow();
            if (row >= 0) {
                int idTrx = Integer.parseInt(modelLaporanTrx.getValueAt(row, 0).toString());
                loadDetailLaporan(idTrx);
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(tblLaporanTrx),
                new JScrollPane(tblLaporanDetail));
        split.setDividerLocation(320);

        panel.add(top, BorderLayout.NORTH);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private void loadLaporanTransaksi() {
        modelLaporanTrx.setRowCount(0);
        modelLaporanDetail.setRowCount(0);
        double totalOmzet = 0;
        for (TransaksiService ts : transaksiController.getAllTransaksi()) {
            totalOmzet += ts.getTotalBayar();
            modelLaporanTrx.addRow(new Object[]{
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
        lblTotalOmzet.setText("Total Pendapatan Bersih: Rp " + nf.format(totalOmzet));
    }

    private void loadDetailLaporan(int idTrx) {
        modelLaporanDetail.setRowCount(0);
        for (DetailTransaksi d : transaksiController.getDetailByTransaksi(idTrx)) {
            modelLaporanDetail.addRow(new Object[]{
                d.getJenisItem(),
                d.getNamaItem(),
                d.getQty(),
                "Rp " + nf.format(d.getHargaSatuan()),
                "Rp " + nf.format(d.getSubtotalItem()),
                d.isFreePromo() ? "GRATIS PROMO (1x)" : "-"
            });
        }
    }

    private void loadAllData() {
        loadSparepartTable("");
        loadJasaTable("");
        loadPelangganDanKendaraan();
        loadUserTable();
        loadLaporanTransaksi();
    }
}
