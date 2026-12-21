package com.itakoreso.controller;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class KelolaLayananController {

    // Model dummy sementara (nanti diganti com.itakoreso.model.Layanan & LayananDAO)
    public static class DummyLayanan {
        private final int idLayanan;
        private String namaLayanan;
        private String deskripsi;
        private double harga;

        public DummyLayanan(int idLayanan, String namaLayanan, String deskripsi, double harga) {
            this.idLayanan = idLayanan;
            this.namaLayanan = namaLayanan;
            this.deskripsi = deskripsi;
            this.harga = harga;
        }

        public int getIdLayanan() { return idLayanan; }
        public String getNamaLayanan() { return namaLayanan; }
        public String getDeskripsi() { return deskripsi; }
        public double getHarga() { return harga; }
        public void setNamaLayanan(String namaLayanan) { this.namaLayanan = namaLayanan; }
        public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
        public void setHarga(double harga) { this.harga = harga; }
    }

    private static final ObservableList<DummyLayanan> DUMMY_DATA = FXCollections.observableArrayList(
            new DummyLayanan(1, "[Banner] Spanduk Outdoor Flexi 280g", "Cetak per meter", 25000),
            new DummyLayanan(2, "[Stiker] Stiker Vinyl A3+ Kiss Cut", "Anti air", 15000),
            new DummyLayanan(3, "[Kartu Nama] Art Carton 260g (1 Box)", "Isi 100 lembar", 35000),
            new DummyLayanan(4, "[Brosur] Art Paper 150g A5 (1 Rim)", "Full color 1 sisi", 180000)
    );
    private static int nextId = 5;

    @FXML private Label lblActiveUser;
    @FXML private TextField txtCari;
    @FXML private TableView<DummyLayanan> tblLayanan;
    @FXML private TableColumn<DummyLayanan, Integer> colId;
    @FXML private TableColumn<DummyLayanan, String> colNama;
    @FXML private TableColumn<DummyLayanan, String> colHarga;

    @FXML private ComboBox<String> cbKategori;
    @FXML private TextField txtNamaLayanan;
    @FXML private TextField txtHarga;
    @FXML private TextArea txtDeskripsi;

    @FXML private Button btnTambah;
    @FXML private Button btnUbah;
    @FXML private Button btnHapus;

    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
    private DummyLayanan selectedLayanan;

    @FXML
    public void initialize() {
        SessionManager.DummyAkun aktif = SessionManager.getCurrentAkun();
        if (aktif != null) {
            lblActiveUser.setText(aktif.getNamaPengguna() + " (" + aktif.getRole() + ")");
        }

        cbKategori.setItems(FXCollections.observableArrayList(
                "Banner", "Stiker", "Cetak Dokumen", "Kartu Nama", "Brosur", "Lainnya"
        ));
        cbKategori.getSelectionModel().selectFirst();

        colId.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getIdLayanan()));
        colNama.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNamaLayanan()));
        colHarga.setCellValueFactory(data -> new SimpleStringProperty(rupiahFormat.format(data.getValue().getHarga())));

        FilteredList<DummyLayanan> filtered = new FilteredList<>(DUMMY_DATA, p -> true);
        txtCari.textProperty().addListener((obs, oldVal, newVal) -> {
            String keyword = newVal == null ? "" : newVal.toLowerCase().trim();
            filtered.setPredicate(l -> keyword.isEmpty() || l.getNamaLayanan().toLowerCase().contains(keyword));
        });
        tblLayanan.setItems(filtered);

        tblLayanan.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) populateForm(newSel);
        });

        resetForm();
    }

    @FXML
    private void handleTambah() {
        DummyLayanan baru = buildFromForm(nextId);
        if (baru == null) return;
        nextId++;
        DUMMY_DATA.add(baru);
        SessionManager.showAlert(Alert.AlertType.INFORMATION, "Berhasil", "Layanan baru ditambahkan (Mode Dummy).");
        resetForm();
    }

    @FXML
    private void handleUbah() {
        if (selectedLayanan == null) return;
        DummyLayanan updated = buildFromForm(selectedLayanan.getIdLayanan());
        if (updated == null) return;

        selectedLayanan.setNamaLayanan(updated.getNamaLayanan());
        selectedLayanan.setHarga(updated.getHarga());
        selectedLayanan.setDeskripsi(updated.getDeskripsi());
        tblLayanan.refresh();

        SessionManager.showAlert(Alert.AlertType.INFORMATION, "Berhasil", "Layanan diperbarui (Mode Dummy).");
        resetForm();
    }

    @FXML
    private void handleHapus() {
        if (selectedLayanan == null) return;
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Konfirmasi Hapus");
        confirm.setHeaderText(null);
        confirm.setContentText("Hapus layanan \"" + selectedLayanan.getNamaLayanan() + "\"?");
        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            DUMMY_DATA.remove(selectedLayanan);
            resetForm();
        }
    }

    @FXML private void handleBatal() { resetForm(); }

    @FXML
    private void goToKelolaPengguna() {
        SessionManager.switchScene(tblLayanan, "/fxml/KelolaPengguna.fxml",
                "ITAKO RESO - Dashboard Admin (Kelola Pengguna)", 1080, 680);
    }

    @FXML
    private void handleLogout() {
        SessionManager.clearSession();
        SessionManager.switchScene(tblLayanan, "/fxml/LoginView.fxml", "ITAKO RESO - Login", 640, 460);
    }

    private DummyLayanan buildFromForm(int id) {
        String kategori = cbKategori.getValue();
        String namaRaw = txtNamaLayanan.getText().trim();
        String hargaRaw = txtHarga.getText().trim();
        String deskripsi = txtDeskripsi.getText().trim();

        if (namaRaw.isEmpty() || hargaRaw.isEmpty()) {
            SessionManager.showAlert(Alert.AlertType.WARNING, "Validasi Input", "Nama layanan dan harga wajib diisi.");
            return null;
        }
        double harga;
        try {
            harga = Double.parseDouble(hargaRaw);
            if (harga < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            SessionManager.showAlert(Alert.AlertType.WARNING, "Validasi Input", "Harga harus berupa angka positif.");
            return null;
        }

        String formattedNama = (kategori != null && !kategori.isEmpty())
                ? "[" + kategori + "] " + namaRaw
                : namaRaw;
        return new DummyLayanan(id, formattedNama, deskripsi.isEmpty() ? "-" : deskripsi, harga);
    }

    private void populateForm(DummyLayanan layanan) {
        selectedLayanan = layanan;
        String fullNama = layanan.getNamaLayanan();
        if (fullNama.startsWith("[") && fullNama.contains("] ")) {
            int closeIdx = fullNama.indexOf("] ");
            cbKategori.setValue(fullNama.substring(1, closeIdx));
            txtNamaLayanan.setText(fullNama.substring(closeIdx + 2));
        } else {
            cbKategori.setValue("Lainnya");
            txtNamaLayanan.setText(fullNama);
        }
        txtHarga.setText(String.valueOf((long) layanan.getHarga()));
        txtDeskripsi.setText(layanan.getDeskripsi());

        btnTambah.setDisable(true);
        btnUbah.setDisable(false);
        btnHapus.setDisable(false);
    }

    private void resetForm() {
        selectedLayanan = null;
        tblLayanan.getSelectionModel().clearSelection();
        cbKategori.getSelectionModel().selectFirst();
        txtNamaLayanan.clear();
        txtHarga.clear();
        txtDeskripsi.clear();

        btnTambah.setDisable(false);
        btnUbah.setDisable(true);
        btnHapus.setDisable(true);
    }
}
