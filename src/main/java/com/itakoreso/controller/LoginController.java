package com.itakoreso.controller;

import java.io.IOException;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;
    @FXML private Button btnLogin;

    @FXML
    public void initialize() {
        hideError();
    }

    @FXML
    private void handleLogin() {
        hideError();
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Username dan kata sandi tidak boleh kosong.");
            return;
        }

        // Autentikasi dummy sementara (nanti diganti akunDAO.login(username, password))
        SessionManager.DummyAkun akun = SessionManager.DUMMY_AKUN_LIST.stream()
                .filter(a -> a.getUsername().equals(username) && a.getPassword().equals(password))
                .findFirst()
                .orElse(null);

        if (akun == null) {
            showError("Username atau kata sandi salah. (Dummy: admin/admin123 atau kasir/kasir123)");
            return;
        }

        SessionManager.setCurrentAkun(akun);

        if (akun instanceof SessionManager.DummyAdmin) {
            SessionManager.switchScene(
                    btnLogin,
                    "/fxml/KelolaLayanan.fxml",
                    "ITAKO RESO - Dashboard Admin (Kelola Layanan)",
                    1080, 680
            );
        } else if (akun instanceof SessionManager.DummyKasir) {
            if (getClass().getResource("/fxml/TransaksiPOS.fxml") == null) {
                SessionManager.showAlert(Alert.AlertType.INFORMATION, "Login Kasir Berhasil",
                        "Autentikasi Kasir sukses!\nLayar TransaksiPOS.fxml sedang dikerjakan oleh Front End Dev B.");
                return;
            }
            SessionManager.switchScene(
                    btnLogin,
                    "/fxml/TransaksiPOS.fxml",
                    "ITAKO RESO - Transaksi POS Kasir",
                    1150, 700
            );
        }
    }

    @FXML
    private void handleBatal() {
        txtUsername.clear();
        txtPassword.clear();
        hideError();
        Platform.exit();
    }

    @FXML
    private void handleOpenDbConfig() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/DbConfigDialog.fxml"));
            Parent root = loader.load();
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Pengaturan Koneksi Database PostgreSQL");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initOwner(btnLogin.getScene().getWindow());
            dialogStage.setScene(new Scene(root));
            dialogStage.setResizable(false);
            dialogStage.showAndWait();
        } catch (IOException e) {
            SessionManager.showAlert(Alert.AlertType.ERROR, "Error",
                    "Gagal membuka dialog Pengaturan Database: " + e.getMessage());
        }
    }

    private void showError(String message) {
        lblError.setText(message);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    private void hideError() {
        lblError.setText("");
        lblError.setVisible(false);
        lblError.setManaged(false);
    }
}
