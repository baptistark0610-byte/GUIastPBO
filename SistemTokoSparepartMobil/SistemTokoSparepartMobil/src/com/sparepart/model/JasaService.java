package com.sparepart.model;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Subclass dari ItemTransaksi (Inheritance) yang merepresentasikan layanan Jasa Service.
 */
public class JasaService extends ItemTransaksi {

    private String kategori;

    public JasaService() {
        super();
    }

    public JasaService(int id, String kodeJasa, String namaJasa, String kategori, double biayaJasa) {
        super(id, kodeJasa, namaJasa, biayaJasa);
        this.kategori = kategori;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    @Override
    public double hitungSubtotal(int qty) {
        return getHarga() * qty;
    }

    @Override
    public String getJenisItem() {
        return "JASA";
    }

    @Override
    public String getDeskripsiSingkat() {
        return "[" + getKode() + "] " + getNama() + " (" + kategori + ")";
    }

    @Override
    public boolean isValid() {
        return getValidationMessage().isEmpty();
    }

    @Override
    public String getValidationMessage() {
        if (getKode() == null || getKode().trim().isEmpty()) {
            return "Kode jasa tidak boleh kosong!";
        }
        if (getNama() == null || getNama().trim().isEmpty()) {
            return "Nama jasa service tidak boleh kosong!";
        }
        if (kategori == null || kategori.trim().isEmpty()) {
            return "Kategori jasa tidak boleh kosong!";
        }
        if (getHarga() <= 0) {
            return "Biaya jasa harus lebih dari 0!";
        }
        return "";
    }

    @Override
    public String toString() {
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        return getDeskripsiSingkat() + " - Rp " + nf.format(getHarga());
    }
}
