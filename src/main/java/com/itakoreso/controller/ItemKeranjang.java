package com.itakoreso.controller;

import com.itakoreso.model.Layanan;

/**
 * Satu baris keranjang pada layar Transaksi POS (belum menjadi Detail_Pesanan).
 * Baru diubah menjadi Detail_Pesanan oleh KasirGateway saat transaksi diproses.
 */
public class ItemKeranjang {

    private final Layanan layanan;
    private int jumlah;

    public ItemKeranjang(Layanan layanan, int jumlah) {
        this.layanan = layanan;
        this.jumlah = jumlah;
    }

    public Layanan getLayanan() {
        return layanan;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void tambahJumlah(int tambahan) {
        this.jumlah += tambahan;
    }

    public String getNamaLayanan() {
        return layanan.getNamaLayanan();
    }

    public double getHargaSatuan() {
        return layanan.getHarga();
    }

    public double getSubtotal() {
        return layanan.getHarga() * jumlah;
    }
}
