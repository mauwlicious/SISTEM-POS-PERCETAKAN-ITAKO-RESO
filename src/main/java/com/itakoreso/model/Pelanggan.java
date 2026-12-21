package com.itakoreso.model;

public class Pelanggan {
    private int idPelanggan;
    private String namaPelanggan;
    private String nomorTelepon;
    private String alamat;

    public Pelanggan() {
        this.alamat = "-";
    }

    public Pelanggan(int idPelanggan, String namaPelanggan, String nomorTelepon) {
        this(idPelanggan, namaPelanggan, nomorTelepon, "-");
    }

    public Pelanggan(int idPelanggan, String namaPelanggan, String nomorTelepon, String alamat) {
        setIdPelanggan(idPelanggan);
        setNamaPelanggan(namaPelanggan);
        setNomorTelepon(nomorTelepon);
        setAlamat(alamat);
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(int idPelanggan) {
        if (idPelanggan < 0) {
            throw new IllegalArgumentException("ID pelanggan tidak boleh negatif.");
        }
        this.idPelanggan = idPelanggan;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        if (namaPelanggan == null || namaPelanggan.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pelanggan wajib diisi.");
        }
        this.namaPelanggan = namaPelanggan.trim();
    }

    public String getNomorTelepon() {
        return nomorTelepon;
    }

    public void setNomorTelepon(String nomorTelepon) {
        if (nomorTelepon == null || nomorTelepon.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor telepon pelanggan wajib diisi.");
        }
        this.nomorTelepon = nomorTelepon.trim();
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = (alamat == null || alamat.trim().isEmpty()) ? "-" : alamat.trim();
    }

    public void tambahPelanggan() {
        System.out.println("Menyiapkan data pelanggan: " + namaPelanggan);
    }

    public String getDetailPelanggan() {
        return String.format("[%d] %s | Telp: %s | Alamat: %s",
                idPelanggan, namaPelanggan, nomorTelepon, alamat);
    }

    @Override
    public String toString() {
        return namaPelanggan + " (" + nomorTelepon + ")";
    }

    
}
