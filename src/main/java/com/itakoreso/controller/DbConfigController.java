package com.itakoreso.controller;

import java.sql.Connection;

import com.itakoreso.config.ConfigManager;
import com.itakoreso.config.DatabaseConnection;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class DbConfigController {

    @FXML private TextField txtHost;
    @FXML private TextField txtPort;
    @FXML private TextField txtDatabase;
    @FXML private TextField txtUser;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblStatus;

    @FXML
    public void initialize() {
        txtHost.setText(ConfigManager.getHost());
        txtPort.setText(ConfigManager.getPort());
        txtDatabase.setText(ConfigManager.getDbName()); // diubah dari getDatabase()
        txtUser.setText(ConfigManager.getUser());       // diubah dari getUsername()
        txtPassword.setText(ConfigManager.getPassword());
    }


    @FXML
    private void handleTestConnection() {
        if (!validateInputs()) return;

        // Simpan sementara agar DatabaseConnection.getConnection() membaca nilai terbaru
        saveToConfigManager();

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null && !conn.isClosed()) {
                lblStatus.setStyle("-fx-text-fill: #16A34A; -fx-font-weight: bold;");
                lblStatus.setText("✔ Koneksi berhasil ke database " + txtDatabase.getText().trim() + "!");
            } else {
                lblStatus.setStyle("-fx-text-fill: #DC2626;");
                lblStatus.setText("✘ Koneksi gagal: objek Connection kosong.");
            }
        } catch (Exception e) {
            lblStatus.setStyle("-fx-text-fill: #DC2626;");
            lblStatus.setText("✘ Koneksi gagal: " + e.getMessage());
        }
    }

    @FXML
    private void handleSave() {
        if (!validateInputs()) return;

        try {
            saveToConfigManager();
            lblStatus.setStyle("-fx-text-fill: #16A34A; -fx-font-weight: bold;");
            lblStatus.setText("✔ Konfigurasi berhasil disimpan ke db.properties.");
        } catch (Exception e) {
            lblStatus.setStyle("-fx-text-fill: #DC2626;");
            lblStatus.setText("✘ Gagal menyimpan konfigurasi: " + e.getMessage());
        }
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) txtHost.getScene().getWindow();
        stage.close();
    }

    private void saveToConfigManager() {
        // Sesuaikan urutan parameter dengan signature ConfigManager.saveConfig(...) dari Core Lead
        ConfigManager.saveConfig(
                txtHost.getText().trim(),
                txtPort.getText().trim(),
                txtDatabase.getText().trim(),
                txtUser.getText().trim(),
                txtPassword.getText()
        );
    }

    private boolean validateInputs() {
        if (txtHost.getText().trim().isEmpty()
                || txtPort.getText().trim().isEmpty()
                || txtDatabase.getText().trim().isEmpty()
                || txtUser.getText().trim().isEmpty()) {
            lblStatus.setStyle("-fx-text-fill: #DC2626;");
            lblStatus.setText("Host, Port, Nama Database, dan Username wajib diisi.");
            return false;
        }
        return true;
    }
}
