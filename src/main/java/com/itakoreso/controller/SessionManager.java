package com.itakoreso.controller;

import java.io.IOException;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class SessionManager {

    // ===== MODEL DUMMY SEMENTARA (Akan diganti com.itakoreso.model.Akun setelah Back End merge) =====
    public static abstract class DummyAkun {
        private int idPengguna;
        private String namaPengguna;
        private String username;
        private String password;
        private String role;

        public DummyAkun(int idPengguna, String namaPengguna, String username, String password, String role) {
            this.idPengguna = idPengguna;
            this.namaPengguna = namaPengguna;
            this.username = username;
            this.password = password;
            this.role = role;
        }

        public int getIdPengguna() { return idPengguna; }
        public String getNamaPengguna() { return namaPengguna; }
        public String getUsername() { return username; }
        public String getPassword() { return password; }
        public String getRole() { return role; }
        public abstract String tampilProfilText();
    }

    public static class DummyAdmin extends DummyAkun {
        public DummyAdmin(int id, String nama, String user, String pass) {
            super(id, nama, user, pass, "Admin");
        }
        @Override
        public String tampilProfilText() {
            return "[ADMIN] " + getNamaPengguna() + " (@" + getUsername() + ") — Hak Akses: Kelola Layanan & Kelola Pengguna";
        }
    }

    public static class DummyKasir extends DummyAkun {
        public DummyKasir(int id, String nama, String user, String pass) {
            super(id, nama, user, pass, "Kasir");
        }
        @Override
        public String tampilProfilText() {
            return "[KASIR] " + getNamaPengguna() + " (@" + getUsername() + ") — Hak Akses: Transaksi POS & Daftar Pesanan";
        }
    }

    // Data pengguna dummy default untuk pengujian lokal
    public static final ObservableList<DummyAkun> DUMMY_AKUN_LIST = FXCollections.observableArrayList(
            new DummyAdmin(1, "Administrator ITAKO", "admin", "admin123"),
            new DummyKasir(2, "Kasir Utama", "kasir", "kasir123")
    );

    private static DummyAkun currentAkun;

    public static DummyAkun getCurrentAkun() { return currentAkun; }
    public static void setCurrentAkun(DummyAkun akun) { currentAkun = akun; }
    public static void clearSession() { currentAkun = null; }

    public static String getPolimorfikProfilText(DummyAkun akun) {
        return (akun == null) ? "Tidak ada pengguna aktif." : akun.tampilProfilText();
    }

    public static void switchScene(Node sourceNode, String fxmlPath, String title, double width, double height) {
        try {
            FXMLLoader loader = new FXMLLoader(SessionManager.class.getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) sourceNode.getScene().getWindow();
            Scene scene = new Scene(root, width, height);
            stage.setTitle(title);
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException | NullPointerException e) {
            showAlert(Alert.AlertType.ERROR, "Kesalahan Navigasi",
                    "Gagal memuat tampilan: " + fxmlPath + "\nDetail: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
