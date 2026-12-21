package com.itakoreso.model;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class Pesanan {
    private int idPesanan;
    private Date tanggalPesanan;
    private String statusPesanan;
    private double totalHarga;
    private List<Detail_Pesanan> daftarDetailPesanan;
    private List<Pembayaran> daftarPembayaran;
    private Pelanggan pelanggan;
    private Kasir kasir;

    public Pesanan() {
        this.tanggalPesanan = new Date(System.currentTimeMillis());
        this.statusPesanan = "Pending";
        this.daftarDetailPesanan = new ArrayList<>();
        this.daftarPembayaran = new ArrayList<>();
    }

    public Pesanan(int idPesanan, Date tanggalPesanan, String statusPesanan, double totalHarga,
                   Pelanggan pelanggan, Kasir kasir) {
        this();
        setIdPesanan(idPesanan);
        setTanggalPesanan(tanggalPesanan);
        setStatusPesanan(statusPesanan);
        setTotalHarga(totalHarga);
        setPelanggan(pelanggan);
        setKasir(kasir);

        
    }

    public Pesanan(Pelanggan pelanggan, Kasir kasir) {
        this();
        setPelanggan(pelanggan);
        setKasir(kasir);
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

    public Date getTanggalPesanan() {
        return tanggalPesanan;
    }

    public void setTanggalPesanan(Date tanggalPesanan) {
        this.tanggalPesanan = (tanggalPesanan == null)
                ? new Date(System.currentTimeMillis())
                : tanggalPesanan;
    }

    public String getStatusPesanan() {
        return statusPesanan;
    }

    public void setStatusPesanan(String statusPesanan) {
        if (statusPesanan == null || statusPesanan.trim().isEmpty()) {
            throw new IllegalArgumentException("Status pesanan wajib diisi.");
        }
        this.statusPesanan = statusPesanan.trim();
    }

    public double getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(double totalHarga) {
        if (Double.isNaN(totalHarga) || Double.isInfinite(totalHarga) || totalHarga < 0) {
            throw new IllegalArgumentException("Total harga tidak boleh negatif.");
        }
        this.totalHarga = totalHarga;
    }

    public List<Detail_Pesanan> getDaftarDetailPesanan() {
        return daftarDetailPesanan;
    }

    public void setDaftarDetailPesanan(List<Detail_Pesanan> daftarDetailPesanan) {
        this.daftarDetailPesanan = (daftarDetailPesanan == null) ? new ArrayList<>() : daftarDetailPesanan;
        hitungTotalHarga();
    }

    public List<Pembayaran> getDaftarPembayaran() {
        return daftarPembayaran;
    }

    public void setDaftarPembayaran(List<Pembayaran> daftarPembayaran) {
        this.daftarPembayaran = (daftarPembayaran == null) ? new ArrayList<>() : daftarPembayaran;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        this.pelanggan = pelanggan;
    }

    public Kasir getKasir() {
        return kasir;
    }

    public void setKasir(Kasir kasir) {
        this.kasir = kasir;
    }

    public void tambahDetail(Detail_Pesanan detail) {
        if (detail == null) {
            throw new IllegalArgumentException("Detail pesanan tidak boleh null.");
        }
        detail.hitungSubtotal();
        this.daftarDetailPesanan.add(detail);
        hitungTotalHarga();
    }

    public void tambahPembayaran(Pembayaran pembayaran) {
        if (pembayaran == null) {
            throw new IllegalArgumentException("Data pembayaran tidak boleh null.");
        }
        this.daftarPembayaran.add(pembayaran);
    }

    public double hitungTotalHarga() {
        double total = 0;
        for (Detail_Pesanan detail : daftarDetailPesanan) {
            total += detail.hitungSubtotal();
        }
        this.totalHarga = total;
        return this.totalHarga;
    }

    public void ubahStatus(String status) {
        setStatusPesanan(status);
    }

    /**
     * Menghitung total uang yang sudah dibayarkan secara efektif
     * (jumlah_bayar dikurangi kembalian untuk setiap riwayat pembayaran).
     */
    public double getTotalTerbayar() {
        double totalBayar = 0;
        for (Pembayaran p : daftarPembayaran) {
            totalBayar += (p.getJumlahBayar() - p.getKembalian());
        }
        return totalBayar;
    }

    public double getSisaTagihan() {
        double sisa = this.totalHarga - getTotalTerbayar();
        return Math.max(sisa, 0);
    }

    public String getStatusPembayaranTerakhir() {
        if (daftarPembayaran == null || daftarPembayaran.isEmpty()) {
            return "Belum Lunas";
        }
        return daftarPembayaran.get(daftarPembayaran.size() - 1).getStatusPembayaran();
    }

    @Override
    public String toString() {
        String namaPel = (pelanggan != null) ? pelanggan.getNamaPelanggan() : "-";
        return String.format("#%d | %s | %s | Rp %,.0f", idPesanan, namaPel, statusPesanan, totalHarga);
    }
}