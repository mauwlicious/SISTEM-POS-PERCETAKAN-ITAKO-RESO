package com.itakoreso.model;

public class Layanan {
    private int idLayanan;
    private String namaLayanan;
    private String deskripsi;
    private double harga;

    public Layanan() {
        this.deskripsi = "-";
    }

    public Layanan(int idLayanan, String namaLayanan, double harga) {
        this(idLayanan, namaLayanan, "-", harga);
    }

    public Layanan(int idLayanan, String namaLayanan, String deskripsi, double harga) {
        setIdLayanan(idLayanan);
        setNamaLayanan(namaLayanan);
        setDeskripsi(deskripsi);
        setHarga(harga);
    }

    public int getIdLayanan() {
        return idLayanan;
    }

    public void setIdLayanan(int idLayanan) {
        if (idLayanan < 0) {
            throw new IllegalArgumentException("ID layanan tidak boleh negatif.");
        }
        this.idLayanan = idLayanan;
    }

    public String getNamaLayanan() {
        return namaLayanan;
    }

    public void setNamaLayanan(String namaLayanan) {
        if (namaLayanan == null || namaLayanan.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama layanan wajib diisi.");
        }
        this.namaLayanan = namaLayanan.trim();
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = (deskripsi == null || deskripsi.trim().isEmpty()) ? "-" : deskripsi.trim();
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        if (Double.isNaN(harga) || Double.isInfinite(harga) || harga < 0) {
            throw new IllegalArgumentException("Harga layanan tidak boleh negatif.");
        }
        this.harga = harga;
    }

    public String getDetailLayanan() {
        return String.format("[%d] %s - Rp %.2f (%s)",
                idLayanan, namaLayanan, harga, deskripsi);
    }

    @Override
    public String toString() {
        return String.format("%s - Rp %,.0f", namaLayanan, harga);
    }
}
