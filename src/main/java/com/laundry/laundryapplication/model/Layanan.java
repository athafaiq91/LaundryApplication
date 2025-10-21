package com.laundry.laundryapplication.model;

public class Layanan {
    private int idLayanan;
    private String namaLayanan;
    private double hargaPerKilo;
    private int estimasiHari;

    public Layanan(int idLayanan, String namaLayanan, double hargaPerKilo, int estimasiHari) {
        this.idLayanan = idLayanan;
        this.namaLayanan = namaLayanan;
        this.hargaPerKilo = hargaPerKilo;
        this.estimasiHari = estimasiHari;
    }

    // --- Getters ---
    public int getIdLayanan() {
        return idLayanan;
    }

    public double getHargaPerKilo() {
        return hargaPerKilo;
    }

    public int getEstimasiHari() {
        return estimasiHari;
    }

    // Penting untuk ComboBox
    @Override
    public String toString() {
        return namaLayanan + " (Rp " + hargaPerKilo + "/kg)";
    }
}
