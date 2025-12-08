package com.laundry.laundryapplication.model;

public class Layanan {
    private final int idLayanan;
    private final String namaLayanan;
    private final double hargaPerKilo;
    private final int estimasiHari;

    public Layanan(int idLayanan, String namaLayanan, double hargaPerKilo, int estimasiHari) {
        this.idLayanan = idLayanan;
        this.namaLayanan = namaLayanan;
        this.hargaPerKilo = hargaPerKilo;
        this.estimasiHari = estimasiHari;
    }

    public int getIdLayanan() {
        return idLayanan;
    }

    public String getNamaLayanan() {
        return namaLayanan;
    }

    public double getHargaPerKilo() {
        return hargaPerKilo;
    }

    public int getEstimasiHari() {
        return estimasiHari;
    }

    @Override
    public String toString() {
        java.text.NumberFormat currencyFormat = java.text.NumberFormat.getCurrencyInstance(java.util.Locale.of("id", "ID"));
        currencyFormat.setMaximumFractionDigits(0);
        return namaLayanan + " (" + currencyFormat.format(hargaPerKilo) + "/kg)";
    }
}