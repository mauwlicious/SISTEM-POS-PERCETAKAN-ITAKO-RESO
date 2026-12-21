package com.itakoreso.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.itakoreso.config.DatabaseConnection;
import com.itakoreso.model.Pelanggan;

public class PelangganDAO {

    public List<Pelanggan> getAll() throws SQLException {
        List<Pelanggan> daftarPelanggan = new ArrayList<>();
        String sql = "SELECT id_pelanggan, nama_pelanggan, no_telp " +
                     "FROM pelanggan ORDER BY id_pelanggan ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                daftarPelanggan.add(mapRowToPelanggan(rs));
            }
        }
        return daftarPelanggan;
    }

    public Pelanggan getById(int idPelanggan) throws SQLException {
        if (idPelanggan <= 0) {
            throw new IllegalArgumentException("ID pelanggan harus lebih dari 0.");
        }

        String sql = "SELECT id_pelanggan, nama_pelanggan, no_telp " +
                     "FROM pelanggan WHERE id_pelanggan = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idPelanggan);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToPelanggan(rs);
                }
            }
        }
        return null;
    }

    public List<Pelanggan> search(String keyword) throws SQLException {
        return searchByNamaOrTelepon(keyword);
    }

    public List<Pelanggan> searchByNamaOrTelepon(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAll();
        }

        List<Pelanggan> hasil = new ArrayList<>();
        String sql = "SELECT id_pelanggan, nama_pelanggan, no_telp " +
                     "FROM pelanggan " +
                     "WHERE LOWER(nama_pelanggan) LIKE LOWER(?) OR no_telp LIKE ? " +
                     "ORDER BY nama_pelanggan ASC";

        String pola = "%" + keyword.trim() + "%";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, pola);
            stmt.setString(2, pola);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRowToPelanggan(rs));
                }
            }
        }
        return hasil;
    }

    public boolean insert(Pelanggan pelanggan) throws SQLException {
        validasiPelanggan(pelanggan, false);

        String sql = "INSERT INTO pelanggan (nama_pelanggan, no_telp) " +
                     "VALUES (?, ?) RETURNING id_pelanggan";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, pelanggan.getNamaPelanggan().trim());
            stmt.setString(2, pelanggan.getNomorTelepon().trim());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    pelanggan.setIdPelanggan(rs.getInt("id_pelanggan"));
                    return true;
                }
            }
        }
        return false;
    }

    public boolean update(Pelanggan pelanggan) throws SQLException {
        validasiPelanggan(pelanggan, true);

        String sql = "UPDATE pelanggan SET nama_pelanggan = ?, no_telp = ? " +
                     "WHERE id_pelanggan = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, pelanggan.getNamaPelanggan().trim());
            stmt.setString(2, pelanggan.getNomorTelepon().trim());
            stmt.setInt(3, pelanggan.getIdPelanggan());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int idPelanggan) throws SQLException {
        if (idPelanggan <= 0) {
            throw new IllegalArgumentException("ID pelanggan tidak valid untuk dihapus.");
        }

        String sql = "DELETE FROM pelanggan WHERE id_pelanggan = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idPelanggan);
            return stmt.executeUpdate() > 0;
        }
    }

    private Pelanggan mapRowToPelanggan(ResultSet rs) throws SQLException {
        return new Pelanggan(
                rs.getInt("id_pelanggan"),
                rs.getString("nama_pelanggan"),
                rs.getString("no_telp"),
                "-"
        );
    }

    private void validasiPelanggan(Pelanggan pelanggan, boolean wajibIdPositif) {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Data pelanggan tidak boleh null.");
        }
        if (wajibIdPositif && pelanggan.getIdPelanggan() <= 0) {
            throw new IllegalArgumentException("ID pelanggan harus lebih dari 0.");
        }
        if (pelanggan.getNamaPelanggan() == null || pelanggan.getNamaPelanggan().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pelanggan wajib diisi.");
        }
        if (pelanggan.getNomorTelepon() == null || pelanggan.getNomorTelepon().trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor telepon pelanggan wajib diisi.");
        }
    }
}
