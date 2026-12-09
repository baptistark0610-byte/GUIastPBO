package com.sparepart.view;

import com.sparepart.controller.AuthController;
import com.sparepart.model.User;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Tampilan GUI Login dengan validasi 2 Role (ADMIN dan PETUGAS).
 */
public class LoginView extends JFrame {

    private final AuthController authController;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRole;
    private JButton btnLogin;

    public LoginView() {
        this.authController = new AuthController();
        initComponents();
    }

    private void initComponents() {
        setTitle("Login - Sistem Toko Sparepart & Service Mobil");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 390);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));

        // Header Banner
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(24, 54, 97));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitle = new JLabel("TOKO SPAREPART & SERVICE MOBIL", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Silakan Login Sesuai Hak Akses Anda", SwingConstants.CENTER);
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(new Color(200, 218, 240));
        lblSub.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));

        headerPanel.add(lblTitle, BorderLayout.CENTER);
        headerPanel.add(lblSub, BorderLayout.SOUTH);

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(20, 30, 15, 30),
                BorderFactory.createLineBorder(new Color(220, 225, 232))
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblUser = new JLabel("Username:");
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 13));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.3;
        formPanel.add(lblUser, gbc);

        txtUsername = new JTextField(18);
        txtUsername.setFont(new Font("SansSerif", Font.PLAIN, 13));
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        formPanel.add(txtUsername, gbc);

        JLabel lblPass = new JLabel("Password:");
        lblPass.setFont(new Font("SansSerif", Font.BOLD, 13));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        formPanel.add(lblPass, gbc);

        txtPassword = new JPasswordField(18);
        txtPassword.setFont(new Font("SansSerif", Font.PLAIN, 13));
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        formPanel.add(txtPassword, gbc);

        JLabel lblRole = new JLabel("Role Akses:");
        lblRole.setFont(new Font("SansSerif", Font.BOLD, 13));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.3;
        formPanel.add(lblRole, gbc);

        cmbRole = new JComboBox<>(new String[]{"ADMIN", "PETUGAS"});
        cmbRole.setFont(new Font("SansSerif", Font.PLAIN, 13));
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        formPanel.add(cmbRole, gbc);

        btnLogin = new JButton("MASUK KE SISTEM");
        btnLogin.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnLogin.setBackground(new Color(24, 90, 157));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setPreferredSize(new Dimension(200, 38));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 12, 8, 12);
        formPanel.add(btnLogin, gbc);

        // Footer hint
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(new Color(245, 247, 250));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(5, 15, 15, 15));
        JLabel lblHint = new JLabel("Default Login -> Admin: admin / admin123 | Petugas: kasir / kasir123", SwingConstants.CENTER);
        lblHint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        lblHint.setForeground(new Color(100, 110, 125));
        footerPanel.add(lblHint, BorderLayout.CENTER);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        add(mainPanel);
        getRootPane().setDefaultButton(btnLogin);

        btnLogin.addActionListener(e -> prosesLogin());
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String selectedRole = (String) cmbRole.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Username dan Password tidak boleh kosong!",
                    "Validasi Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = authController.login(username, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this,
                        "Username atau Password salah!",
                        "Login Gagal", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!user.getRole().equalsIgnoreCase(selectedRole)) {
                JOptionPane.showMessageDialog(this,
                        "Akun ini terdaftar sebagai '" + user.getRole() + "', bukan '" + selectedRole + "'!",
                        "Role Tidak Sesuai", JOptionPane.WARNING_MESSAGE);
                return;
            }

            JOptionPane.showMessageDialog(this,
                    "Selamat datang, " + user.getNama() + "!
" + user.getRoleInfo(),
                    "Login Berhasil", JOptionPane.INFORMATION_MESSAGE);

            dispose();
            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                new AdminDashboardView(user).setVisible(true);
            } else {
                new PetugasDashboardView(user).setVisible(true);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Koneksi Database Gagal! Pastikan MySQL di XAMPP aktif dan database 'db_toko_sparepart' sudah di-import.
Detail: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
