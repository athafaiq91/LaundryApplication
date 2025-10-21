package com.laundry.laundryapplication.model;

public class Pelanggan {
    private int idPelanggan;
    private String namaPelanggan;
    private String noTelepon;

    public Pelanggan(int idPelanggan, String namaPelanggan, String noTelepon) {
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
        this.noTelepon = noTelepon;
    }

    // --- Getters ---
    public int getIdPelanggan() {
        return idPelanggan;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    // Method ini SANGAT PENTING untuk ComboBox
    // Ini menentukan teks apa yang akan tampil di ComboBox
    @Override
    public String toString() {
        return namaPelanggan + " (" + noTelepon + ")";
    }
}
