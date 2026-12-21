package com.itakoreso.controller;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.itakoreso.dao.LayananDAO;
import com.itakoreso.dao.PelangganDAO;
import com.itakoreso.dao.TransaksiDAO;
import com.itakoreso.model.Akun;
import com.itakoreso.model.Detail_Pesanan;
import com.itakoreso.model.Kasir;
import com.itakoreso.model.Layanan;
import com.itakoreso.model.Pelanggan;
import com.itakoreso.model.Pembayaran;
import com.itakoreso.model.Pesanan;

/**
 * Penghubung tunggal antara layar kasir (Front End Dev B) dan lapisan Back End.
 *
 * Seluruh pemanggilan ke kelas model dan DAO milik Back End dipusatkan di sini. Jika tanda tangan
 * method/konstruktor di proyek berbeda dari yang diasumsikan, cukup perbaiki file ini
 * (terutama bagian "ZONA ADAPTASI" di bagian bawah). Controller tidak perlu diubah.
 *
 * Tidak ada SQL di kelas ini: semua query tetap berada di DAO (PreparedStatement + try-with-resources).
 */
public class KasirGateway {

    // ------------------------------------------------------------------ Konstanta bisnis

    public static final String METODE_TUNAI = "Tunai";
    public static final String METODE_QRIS = "QRIS";
    public static final String METODE_TRANSFER = "Transfer";
    public static final List<String> METODE = List.of(METODE_TUNAI, METODE_QRIS, METODE_TRANSFER);

    public static final String STATUS_DP = "DP";
    public static final String STATUS_PENDING = "Pending";
    public static final String STATUS_PROSES = "Proses Cetak";
    public static final String STATUS_SELESAI = "Selesai";
    /** Status yang boleh dipilih kasir pada menu Update Status. */
    public static final List<String> STATUS_PRODUKSI = List.of(STATUS_PENDING, STATUS_PROSES, STATUS_SELESAI);

    // ------------------------------------------------------------------ Eksepsi untuk UI

    public static class KasirException extends Exception {
        private static final long serialVersionUID = 1L;

        public KasirException(String pesan) {
            super(pesan);
        }

        public KasirException(String pesan, Throwable sebab) {
            super(pesan, sebab);
        }
    }

    // ------------------------------------------------------------------ Sesi pengguna aktif

    private static Akun akunAktif;

    /** Dipanggil LoginController (Front End A) sesudah login berhasil; null saat logout. */
    public static void setAkunAktif(Akun akun) {
        akunAktif = akun;
    }

    public static Akun getAkunAktif() {
        return akunAktif;
    }

    // ------------------------------------------------------------------ DAO

    private final LayananDAO layananDAO = new LayananDAO();
    private final PelangganDAO pelangganDAO = new PelangganDAO();
    private final TransaksiDAO transaksiDAO = new TransaksiDAO();

    // ------------------------------------------------------------------ Aturan bisnis sisi UI (satu sumber)

    /** Kembalian hanya ada untuk Tunai. QRIS/Transfer selalu 0. */
    public static double hitungKembalian(String metode, double tagihan, double bayar) {
        if (!METODE_TUNAI.equals(metode)) {
            return 0;
        }
        return Math.max(0, bayar - tagihan);
    }

    /** "Lunas" bila bayar >= tagihan, selain itu "DP". */
    public static String statusBayar(double tagihan, double bayar) {
        return bayar >= tagihan ? "Lunas" : "DP";
    }

    // ------------------------------------------------------------------ Data master

    public List<Layanan> daftarLayanan() throws KasirException {
        try {
            return new ArrayList<>(layananDAO.getAll());
        } catch (Exception e) {
            throw new KasirException("Gagal memuat data layanan: " + pesan(e), e);
        }
    }

    public List<Pelanggan> daftarPelanggan() throws KasirException {
        try {
            return new ArrayList<>(pelangganDAO.getAll());
        } catch (Exception e) {
            throw new KasirException("Gagal memuat data pelanggan: " + pesan(e), e);
        }
    }

