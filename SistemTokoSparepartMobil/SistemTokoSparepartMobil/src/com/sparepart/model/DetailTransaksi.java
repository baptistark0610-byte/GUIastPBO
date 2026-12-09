package com.sparepart.model;

/**
 * Entitas DetailTransaksi yang menyimpan rincian item (Sparepart atau JasaService) dalam satu nota.
 */
public class DetailTransaksi {

    private int idDetail;
    private int idTransaksi;
    private String jenisItem; // "SPAREPART" atau "JASA"
    private Integer idSparepart;
    private Integer idJasa;
    private String kodeItem;
    private String namaItem;
    private int qty;
    private double hargaSatuan;
    private double subtotalItem;
    private boolean freePromo;

    public DetailTransaksi() {
    }

    /**
     * Constructor polimorfik yang menerima objek ItemTransaksi (bisa Sparepart maupun JasaService).
     */
    public DetailTransaksi(ItemTransaksi item, int qty) {
        this.jenisItem = item.getJenisItem();
        this.kodeItem = item.getKode();
        this.namaItem = item.getNama();
        this.qty = qty;
        this.hargaSatuan = item.getHarga();
        this.subtotalItem = item.hitungSubtotal(qty); // Polymorphic call
        this.freePromo = false;

        if (item instanceof Sparepart) {
            this.idSparepart = item.getId();
            this.idJasa = null;
        } else if (item instanceof JasaService) {
            this.idJasa = item.getId();
            this.idSparepart = null;
        }
    }

    public int getIdDetail() {
        return idDetail;
    }

    public void setIdDetail(int idDetail) {
        this.idDetail = idDetail;
    }

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(int idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public String getJenisItem() {
        return jenisItem;
    }

    public void setJenisItem(String jenisItem) {
        this.jenisItem = jenisItem;
    }

    public Integer getIdSparepart() {
        return idSparepart;
    }

    public void setIdSparepart(Integer idSparepart) {
        this.idSparepart = idSparepart;
    }

    public Integer getIdJasa() {
        return idJasa;
    }

    public void setIdJasa(Integer idJasa) {
        this.idJasa = idJasa;
    }

    public String getKodeItem() {
        return kodeItem;
    }

    public void setKodeItem(String kodeItem) {
        this.kodeItem = kodeItem;
    }

    public String getNamaItem() {
        return namaItem;
    }

    public void setNamaItem(String namaItem) {
        this.namaItem = namaItem;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
        this.subtotalItem = this.hargaSatuan * qty;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(double hargaSatuan) {
        this.hargaSatuan = hargaSatuan;
    }

    public double getSubtotalItem() {
        return subtotalItem;
    }

    public void setSubtotalItem(double subtotalItem) {
        this.subtotalItem = subtotalItem;
    }

    public boolean isFreePromo() {
        return freePromo;
    }

    public void setFreePromo(boolean freePromo) {
        this.freePromo = freePromo;
    }
}
