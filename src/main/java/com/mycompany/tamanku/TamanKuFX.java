package com.mycompany.tamanku;

import com.mycompany.tamanku.controller.AppController;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Class aplikasi JavaFX. Seluruh pengaturan diserahkan ke {@link AppController}
 * supaya class ini tetap kecil (arsitektur MVC).
 */
public class TamanKuFX extends Application {

    /** Membuat aplikasi (dipanggil oleh JavaFX). */
    public TamanKuFX() {
    }

    @Override
    public void start(Stage stage) {
        new AppController(stage).mulai();
    }
}