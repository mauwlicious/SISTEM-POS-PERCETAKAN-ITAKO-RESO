package com.itakoreso.controller;

import java.io.IOException;
import java.net.URL;

import com.itakoreso.model.Akun;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/** Controller Dashboard Kasir: sidebar + area konten untuk Transaksi POS dan Daftar Pesanan. */
public class DashboardKasirController {

    @FXML private Label lblPengguna;
    @FXML private Button btnMenuPos;
    @FXML private Button btnMenuDaftar;
    @FXML private StackPane areaKonten;

    @FXML
    private void initialize() {
        Akun akun = KasirGateway.getAkunAktif();
        lblPengguna.setText(akun == null ? "(belum login)" : akun.getNamaPengguna() + " | " + akun.getRole());
        bukaPos();
    }

    @FXML
    private void bukaPos() {
        tampilkan("/fxml/TransaksiPOS.fxml", btnMenuPos);
    }

    @FXML
    private void bukaDaftarPesanan() {
        tampilkan("/fxml/DaftarPesanan.fxml", btnMenuDaftar);
    }

    @FXML
    private void logout() {
        if (!UiUtil.konfirmasi("Logout", "Keluar dari akun kasir?")) {
            return;
        }
        Akun akun = KasirGateway.getAkunAktif();
        if (akun != null) {
            akun.logout();
        }
        KasirGateway.setAkunAktif(null);
        try {
            URL lokasi = getClass().getResource("/fxml/LoginView.fxml");
            Parent login = FXMLLoader.load(lokasi);
            Stage stage = (Stage) areaKonten.getScene().getWindow();
            stage.setScene(new Scene(login));
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (IOException | RuntimeException e) {
            UiUtil.error("Gagal kembali ke layar login", String.valueOf(e.getMessage()));
        }
    }

    private void tampilkan(String lokasiFxml, Button menuAktif) {
        try {
            URL lokasi = getClass().getResource(lokasiFxml);
            if (lokasi == null) {
                throw new IOException("File tidak ditemukan: " + lokasiFxml);
            }
            Parent isi = FXMLLoader.load(lokasi);
            areaKonten.getChildren().setAll(isi);
            btnMenuPos.getStyleClass().remove("menu-aktif");
            btnMenuDaftar.getStyleClass().remove("menu-aktif");
            menuAktif.getStyleClass().add("menu-aktif");
        } catch (IOException e) {
            UiUtil.error("Gagal membuka layar", e.getMessage());
        }
    }
}
