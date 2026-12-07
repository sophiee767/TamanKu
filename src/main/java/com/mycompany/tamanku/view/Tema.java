package com.mycompany.tamanku.view;

import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.stage.Stage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.Optional;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

/**
 * Bagian tampilan yang dipakai bersama: tema hijau (CSS), banner, pop up (Alert), dan penampil foto.
 * Class ini hanya mengurus tampilan, tidak berisi logika aplikasi.
 */
public final class Tema {

    private static final double JARAK_BANNER = 2;
    private static final double LEBAR_JENDELA_FOTO = 820;
    private static final double TINGGI_JENDELA_FOTO = 620;

    private static String cssUrl = null;
    private static boolean sudahDicoba = false;

    // Isi CSS tema hijau
    private static final String CSS = """
/* ===== Tema hijau TamanKu ===== */
.root { -fx-font-family: "Segoe UI", "Calibri", Arial; -fx-font-size: 13px; -fx-background-color: #F1F8E9; }

.banner { -fx-background-color: linear-gradient(to right, #1B5E20, #43A047); -fx-padding: 16 22 16 22; }
.banner-judul { -fx-text-fill: white; -fx-font-size: 26px; -fx-font-weight: bold; }
.banner-sub { -fx-text-fill: #DCEDC8; -fx-font-size: 12px; }

.tab-pane > .tab-header-area > .tab-header-background { -fx-background-color: #E8F5E9; }
.tab-pane > .tab-header-area > .headers-region > .tab { -fx-background-color: #C8E6C9; -fx-background-radius: 8 8 0 0; -fx-padding: 7 18 7 18; }
.tab-pane > .tab-header-area > .headers-region > .tab:selected { -fx-background-color: #2E7D32; }
.tab .tab-label { -fx-text-fill: #1B5E20; -fx-font-weight: bold; }
.tab:selected .tab-label { -fx-text-fill: white; }
.tab-pane > .tab-content-area { -fx-background-color: #F1F8E9; }

.judul-tab { -fx-text-fill: #1B5E20; -fx-font-size: 18px; -fx-font-weight: bold; }
.petunjuk { -fx-text-fill: #558B2F; -fx-font-size: 12px; }
.jumlah { -fx-text-fill: #33691E; -fx-font-weight: bold; }
.label-form { -fx-text-fill: #1B5E20; -fx-font-weight: bold; }

.button { -fx-background-color: #43A047; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8 18 8 18; -fx-cursor: hand; }
.button:hover { -fx-background-color: #2E7D32; }
.button:pressed { -fx-background-color: #1B5E20; }
.tombol-sekunder { -fx-background-color: #C8E6C9; -fx-text-fill: #1B5E20; }
.tombol-sekunder:hover { -fx-background-color: #A5D6A7; }
.tombol-sekunder:pressed { -fx-background-color: #81C784; }
.tombol-bahaya { -fx-background-color: #E57373; -fx-text-fill: white; }
.tombol-bahaya:hover { -fx-background-color: #C62828; }

.text-field, .combo-box-base { -fx-background-color: white; -fx-background-radius: 8; -fx-border-color: #A5D6A7; -fx-border-radius: 8; -fx-padding: 4 8 4 8; }
.text-field:focused, .combo-box-base:focused { -fx-border-color: #2E7D32; }
.text-area { -fx-background-color: white; -fx-background-radius: 8; -fx-border-color: #A5D6A7; -fx-border-radius: 8; }
.text-area .content { -fx-background-color: white; -fx-background-radius: 8; }
.text-area:focused { -fx-border-color: #2E7D32; }

.list-view { -fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #A5D6A7; -fx-border-radius: 10; }
.list-cell { -fx-padding: 9 14 9 14; -fx-text-fill: #263238; }
.list-cell:odd { -fx-background-color: #F9FBE7; }
.list-cell:even { -fx-background-color: white; }
.list-cell:filled:hover { -fx-background-color: #DCEDC8; }
.list-cell:filled:selected { -fx-background-color: #66BB6A; -fx-text-fill: white; }

.table-view { -fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #A5D6A7; -fx-border-radius: 10; }
.table-view .column-header-background { -fx-background-color: #2E7D32; -fx-background-radius: 10 10 0 0; }
.table-view .column-header, .table-view .filler { -fx-background-color: #2E7D32; -fx-border-color: transparent; }
.table-view .column-header .label { -fx-text-fill: white; -fx-font-weight: bold; }
.table-row-cell:odd { -fx-background-color: #F9FBE7; }
.table-row-cell:even { -fx-background-color: white; }
.table-row-cell:filled:hover { -fx-background-color: #DCEDC8; }
.table-row-cell:filled:selected { -fx-background-color: #66BB6A; }
.table-row-cell:filled:selected .table-cell { -fx-text-fill: white; }
.table-cell { -fx-padding: 7 10 7 10; -fx-text-fill: #263238; }

.kartu { -fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #C8E6C9; -fx-border-radius: 10; -fx-padding: 14 18 14 18; -fx-effect: dropshadow(gaussian, rgba(27,94,32,0.12), 8, 0, 0, 2); }
.kartu-judul { -fx-text-fill: #2E7D32; -fx-font-size: 15px; -fx-font-weight: bold; }
.stat-angka { -fx-text-fill: #2E7D32; -fx-font-size: 28px; -fx-font-weight: bold; }
.stat-label { -fx-text-fill: #558B2F; -fx-font-size: 12px; }

.dialog-pane { -fx-background-color: #F1F8E9; }
.dialog-pane > .header-panel { -fx-background-color: #2E7D32; -fx-padding: 12 16 12 16; }
.dialog-pane > .header-panel > .label { -fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold; }
.dialog-pane > .content.label { -fx-text-fill: #263238; }
""";

