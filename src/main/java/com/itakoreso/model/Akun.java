package com.itakoreso.model;

import java.util.Objects;

public abstract class Akun {
    private int idPengguna;
    private String namaPengguna;
    private String username;
    private String kataSandi;
    private String role;

    public Akun() {
    }

    public Akun(int idPengguna, String namaPengguna, String username, String kataSandi, String role) {
        setIdPengguna(idPengguna);
        setNamaPengguna(namaPengguna);
        setUsername(username);
        setKataSandi(kataSandi);
        setRole(role);
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        if (idPengguna < 0) {
            throw new IllegalArgumentException("ID pengguna tidak boleh negatif.");
        }
        this.idPengguna = idPengguna;
    }

    public String getNamaPengguna() {
        return namaPengguna;
    }

    public void setNamaPengguna(String namaPengguna) {
        if (namaPengguna == null || namaPengguna.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pengguna wajib diisi.");
        }
        this.namaPengguna = namaPengguna.trim();
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username wajib diisi.");
        }
        this.username = username.trim();
    }

    public String getKataSandi() {
        return kataSandi;
    }

    public void setKataSandi(String kataSandi) {
        if (kataSandi == null || kataSandi.trim().isEmpty()) {
            throw new IllegalArgumentException("Kata sandi wajib diisi.");
        }
        this.kataSandi = kataSandi;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Role/peran wajib diisi.");
        }
        this.role = role.trim();
    }

    public boolean verifikasiSandi(String inputSandi) {
        if (inputSandi == null || this.kataSandi == null) {
            return false;
        }
        return Objects.equals(this.kataSandi, inputSandi);
    }

    public void logout() {
        this.kataSandi = null;
    }

    public abstract void tampilProfil();

    public String getInfoProfil() {
        return String.format("%s (@%s) - %s", getNamaPengguna(), getUsername(), getRole());
    }
}
