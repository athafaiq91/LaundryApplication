package com.laundry.laundryapplication.model;

public class Pelanggan {
    private final int idPelanggan;
    private final String namaPelanggan;
    private final String noTelepon;

    public Pelanggan(int idPelanggan, String namaPelanggan, String noTelepon) {
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
        this.noTelepon = noTelepon;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    @Override
    public String toString() {
        return namaPelanggan + " (" + noTelepon + ")";
    }
}