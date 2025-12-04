package com.laundry.laundryapplication.model;

import javafx.beans.property.*;

public class Transaksi {
    private final IntegerProperty idTransaksi;
    private final StringProperty nomorNota;
    private final StringProperty namaPelanggan;
    private final StringProperty status;
    private final StringProperty estimasiSelesai;
    private final StringProperty tanggalMasuk;
    private final DoubleProperty totalHarga;

    public Transaksi(int idTransaksi, String nomorNota, String namaPelanggan, String status, String estimasiSelesai, String tanggalMasuk, double totalHarga) {
        this.idTransaksi = new SimpleIntegerProperty(idTransaksi);
        this.nomorNota = new SimpleStringProperty(nomorNota);
        this.namaPelanggan = new SimpleStringProperty(namaPelanggan);
        this.status = new SimpleStringProperty(status);
        this.estimasiSelesai = new SimpleStringProperty(estimasiSelesai);
        this.tanggalMasuk = new SimpleStringProperty(tanggalMasuk);
        this.totalHarga = new SimpleDoubleProperty(totalHarga);
    }

    public int getIdTransaksi() { return idTransaksi.get(); }
    public StringProperty nomorNotaProperty() { return nomorNota; }
    public StringProperty namaPelangganProperty() { return namaPelanggan; }
    public StringProperty statusProperty() { return status; }
    public StringProperty estimasiSelesaiProperty() { return estimasiSelesai; }
    public StringProperty tanggalMasukProperty() { return tanggalMasuk; }
    public DoubleProperty totalHargaProperty() { return totalHarga; }

    public String getStatus() { return status.get(); }
    public String getNamaPelanggan() { return namaPelanggan.get(); }
    public String getNomorNota() { return nomorNota.get(); }

    public String getEstimasiSelesai() {
        return estimasiSelesai.get();
    }

    public String getTanggalMasuk() {
        return tanggalMasuk.get();
    }

    public double getTotalHarga() {
        return totalHarga.get();
    }
}
