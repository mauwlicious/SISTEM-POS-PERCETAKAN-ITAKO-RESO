package com.itakoreso.controller;

import java.io.IOException;

import com.itakoreso.model.Akun;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class SessionManager {

    private static Akun currentAkun;

    public static Akun getCurrentAkun() {
        return currentAkun;
    }

    public static void setCurrentAkun(Akun akun) {
        currentAkun = akun;
    }

    public static void clearSession() {
        if (currentAkun != null) {
            currentAkun.logout();
        }
        currentAkun = null;
    }

    public static String getPolimorfikProfilText(Akun akun) {
        return (akun == null) ? "Tidak ada pengguna aktif." : akun.getInfoProfil();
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