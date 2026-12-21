package com.itakoreso.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.itakoreso.config.DatabaseConnection;
import com.itakoreso.model.Admin;
import com.itakoreso.model.Akun;
import com.itakoreso.model.Kasir;

public class AkunDAO {

    public Akun login(String username, String password) throws SQLException {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username tidak boleh kosong.");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Kata sandi tidak boleh kosong.");
        }

        String sql = "SELECT id_pengguna, nama_pengguna, username, password, peran " +
                     "FROM pengguna WHERE username = ? AND password = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username.trim());
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToAkun(rs);
                }
            }
        }
        return null;
    }

    public List<Akun> getAll() throws SQLException {
        List<Akun> daftarAkun = new ArrayList<>();
        String sql = "SELECT id_pengguna, nama_pengguna, username, password, peran " +
                     "FROM pengguna ORDER BY id_pengguna ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                daftarAkun.add(mapRowToAkun(rs));
            }
        }
        return daftarAkun;
    }

    public boolean insert(Akun akun) throws SQLException {
        validasiAkun(akun, false);

        String sql = "INSERT INTO pengguna (nama_pengguna, username, password, peran) " +
                     "VALUES (?, ?, ?, ?) RETURNING id_pengguna";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, akun.getNamaPengguna().trim());
            stmt.setString(2, akun.getUsername().trim());
            stmt.setString(3, akun.getKataSandi());
            stmt.setString(4, normalisasiPeran(akun.getRole()));

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    akun.setIdPengguna(rs.getInt("id_pengguna"));
                    return true;
                }
            }
        }
        return false;
    }

    public boolean update(Akun akun) throws SQLException {
        validasiAkun(akun, true);

        String sql = "UPDATE pengguna SET nama_pengguna = ?, username = ?, password = ?, peran = ? " +
                     "WHERE id_pengguna = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, akun.getNamaPengguna().trim());
            stmt.setString(2, akun.getUsername().trim());
            stmt.setString(3, akun.getKataSandi());
            stmt.setString(4, normalisasiPeran(akun.getRole()));
            stmt.setInt(5, akun.getIdPengguna());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean update(Akun akun, boolean ubahPassword) throws SQLException {
        if (ubahPassword) {
            return update(akun);
        }

        if (akun == null) {
            throw new IllegalArgumentException("Data akun tidak boleh null.");
        }
        if (akun.getIdPengguna() <= 0) {
            throw new IllegalArgumentException("ID pengguna harus lebih dari 0.");
        }
        if (akun.getNamaPengguna() == null || akun.getNamaPengguna().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pengguna wajib diisi.");
        }
        if (akun.getUsername() == null || akun.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("Username wajib diisi.");
        }
        String peranValid = normalisasiPeran(akun.getRole());

        String sql = "UPDATE pengguna SET nama_pengguna = ?, username = ?, peran = ? " +
                     "WHERE id_pengguna = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, akun.getNamaPengguna().trim());
            stmt.setString(2, akun.getUsername().trim());
            stmt.setString(3, peranValid);
            stmt.setInt(4, akun.getIdPengguna());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int idPengguna) throws SQLException {
        if (idPengguna <= 0) {
            throw new IllegalArgumentException("ID pengguna tidak valid untuk dihapus.");
        }

        String sql = "DELETE FROM pengguna WHERE id_pengguna = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idPengguna);
            return stmt.executeUpdate() > 0;
        }
    }

    private Akun mapRowToAkun(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_pengguna");
        String nama = rs.getString("nama_pengguna");
        String user = rs.getString("username");
        String pass = rs.getString("password");
        String peran = rs.getString("peran");

        if (peran != null && peran.equalsIgnoreCase("Admin")) {
            return new Admin(id, nama, user, pass);
        }
        return new Kasir(id, nama, user, pass);
    }

    private String normalisasiPeran(String role) {
        if (role == null) {
            throw new IllegalArgumentException("Peran wajib diisi.");
        }
        if ("admin".equalsIgnoreCase(role.trim())) {
            return "Admin";
        }
        if ("kasir".equalsIgnoreCase(role.trim())) {
            return "Kasir";
        }
        throw new IllegalArgumentException("Peran harus berupa 'Admin' atau 'Kasir'.");
    }

    private void validasiAkun(Akun akun, boolean wajibIdPositif) {
        if (akun == null) {
            throw new IllegalArgumentException("Data akun tidak boleh null.");
        }
        if (wajibIdPositif && akun.getIdPengguna() <= 0) {
            throw new IllegalArgumentException("ID pengguna harus lebih dari 0.");
        }
        if (akun.getNamaPengguna() == null || akun.getNamaPengguna().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pengguna wajib diisi.");
        }
        if (akun.getUsername() == null || akun.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("Username wajib diisi.");
        }
        if (akun.getKataSandi() == null || akun.getKataSandi().trim().isEmpty()) {
            throw new IllegalArgumentException("Kata sandi wajib diisi.");
        }
        normalisasiPeran(akun.getRole());
    }
}
