package com.mycompany.tamanku.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** VIEW kerangka jendela: banner hijau, lalu layar login atau layar utama dengan tombol Keluar. */
public class KerangkaView {

    private static final String JUDUL_APLIKASI = "TamanKu";
    private static final String SUBJUDUL_WARGA =
            "Informasi dan Pelaporan Ruang Terbuka Hijau (RTH) Kota Bandar Lampung";
    private static final String SUBJUDUL_ADMIN = "Panel Admin";
    private static final double JARAK_BAR = 10;
    private static final double BATAS_VERTIKAL_BAR = 8;
    private static final double BATAS_HORIZONTAL_BAR = 18;

    private final BorderPane root = new BorderPane();
    private final Button btnKeluar = new Button("Keluar");

    private KerangkaView() {
    }

    /**
     * Kerangka untuk layar login.
     *
     * @param isi tampilan login
     * @return kerangka yang siap dipasang ke Scene
     */
    public static KerangkaView layarLogin(Node isi) {
        KerangkaView kerangka = new KerangkaView();
        kerangka.root.setTop(Tema.banner(JUDUL_APLIKASI, SUBJUDUL_WARGA));
        kerangka.root.setCenter(isi);
        return kerangka;
    }

    /**
     * Kerangka untuk layar utama setelah login.
     *
     * @param namaUser nama akun yang login
     * @param peran tulisan peran, misalnya "Admin" atau "Warga"
     * @param admin true jika akun admin (mengubah subjudul banner)
     * @param isi tampilan utama (admin atau warga)
     * @return kerangka yang siap dipasang ke Scene
     */
    public static KerangkaView layarUtama(String namaUser, String peran, boolean admin, Node isi) {
        KerangkaView kerangka = new KerangkaView();

        Label lbUser = new Label("Masuk sebagai: " + namaUser + " (" + peran + ")");
        lbUser.getStyleClass().add("jumlah");
        Region pengisi = new Region();
        HBox.setHgrow(pengisi, Priority.ALWAYS);
        kerangka.btnKeluar.getStyleClass().add("tombol-sekunder");

        HBox bar = new HBox(JARAK_BAR, lbUser, pengisi, kerangka.btnKeluar);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(BATAS_VERTIKAL_BAR, BATAS_HORIZONTAL_BAR,
                BATAS_VERTIKAL_BAR, BATAS_HORIZONTAL_BAR));

        String subjudul = admin ? SUBJUDUL_ADMIN : SUBJUDUL_WARGA;
        kerangka.root.setTop(new VBox(Tema.banner(JUDUL_APLIKASI, subjudul), bar));
        kerangka.root.setCenter(isi);
        return kerangka;
    }

    /**
     * Mengambil root.
     *
     * @return root
     */
    public BorderPane getRoot() {
        return root;
    }

    /**
     * Mengambil btn keluar.
     *
     * @return btn keluar
     */
    public Button getBtnKeluar() {
        return btnKeluar;
    }
}