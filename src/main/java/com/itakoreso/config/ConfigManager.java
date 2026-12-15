package com.itakoreso.config;

import java.io.*;
import java.util.Properties;

public class ConfigManager {
    private static final String CONFIG_FILE = "db.properties";
    private static final Properties props = new Properties();

    static {
        loadConfig();
    }

    public static void loadConfig() {
        File file = new File(CONFIG_FILE);
        if (file.exists()) {
            try (FileInputStream fis = new FileInputStream(file)) {
                props.load(fis);
            } catch (IOException e) {
                System.err.println("Gagal membaca db.properties, menggunakan default: " + e.getMessage());
            }
        } else {
            // Nilai bawaan jika file belum ada di komputer penguji
            props.setProperty("db.host", "localhost");
            props.setProperty("db.port", "5432");
            props.setProperty("db.name", "db_pos_itakoreso");
            props.setProperty("db.user", "postgres");
            props.setProperty("db.password", "postgres");
            saveConfig("localhost", "5432", "db_pos_itakoreso", "postgres", "postgres");
        }
    }

    public static void saveConfig(String host, String port, String dbName, String user, String password) {
        props.setProperty("db.host", host);
        props.setProperty("db.port", port);
        props.setProperty("db.name", dbName);
        props.setProperty("db.user", user);
        props.setProperty("db.password", password);
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            props.store(fos, "Konfigurasi Koneksi PostgreSQL - POS Percetakan Kelompok 4");
        } catch (IOException e) {
            throw new RuntimeException("Gagal menyimpan konfigurasi database: " + e.getMessage(), e);
        }
    }

    public static String getHost() { return props.getProperty("db.host", "localhost"); }
    public static String getPort() { return props.getProperty("db.port", "5432"); }
    public static String getDbName() { return props.getProperty("db.name", "db_pos_itakoreso"); }
    public static String getUser() { return props.getProperty("db.user", "postgres"); }
    public static String getPassword() { return props.getProperty("db.password", "postgres"); }
}