    /** Menyimpan pelanggan baru lalu mengembalikan objek yang sudah memiliki id dari database. */
    public Pelanggan tambahPelanggan(String nama, String telepon) throws KasirException {
        String namaBersih = nama == null ? "" : nama.trim();
        String telpBersih = telepon == null ? "" : telepon.trim();
        if (namaBersih.isEmpty()) {
            throw new KasirException("Nama pelanggan tidak boleh kosong.");
        }
        if (namaBersih.length() > 100) {
            throw new KasirException("Nama pelanggan terlalu panjang (maksimal 100 karakter).");
        }
        if (!telpBersih.matches("\\+?[0-9]{8,15}")) {
            throw new KasirException("Nomor telepon harus berupa 8-15 digit angka (boleh diawali +).");
        }
        try {
            pelangganDAO.insert(buatPelanggan(namaBersih, telpBersih));
            Pelanggan baru = null;
            for (Pelanggan p : pelangganDAO.getAll()) {
                if (namaBersih.equalsIgnoreCase(p.getNamaPelanggan()) && telpBersih.equals(p.getNomorTelepon())) {
                    if (baru == null || p.getIdPelanggan() > baru.getIdPelanggan()) {
                        baru = p;
                    }
                }
            }
            if (baru == null) {
                throw new KasirException("Pelanggan tersimpan, tetapi tidak ditemukan saat dimuat ulang.");
            }
            return baru;
        } catch (KasirException e) {
            throw e;
        } catch (Exception e) {
            throw new KasirException("Gagal menyimpan pelanggan: " + pesan(e), e);
        }
    }

    // ------------------------------------------------------------------ Transaksi POS

    public void simpanTransaksi(Pelanggan pelanggan, List<ItemKeranjang> items, String metode, double jumlahBayar)
            throws KasirException {
        if (pelanggan == null) {
            throw new KasirException("Pelanggan belum dipilih.");
        }
        if (items == null || items.isEmpty()) {
            throw new KasirException("Keranjang masih kosong.");
        }
        if (!METODE.contains(metode)) {
            throw new KasirException("Metode pembayaran tidak valid.");
        }
        if (!(jumlahBayar > 0)) {
            throw new KasirException("Jumlah bayar harus lebih dari 0.");
        }
        double total = 0;
        for (ItemKeranjang item : items) {
            if (item.getJumlah() < 1) {
                throw new KasirException("Jumlah item '" + item.getNamaLayanan() + "' harus minimal 1.");
            }
            total += item.getSubtotal();
        }
        if (!METODE_TUNAI.equals(metode) && jumlahBayar > total) {
            throw new KasirException("Pembayaran " + metode + " tidak boleh melebihi total tagihan.");
        }
        Kasir kasir = kasirAktif();
        double kembalian = hitungKembalian(metode, total, jumlahBayar);
        boolean lunas = jumlahBayar >= total;
        try {
            Pesanan pesanan = buatPesanan(pelanggan, kasir);
            for (ItemKeranjang item : items) {
                pesanan.tambahDetail(buatDetail(item.getLayanan(), item.getJumlah()));
            }
            pesanan.hitungTotalHarga();
            pesanan.tambahPembayaran(buatPembayaran(metode, jumlahBayar, kembalian, statusBayar(total, jumlahBayar)));
            pesanan.ubahStatus(lunas ? STATUS_PENDING : STATUS_DP);
            transaksiDAO.simpanTransaksi(pesanan);
        } catch (Exception e) {
            throw new KasirException("Transaksi gagal disimpan: " + pesan(e), e);
        }
    }

    // ------------------------------------------------------------------ Daftar pesanan

    public List<PesananRow> daftarPesanan() throws KasirException {
        try {
            List<PesananRow> hasil = new ArrayList<>();
            for (Pesanan p : transaksiDAO.getAllPesanan()) {
                hasil.add(petakan(p));
            }
            hasil.sort(Comparator.comparingInt(PesananRow::id).reversed());
            return hasil;
        } catch (Exception e) {
            throw new KasirException("Gagal memuat daftar pesanan: " + pesan(e), e);
        }
    }

    public void ubahStatus(PesananRow pesanan, String statusBaru) throws KasirException {
        if (pesanan == null) {
            throw new KasirException("Pilih pesanan terlebih dahulu.");
        }
        if (!STATUS_PRODUKSI.contains(statusBaru)) {
            throw new KasirException("Status tidak valid: " + statusBaru);
        }
        if (STATUS_SELESAI.equals(statusBaru) && !pesanan.lunas()) {
            throw new KasirException("Pesanan belum lunas (sisa " + UiUtil.rupiah(pesanan.sisa())
                    + "). Lakukan pelunasan sebelum menandai Selesai.");
        }
        try {
            transaksiDAO.updateStatusPesanan(pesanan.id(), statusBaru);
        } catch (Exception e) {
            throw new KasirException("Gagal mengubah status: " + pesan(e), e);
        }
    }

