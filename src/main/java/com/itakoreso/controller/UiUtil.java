package com.itakoreso.controller;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;

import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;

/**
 * Utilitas UI bersama (Front End Dev B): format Rupiah, dialog, dan helper kolom TableView.
 */
public final class UiUtil {

    private static final DecimalFormat RUPIAH;

    static {
        DecimalFormatSymbols simbol = new DecimalFormatSymbols(Locale.forLanguageTag("id-ID"));
        simbol.setGroupingSeparator('.');
        simbol.setDecimalSeparator(',');
        RUPIAH = new DecimalFormat("#,##0", simbol);
    }

    private UiUtil() {
    }

    // ------------------------------------------------------------------ Rupiah

    public static String rupiah(double nilai) {
        return "Rp " + RUPIAH.format(nilai);
    }

    /** "50000", "50.000", "Rp 50.000", "50.000,50" -> angka. Melempar NumberFormatException bila tidak valid. */
    public static double parseRupiah(String teks) {
        if (teks == null) {
            throw new NumberFormatException("Teks kosong");
        }
        String bersih = teks.trim().replace("Rp", "").replace("rp", "")
                .replace(" ", "").replace(".", "").replace(",", ".");
        if (!bersih.matches("\\d+(\\.\\d{1,2})?")) {
            throw new NumberFormatException("Format angka tidak valid: " + teks);
        }
        return Double.parseDouble(bersih);
    }

    /** 50000.0 -> "50000" (untuk mengisi TextField). */
    public static String plain(double nilai) {
        return nilai == Math.rint(nilai) ? String.valueOf((long) nilai) : String.valueOf(nilai);
    }

    // ------------------------------------------------------------------ Dialog

    public static void info(String judul, String pesan) {
        tampil(Alert.AlertType.INFORMATION, judul, pesan);
    }

    public static void warn(String judul, String pesan) {
        tampil(Alert.AlertType.WARNING, judul, pesan);
    }

    public static void error(String judul, String pesan) {
        tampil(Alert.AlertType.ERROR, judul, pesan);
    }

    public static boolean konfirmasi(String judul, String pesan) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, pesan, ButtonType.OK, ButtonType.CANCEL);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    private static void tampil(Alert.AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    // ------------------------------------------------------------------ Helper kolom TableView

    public static <T> void kolomTeks(TableColumn<T, String> kolom, Function<T, String> ambil) {
        kolom.setCellValueFactory(c -> new ReadOnlyStringWrapper(ambil.apply(c.getValue())));
    }

    public static <T> void kolomAngka(TableColumn<T, Number> kolom, ToIntFunction<T> ambil) {
        kolom.setCellValueFactory(c -> new ReadOnlyIntegerWrapper(ambil.applyAsInt(c.getValue())));
        kolom.setStyle("-fx-alignment: CENTER;");
    }

    public static <T> void kolomRupiah(TableColumn<T, Number> kolom, ToDoubleFunction<T> ambil) {
        kolom.setCellValueFactory(c -> new ReadOnlyDoubleWrapper(ambil.applyAsDouble(c.getValue())));
        kolom.setCellFactory(k -> new TableCell<T, Number>() {
            @Override
            protected void updateItem(Number nilai, boolean kosong) {
                super.updateItem(nilai, kosong);
                setText(kosong || nilai == null ? null : rupiah(nilai.doubleValue()));
                setStyle("-fx-alignment: CENTER-RIGHT;");
            }
        });
    }
}
