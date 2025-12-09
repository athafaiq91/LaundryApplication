package com.laundry.laundryapplication.model;

import javafx.beans.property.*;

public class Transaksi {
    private final IntegerProperty idTransaksi;
    private final StringProperty nomorNota;
    private final StringProperty namaPelanggan;
    private final StringProperty namaLayanan;
    private final StringProperty status;
    private final StringProperty estimasiSelesai;
    private final StringProperty tanggalMasuk;
    private final DoubleProperty totalHarga;
    private final StringProperty catatan;

    public Transaksi(int idTransaksi, String nomorNota, String namaPelanggan, String namaLayanan, String status, String estimasiSelesai, String tanggalMasuk, double totalHarga, String catatan) {
        this.idTransaksi = new SimpleIntegerProperty(idTransaksi);
        this.nomorNota = new SimpleStringProperty(nomorNota);
        this.namaPelanggan = new SimpleStringProperty(namaPelanggan);
        this.namaLayanan = new SimpleStringProperty(namaLayanan);
        this.status = new SimpleStringProperty(status);
        this.estimasiSelesai = new SimpleStringProperty(estimasiSelesai);
        this.tanggalMasuk = new SimpleStringProperty(tanggalMasuk);
        this.totalHarga = new SimpleDoubleProperty(totalHarga);
        this.catatan = new SimpleStringProperty(catatan);
    }

    public int getIdTransaksi() { return idTransaksi.get(); }
    public String getStatus() { return status.get(); }
    public String getNamaPelanggan() { return namaPelanggan.get(); }
    public String getNamaLayanan() { return namaLayanan.get(); }
    public String getNomorNota() { return nomorNota.get(); }
    public String getEstimasiSelesai() { return estimasiSelesai.get(); }
    public String getTanggalMasuk() { return tanggalMasuk.get(); }
    public double getTotalHarga() { return totalHarga.get(); }
    public String getCatatan() { return catatan.get(); }
}