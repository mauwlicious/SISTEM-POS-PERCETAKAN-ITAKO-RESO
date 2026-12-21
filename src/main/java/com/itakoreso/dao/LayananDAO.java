package com.itakoreso.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.itakoreso.config.DatabaseConnection;
import com.itakoreso.model.Layanan;

public class LayananDAO {

    public List<Layanan> getAll() throws SQLException {
        List<Layanan> daftarLayanan = new ArrayList<>();
        String sql = "SELECT id_layanan, nama_layanan, harga_satuan " +
                     "FROM layanan ORDER BY id_layanan ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                daftarLayanan.add(mapRowToLayanan(rs));
            }
        }
        return daftarLayanan;
    }

    public Layanan getById(int idLayanan) throws SQLException {
        if (idLayanan <= 0) {
            throw new IllegalArgumentException("ID layanan harus lebih dari 0.");
        }

        String sql = "SELECT id_layanan, nama_layanan, harga_satuan " +
                     "FROM layanan WHERE id_layanan = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idLayanan);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToLayanan(rs);
                }
            }
        }
        return null;
    }

    public boolean insert(Layanan layanan) throws SQLException {
        validasiLayanan(layanan, false);

        String sql = "INSERT INTO layanan (nama_layanan, harga_satuan) " +
                     "VALUES (?, ?) RETURNING id_layanan";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, layanan.getNamaLayanan().trim());
            stmt.setDouble(2, layanan.getHarga());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    layanan.setIdLayanan(rs.getInt("id_layanan"));
                    return true;
                }
            }
        }
        return false;
    }

    public boolean update(Layanan layanan) throws SQLException {
        validasiLayanan(layanan, true);

        String sql = "UPDATE layanan SET nama_layanan = ?, harga_satuan = ? " +
                     "WHERE id_layanan = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, layanan.getNamaLayanan().trim());
            stmt.setDouble(2, layanan.getHarga());
            stmt.setInt(3, layanan.getIdLayanan());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int idLayanan) throws SQLException {
        if (idLayanan <= 0) {
            throw new IllegalArgumentException("ID layanan tidak valid untuk dihapus.");
        }

        String sql = "DELETE FROM layanan WHERE id_layanan = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idLayanan);
            return stmt.executeUpdate() > 0;
        }
    }

    private Layanan mapRowToLayanan(ResultSet rs) throws SQLException {
        return new Layanan(
                rs.getInt("id_layanan"),
                rs.getString("nama_layanan"),
                "-",
                rs.getDouble("harga_satuan")
        );
    }

    private void validasiLayanan(Layanan layanan, boolean wajibIdPositif) {
        if (layanan == null) {
            throw new IllegalArgumentException("Data layanan tidak boleh null.");
        }
        if (wajibIdPositif && layanan.getIdLayanan() <= 0) {
            throw new IllegalArgumentException("ID layanan harus lebih dari 0.");
        }
        if (layanan.getNamaLayanan() == null || layanan.getNamaLayanan().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama layanan wajib diisi.");
        }
        if (Double.isNaN(layanan.getHarga()) || Double.isInfinite(layanan.getHarga()) || layanan.getHarga() < 0) {
            throw new IllegalArgumentException("Harga layanan tidak boleh negatif.");
        }
    }
}