    private Tema() {
    }

    // File CSS dibuat otomatis (file sementara) saat pertama dipakai
    private static String url() {
        if (!sudahDicoba) {
            sudahDicoba = true;
            try {
                File f = File.createTempFile("tamanku-tema", ".css");
                f.deleteOnExit();
                Files.writeString(f.toPath(), CSS);
                cssUrl = f.toURI().toString();
            } catch (IOException e) {
                cssUrl = null; // jika gagal, aplikasi tetap jalan dengan tampilan standar
            }
        }
        return cssUrl;
    }

    /**
     * Memasang tema hijau ke sebuah Scene.
     *
     * @param scene scene yang akan diberi tema
     */
    public static void pasang(Scene scene) {
        String u = url();
        if (u != null) {
            scene.getStylesheets().add(u);
        }
    }

    /**
     * Memasang tema hijau ke sebuah pop up.
     *
     * @param pane isi pop up yang akan diberi tema
     */
    public static void pasang(DialogPane pane) {
        String u = url();
        if (u != null) {
            pane.getStylesheets().add(u);
        }
    }

    // Banner hijau berisi judul dan subjudul
    /**
     * Membuat banner hijau berisi judul dan subjudul.
     *
     * @param judul judul besar
     * @param sub subjudul kecil
     * @return banner yang siap dipasang
     */
    public static VBox banner(String judul, String sub) {
        Label lj = new Label(judul);
        lj.getStyleClass().add("banner-judul");
        Label ls = new Label(sub);
        ls.getStyleClass().add("banner-sub");
        VBox b = new VBox(JARAK_BANNER, lj, ls);
        b.getStyleClass().add("banner");
        return b;
    }

