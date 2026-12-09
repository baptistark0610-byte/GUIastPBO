package com.sparepart.model;

import java.time.Year;

/**
 * Entitas Kendaraan milik Pelanggan.
 */
public class Kendaraan implements Validatable {

    private int idKendaraan;
    private int idPelanggan;
    private String namaPelanggan; // Untuk tampilan relasi
    private String noPolisi;
    private String merkMobil;
    private String tipeMobil;
    private int tahun;

    public Kendaraan() {
    }

    public Kendaraan(int idKendaraan, int idPelanggan, String noPolisi, String merkMobil, String tipeMobil, int tahun) {
        this.idKendaraan = idKendaraan;
        this.idPelanggan = idPelanggan;
        this.noPolisi = noPolisi;
        this.merkMobil = merkMobil;
        this.tipeMobil = tipeMobil;
        this.tahun = tahun;
    }

    public int getIdKendaraan() {
        return idKendaraan;
    }

    public void setIdKendaraan(int idKendaraan) {
        this.idKendaraan = idKendaraan;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(int idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public String getNoPolisi() {
        return noPolisi;
    }

    public void setNoPolisi(String noPolisi) {
        this.noPolisi = noPolisi;
    }

    public String getMerkMobil() {
        return merkMobil;
    }

    public void setMerkMobil(String merkMobil) {
        this.merkMobil = merkMobil;
    }

    public String getTipeMobil() {
        return tipeMobil;
    }

    public void setTipeMobil(String tipeMobil) {
        this.tipeMobil = tipeMobil;
    }

    public int getTahun() {
        return tahun;
    }

    public void setTahun(int tahun) {
        this.tahun = tahun;
    }

    @Override
    public boolean isValid() {
        return getValidationMessage().isEmpty();
    }

    @Override
    public String getValidationMessage() {
        if (idPelanggan <= 0) {
            return "Pemilik (Pelanggan) harus dipilih!";
        }
        if (noPolisi == null || noPolisi.trim().isEmpty()) {
            return "Nomor Polisi tidak boleh kosong!";
        }
        if (merkMobil == null || merkMobil.trim().isEmpty()) {
            return "Merk mobil tidak boleh kosong!";
        }
        if (tipeMobil == null || tipeMobil.trim().isEmpty()) {
            return "Tipe mobil tidak boleh kosong!";
        }
        int currentYear = Year.now().getValue();
        if (tahun < 1950 || tahun > currentYear + 1) {
            return "Tahun kendaraan tidak valid (1950 - " + (currentYear + 1) + ")!";
        }
        return "";
    }

    @Override
    public String toString() {
        String pemilik = (namaPelanggan != null && !namaPelanggan.isEmpty()) ? " | Pemilik: " + namaPelanggan : "";
        return noPolisi + " - " + merkMobil + " " + tipeMobil + " (" + tahun + ")" + pemilik;
    }
}
