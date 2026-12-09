package com.sparepart.main;

import com.sparepart.config.DatabaseConnection;
import com.sparepart.view.LoginView;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry Point Utama Aplikasi Sistem Toko Sparepart & Service Mobil.
 */
public class MainApp {

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            if (!DatabaseConnection.testConnection()) {
                JOptionPane.showMessageDialog(null,
                        "Peringatan: Tidak dapat terhubung ke database MySQL 'db_toko_sparepart'.
"
                        + "Pastikan Apache & MySQL di XAMPP sudah dijalankan, dan file 'database/db_toko_sparepart.sql' sudah di-import.",
                        "Cek Koneksi MySQL", JOptionPane.WARNING_MESSAGE);
            }
            new LoginView().setVisible(true);
        });
    }
}
