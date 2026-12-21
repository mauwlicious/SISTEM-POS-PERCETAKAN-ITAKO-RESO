package com.itakoreso.controller;

import java.sql.SQLException;
import java.util.Optional;

import com.itakoreso.dao.AkunDAO;
import com.itakoreso.model.Admin;
import com.itakoreso.model.Akun;
import com.itakoreso.model.Kasir;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class KelolaPenggunaController {

    private final AkunDAO akunDAO = new AkunDAO();
    private final ObservableList<Akun> masterAkun = FXCollections.observableArrayList();

    @FXML private Label lblActiveUser;
    @FXML private Label lblProfilPolimorfik;

    @FXML private TableView<Akun> tblPengguna;
    @FXML private TableColumn<Akun, Integer> colId;
    @FXML private TableColumn<Akun, String> colNama;
    @FXML private TableColumn<Akun, String> colUsername;
    @FXML private TableColumn<Akun, String> colRole;

    @FXML private TextField txtNama;
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<String> cbRole;

    @FXML private Button btnTambah;
    @FXML private Button btnUbah;
    @FXML private Button btnHapus;

    private Akun selectedAkun;

    @FXML
    public void initialize() {
        Akun aktif = SessionManager.getCurrentAkun();
        if (aktif != null) {
            lblActiveUser.setText(aktif.getNamaPengguna() + " (" + aktif.getRole() + ")");
            lblProfilPolimorfik.setText(SessionManager.getPolimorfikProfilText(aktif));
        }

        cbRole.setItems(FXCollections.observableArrayList("Admin", "Kasir"));
        cbRole.getSelectionModel().select("Kasir");

        colId.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getIdPengguna()));
        colNama.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNamaPengguna()));
        colUsername.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUsername()));
        colRole.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRole()));

        tblPengguna.setItems(masterAkun);
        tblPengguna.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) populateForm(newSel);
        });

        loadDataFromDatabase();
        resetForm();
    }

    private void loadDataFromDatabase() {
        try {
            masterAkun.setAll(akunDAO.getAll());
        } catch (SQLException e) {
            SessionManager.showAlert(Alert.AlertType.ERROR, "Error Database",
                    "Gagal memuat data pengguna dari PostgreSQL:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleCekProfilTerpilih() {
        if (selectedAkun != null) {
            SessionManager.showAlert(Alert.AlertType.INFORMATION,
                    "Profil Polimorfik (" + selectedAkun.getClass().getSimpleName() + ")",
                    selectedAkun.getInfoProfil());
            return;
        }
        Akun aktif = SessionManager.getCurrentAkun();
        if (aktif != null) {
            SessionManager.showAlert(Alert.AlertType.INFORMATION,
                    "Profil Polimorfik (" + aktif.getClass().getSimpleName() + ")",
                    SessionManager.getPolimorfikProfilText(aktif));
        }
    }

    @FXML
    private void handleTambah() {
        Akun baru = buildAkunFromForm(0, true);
        if (baru == null) return;

        try {
            if (akunDAO.insert(baru)) {
                loadDataFromDatabase();
                SessionManager.showAlert(Alert.AlertType.INFORMATION, "Berhasil",
                        "Pengguna baru berhasil disimpan ke database.");
                resetForm();
            }
        } catch (SQLException e) {
            SessionManager.showAlert(Alert.AlertType.ERROR, "Gagal Simpan",
                    "Gagal menambahkan pengguna (pastikan username belum dipakai):\n" + e.getMessage());
        }
    }

    @FXML
    private void handleUbah() {
        if (selectedAkun == null) return;
        boolean ubahPassword = !txtPassword.getText().isEmpty();
        Akun updated = buildAkunFromForm(selectedAkun.getIdPengguna(), ubahPassword);
        if (updated == null) return;

        try {
            if (akunDAO.update(updated, ubahPassword)) {
                loadDataFromDatabase();
                SessionManager.showAlert(Alert.AlertType.INFORMATION, "Berhasil",
                        "Data pengguna berhasil diperbarui di database.");
                resetForm();
            }
        } catch (SQLException e) {
            SessionManager.showAlert(Alert.AlertType.ERROR, "Gagal Ubah",
                    "Gagal memperbarui pengguna di database:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleHapus() {
        if (selectedAkun == null) return;
        Akun aktif = SessionManager.getCurrentAkun();
        if (aktif != null && aktif.getIdPengguna() == selectedAkun.getIdPengguna()) {
            SessionManager.showAlert(Alert.AlertType.WARNING, "Tidak Diizinkan",
                    "Anda tidak dapat menghapus akun yang sedang login.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Konfirmasi Hapus");
        confirm.setHeaderText(null);
        confirm.setContentText("Hapus pengguna \"" + selectedAkun.getNamaPengguna() + "\" dari database?");
        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                if (akunDAO.delete(selectedAkun.getIdPengguna())) {
                    loadDataFromDatabase();
                    SessionManager.showAlert(Alert.AlertType.INFORMATION, "Berhasil",
                            "Pengguna berhasil dihapus dari database.");
                    resetForm();
                }
            } catch (SQLException e) {
                SessionManager.showAlert(Alert.AlertType.ERROR, "Gagal Hapus",
                        "Pengguna tidak dapat dihapus (kemungkinan sudah menangani transaksi pesanan):\n" + e.getMessage());
            }
        }
    }

    @FXML
    private void handleBatal() {
        resetForm();
    }

    @FXML
    private void goToKelolaLayanan() {
        SessionManager.switchScene(tblPengguna, "/fxml/KelolaLayanan.fxml",
                "ITAKO RESO - Dashboard Admin (Kelola Layanan)", 1080, 680);
    }

    @FXML
    private void handleLogout() {
        SessionManager.clearSession();
        SessionManager.switchScene(tblPengguna, "/fxml/LoginView.fxml", "ITAKO RESO - Login", 640, 460);
    }

    private Akun buildAkunFromForm(int id, boolean wajibPassword) {
        String nama = txtNama.getText().trim();
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();
        String role = cbRole.getValue();

        if (nama.isEmpty() || username.isEmpty() || role == null) {
            SessionManager.showAlert(Alert.AlertType.WARNING, "Validasi Input", "Nama, username, dan role wajib diisi.");
            return null;
        }
        if (wajibPassword && password.isEmpty()) {
            SessionManager.showAlert(Alert.AlertType.WARNING, "Validasi Input", "Password wajib diisi untuk akun baru.");
            return null;
        }

        // Jika tidak ubah password saat edit, isi placeholder sementara agar tidak ditolak validasi setter Akun
        String passUntukModel = password.isEmpty() ? "UNCHANGED" : password;
        return "Admin".equalsIgnoreCase(role)
                ? new Admin(id, nama, username, passUntukModel)
                : new Kasir(id, nama, username, passUntukModel);
    }

    private void populateForm(Akun akun) {
        selectedAkun = akun;
        txtNama.setText(akun.getNamaPengguna());
        txtUsername.setText(akun.getUsername());
        txtPassword.clear();
        cbRole.setValue(akun.getRole());

        btnTambah.setDisable(true);
        btnUbah.setDisable(false);
        btnHapus.setDisable(false);
    }

    private void resetForm() {
        selectedAkun = null;
        tblPengguna.getSelectionModel().clearSelection();
        txtNama.clear();
        txtUsername.clear();
        txtPassword.clear();
        cbRole.setValue("Kasir");

        btnTambah.setDisable(false);
        btnUbah.setDisable(true);
        btnHapus.setDisable(true);
    }
}