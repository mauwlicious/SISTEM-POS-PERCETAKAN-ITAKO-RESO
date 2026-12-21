package com.itakoreso.controller;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

import com.itakoreso.dao.LayananDAO;
import com.itakoreso.model.Akun;
import com.itakoreso.model.Layanan;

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

    private final LayananDAO layananDAO = new LayananDAO();
    private final ObservableList<Layanan> masterData = FXCollections.observableArrayList();

    @FXML private Label lblActiveUser;
    @FXML private TextField txtCari;
    @FXML private TableView<Layanan> tblLayanan;
    @FXML private TableColumn<Layanan, Integer> colId;
    @FXML private TableColumn<Layanan, String> colNama;
    @FXML private TableColumn<Layanan, String> colHarga;

    @FXML private ComboBox<String> cbKategori;
    @FXML private TextField txtNamaLayanan;
    @FXML private TextField txtHarga;
    @FXML private TextArea txtDeskripsi;

    @FXML private Button btnTambah;
    @FXML private Button btnUbah;
    @FXML private Button btnHapus;

    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
    private Layanan selectedLayanan;

    @FXML
    public void initialize() {
        Akun aktif = SessionManager.getCurrentAkun();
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

        FilteredList<Layanan> filtered = new FilteredList<>(masterData, p -> true);
        txtCari.textProperty().addListener((obs, oldVal, newVal) -> {
            String keyword = newVal == null ? "" : newVal.toLowerCase().trim();
            filtered.setPredicate(l -> keyword.isEmpty() || l.getNamaLayanan().toLowerCase().contains(keyword));
        });
        tblLayanan.setItems(filtered);

        tblLayanan.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) populateForm(newSel);
        });

        loadDataFromDatabase();
        resetForm();
    }

    private void loadDataFromDatabase() {
        try {
            masterData.setAll(layananDAO.getAll());
        } catch (SQLException e) {
            SessionManager.showAlert(Alert.AlertType.ERROR, "Error Database",
                    "Gagal memuat data layanan dari PostgreSQL:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleTambah() {
        Layanan baru = buildFromForm(0);
        if (baru == null) return;

        try {
            if (layananDAO.insert(baru)) {
                loadDataFromDatabase();
                SessionManager.showAlert(Alert.AlertType.INFORMATION, "Berhasil",
                        "Layanan baru berhasil disimpan ke database.");
                resetForm();
            }
        } catch (SQLException e) {
            SessionManager.showAlert(Alert.AlertType.ERROR, "Gagal Simpan",
                    "Gagal menambahkan layanan ke database:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleUbah() {
        if (selectedLayanan == null) return;
        Layanan updated = buildFromForm(selectedLayanan.getIdLayanan());
        if (updated == null) return;

        try {
            if (layananDAO.update(updated)) {
                loadDataFromDatabase();
                SessionManager.showAlert(Alert.AlertType.INFORMATION, "Berhasil",
                        "Data layanan berhasil diperbarui di database.");
                resetForm();
            }
        } catch (SQLException e) {
            SessionManager.showAlert(Alert.AlertType.ERROR, "Gagal Ubah",
                    "Gagal memperbarui layanan di database:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleHapus() {
        if (selectedLayanan == null) return;
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Konfirmasi Hapus");
        confirm.setHeaderText(null);
        confirm.setContentText("Hapus layanan \"" + selectedLayanan.getNamaLayanan() + "\" dari database?");
        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                if (layananDAO.delete(selectedLayanan.getIdLayanan())) {
                    loadDataFromDatabase();
                    SessionManager.showAlert(Alert.AlertType.INFORMATION, "Berhasil",
                            "Layanan berhasil dihapus dari database.");
                    resetForm();
                }
            } catch (SQLException e) {
                SessionManager.showAlert(Alert.AlertType.ERROR, "Gagal Hapus",
                        "Layanan tidak dapat dihapus (kemungkinan sudah dipakai pada transaksi pesanan):\n" + e.getMessage());
            }
        }
    }

    @FXML
    private void handleBatal() {
        resetForm();
    }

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

    private Layanan buildFromForm(int id) {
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
        return new Layanan(id, formattedNama, deskripsi.isEmpty() ? "-" : deskripsi, harga);
    }

    private void populateForm(Layanan layanan) {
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