    /** Pelunasan (atau cicilan lanjutan) untuk pesanan berstatus DP. */
    public void lunasi(PesananRow pesanan, String metode, double jumlahBayar) throws KasirException {
        if (pesanan == null) {
            throw new KasirException("Pilih pesanan terlebih dahulu.");
        }
        if (pesanan.lunas()) {
            throw new KasirException("Pesanan ini sudah lunas.");
        }
        if (!METODE.contains(metode)) {
            throw new KasirException("Metode pembayaran tidak valid.");
        }
        if (!(jumlahBayar > 0)) {
            throw new KasirException("Jumlah bayar harus lebih dari 0.");
        }
        double sisa = pesanan.sisa();
        if (!METODE_TUNAI.equals(metode) && jumlahBayar > sisa) {
            throw new KasirException("Pembayaran " + metode + " tidak boleh melebihi sisa tagihan ("
                    + UiUtil.rupiah(sisa) + ").");
        }
        double kembalian = hitungKembalian(metode, sisa, jumlahBayar);
        boolean lunasKini = jumlahBayar >= sisa;
        try {
            transaksiDAO.tambahPelunasanDP(pesanan.id(),
                    buatPembayaran(metode, jumlahBayar, kembalian, statusBayar(sisa, jumlahBayar)));
            if (lunasKini && STATUS_DP.equals(pesanan.status())) {
                transaksiDAO.updateStatusPesanan(pesanan.id(), STATUS_PENDING);
            }
        } catch (Exception e) {
            throw new KasirException("Pelunasan gagal disimpan: " + pesan(e), e);
        }
    }

    // ------------------------------------------------------------------ Internal

    private Kasir kasirAktif() throws KasirException {
        if (akunAktif instanceof Kasir kasir) {
            return kasir;
        }
        // Fallback otomatis: ambil dari SessionManager jika akunAktif belum diset
        com.itakoreso.model.Akun dariSession = SessionManager.getCurrentAkun();
        if (dariSession instanceof Kasir kasir) {
            this.akunAktif = kasir;
            return kasir;
        }
        throw new KasirException("Transaksi hanya dapat dibuat oleh akun Kasir. Silakan login sebagai Kasir.");
    }

    private PesananRow petakan(Pesanan p) {
        List<PesananRow.Detail> detail = new ArrayList<>();
        if (p.getDaftarDetailPesanan() != null) {
            for (Detail_Pesanan d : p.getDaftarDetailPesanan()) {
                String namaLayanan = d.getLayanan() == null ? "-" : d.getLayanan().getNamaLayanan();
                detail.add(new PesananRow.Detail(namaLayanan, d.getHargaSatuan(), d.getJumlah(), d.getSubtotal()));
            }
        }
        List<PesananRow.Bayar> bayar = new ArrayList<>();
        double terbayar = 0;
        if (p.getDaftarPembayaran() != null) {
            for (Pembayaran b : p.getDaftarPembayaran()) {
                terbayar += b.getJumlahBayar() - b.getKembalian();
                bayar.add(new PesananRow.Bayar(rapikan(b.getTanggalPembayaran()), b.getMetodePembayaran(),
                        b.getJumlahBayar(), b.getKembalian(), b.getStatusPembayaran()));
            }
        }
        String namaPelanggan = p.getPelanggan() == null ? "-" : p.getPelanggan().getNamaPelanggan();
        return new PesananRow(p.getIdPesanan(), rapikan(p.getTanggalPesanan()), namaPelanggan,
                p.getStatusPesanan(), p.getTotalHarga(), terbayar, detail, bayar);
    }

    /** Date/Timestamp -> teks "yyyy-MM-dd HH:mm" (atau "yyyy-MM-dd" untuk Date). */
    private static String rapikan(Object tanggal) {
        String teks = String.valueOf(tanggal);
        return teks.length() > 16 ? teks.substring(0, 16) : teks;
    }

    private static String pesan(Exception e) {
        return e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
    }

    // =====================================================================================
    // ZONA ADAPTASI: satu-satunya tempat konstruktor model dipanggil.
    // Jika konstruktor di proyek Anda berbeda, ubah HANYA empat method di bawah ini.
    // =====================================================================================

    /** Asumsi: Pelanggan(int idPelanggan, String nama, String nomorTelepon, String alamat); id 0 = belum ada. */
    private static Pelanggan buatPelanggan(String nama, String telepon) {
        return new Pelanggan(0, nama, telepon, "-");
    }

    /** Asumsi: Pesanan(Pelanggan, Kasir); tanggal diisi otomatis (hari ini) oleh konstruktor. */
    private static Pesanan buatPesanan(Pelanggan pelanggan, Kasir kasir) {
        return new Pesanan(pelanggan, kasir);
    }

    /** Asumsi: Detail_Pesanan(Layanan, int jumlah); harga_satuan dan subtotal dihitung di dalam kelas. */
    private static Detail_Pesanan buatDetail(Layanan layanan, int jumlah) {
        return new Detail_Pesanan(layanan, jumlah);
    }

    /** Asumsi: Pembayaran(String metode, double jumlahBayar, double kembalian, String statusPembayaran). */
    private static Pembayaran buatPembayaran(String metode, double jumlahBayar, double kembalian, String status) {
        return new Pembayaran(metode, jumlahBayar, kembalian, status);
    }
}
