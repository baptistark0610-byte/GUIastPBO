package com.sparepart.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entitas Header Transaksi Penjualan Sparepart & Jasa Service.
 */
public class TransaksiService {

    private int idTransaksi;
    private String noNota;
    private int idKendaraan;
    private String infoKendaraan;
    private String namaPelanggan;
    private int idUser;
    private String namaPetugas;
    private LocalDate tanggalTransaksi;
    private double subtotal;
    private double diskonPromo;
    private double totalBayar;
    private String keteranganPromo;
    private List<DetailTransaksi> daftarDetail;

    public TransaksiService() {
        this.daftarDetail = new ArrayList<>();
    }

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(int idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public String getNoNota() {
        return noNota;
    }

    public void setNoNota(String noNota) {
        this.noNota = noNota;
    }

    public int getIdKendaraan() {
        return idKendaraan;
    }

    public void setIdKendaraan(int idKendaraan) {
        this.idKendaraan = idKendaraan;
    }

    public String getInfoKendaraan() {
        return infoKendaraan;
    }

    public void setInfoKendaraan(String infoKendaraan) {
        this.infoKendaraan = infoKendaraan;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public String getNamaPetugas() {
        return namaPetugas;
    }

    public void setNamaPetugas(String namaPetugas) {
        this.namaPetugas = namaPetugas;
    }

    public LocalDate getTanggalTransaksi() {
        return tanggalTransaksi;
    }

    public void setTanggalTransaksi(LocalDate tanggalTransaksi) {
        this.tanggalTransaksi = tanggalTransaksi;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getDiskonPromo() {
        return diskonPromo;
    }

    public void setDiskonPromo(double diskonPromo) {
        this.diskonPromo = diskonPromo;
    }

    public double getTotalBayar() {
        return totalBayar;
    }

    public void setTotalBayar(double totalBayar) {
        this.totalBayar = totalBayar;
    }

    public String getKeteranganPromo() {
        return keteranganPromo;
    }

    public void setKeteranganPromo(String keteranganPromo) {
        this.keteranganPromo = keteranganPromo;
    }

    public List<DetailTransaksi> getDaftarDetail() {
        return daftarDetail;
    }

    public void setDaftarDetail(List<DetailTransaksi> daftarDetail) {
        this.daftarDetail = daftarDetail;
    }
}
