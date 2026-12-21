package com.itakoreso.model;

public class Kasir extends Akun {

    public Kasir() {
        super();
        setRole("Kasir");
    }

    public Kasir(int idPengguna, String namaPengguna, String username, String kataSandi) {
        super(idPengguna, namaPengguna, username, kataSandi, "Kasir");
    }

    public void buatPesanan() {
        System.out.println("Kasir [" + getUsername() + "] membuat pesanan baru.");
    }

    public void prosesPembayaran() {
        System.out.println("Kasir [" + getUsername() + "] memproses pembayaran pesanan.");
    }

    @Override
    public void tampilProfil() {
        System.out.println("=== PROFIL KASIR ===");
        System.out.println("ID       : " + getIdPengguna());
        System.out.println("Nama     : " + getNamaPengguna());
        System.out.println("Username : " + getUsername());
        System.out.println("Peran    : " + getRole());
    }

    @Override
    public String getInfoProfil() {
        return String.format("[KASIR] %s (@%s) | ID: %d", getNamaPengguna(), getUsername(), getIdPengguna());
    }
}
