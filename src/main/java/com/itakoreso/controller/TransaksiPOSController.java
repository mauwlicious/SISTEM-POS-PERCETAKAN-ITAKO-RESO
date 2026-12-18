package com.itakoreso.controller;

import java.util.ArrayList;

import com.itakoreso.model.Layanan;
import com.itakoreso.model.Pelanggan;

import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import javafx.util.StringConverter;

/** Controller layar Transaksi POS (TransaksiPOS.fxml). */
public class TransaksiPOSController {

    @FXML private TextField tfCariPelanggan;
    @FXML private ComboBox<Pelanggan> cbPelanggan;
    @FXML private ComboBox<Layanan> cbLayanan;
    @FXML private Label lblHargaSatuan;
    @FXML private Spinner<Integer> spJumlah;

    @FXML private TableView<ItemKeranjang> tblKeranjang;
    @FXML private TableColumn<ItemKeranjang, String> colLayanan;
    @FXML private TableColumn<ItemKeranjang, Number> colHarga;
    @FXML private TableColumn<ItemKeranjang, Number> colJumlah;
    @FXML private TableColumn<ItemKeranjang, Number> colSubtotal;
    @FXML private Button btnHapusItem;

    @FXML private Label lblTotal;
    @FXML private ComboBox<String> cbMetode;
    @FXML private TextField tfJumlahBayar;
    @FXML private Label lblKembalian;
    @FXML private Label lblStatusBayar;
    @FXML private Button btnProses;

    private final KasirGateway gateway = new KasirGateway();
    private final ObservableList<Pelanggan> semuaPelanggan = FXCollections.observableArrayList();
    private final FilteredList<Pelanggan> pelangganTersaring = new FilteredList<>(semuaPelanggan, p -> true);
    private final ObservableList<ItemKeranjang> keranjang = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        // --- Pelanggan
        cbPelanggan.setItems(pelangganTersaring);
        cbPelanggan.setConverter(new StringConverter<Pelanggan>() {
            @Override
            public String toString(Pelanggan p) {
                return p == null ? "" : p.getNamaPelanggan() + " - " + p.getNomorTelepon();
            }

            @Override
            public Pelanggan fromString(String teks) {
                return null;
            }
        });
        tfCariPelanggan.textProperty().addListener((o, lama, baru) -> {
            String kata = baru == null ? "" : baru.trim().toLowerCase();
            pelangganTersaring.setPredicate(p -> kata.isEmpty()
                    || String.valueOf(p.getNamaPelanggan()).toLowerCase().contains(kata)
                    || String.valueOf(p.getNomorTelepon()).contains(kata));
        });

        // --- Layanan
        cbLayanan.setConverter(new StringConverter<Layanan>() {
            @Override
            public String toString(Layanan l) {
                return l == null ? "" : l.getNamaLayanan() + " (" + UiUtil.rupiah(l.getHarga()) + ")";
            }

            @Override
            public Layanan fromString(String teks) {
                return null;
            }
        });
        cbLayanan.valueProperty().addListener((o, lama, l) ->
                lblHargaSatuan.setText(l == null ? "Harga satuan: -" : "Harga satuan: " + UiUtil.rupiah(l.getHarga())));

