package com.itakoreso.controller;

import java.util.List;

import com.itakoreso.dao.AkunDAO;
import com.itakoreso.model.Akun;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * KHUSUS PENGUJIAN LOKAL, JANGAN DI-COMMIT.
 * Melewati layar Login: langsung login lewat AkunDAO lalu membuka Dashboard Kasir.
 * Argumen opsional: [username] [password]. Bawaan: kasir / kasir123 (sesuaikan dengan seed.sql).
 */
public class KasirDevApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        List<String> arg = getParameters().getRaw();
        String username = arg.size() > 0 ? arg.get(0) : "kasir";
        String password = arg.size() > 1 ? arg.get(1) : "kasir123";
        try {
            Akun akun = new AkunDAO().login(username, password);
            if (akun == null) {
                UiUtil.error("Login dev gagal", "Username/password salah: " + username
                        + "\nSesuaikan dengan data pada seed.sql.");
                Platform.exit();
                return;
            }
            KasirGateway.setAkunAktif(akun);
        } catch (Exception e) {
            UiUtil.error("Login dev gagal", String.valueOf(e.getMessage()));
            Platform.exit();
            return;
        }
        Parent root = FXMLLoader.load(getClass().getResource("/fxml/DashboardKasir.fxml"));
        stage.setTitle("DEV - Dashboard Kasir");
        stage.setScene(new Scene(root));
        stage.show();
    }
}
