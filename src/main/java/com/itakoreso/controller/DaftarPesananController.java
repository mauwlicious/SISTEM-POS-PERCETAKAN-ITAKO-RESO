package com.itakoreso.controller;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

/** Controller layar Daftar Pesanan, Update Status, dan Pelunasan DP (DaftarPesanan.fxml). */
public class DaftarPesananController {

    private static final String SEMUA = "Semua";

    @FXML private TextField tfCari;
    @FXML private ComboBox<String> cbFilterStatus;

    @FXML private TableView<PesananRow> tblPesanan;
    @FXML private TableColumn<PesananRow, Number> colId;
    @FXML private TableColumn<PesananRow, String> colTanggal;
    @FXML private TableColumn<PesananRow, String> colPelanggan;
    @FXML private TableColumn<PesananRow, String> colStatus;
    @FXML private TableColumn<PesananRow, String> colBayar;
    @FXML private TableColumn<PesananRow, Number> colTotal;
    @FXML private TableColumn<PesananRow, Number> colTerbayar;
    @FXML private TableColumn<PesananRow, Number> colSisa;

    @FXML private TableView<PesananRow.Detail> tblDetail;
    @FXML private TableColumn<PesananRow.Detail, String> colDLayanan;
    @FXML private TableColumn<PesananRow.Detail, Number> colDHarga;
    @FXML private TableColumn<PesananRow.Detail, Number> colDJumlah;
    @FXML private TableColumn<PesananRow.Detail, Number> colDSubtotal;

    @FXML private TableView<PesananRow.Bayar> tblBayar;
    @FXML private TableColumn<PesananRow.Bayar, String> colBTanggal;
    @FXML private TableColumn<PesananRow.Bayar, String> colBMetode;
    @FXML private TableColumn<PesananRow.Bayar, Number> colBJumlah;
    @FXML private TableColumn<PesananRow.Bayar, Number> colBKembalian;
    @FXML private TableColumn<PesananRow.Bayar, String> colBStatus;

    @FXML private ComboBox<String> cbStatusBaru;
    @FXML private Button btnUbahStatus;
    @FXML private Button btnLunasi;
    @FXML private Label lblSisa;

    private final KasirGateway gateway = new KasirGateway();
    private final ObservableList<PesananRow> semua = FXCollections.observableArrayList();
    private FilteredList<PesananRow> tersaring;

    @FXML
    private void initialize() {
        // --- Tabel pesanan
        UiUtil.kolomAngka(colId, PesananRow::id);
        UiUtil.kolomTeks(colTanggal, PesananRow::tanggal);
        UiUtil.kolomTeks(colPelanggan, PesananRow::pelanggan);
        UiUtil.kolomTeks(colStatus, PesananRow::status);
        UiUtil.kolomTeks(colBayar, PesananRow::statusBayar);
        UiUtil.kolomRupiah(colTotal, PesananRow::total);
        UiUtil.kolomRupiah(colTerbayar, PesananRow::terbayar);
        UiUtil.kolomRupiah(colSisa, PesananRow::sisa);

        tersaring = new FilteredList<>(semua, r -> true);
        SortedList<PesananRow> terurut = new SortedList<>(tersaring);
        terurut.comparatorProperty().bind(tblPesanan.comparatorProperty());
        tblPesanan.setItems(terurut);

        // --- Tabel rincian
        UiUtil.kolomTeks(colDLayanan, PesananRow.Detail::layanan);
        UiUtil.kolomRupiah(colDHarga, PesananRow.Detail::hargaSatuan);
        UiUtil.kolomAngka(colDJumlah, PesananRow.Detail::jumlah);
        UiUtil.kolomRupiah(colDSubtotal, PesananRow.Detail::subtotal);

        UiUtil.kolomTeks(colBTanggal, PesananRow.Bayar::tanggal);
        UiUtil.kolomTeks(colBMetode, PesananRow.Bayar::metode);
        UiUtil.kolomRupiah(colBJumlah, PesananRow.Bayar::jumlah);
        UiUtil.kolomRupiah(colBKembalian, PesananRow.Bayar::kembalian);
        UiUtil.kolomTeks(colBStatus, PesananRow.Bayar::status);

        // --- Filter
        ObservableList<String> opsiFilter = FXCollections.observableArrayList(SEMUA, KasirGateway.STATUS_DP);
        opsiFilter.addAll(KasirGateway.STATUS_PRODUKSI);
        cbFilterStatus.setItems(opsiFilter);
        cbFilterStatus.setValue(SEMUA);
        cbFilterStatus.valueProperty().addListener((o, lama, baru) -> terapkanFilter());
        tfCari.textProperty().addListener((o, lama, baru) -> terapkanFilter());

        cbStatusBaru.setItems(FXCollections.observableArrayList(KasirGateway.STATUS_PRODUKSI));

        tblPesanan.getSelectionModel().selectedItemProperty()
                .addListener((o, lama, baru) -> tampilkanDetail(baru));
        tampilkanDetail(null);
        muatUlang();
    }

    // ------------------------------------------------------------------ Data & tampilan

