package com.itakoreso.model;

public class Admin extends Akun {

    public Admin() {
        super();
        setRole("Admin");
    }

    public Admin(int idPengguna, String namaPengguna, String username, String kataSandi) {
        super(idPengguna, namaPengguna, username, kataSandi, "Admin");
    }

    public void kelolaLayanan() {
        System.out.println("Admin [" + getUsername() + "] mengakses modul Kelola Layanan.");
    }

    public void kelolaPengguna() {
        System.out.println("Admin [" + getUsername() + "] mengakses modul Kelola Pengguna.");
    }

    @Override
    public void tampilProfil() {
        System.out.println("=== PROFIL ADMIN ===");
        System.out.println("ID       : " + getIdPengguna());
        System.out.println("Nama     : " + getNamaPengguna());
        System.out.println("Username : " + getUsername());
        System.out.println("Peran    : " + getRole());
    }

    @Override
    public String getInfoProfil() {
        return String.format("[ADMIN] %s (@%s) | ID: %d", getNamaPengguna(), getUsername(), getIdPengguna());
    }
}
