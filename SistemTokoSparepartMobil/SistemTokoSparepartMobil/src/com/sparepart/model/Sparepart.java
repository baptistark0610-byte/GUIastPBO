package com.sparepart.model;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Subclass dari ItemTransaksi (Inheritance) yang merepresentasikan barang Sparepart.
 */
public class Sparepart extends ItemTransaksi {

    private String merk;
    private int stok;

    public Sparepart() {
        super();
    }

    public Sparepart(int id, String kodePart, String namaSparepart, String merk, double harga, int stok) {
        super(id, kodePart, namaSparepart, harga);
        this.merk = merk;
        this.stok = stok;
    }

    public String getMerk() {
        return merk;
    }

    public void setMerk(String merk) {
        this.merk = merk;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    @Override
    public double hitungSubtotal(int qty) {
        return getHarga() * qty;
    }

    @Override
    public String getJenisItem() {
        return "SPAREPART";
    }

    @Override
    public String getDeskripsiSingkat() {
        return "[" + getKode() + "] " + getNama() + " (" + merk + ")";
    }

    @Override
    public boolean isValid() {
        return getValidationMessage().isEmpty();
    }

    @Override
    public String getValidationMessage() {
        if (getKode() == null || getKode().trim().isEmpty()) {
            return "Kode sparepart tidak boleh kosong!";
        }
        if (getNama() == null || getNama().trim().isEmpty()) {
            return "Nama sparepart tidak boleh kosong!";
        }
        if (merk == null || merk.trim().isEmpty()) {
            return "Merk sparepart tidak boleh kosong!";
        }
        if (getHarga() <= 0) {
            return "Harga sparepart harus lebih dari 0!";
        }
        if (stok < 0) {
            return "Stok sparepart tidak boleh negatif!";
        }
        return "";
    }

    @Override
    public String toString() {
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        return getDeskripsiSingkat() + " - Rp " + nf.format(getHarga()) + " [Stok: " + stok + "]";
    }
}
