package com.sparepart.model;

/**
 * Abstract Class (Abstraction) untuk semua item yang dapat masuk ke transaksi
 * (Sparepart maupun JasaService).
 */
public abstract class ItemTransaksi implements Validatable {

    private int id;
    private String kode;
    private String nama;
    private double harga;

    public ItemTransaksi() {
    }

    public ItemTransaksi(int id, String kode, String nama, double harga) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.harga = harga;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        this.kode = kode;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        this.harga = harga;
    }

    // Abstract methods (Abstraction & Runtime Polymorphism)
    public abstract double hitungSubtotal(int qty);

    public abstract String getJenisItem();

    public abstract String getDeskripsiSingkat();

    // Method Overloading (Compile-time Polymorphism)
    public double hitungSubtotal(int qty, double potonganHarga) {
        double total = hitungSubtotal(qty) - potonganHarga;
        return Math.max(0, total);
    }
}