    @FXML
    private void muatUlang() {
        PesananRow terpilih = tblPesanan.getSelectionModel().getSelectedItem();
        Integer idTerpilih = terpilih == null ? null : terpilih.id();
        try {
            semua.setAll(gateway.daftarPesanan());
        } catch (KasirGateway.KasirException e) {
            UiUtil.error("Gagal memuat data", e.getMessage()
                    + "\n\nPeriksa koneksi database (Pengaturan Database pada layar Login).");
            return;
        }
        if (idTerpilih != null) {
            for (PesananRow r : tblPesanan.getItems()) {
                if (r.id() == idTerpilih) {
                    tblPesanan.getSelectionModel().select(r);
                    break;
                }
            }
        }
    }

    private void terapkanFilter() {
        String kata = tfCari.getText() == null ? "" : tfCari.getText().trim().toLowerCase();
        String status = cbFilterStatus.getValue();
        tersaring.setPredicate(r -> {
            boolean cocokKata = kata.isEmpty()
                    || String.valueOf(r.id()).contains(kata)
                    || String.valueOf(r.pelanggan()).toLowerCase().contains(kata);
            boolean cocokStatus = status == null || SEMUA.equals(status) || status.equals(r.status());
            return cocokKata && cocokStatus;
        });
    }

    private void tampilkanDetail(PesananRow r) {
        if (r == null) {
            tblDetail.setItems(FXCollections.observableArrayList());
            tblBayar.setItems(FXCollections.observableArrayList());
            lblSisa.setText("Pilih pesanan pada tabel");
            cbStatusBaru.setValue(null);
            btnUbahStatus.setDisable(true);
            btnLunasi.setDisable(true);
            return;
        }
        tblDetail.setItems(FXCollections.observableArrayList(r.detail()));
        tblBayar.setItems(FXCollections.observableArrayList(r.pembayaran()));
        lblSisa.setText("Pesanan #" + r.id() + " | Total " + UiUtil.rupiah(r.total())
                + " | Sisa " + UiUtil.rupiah(r.sisa()));
        cbStatusBaru.setValue(KasirGateway.STATUS_PRODUKSI.contains(r.status()) ? r.status() : null);
        btnUbahStatus.setDisable(false);
        btnLunasi.setDisable(r.lunas());
    }

    // ------------------------------------------------------------------ Aksi

    @FXML
    private void ubahStatus() {
        PesananRow r = tblPesanan.getSelectionModel().getSelectedItem();
        String baru = cbStatusBaru.getValue();
        if (r == null) {
            UiUtil.warn("Pesanan belum dipilih", "Pilih pesanan pada tabel terlebih dahulu.");
            return;
        }
        if (baru == null) {
            UiUtil.warn("Status belum dipilih", "Pilih status baru pada daftar.");
            return;
        }
        if (baru.equals(r.status())) {
            UiUtil.info("Tidak ada perubahan", "Pesanan #" + r.id() + " sudah berstatus " + baru + ".");
            return;
        }
        if (!UiUtil.konfirmasi("Ubah Status", "Ubah status pesanan #" + r.id() + " dari '" + r.status()
                + "' menjadi '" + baru + "'?")) {
            return;
        }
        try {
            gateway.ubahStatus(r, baru);
        } catch (KasirGateway.KasirException e) {
            UiUtil.error("Gagal mengubah status", e.getMessage());
            return;
        }
        muatUlang();
    }

    @FXML
    private void lunasi() {
        PesananRow r = tblPesanan.getSelectionModel().getSelectedItem();
        if (r == null || r.lunas()) {
            return;
        }
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Pelunasan Pesanan #" + r.id());
        dialog.setHeaderText("Sisa tagihan: " + UiUtil.rupiah(r.sisa()));
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<String> cbMetode = new ComboBox<>(FXCollections.observableArrayList(KasirGateway.METODE));
        cbMetode.setValue(KasirGateway.METODE_TUNAI);
        TextField tfBayar = new TextField(UiUtil.plain(r.sisa()));
        Label lblError = new Label();
        lblError.setStyle("-fx-text-fill: #b91c1c;");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));
        grid.addRow(0, new Label("Metode"), cbMetode);
        grid.addRow(1, new Label("Jumlah bayar"), tfBayar);
        grid.add(lblError, 0, 2, 2, 1);
        dialog.getDialogPane().setContent(grid);

        final double[] kembalian = new double[1];
        final boolean[] sukses = new boolean[1];
        Node tombolOk = dialog.getDialogPane().lookupButton(ButtonType.OK);
        tombolOk.addEventFilter(ActionEvent.ACTION, ev -> {
            double bayar;
            try {
                bayar = UiUtil.parseRupiah(tfBayar.getText());
            } catch (NumberFormatException ex) {
                lblError.setText("Jumlah bayar harus berupa angka, contoh: 50000");
                ev.consume();
                return;
            }
            try {
                gateway.lunasi(r, cbMetode.getValue(), bayar);
                kembalian[0] = KasirGateway.hitungKembalian(cbMetode.getValue(), r.sisa(), bayar);
                sukses[0] = true;
            } catch (KasirGateway.KasirException ex) {
                lblError.setText(ex.getMessage());
                ev.consume();
            }
        });
        Platform.runLater(tfBayar::requestFocus);
        dialog.showAndWait();

        if (sukses[0]) {
            UiUtil.info("Pelunasan tersimpan", "Pembayaran untuk pesanan #" + r.id() + " berhasil dicatat."
                    + "\nKembalian: " + UiUtil.rupiah(kembalian[0]));
            muatUlang();
        }
    }
}
