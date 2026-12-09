package com.sparepart.view;

import com.sparepart.model.DetailTransaksi;
import com.sparepart.model.TransaksiService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Frame;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Dialog cetak/tampil Nota Transaksi Penjualan Sparepart & Jasa Service.
 */
public class NotaDialog extends JDialog {

    public NotaDialog(Frame owner, TransaksiService trx) {
        super(owner, "Nota Transaksi - " + trx.getNoNota(), true);
        setSize(540, 560);
        setLocationRelativeTo(owner);

        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        StringBuilder sb = new StringBuilder();
        sb.append("============================================================
");
        sb.append("          BENGKEL & TOKO SPAREPART MOBIL SEJAHTERA          
");
        sb.append("            Jl. Diponegoro No. 88, Kota Salatiga            
");
        sb.append("============================================================
");
        sb.append(String.format("No. Nota    : %s
", trx.getNoNota()));
        sb.append(String.format("Tanggal     : %s
", trx.getTanggalTransaksi()));
        sb.append(String.format("Pelanggan   : %s
", trx.getNamaPelanggan()));
        sb.append(String.format("Kendaraan   : %s
", trx.getInfoKendaraan()));
        sb.append(String.format("Kasir       : %s
", trx.getNamaPetugas()));
        sb.append("------------------------------------------------------------
");
        sb.append(String.format("%-10s %-24s %4s %15s
", "JENIS", "NAMA ITEM", "QTY", "SUBTOTAL"));
        sb.append("------------------------------------------------------------
");

        for (DetailTransaksi d : trx.getDaftarDetail()) {
            String nama = d.getNamaItem();
            if (nama.length() > 24) {
                nama = nama.substring(0, 21) + "...";
            }
            sb.append(String.format("%-10s %-24s %4d %15s
",
                    d.getJenisItem(),
                    nama,
                    d.getQty(),
                    "Rp " + nf.format(d.getSubtotalItem())));
            if (d.isFreePromo()) {
                sb.append(String.format("           >> [GRATIS 1 ITEM PROMO -Rp %s]
", nf.format(d.getHargaSatuan())));
            }
        }

        sb.append("------------------------------------------------------------
");
        sb.append(String.format("%-38s : Rp %12s
", "Subtotal", nf.format(trx.getSubtotal())));
        sb.append(String.format("%-38s : -Rp %11s
", "Diskon Promo (3 Hari >=5 Item)", nf.format(trx.getDiskonPromo())));
        sb.append("============================================================
");
        sb.append(String.format("%-38s : Rp %12s
", "TOTAL BAYAR", nf.format(trx.getTotalBayar())));
        sb.append("============================================================
");
        if (trx.getKeteranganPromo() != null && !trx.getKeteranganPromo().isEmpty()) {
            sb.append("Info Promo: ").append(trx.getKeteranganPromo()).append("
");
        }
        sb.append("
     Terima kasih atas kepercayaan Anda servis di tempat kami!
");

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setBackground(new Color(252, 252, 248));
        textArea.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton btnTutup = new JButton("Tutup Nota");
        btnTutup.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnTutup.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel();
        btnPanel.add(btnTutup);

        setLayout(new BorderLayout());
        add(new JScrollPane(textArea), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }
}