        spJumlah.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 9999, 1));
        spJumlah.focusedProperty().addListener((o, lama, fokus) -> {
            if (!fokus) {
                spJumlah.increment(0); // memaksa nilai yang diketik ikut ter-commit
            }
        });

        // --- Keranjang
        UiUtil.kolomTeks(colLayanan, ItemKeranjang::getNamaLayanan);
        UiUtil.kolomRupiah(colHarga, ItemKeranjang::getHargaSatuan);
        UiUtil.kolomAngka(colJumlah, ItemKeranjang::getJumlah);
        UiUtil.kolomRupiah(colSubtotal, ItemKeranjang::getSubtotal);
        tblKeranjang.setItems(keranjang);
        keranjang.addListener((ListChangeListener<ItemKeranjang>) c -> hitungUlang());
        btnHapusItem.disableProperty().bind(tblKeranjang.getSelectionModel().selectedItemProperty().isNull());
        btnProses.disableProperty().bind(Bindings.isEmpty(keranjang));

        // --- Pembayaran
        cbMetode.setItems(FXCollections.observableArrayList(KasirGateway.METODE));
        cbMetode.setValue(KasirGateway.METODE_TUNAI);
        cbMetode.valueProperty().addListener((o, lama, baru) -> hitungUlang());
        tfJumlahBayar.textProperty().addListener((o, lama, baru) -> hitungUlang());

        muatData();
        hitungUlang();
    }

    // ------------------------------------------------------------------ Data

    private boolean muatPelanggan() {
        try {
            semuaPelanggan.setAll(gateway.daftarPelanggan());
            return true;
        } catch (KasirGateway.KasirException e) {
            UiUtil.error("Gagal memuat data", e.getMessage()
                    + "\n\nPeriksa koneksi database (Pengaturan Database pada layar Login).");
            return false;
        }
    }

    private void muatData() {
        muatPelanggan();
        try {
            cbLayanan.setItems(FXCollections.observableArrayList(gateway.daftarLayanan()));
        } catch (KasirGateway.KasirException e) {
            UiUtil.error("Gagal memuat data", e.getMessage()
                    + "\n\nPeriksa koneksi database (Pengaturan Database pada layar Login).");
        }
    }

    // ------------------------------------------------------------------ Aksi tombol

    @FXML
    private void pelangganBaru() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Pelanggan Baru");
        dialog.setHeaderText("Masukkan data pelanggan");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField tfNama = new TextField();
        tfNama.setPromptText("Nama pelanggan");
        TextField tfTelp = new TextField();
        tfTelp.setPromptText("08xxxxxxxxxx");
        Label lblError = new Label();
        lblError.setStyle("-fx-text-fill: #b91c1c;");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));
        grid.addRow(0, new Label("Nama"), tfNama);
        grid.addRow(1, new Label("No. Telepon"), tfTelp);
        grid.add(lblError, 0, 2, 2, 1);
        dialog.getDialogPane().setContent(grid);

        final Pelanggan[] hasil = new Pelanggan[1];
        Node tombolOk = dialog.getDialogPane().lookupButton(ButtonType.OK);
        tombolOk.addEventFilter(ActionEvent.ACTION, ev -> {
            try {
                hasil[0] = gateway.tambahPelanggan(tfNama.getText(), tfTelp.getText());
            } catch (KasirGateway.KasirException ex) {
                lblError.setText(ex.getMessage());
                ev.consume(); // dialog tetap terbuka agar bisa diperbaiki
            }
        });
        Platform.runLater(tfNama::requestFocus);
        dialog.showAndWait();

        if (hasil[0] != null && muatPelanggan()) {
            tfCariPelanggan.clear();
            for (Pelanggan p : pelangganTersaring) {
                if (p.getIdPelanggan() == hasil[0].getIdPelanggan()) {
                    cbPelanggan.getSelectionModel().select(p);
                    break;
                }
            }
        }
    }

    @FXML
    private void tambahItem() {
        Layanan layanan = cbLayanan.getValue();
        if (layanan == null) {
            UiUtil.warn("Layanan belum dipilih", "Pilih layanan terlebih dahulu.");
            return;
        }
        spJumlah.increment(0);
        Integer jumlah = spJumlah.getValue();
        if (jumlah == null || jumlah < 1) {
            UiUtil.warn("Jumlah tidak valid", "Jumlah minimal 1.");
            return;
        }
        ItemKeranjang ada = null;
        for (ItemKeranjang item : keranjang) {
            if (item.getLayanan().getIdLayanan() == layanan.getIdLayanan()) {
                ada = item;
                break;
            }
        }
        if (ada != null) {
            ada.tambahJumlah(jumlah);
        } else {
            keranjang.add(new ItemKeranjang(layanan, jumlah));
        }
        tblKeranjang.refresh();
        spJumlah.getValueFactory().setValue(1);
        hitungUlang();
    }

    @FXML
    private void hapusItem() {
        ItemKeranjang terpilih = tblKeranjang.getSelectionModel().getSelectedItem();
        if (terpilih != null) {
            keranjang.remove(terpilih);
        }
    }

    @FXML
    private void uangPas() {
        double total = hitungTotal();
        if (total > 0) {
            tfJumlahBayar.setText(UiUtil.plain(total));
        }
    }

    @FXML
    private void batal() {
        boolean kosong = keranjang.isEmpty() && cbPelanggan.getValue() == null && tfJumlahBayar.getText().isBlank();
        if (!kosong && !UiUtil.konfirmasi("Batal Transaksi", "Semua isian transaksi ini akan dihapus. Lanjutkan?")) {
            return;
        }
        resetForm();
    }

    @FXML
    private void prosesTransaksi() {
        Pelanggan pelanggan = cbPelanggan.getValue();
        if (pelanggan == null) {
            UiUtil.warn("Pelanggan belum dipilih", "Pilih pelanggan atau tambahkan pelanggan baru.");
            return;
        }
        if (keranjang.isEmpty()) {
            UiUtil.warn("Keranjang kosong", "Tambahkan minimal satu item layanan.");
            return;
        }
        Double bayar = bacaBayar();
        if (bayar == null || bayar <= 0) {
            UiUtil.warn("Jumlah bayar tidak valid", "Isi jumlah bayar dengan angka lebih dari 0 (contoh: 50000).");
            return;
        }
        String metode = cbMetode.getValue();
        double total = hitungTotal();
        if (!KasirGateway.METODE_TUNAI.equals(metode) && bayar > total) {
            UiUtil.warn("Jumlah bayar melebihi total", "Pembayaran " + metode + " tidak boleh melebihi total tagihan.");
            return;
        }
        double kembalian = KasirGateway.hitungKembalian(metode, total, bayar);
        String status = KasirGateway.statusBayar(total, bayar);

        String ringkasan = "Pelanggan : " + pelanggan.getNamaPelanggan()
                + "\nTotal     : " + UiUtil.rupiah(total)
                + "\nMetode    : " + metode
                + "\nBayar     : " + UiUtil.rupiah(bayar)
                + "\nKembalian : " + UiUtil.rupiah(kembalian)
                + "\nStatus    : " + (status.equals("Lunas") ? "LUNAS" : "DP, sisa " + UiUtil.rupiah(total - bayar))
                + "\n\nSimpan transaksi?";
        if (!UiUtil.konfirmasi("Konfirmasi Transaksi", ringkasan)) {
            return;
        }
        try {
            gateway.simpanTransaksi(pelanggan, new ArrayList<>(keranjang), metode, bayar);
        } catch (KasirGateway.KasirException e) {
            UiUtil.error("Transaksi gagal", e.getMessage());
            return;
        }
        UiUtil.info("Transaksi berhasil", "Transaksi tersimpan.\nStatus: " + status.toUpperCase()
                + "\nKembalian: " + UiUtil.rupiah(kembalian));
        resetForm();
    }

    // ------------------------------------------------------------------ Perhitungan tampilan

    private double hitungTotal() {
        double total = 0;
        for (ItemKeranjang item : keranjang) {
            total += item.getSubtotal();
        }
        return total;
    }

    private Double bacaBayar() {
        String teks = tfJumlahBayar.getText();
        if (teks == null || teks.isBlank()) {
            return null;
        }
        try {
            return UiUtil.parseRupiah(teks);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void hitungUlang() {
        double total = hitungTotal();
        lblTotal.setText(UiUtil.rupiah(total));

        Double bayar = bacaBayar();
        if (bayar == null || total <= 0) {
            lblKembalian.setText(UiUtil.rupiah(0));
            lblStatusBayar.setText("-");
            lblStatusBayar.setStyle("");
            return;
        }
        String metode = cbMetode.getValue();
        if (!KasirGateway.METODE_TUNAI.equals(metode) && bayar > total) {
            lblKembalian.setText(UiUtil.rupiah(0));
            lblStatusBayar.setText("Melebihi total (tidak boleh untuk " + metode + ")");
            lblStatusBayar.setStyle("-fx-text-fill: #b91c1c; -fx-font-weight: bold;");
            return;
        }
        lblKembalian.setText(UiUtil.rupiah(KasirGateway.hitungKembalian(metode, total, bayar)));
        if (KasirGateway.statusBayar(total, bayar).equals("Lunas")) {
            lblStatusBayar.setText("LUNAS");
            lblStatusBayar.setStyle("-fx-text-fill: #15803d; -fx-font-weight: bold;");
        } else {
            lblStatusBayar.setText("DP (kurang " + UiUtil.rupiah(total - bayar) + ")");
            lblStatusBayar.setStyle("-fx-text-fill: #b45309; -fx-font-weight: bold;");
        }
    }

    private void resetForm() {
        keranjang.clear();
        tfJumlahBayar.clear();
        tfCariPelanggan.clear();
        cbPelanggan.getSelectionModel().clearSelection();
        cbPelanggan.setValue(null);
        cbLayanan.getSelectionModel().clearSelection();
        cbLayanan.setValue(null);
        spJumlah.getValueFactory().setValue(1);
        cbMetode.setValue(KasirGateway.METODE_TUNAI);
        hitungUlang();
    }
}
