package com.mycompany.tamanku.view;

import com.mycompany.tamanku.model.KategoriRTH;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;

/** VIEW formulir tambah RTH baru (dipakai admin). Validasi dan penyimpanan ada di AdminController. */
public class FormTambahRthView {

    private static final double LEBAR_JENDELA = 560;
    private static final double TINGGI_JENDELA = 640;
    private static final double LEBAR_KOLOM_LABEL = 120;
    private static final double JARAK_HORIZONTAL = 12;
    private static final double JARAK_VERTIKAL = 10;
    private static final double BATAS = 18;

    private final Stage jendela = new Stage();
    private final TextField tfNama = new TextField();
    private final ComboBox<String> cbKategori = new ComboBox<>();
    private final TextField tfJenis = new TextField();
    private final TextField tfKecamatan = new TextField();
    private final TextField tfAlamat = new TextField();
    private final TextField tfJam = new TextField();
    private final TextField tfFasilitas = new TextField();
    private final TextField tfKondisi = new TextField();
    private final TextField tfCatatan = new TextField();
    private final Button btnSimpan = new Button("Simpan");
    private final Button btnBatal = new Button("Batal");

    /**
     * Membuat objek FormTambahRthView.
     */
    public FormTambahRthView() {
        jendela.setTitle("Tambah RTH");

        cbKategori.getItems().addAll(KategoriRTH.SEMUA);
        cbKategori.setValue(KategoriRTH.TAMAN_KOTA);
        cbKategori.setMaxWidth(Double.MAX_VALUE);
        tfJenis.setPromptText("Kosongkan jika sama dengan kategori");
        tfJam.setPromptText("Contoh: 06.00 - 18.00");
        tfKondisi.setPromptText("Contoh: Baik");
        btnBatal.getStyleClass().add("tombol-sekunder");

        BorderPane root = new BorderPane();
        root.setTop(Tema.banner("Tambah RTH Baru", "Data akan tampil di daftar RTH warga"));
        root.setCenter(buatGrid());

        Scene scene = new Scene(root, LEBAR_JENDELA, TINGGI_JENDELA);
        Tema.pasang(scene);
        jendela.setScene(scene);
    }

    // ===== Data dan komponen untuk controller =====
    /**
     * Mengambil nama.
     *
     * @return nama
     */
    public String getNama() { return tfNama.getText().trim(); }
    /**
     * Mengambil kategori.
     *
     * @return kategori
     */
    public String getKategori() { return cbKategori.getValue(); }
    /**
     * Mengambil jenis.
     *
     * @return jen
     */
    public String getJenis() { return tfJenis.getText().trim(); }
    /**
     * Mengambil kecamatan.
     *
     * @return kecamatan
     */
    public String getKecamatan() { return tfKecamatan.getText().trim(); }
    /**
     * Mengambil alamat.
     *
     * @return alamat
     */
    public String getAlamat() { return tfAlamat.getText().trim(); }
    /**
     * Mengambil jam buka.
     *
     * @return jam buka
     */
    public String getJamBuka() { return tfJam.getText().trim(); }
    /**
     * Mengambil fasilitas.
     *
     * @return fasilitas
     */
    public String getFasilitas() { return tfFasilitas.getText().trim(); }
    /**
     * Mengambil kondisi.
     *
     * @return kondi
     */
    public String getKondisi() { return tfKondisi.getText().trim(); }
    /**
     * Mengambil catatan.
     *
     * @return catatan
     */
    public String getCatatan() { return tfCatatan.getText().trim(); }
    /**
     * Mengambil btn simpan.
     *
     * @return btn simpan
     */
    public Button getBtnSimpan() { return btnSimpan; }
    /**
     * Mengambil btn batal.
     *
     * @return btn batal
     */
    public Button getBtnBatal() { return btnBatal; }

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

    private GridPane buatGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(JARAK_HORIZONTAL);
        grid.setVgap(JARAK_VERTIKAL);
        grid.setPadding(new Insets(BATAS));
        ColumnConstraints kolom1 = new ColumnConstraints(LEBAR_KOLOM_LABEL);
        ColumnConstraints kolom2 = new ColumnConstraints();
        kolom2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(kolom1, kolom2);

        grid.add(label("Nama RTH *"), 0, 0);
        grid.add(tfNama, 1, 0);
        grid.add(label("Kategori"), 0, 1);
        grid.add(cbKategori, 1, 1);
        grid.add(label("Jenis"), 0, 2);
        grid.add(tfJenis, 1, 2);
        grid.add(label("Kecamatan *"), 0, 3);
        grid.add(tfKecamatan, 1, 3);
        grid.add(label("Alamat *"), 0, 4);
        grid.add(tfAlamat, 1, 4);
        grid.add(label("Jam buka"), 0, 5);
        grid.add(tfJam, 1, 5);
        grid.add(label("Fasilitas"), 0, 6);
        grid.add(tfFasilitas, 1, 6);
        grid.add(label("Kondisi"), 0, 7);
        grid.add(tfKondisi, 1, 7);
        grid.add(label("Catatan"), 0, 8);
        grid.add(tfCatatan, 1, 8);
        grid.add(new HBox(JARAK_VERTIKAL, btnSimpan, btnBatal), 1, 9);
        return grid;
    }

    private Label label(String teks) {
        Label l = new Label(teks);
        l.getStyleClass().add("label-form");
        return l;
    }
}