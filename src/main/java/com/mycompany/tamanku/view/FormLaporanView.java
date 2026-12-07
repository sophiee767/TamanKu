package com.mycompany.tamanku.view;

import com.mycompany.tamanku.model.KategoriMasalah;
import com.mycompany.tamanku.model.RTH;
import java.io.File;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

/**
 * VIEW formulir laporan: jendela berisi kolom isian dan tombol pilih foto.
 * Pengecekan isian dan penyimpanan dilakukan oleh FormLaporanController.
 */
public class FormLaporanView {

    private static final double LEBAR_JENDELA = 600;
    private static final double TINGGI_JENDELA = 660;
    private static final double LEBAR_KOLOM_LABEL = 140;
    private static final double JARAK = 12;
    private static final double BATAS = 18;
    private static final double JARAK_TOMBOL = 10;
    private static final int BARIS_KETERANGAN = 3;
    private static final double LEBAR_PRATINJAU = 180;

    private final Stage jendela = new Stage();
    private final ComboBox<String> cbKategori = new ComboBox<>();
    private final TextArea taKeterangan = new TextArea();
    private final TextField tfNama = new TextField();
    private final TextField tfKontak = new TextField();
    private final Label lbFoto = new Label("Belum ada foto dipilih");
    private final ImageView pratinjau = new ImageView();
    private final Button btnPilihFoto = new Button("Pilih Foto...");
    private final Button btnKirim = new Button("Kirim Laporan");
    private final Button btnBatal = new Button("Batal");

    /**
     * Menyusun formulir.
     *
     * @param rth RTH yang dilaporkan (terisi otomatis)
     * @param namaAwal nama pelapor yang sudah terisi dari akun
     * @param kontakAwal kontak pelapor yang sudah terisi dari akun
     */
    public FormLaporanView(RTH rth, String namaAwal, String kontakAwal) {
        jendela.setTitle("Formulir Laporan");

        cbKategori.getItems().addAll(KategoriMasalah.SEMUA);
        cbKategori.setValue(KategoriMasalah.FASILITAS_RUSAK);
        cbKategori.setMaxWidth(Double.MAX_VALUE);

        taKeterangan.setPromptText("Keterangan singkat (wajib)");
        taKeterangan.setPrefRowCount(BARIS_KETERANGAN);

        tfNama.setText(namaAwal);
        tfNama.setPromptText("Terisi dari akun Anda");
        tfKontak.setText(kontakAwal);
        tfKontak.setPromptText("Opsional, nomor HP (angka saja)");

        pratinjau.setFitWidth(LEBAR_PRATINJAU);
        pratinjau.setPreserveRatio(true);
        btnPilihFoto.getStyleClass().add("tombol-sekunder");
        btnBatal.getStyleClass().add("tombol-sekunder");

        BorderPane root = new BorderPane();
        root.setTop(Tema.banner("Laporkan Masalah RTH", rth.getNama()));
        root.setCenter(buatGrid(rth));

        Scene scene = new Scene(root, LEBAR_JENDELA, TINGGI_JENDELA);
        Tema.pasang(scene);
        jendela.setScene(scene);
    }

    // ===== Data dan komponen untuk controller =====
    /**
     * Mengambil kategori masalah.
     *
     * @return kategori masalah
     */
    public String getKategoriMasalah() { return cbKategori.getValue(); }
    /**
     * Mengambil keterangan.
     *
     * @return keterangan
     */
    public String getKeterangan() { return taKeterangan.getText().trim(); }
    /**
     * Mengambil nama.
     *
     * @return nama
     */
    public String getNama() { return tfNama.getText().trim(); }
    /**
     * Mengambil kontak.
     *
     * @return kontak
     */
    public String getKontak() { return tfKontak.getText().trim(); }
    /**
     * Mengambil btn pilih foto.
     *
     * @return btn pilih foto
     */
    public Button getBtnPilihFoto() { return btnPilihFoto; }
    /**
     * Mengambil btn kirim.
     *
     * @return btn kirim
     */
    public Button getBtnKirim() { return btnKirim; }
    /**
     * Mengambil btn batal.
     *
     * @return btn batal
     */
    public Button getBtnBatal() { return btnBatal; }

    // ===== Perintah tampilan =====

    /**
     * Membuka jendela pilih file foto.
     *
     * @return file yang dipilih, atau null jika pengguna membatalkan
     */
    public File pilihFile() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Pilih foto laporan");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "Gambar", "*.jpg", "*.jpeg", "*.png", "*.gif"));
        return fc.showOpenDialog(jendela);
    }

    /**
     * Menampilkan nama file dan pratinjau foto yang dipilih.
     *
     * @param foto file foto yang dipilih
     */
    public void tampilkanFoto(File foto) {
        lbFoto.setText(foto.getName());
        pratinjau.setImage(new Image(foto.toURI().toString(), LEBAR_PRATINJAU, 0, true, true));
    }

    /**
     * Menjalankan tampil.
     */
    public void tampil() {
        jendela.show();
    }

    /**
     * Menjalankan tutup.
     */
    public void tutup() {
        jendela.close();
    }

    // ===== Penyusunan layout =====
    private GridPane buatGrid(RTH rth) {
        GridPane grid = new GridPane();
        grid.setHgap(JARAK);
        grid.setVgap(JARAK);
        grid.setPadding(new Insets(BATAS));
        ColumnConstraints kolom1 = new ColumnConstraints(LEBAR_KOLOM_LABEL);
        ColumnConstraints kolom2 = new ColumnConstraints();
        kolom2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(kolom1, kolom2);

        grid.add(formLabel("RTH yang dilaporkan"), 0, 0);
        grid.add(new Label(rth.getNama() + " (terisi otomatis)"), 1, 0);
        grid.add(formLabel("Kategori masalah"), 0, 1);
        grid.add(cbKategori, 1, 1);
        grid.add(formLabel("Keterangan *"), 0, 2);
        grid.add(taKeterangan, 1, 2);
        grid.add(formLabel("Nama"), 0, 3);
        grid.add(tfNama, 1, 3);
        grid.add(formLabel("Kontak"), 0, 4);
        grid.add(tfKontak, 1, 4);
        grid.add(formLabel("Foto"), 0, 5);
        grid.add(new HBox(JARAK_TOMBOL, btnPilihFoto, lbFoto), 1, 5);
        grid.add(pratinjau, 1, 6);
        grid.add(new HBox(JARAK_TOMBOL, btnKirim, btnBatal), 1, 7);
        return grid;
    }

    private Label formLabel(String teks) {
        Label l = new Label(teks);
        l.getStyleClass().add("label-form");
        return l;
    }
}