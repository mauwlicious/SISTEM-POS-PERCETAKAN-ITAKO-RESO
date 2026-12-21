package com.itakoreso.model;

public class Detail_Pesanan {
    private int idDetail;
    private int idPesanan;
    private Layanan layanan;
    private int jumlah;
    private double hargaSatuan;
    private double subtotal;

    public Detail_Pesanan() {
    }

    public Detail_Pesanan(int idDetail, Layanan layanan, int jumlah, double hargaSatuan) {
        setIdDetail(idDetail);
        setLayanan(layanan);
        setJumlah(jumlah);
        setHargaSatuan(hargaSatuan);
        hitungSubtotal();
    }

    public Detail_Pesanan(int idDetail, int idPesanan, Layanan layanan, int jumlah, double hargaSatuan, double subtotal) {
        setIdDetail(idDetail);
        setIdPesanan(idPesanan);
        setLayanan(layanan);
        setJumlah(jumlah);
        setHargaSatuan(hargaSatuan);
        this.subtotal = subtotal;
    }

    // ---> TEMPEL DI BAWAH CONSTRUCTOR TERAKHIR <---
    public Detail_Pesanan(Layanan layanan, int jumlah) {
        this();
        this.layanan = layanan;
        this.jumlah = jumlah;
        if (layanan != null) {
            this.hargaSatuan = layanan.getHarga();
        }
        hitungSubtotal();
    }

    public int getIdDetail() {
        return idDetail;
    }

    public void setIdDetail(int idDetail) {
        if (idDetail < 0) {
            throw new IllegalArgumentException("ID detail tidak boleh negatif.");
        }
        this.idDetail = idDetail;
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

    public Layanan getLayanan() {
        return layanan;
    }

    public void setLayanan(Layanan layanan) {
        if (layanan == null) {
            throw new IllegalArgumentException("Layanan wajib dipilih.");
        }
        this.layanan = layanan;
        if (this.hargaSatuan == 0) {
            this.hargaSatuan = layanan.getHarga();
        }
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah cetak harus lebih dari 0.");
        }
        this.jumlah = jumlah;
        hitungSubtotal();
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(double hargaSatuan) {
        if (Double.isNaN(hargaSatuan) || Double.isInfinite(hargaSatuan) || hargaSatuan < 0) {
            throw new IllegalArgumentException("Harga satuan tidak boleh negatif.");
        }
        this.hargaSatuan = hargaSatuan;
        hitungSubtotal();
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        if (Double.isNaN(subtotal) || Double.isInfinite(subtotal) || subtotal < 0) {
            throw new IllegalArgumentException("Subtotal tidak boleh negatif.");
        }
        this.subtotal = subtotal;
    }

    public double hitungSubtotal() {
        this.subtotal = this.jumlah * this.hargaSatuan;
        return this.subtotal;
    }

    // Helper opsional untuk memudahkan binding kolom TableView JavaFX
    public String getNamaLayanan() {
        return (layanan != null) ? layanan.getNamaLayanan() : "-";
    }

    @Override
    public String toString() {
        return String.format("%s x %d = Rp %,.0f", getNamaLayanan(), jumlah, subtotal);
    }
}