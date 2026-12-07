package com.mycompany.tamanku;

import javafx.application.Application;

/** Titik masuk program. Dipisah dari {@link TamanKuFX} agar JavaFX bisa berjalan dari proyek Maven biasa. */
public class MainFX {

    private MainFX() {
    }

    /**
     * Menjalankan aplikasi.
     *
     * @param args argumen baris perintah (tidak dipakai)
     */
    public static void main(String[] args) {
        Application.launch(TamanKuFX.class, args);
    }
}