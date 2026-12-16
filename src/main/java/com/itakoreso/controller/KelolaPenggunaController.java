package com.itakoreso.controller;

import java.util.Optional;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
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

    private static int nextId = 3;

    @FXML private Label lblActiveUser;
    @FXML private Label lblProfilPolimorfik;

    @FXML private TableView<SessionManager.DummyAkun> tblPengguna;
    @FXML private TableColumn<SessionManager.DummyAkun, Integer> colId;
    @FXML private TableColumn<SessionManager.DummyAkun, String> colNama;
    @FXML private TableColumn<SessionManager.DummyAkun, String> colUsername;
    @FXML private TableColumn<SessionManager.DummyAkun, String> colRole;

    @FXML private TextField txtNama;
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<String> cbRole;

    @FXML private Button btnTambah;
    @FXML private Button btnUbah;
    @FXML private Button btnHapus;

    private SessionManager.DummyAkun selectedAkun;

    @FXML
    public void initialize() {
        SessionManager.DummyAkun aktif = SessionManager.getCurrentAkun();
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

        tblPengguna.setItems(SessionManager.DUMMY_AKUN_LIST);
        tblPengguna.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) populateForm(newSel);
        });

        resetForm();
    }

    @FXML
    private void handleCekProfilTerpilih() {
        SessionManager.DummyAkun target = (selectedAkun != null) ? selectedAkun : SessionManager.getCurrentAkun();
        if (target == null) return;
        SessionManager.showAlert(Alert.AlertType.INFORMATION,
                "Profil Polimorfik (" + target.getClass().getSimpleName() + ")",
                SessionManager.getPolimorfikProfilText(target));
    }

    @FXML
    private void handleTambah() {
        SessionManager.DummyAkun baru = buildAkunFromForm(nextId);
        if (baru == null) return;
        nextId++;
        SessionManager.DUMMY_AKUN_LIST.add(baru);
        SessionManager.showAlert(Alert.AlertType.INFORMATION, "Berhasil", "Pengguna baru ditambahkan (Mode Dummy).");
        resetForm();
    }

    @FXML
    private void handleUbah() {
        if (selectedAkun == null) return;
        SessionManager.DummyAkun updated = buildAkunFromForm(selectedAkun.getIdPengguna());
        if (updated == null) return;

        int idx = SessionManager.DUMMY_AKUN_LIST.indexOf(selectedAkun);
        if (idx >= 0) {
            SessionManager.DUMMY_AKUN_LIST.set(idx, updated);
        }
        SessionManager.showAlert(Alert.AlertType.INFORMATION, "Berhasil", "Data pengguna diperbarui (Mode Dummy).");
        resetForm();
    }

    @FXML
    private void handleHapus() {
        if (selectedAkun == null) return;
        SessionManager.DummyAkun aktif = SessionManager.getCurrentAkun();
        if (aktif != null && aktif.getIdPengguna() == selectedAkun.getIdPengguna()) {
            SessionManager.showAlert(Alert.AlertType.WARNING, "Tidak Diizinkan",
                    "Anda tidak dapat menghapus akun yang sedang login.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Konfirmasi Hapus");
        confirm.setHeaderText(null);
        confirm.setContentText("Hapus pengguna \"" + selectedAkun.getNamaPengguna() + "\"?");
        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            SessionManager.DUMMY_AKUN_LIST.remove(selectedAkun);
            resetForm();
        }
    }

    @FXML private void handleBatal() { resetForm(); }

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

    private SessionManager.DummyAkun buildAkunFromForm(int id) {
        String nama = txtNama.getText().trim();
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();
        String role = cbRole.getValue();

        if (nama.isEmpty() || username.isEmpty() || password.isEmpty() || role == null) {
            SessionManager.showAlert(Alert.AlertType.WARNING, "Validasi Input", "Semua field wajib diisi.");
            return null;
        }
        return "Admin".equalsIgnoreCase(role)
                ? new SessionManager.DummyAdmin(id, nama, username, password)
                : new SessionManager.DummyKasir(id, nama, username, password);
    }

    private void populateForm(SessionManager.DummyAkun akun) {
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
