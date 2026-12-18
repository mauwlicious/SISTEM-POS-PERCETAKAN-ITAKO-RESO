package com.itakoreso.controller;

import javafx.application.Application;

/** KHUSUS PENGUJIAN LOKAL, JANGAN DI-COMMIT. Peluncur tanpa extends Application (menghindari error JavaFX runtime). */
public class KasirDevLauncher {
    public static void main(String[] args) {
        Application.launch(KasirDevApp.class, args);
    }
}
