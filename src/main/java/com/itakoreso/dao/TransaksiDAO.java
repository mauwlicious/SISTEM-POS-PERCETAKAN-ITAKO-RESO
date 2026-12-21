package com.itakoreso.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.itakoreso.config.DatabaseConnection;
import com.itakoreso.model.Detail_Pesanan;
import com.itakoreso.model.Kasir;
import com.itakoreso.model.Layanan;
import com.itakoreso.model.Pelanggan;
import com.itakoreso.model.Pembayaran;
import com.itakoreso.model.Pesanan;

public class TransaksiDAO {

    /**
     * Menyimpan 1 transaksi pesanan secara atomik (ACID):
     * 1. INSERT INTO pesanan (...) RETURNING id_pesanan
     * 2. INSERT INTO detail_pesanan (...) untuk setiap item
     * 3. INSERT INTO pembayaran (...) untuk setiap catatan pembayaran
     * Jika salah satu gagal, seluruh perubahan dibatalkan (rollback).
     */
    public int simpanTransaksi(Pesanan pesanan) throws SQLException {
        validasiTransaksiBaru(pesanan);

        String sqlPesanan = "INSERT INTO pesanan (id_pengguna, id_pelanggan, tanggal_pesanan, status_pesanan, total_harga) " +
                            "VALUES (?, ?, ?, ?, ?) RETURNING id_pesanan";
        String sqlDetail = "INSERT INTO detail_pesanan (id_pesanan, id_layanan, jumlah, harga_satuan, subtotal) " +
                           "VALUES (?, ?, ?, ?, ?)";
        String sqlPembayaran = "INSERT INTO pembayaran (id_pesanan, tanggal_pembayaran, metode_pembayaran, jumlah_bayar, kembalian, status_pembayaran) " +
                               "VALUES (?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            double totalHarga = pesanan.hitungTotalHarga();
            Date tanggal = (pesanan.getTanggalPesanan() != null)
                    ? pesanan.getTanggalPesanan()
                    : new Date(System.currentTimeMillis());

            // 1. Insert Header Pesanan & ambil id_pesanan terbaru
            int idPesananBaru;
            try (PreparedStatement stmtPesanan = conn.prepareStatement(sqlPesanan)) {
                stmtPesanan.setInt(1, pesanan.getKasir().getIdPengguna());
                stmtPesanan.setInt(2, pesanan.getPelanggan().getIdPelanggan());
                stmtPesanan.setDate(3, tanggal);
                stmtPesanan.setString(4, pesanan.getStatusPesanan());
                stmtPesanan.setDouble(5, totalHarga);

                try (ResultSet rs = stmtPesanan.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Gagal mendapatkan id_pesanan setelah INSERT.");
                    }
                    idPesananBaru = rs.getInt("id_pesanan");
                    pesanan.setIdPesanan(idPesananBaru);
                }
            }

            // 2. Insert seluruh Detail Pesanan
            try (PreparedStatement stmtDetail = conn.prepareStatement(sqlDetail)) {
                for (Detail_Pesanan detail : pesanan.getDaftarDetailPesanan()) {
                    double subtotal = detail.hitungSubtotal();
                    detail.setIdPesanan(idPesananBaru);

                    stmtDetail.setInt(1, idPesananBaru);
                    stmtDetail.setInt(2, detail.getLayanan().getIdLayanan());
                    stmtDetail.setInt(3, detail.getJumlah());
                    stmtDetail.setDouble(4, detail.getHargaSatuan());
                    stmtDetail.setDouble(5, subtotal);
                    stmtDetail.addBatch();
                }
                stmtDetail.executeBatch();
            }

            // 3. Insert Pembayaran
            try (PreparedStatement stmtBayar = conn.prepareStatement(sqlPembayaran)) {
                for (Pembayaran bayar : pesanan.getDaftarPembayaran()) {
                    bayar.setIdPesanan(idPesananBaru);
                    bayar.hitungKembalian(totalHarga);
                    Timestamp waktuBayar = (bayar.getTanggalPembayaran() != null)
                            ? bayar.getTanggalPembayaran()
                            : new Timestamp(System.currentTimeMillis());

                    stmtBayar.setInt(1, idPesananBaru);
                    stmtBayar.setTimestamp(2, waktuBayar);
                    stmtBayar.setString(3, bayar.getMetodePembayaran());
                    stmtBayar.setDouble(4, bayar.getJumlahBayar());
                    stmtBayar.setDouble(5, bayar.getKembalian());
                    stmtBayar.setString(6, bayar.getStatusPembayaran());
                    stmtBayar.addBatch();
                }
                stmtBayar.executeBatch();
            }

