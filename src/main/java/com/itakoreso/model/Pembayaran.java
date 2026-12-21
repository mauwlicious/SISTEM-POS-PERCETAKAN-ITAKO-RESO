package com.itakoreso.model;

import java.sql.Timestamp;

public class Pembayaran {
    private int idPembayaran;
    private int idPesanan;
    private Timestamp tanggalPembayaran;
    private String metodePembayaran;
    private double jumlahBayar;
    private double kembalian;
    private String statusPembayaran;

    public Pembayaran() {
        this.tanggalPembayaran = new Timestamp(System.currentTimeMillis());
        this.metodePembayaran = "Tunai";
        this.statusPembayaran = "Belum Lunas";
    }

    public Pembayaran(int idPembayaran, Timestamp tanggalPembayaran, String metodePembayaran,
                      double jumlahBayar, double kembalian, String statusPembayaran) {
        setIdPembayaran(idPembayaran);
        setTanggalPembayaran(tanggalPembayaran);
        setMetodePembayaran(metodePembayaran);
        setJumlahBayar(jumlahBayar);
        setKembalian(kembalian);
        setStatusPembayaran(statusPembayaran);
    }

    public Pembayaran(int idPembayaran, int idPesanan, Timestamp tanggalPembayaran, String metodePembayaran,
                      double jumlahBayar, double kembalian, String statusPembayaran) {
        this(idPembayaran, tanggalPembayaran, metodePembayaran, jumlahBayar, kembalian, statusPembayaran);
        setIdPesanan(idPesanan);
    }

    // ---> TEMPEL DI BAWAH CONSTRUCTOR TERAKHIR <---
    public Pembayaran(String metodePembayaran, double jumlahBayar, double kembalian, String statusPembayaran) {
        this(0, new java.sql.Timestamp(System.currentTimeMillis()), metodePembayaran, jumlahBayar, kembalian, statusPembayaran);
    }

    public int getIdPembayaran() {
        return idPembayaran;
    }

    public void setIdPembayaran(int idPembayaran) {
        if (idPembayaran < 0) {
            throw new IllegalArgumentException("ID pembayaran tidak boleh negatif.");
        }
        this.idPembayaran = idPembayaran;
    }

    public int getIdPesanan() {
        return idPesanan;
    }

    public void setIdPesanan(int idPesanan) {
        if (idPesanan < 0) {
            throw new IllegalArgumentException("ID pesanan tidak boleh negatif.");
        }
        this.idPesanan = idPesanan;
    }

    public Timestamp getTanggalPembayaran() {
        return tanggalPembayaran;
    }

    public void setTanggalPembayaran(Timestamp tanggalPembayaran) {
        this.tanggalPembayaran = (tanggalPembayaran == null)
                ? new Timestamp(System.currentTimeMillis())
                : tanggalPembayaran;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public void setMetodePembayaran(String metodePembayaran) {
        if (metodePembayaran == null || metodePembayaran.trim().isEmpty()) {
            throw new IllegalArgumentException("Metode pembayaran wajib dipilih.");
        }
        String m = metodePembayaran.trim();
        if (!m.equalsIgnoreCase("Tunai") && !m.equalsIgnoreCase("QRIS") && !m.equalsIgnoreCase("Transfer")) {
            throw new IllegalArgumentException("Metode pembayaran harus berupa Tunai, QRIS, atau Transfer.");
        }
        this.metodePembayaran = m.equalsIgnoreCase("QRIS") ? "QRIS"
                : (m.equalsIgnoreCase("Transfer") ? "Transfer" : "Tunai");
    }

    public double getJumlahBayar() {
        return jumlahBayar;
    }

    public void setJumlahBayar(double jumlahBayar) {
        if (Double.isNaN(jumlahBayar) || Double.isInfinite(jumlahBayar) || jumlahBayar < 0) {
            throw new IllegalArgumentException("Jumlah bayar tidak boleh negatif.");
        }
        this.jumlahBayar = jumlahBayar;
    }

    public double getKembalian() {
        return kembalian;
    }

    public void setKembalian(double kembalian) {
        if (Double.isNaN(kembalian) || Double.isInfinite(kembalian) || kembalian < 0) {
            throw new IllegalArgumentException("Kembalian tidak boleh negatif.");
        }
        this.kembalian = kembalian;
    }

    public String getStatusPembayaran() {
        return statusPembayaran;
    }

    public void setStatusPembayaran(String statusPembayaran) {
        if (statusPembayaran == null || statusPembayaran.trim().isEmpty()) {
            throw new IllegalArgumentException("Status pembayaran wajib diisi.");
        }
        this.statusPembayaran = statusPembayaran.trim();
    }

    /**
     * Menghitung kembalian sekaligus menentukan status pembayaran:
     * - Non-tunai (QRIS/Transfer): kembalian selalu 0.
     * - Tunai dengan jumlahBayar >= totalTagihan: kembalian = jumlahBayar - totalTagihan, status = 'Lunas'.
     * - jumlahBayar > 0 dan < totalTagihan: kembalian = 0, status = 'DP'.
     * - jumlahBayar == 0: status = 'Belum Lunas'.
     */
    public double hitungKembalian(double totalTagihan) {
        if (totalTagihan < 0) {
            throw new IllegalArgumentException("Total tagihan tidak boleh negatif.");
        }

        if (this.jumlahBayar >= totalTagihan && totalTagihan > 0) {
            this.statusPembayaran = "Lunas";
            if ("Tunai".equalsIgnoreCase(this.metodePembayaran)) {
                this.kembalian = this.jumlahBayar - totalTagihan;
            } else {
                this.kembalian = 0;
            }
        } else if (this.jumlahBayar > 0 && this.jumlahBayar < totalTagihan) {
            this.statusPembayaran = "DP";
            this.kembalian = 0;
        } else {
            this.statusPembayaran = "Belum Lunas";
            this.kembalian = 0;
        }
        return this.kembalian;
    }

    public boolean prosesPembayaran() {
        return this.jumlahBayar > 0 && this.metodePembayaran != null && !this.metodePembayaran.isEmpty();
    }

    @Override
    public String toString() {
        return String.format("%s | Rp %,.0f | Kembalian: Rp %,.0f | %s",
                metodePembayaran, jumlahBayar, kembalian, statusPembayaran);
    }
}