package com.itakoreso.controller;

import java.util.List;

/**
 * Data siap-tampil untuk layar Daftar Pesanan. Dibuat oleh KasirGateway dari objek Pesanan,
 * sehingga controller tidak bergantung langsung pada getter kelas model.
 */
public record PesananRow(
        int id,
        String tanggal,
        String pelanggan,
        String status,
        double total,
        double terbayar,
        List<Detail> detail,
        List<Bayar> pembayaran) {

    public record Detail(String layanan, double hargaSatuan, int jumlah, double subtotal) {
    }

    public record Bayar(String tanggal, String metode, double jumlah, double kembalian, String status) {
    }

    public double sisa() {
        return Math.max(0, total - terbayar);
    }

    public boolean lunas() {
        return sisa() <= 0.0001;
    }

    /** Status pembayaran turunan: Belum Bayar / DP / Lunas. */
    public String statusBayar() {
        if (terbayar <= 0) {
            return "Belum Bayar";
        }
        return lunas() ? "Lunas" : "DP";
    }
}