            // 4. Jika semua sukses -> COMMIT
            conn.commit();
            return idPesananBaru;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                    // Abaikan error penutupan sekunder
                }
            }
        }
    }

    /**
     * Mengambil seluruh daftar pesanan beserta data pelanggan, kasir, detail item, dan pembayaran.
     */
    public List<Pesanan> getAllPesanan() throws SQLException {
        List<Pesanan> daftarPesanan = new ArrayList<>();
        String sql = "SELECT p.id_pesanan, p.tanggal_pesanan, p.status_pesanan, p.total_harga, " +
                     "       u.id_pengguna, u.nama_pengguna, u.username, u.password, u.peran, " +
                     "       c.id_pelanggan, c.nama_pelanggan, c.no_telp " +
                     "FROM pesanan p " +
                     "JOIN pengguna u ON p.id_pengguna = u.id_pengguna " +
                     "JOIN pelanggan c ON p.id_pelanggan = c.id_pelanggan " +
                     "ORDER BY p.id_pesanan DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Pesanan pesanan = mapRowToPesanan(rs);
                pesanan.setDaftarDetailPesanan(getDetailByPesanan(conn, pesanan.getIdPesanan()));
                pesanan.setDaftarPembayaran(getPembayaranByPesanan(conn, pesanan.getIdPesanan()));
                daftarPesanan.add(pesanan);
            }
        }
        return daftarPesanan;
    }

    public List<Detail_Pesanan> getDetailByPesanan(int idPesanan) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return getDetailByPesanan(conn, idPesanan);
        }
    }

    private List<Detail_Pesanan> getDetailByPesanan(Connection conn, int idPesanan) throws SQLException {
        List<Detail_Pesanan> list = new ArrayList<>();
        String sql = "SELECT d.id_detail, d.id_pesanan, d.id_layanan, d.jumlah, d.harga_satuan, d.subtotal, " +
                     "       l.nama_layanan, l.harga_satuan AS harga_master " +
                     "FROM detail_pesanan d " +
                     "JOIN layanan l ON d.id_layanan = l.id_layanan " +
                     "WHERE d.id_pesanan = ? ORDER BY d.id_detail ASC";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPesanan);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Layanan layanan = new Layanan(
                            rs.getInt("id_layanan"),
                            rs.getString("nama_layanan"),
                            "-",
                            rs.getDouble("harga_master")
                    );
                    list.add(new Detail_Pesanan(
                            rs.getInt("id_detail"),
                            rs.getInt("id_pesanan"),
                            layanan,
                            rs.getInt("jumlah"),
                            rs.getDouble("harga_satuan"),
                            rs.getDouble("subtotal")
                    ));
                }
            }
        }
        return list;
    }

    public List<Pembayaran> getPembayaranByPesanan(int idPesanan) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return getPembayaranByPesanan(conn, idPesanan);
        }
    }

    private List<Pembayaran> getPembayaranByPesanan(Connection conn, int idPesanan) throws SQLException {
        List<Pembayaran> list = new ArrayList<>();
        String sql = "SELECT id_pembayaran, id_pesanan, tanggal_pembayaran, metode_pembayaran, " +
                     "       jumlah_bayar, kembalian, status_pembayaran " +
                     "FROM pembayaran WHERE id_pesanan = ? ORDER BY id_pembayaran ASC";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPesanan);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Pembayaran(
                            rs.getInt("id_pembayaran"),
                            rs.getInt("id_pesanan"),
                            rs.getTimestamp("tanggal_pembayaran"),
                            rs.getString("metode_pembayaran"),
                            rs.getDouble("jumlah_bayar"),
                            rs.getDouble("kembalian"),
                            rs.getString("status_pembayaran")
                    ));
                }
            }
        }
        return list;
    }

    /**
     * Mengubah status cetak pesanan (misal: Pending -> Proses Cetak -> Selesai).
     */
    public boolean updateStatusPesanan(int idPesanan, String statusBaru) throws SQLException {
        if (idPesanan <= 0) {
            throw new IllegalArgumentException("ID pesanan tidak valid.");
        }
        if (statusBaru == null || statusBaru.trim().isEmpty()) {
            throw new IllegalArgumentException("Status pesanan baru wajib diisi.");
        }

        String sql = "UPDATE pesanan SET status_pesanan = ? WHERE id_pesanan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, statusBaru.trim());
            stmt.setInt(2, idPesanan);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Menambahkan catatan pelunasan untuk pesanan yang sebelumnya berstatus 'DP'.
     * Menggunakan transaksi manual agar perhitungan sisa tagihan & insert pembayaran aman.
     */
    public boolean tambahPelunasanDP(int idPesanan, Pembayaran pelunasan) throws SQLException {
        if (idPesanan <= 0) {
            throw new IllegalArgumentException("ID pesanan tidak valid.");
        }
        if (pelunasan == null || pelunasan.getJumlahBayar() <= 0) {
            throw new IllegalArgumentException("Nominal pelunasan harus lebih dari 0.");
        }

        String sqlTotalPesanan = "SELECT total_harga FROM pesanan WHERE id_pesanan = ?";
        String sqlSudahBayar = "SELECT COALESCE(SUM(jumlah_bayar - kembalian), 0) AS total_terbayar " +
                               "FROM pembayaran WHERE id_pesanan = ?";
        String sqlInsert = "INSERT INTO pembayaran (id_pesanan, tanggal_pembayaran, metode_pembayaran, jumlah_bayar, kembalian, status_pembayaran) " +
                           "VALUES (?, ?, ?, ?, ?, ?) RETURNING id_pembayaran";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            double totalHarga;
            try (PreparedStatement stmtTotal = conn.prepareStatement(sqlTotalPesanan)) {
                stmtTotal.setInt(1, idPesanan);
                try (ResultSet rs = stmtTotal.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Pesanan dengan ID " + idPesanan + " tidak ditemukan.");
                    }
                    totalHarga = rs.getDouble("total_harga");
                }
            }

            double totalTerbayar;
            try (PreparedStatement stmtBayar = conn.prepareStatement(sqlSudahBayar)) {
                stmtBayar.setInt(1, idPesanan);
                try (ResultSet rs = stmtBayar.executeQuery()) {
                    totalTerbayar = rs.next() ? rs.getDouble("total_terbayar") : 0;
                }
            }

            double sisaTagihan = Math.max(totalHarga - totalTerbayar, 0);
            pelunasan.setIdPesanan(idPesanan);
            pelunasan.hitungKembalian(sisaTagihan);

            try (PreparedStatement stmtInsert = conn.prepareStatement(sqlInsert)) {
                stmtInsert.setInt(1, idPesanan);
                stmtInsert.setTimestamp(2, pelunasan.getTanggalPembayaran());
                stmtInsert.setString(3, pelunasan.getMetodePembayaran());
                stmtInsert.setDouble(4, pelunasan.getJumlahBayar());
                stmtInsert.setDouble(5, pelunasan.getKembalian());
                stmtInsert.setString(6, pelunasan.getStatusPembayaran());

                try (ResultSet rs = stmtInsert.executeQuery()) {
                    if (rs.next()) {
                        pelunasan.setIdPembayaran(rs.getInt("id_pembayaran"));
                    }
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                    // Abaikan error penutupan sekunder
                }
            }
        }
    }

    private Pesanan mapRowToPesanan(ResultSet rs) throws SQLException {
        Kasir kasir = new Kasir(
                rs.getInt("id_pengguna"),
                rs.getString("nama_pengguna"),
                rs.getString("username"),
                rs.getString("password")
        );
        Pelanggan pelanggan = new Pelanggan(
                rs.getInt("id_pelanggan"),
                rs.getString("nama_pelanggan"),
                rs.getString("no_telp"),
                "-"
        );
        return new Pesanan(
                rs.getInt("id_pesanan"),
                rs.getDate("tanggal_pesanan"),
                rs.getString("status_pesanan"),
                rs.getDouble("total_harga"),
                pelanggan,
                kasir
        );
    }

    private void validasiTransaksiBaru(Pesanan pesanan) {
        if (pesanan == null) {
            throw new IllegalArgumentException("Objek pesanan tidak boleh null.");
        }
        if (pesanan.getKasir() == null || pesanan.getKasir().getIdPengguna() <= 0) {
            throw new IllegalArgumentException("Data kasir belum valid.");
        }
        if (pesanan.getPelanggan() == null || pesanan.getPelanggan().getIdPelanggan() <= 0) {
            throw new IllegalArgumentException("Pelanggan wajib dipilih.");
        }
        if (pesanan.getDaftarDetailPesanan() == null || pesanan.getDaftarDetailPesanan().isEmpty()) {
            throw new IllegalArgumentException("Keranjang pesanan masih kosong.");
        }
        if (pesanan.getDaftarPembayaran() == null || pesanan.getDaftarPembayaran().isEmpty()) {
            throw new IllegalArgumentException("Data pembayaran wajib diisi.");
        }
    }
}