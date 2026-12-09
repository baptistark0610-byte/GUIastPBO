package com.sparepart.model;

import java.time.LocalDate;

/**
 * Subclass dari Person (Inheritance) yang merepresentasikan Pelanggan.
 * Pelanggan didaftarkan sekali (termasuk tanggal lahir jika ada), bukan diinput ulang tiap transaksi.
 */
public class Pelanggan extends Person {

    private String noHp;
    private String alamat;
    private LocalDate tanggalLahir; // Opsional (boleh null)

    public Pelanggan() {
        super();
    }

    public Pelanggan(int id, String nama, String noHp, String alamat, LocalDate tanggalLahir) {
        super(id, nama);
        this.noHp = noHp;
        this.alamat = alamat;
        this.tanggalLahir = tanggalLahir;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public LocalDate getTanggalLahir() {
        return tanggalLahir;
    }

    public void setTanggalLahir(LocalDate tanggalLahir) {
        this.tanggalLahir = tanggalLahir;
    }

    @Override
    public String getRoleInfo() {
        return "Pelanggan: " + getNama() + " (" + noHp + ")";
    }

    @Override
    public boolean isValid() {
        return getValidationMessage().isEmpty();
    }

    @Override
    public String getValidationMessage() {
        if (getNama() == null || getNama().trim().isEmpty()) {
            return "Nama pelanggan tidak boleh kosong!";
        }
        if (noHp == null || noHp.trim().isEmpty()) {
            return "Nomor HP tidak boleh kosong!";
        }
        if (!noHp.trim().matches("[0-9+]{8,15}")) {
            return "Format Nomor HP tidak valid (8-15 digit angka)!";
        }
        if (alamat == null || alamat.trim().isEmpty()) {
            return "Alamat pelanggan tidak boleh kosong!";
        }
        if (tanggalLahir != null && tanggalLahir.isAfter(LocalDate.now())) {
            return "Tanggal lahir tidak boleh melebihi hari ini!";
        }
        return "";
    }

    @Override
    public String toString() {
        return getId() + " - " + getNama() + " (" + noHp + ")";
    }
}