    // ===== Pop up Alert =====
    /**
     * Menampilkan pop up informasi.
     *
     * @param judul judul pop up
     * @param pesan isi pesan
     */
    public static void info(String judul, String pesan) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, pesan, ButtonType.OK);
        a.setTitle(judul);
        a.setHeaderText(judul);
        pasang(a.getDialogPane());
        a.showAndWait();
    }

    /**
     * Menampilkan pesan bahwa berkas data tidak dapat dibaca atau ditulis.
     *
     * @param e kesalahan yang terjadi
     */
    public static void galatFile(UncheckedIOException e) {
        Alert a = new Alert(Alert.AlertType.ERROR,
                "Berkas data tidak dapat diakses.\n\nDetail: " + e.getMessage(), ButtonType.OK);
        a.setTitle("Kesalahan");
        a.setHeaderText("Operasi gagal");
        pasang(a.getDialogPane());
        a.showAndWait();
    }

    /**
     * Menampilkan pop up peringatan.
     *
     * @param pesan isi peringatan
     */
    public static void peringatan(String pesan) {
        Alert a = new Alert(Alert.AlertType.WARNING, pesan, ButtonType.OK);
        a.setTitle("Peringatan");
        a.setHeaderText("Periksa kembali");
        pasang(a.getDialogPane());
        a.showAndWait();
    }

    /**
     * Menampilkan pop up konfirmasi OK/Batal.
     *
     * @param pesan pertanyaan yang ditampilkan
     * @return true jika pengguna menekan OK
     */
    public static boolean konfirmasi(String pesan) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, pesan, ButtonType.OK, ButtonType.CANCEL);
        a.setTitle("Konfirmasi");
        a.setHeaderText("Apakah Anda yakin?");
        pasang(a.getDialogPane());
        Optional<ButtonType> hasil = a.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    // Menampilkan foto laporan. Jika foto tidak bisa ditampilkan, hasilnya berupa tulisan
    // yang menjelaskan sebabnya (tidak ada foto / file hilang / file rusak).
    /**
     * Membuat tampilan foto; jika foto tidak ada atau rusak, yang dikembalikan adalah tulisan penjelasan.
     * Foto dapat diklik untuk dibuka dalam ukuran penuh.
     *
     * @param path lokasi file foto (boleh kosong)
     * @param lebar lebar tampilan
     * @param tinggiMaks tinggi maksimal tampilan
     * @return komponen yang menampilkan foto atau pesan
     */
    public static Node foto(String path, double lebar, double tinggiMaks) {
        if (path == null || path.isEmpty()) {
            return new Label("(Laporan ini tidak memiliki foto)");
        }
        File f = new File(path);
        if (!f.exists()) {
            Label l = new Label("(File foto tidak ditemukan di:\n" + f.getAbsolutePath() + ")");
            l.setWrapText(true);
            return l;
        }
        Image img = new Image(f.toURI().toString(), lebar, 0, true, true);
        if (img.isError()) {
            Label l = new Label("(Foto tidak bisa dibuka: " + f.getName() + ")");
            l.setWrapText(true);
            return l;
        }
        ImageView iv = new ImageView(img);
        iv.setPreserveRatio(true);
        iv.setFitWidth(lebar);
        iv.setFitHeight(tinggiMaks);

        // Klik foto untuk melihat ukuran penuh
        iv.setCursor(Cursor.HAND);
        Tooltip.install(iv, new Tooltip("Klik untuk memperbesar"));
        iv.setOnMouseClicked(e -> perbesarFoto(f));
        return iv;
    }

    // Membuka foto dalam jendela sendiri (bisa di-scroll jika fotonya besar)
    private static void perbesarFoto(File f) {
        ImageView besar = new ImageView(new Image(f.toURI().toString()));
        besar.setPreserveRatio(true);
        ScrollPane gulung = new ScrollPane(besar);
        gulung.setPrefSize(LEBAR_JENDELA_FOTO, TINGGI_JENDELA_FOTO);
        Stage jendela = new Stage();
        jendela.setTitle("Foto Laporan - " + f.getName());
        jendela.setScene(new Scene(gulung));
        jendela.show();
    }
}