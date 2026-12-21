package com.itakoreso.controller;

import java.io.IOException;
import java.sql.SQLException;

import com.itakoreso.dao.AkunDAO;
import com.itakoreso.model.Admin;
import com.itakoreso.model.Akun;
import com.itakoreso.model.Kasir;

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

    private final AkunDAO akunDAO = new AkunDAO();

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

        Akun akun;
        try {
            akun = akunDAO.login(username, password);
        } catch (SQLException e) {
            showError("Gagal terhubung ke database PostgreSQL. Cek Pengaturan Database.\nDetail: " + e.getMessage());
            return;
        }

        if (akun == null) {
            showError("Username atau kata sandi salah.");
            return;
        }

        SessionManager.setCurrentAkun(akun);

        if (akun instanceof Admin) {
            SessionManager.switchScene(
                    btnLogin,
                    "/fxml/KelolaLayanan.fxml",
                    "ITAKO RESO - Dashboard Admin (Kelola Layanan)",
                    1080, 680
            );
        } else if (akun instanceof Kasir) {
            SessionManager.switchScene(
                    btnLogin,
                    "/fxml/DashboardKasir.fxml",
                    "ITAKO RESO - Dashboard Kasir",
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