package com.mycompany.tamanku.view;

import com.mycompany.tamanku.model.Laporan;
import com.mycompany.tamanku.model.RTH;
import com.mycompany.tamanku.model.StatusLaporan;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * VIEW sisi admin: ringkasan angka, tab Laporan Masuk, dan tab Data RTH.
 * Class ini hanya menyusun dan menampilkan; semua aksi dan logikanya ada di AdminController.
 */
public class AdminView {

    private static final double BATAS = 18;
    private static final double JARAK = 12;
    private static final double JARAK_KECIL = 10;
    private static final double JARAK_TOMBOL = 8;
    private static final double BATAS_TAB = 12;
    private static final double JARAK_KONTEN = 14;
    private static final double LEBAR_PANEL_DETAIL = 340;
    private static final double LEBAR_GULUNG = 370;
    private static final double BATAS_PANEL_DETAIL = 4;
    private static final int BARIS_DETAIL = 8;
    private static final double LEBAR_FOTO_DETAIL = 300;
    private static final double TINGGI_FOTO_DETAIL = 150;
    private static final String ANGKA_AWAL = "0";
    private static final double JARAK_STAT = 2;
    private static final double LEBAR_KODE = 80;
    private static final double LEBAR_TANGGAL = 100;
    private static final double LEBAR_NAMA_RTH = 230;
    private static final double LEBAR_KATEGORI_MASALAH = 150;
    private static final double LEBAR_STATUS = 90;
    private static final double LEBAR_ID = 50;
    private static final double LEBAR_NAMA_DATA_RTH = 300;
    private static final double LEBAR_KATEGORI_RTH = 160;
    private static final double LEBAR_KECAMATAN = 160;
    private static final double LEBAR_KONDISI = 180;

    private final Node root;

    private final Label lbTotalRth = new Label(ANGKA_AWAL);
    private final Label lbDiterima = new Label(ANGKA_AWAL);
    private final Label lbDiproses = new Label(ANGKA_AWAL);
    private final Label lbSelesai = new Label(ANGKA_AWAL);

    // Tab Laporan Masuk
    private final TableView<Laporan> tabelLaporan = new TableView<>();
    private final TextArea taDetail = new TextArea();
    private final VBox kotakFoto = new VBox();
    private final ComboBox<String> cbStatus = new ComboBox<>();
    private final Button btnSimpanStatus = new Button("Simpan Status");
    private final Button btnHapusLaporan = new Button("Hapus Laporan");
    private final Button btnMuatLaporan = new Button("Muat Ulang");

    // Tab Data RTH
    private final TableView<RTH> tabelRth = new TableView<>();
    private final Button btnTambahRth = new Button("Tambah RTH");
    private final Button btnUbahKondisi = new Button("Ubah Kondisi");
    private final Button btnHapusRth = new Button("Hapus RTH");

    /**
     * Membuat objek AdminView.
     */
    public AdminView() {
        Label judul = new Label("Dashboard Admin");
        judul.getStyleClass().add("judul-tab");

        HBox statistik = new HBox(JARAK,
                kartuStat("Total RTH", lbTotalRth),
                kartuStat("Laporan Diterima", lbDiterima),
                kartuStat("Laporan Diproses", lbDiproses),
                kartuStat("Laporan Selesai", lbSelesai));

        TabPane subTab = new TabPane(buatTabLaporan(), buatTabRth());
        subTab.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(subTab, Priority.ALWAYS);

        HBox atas = new HBox(JARAK_KECIL, judul);
        atas.setAlignment(Pos.CENTER_LEFT);

        VBox isi = new VBox(JARAK, atas, statistik, subTab);
        isi.setPadding(new Insets(BATAS));
        root = isi;
    }

    /**
     * Mengambil view.
     *
     * @return view
     */
    public Node getView() {
        return root;
    }

    // ===== Komponen dan data untuk controller =====
    /**
     * Mengambil btn simpan status.
     *
     * @return btn simpan status
     */
    public Button getBtnSimpanStatus() { return btnSimpanStatus; }
    /**
     * Mengambil btn hapus laporan.
     *
     * @return btn hapus laporan
     */
    public Button getBtnHapusLaporan() { return btnHapusLaporan; }
    /**
     * Mengambil btn muat laporan.
     *
     * @return btn muat laporan
     */
    public Button getBtnMuatLaporan() { return btnMuatLaporan; }
    /**
     * Mengambil btn tambah rth.
     *
     * @return btn tambah rth
     */
    public Button getBtnTambahRth() { return btnTambahRth; }
    /**
     * Mengambil btn ubah kondisi.
     *
     * @return btn ubah kondi
     */
    public Button getBtnUbahKondisi() { return btnUbahKondisi; }
    /**
     * Mengambil btn hapus rth.
     *
     * @return btn hapus rth
     */
    public Button getBtnHapusRth() { return btnHapusRth; }
    /**
     * Mengambil tabel laporan.
     *
     * @return tabel laporan
     */
    public TableView<Laporan> getTabelLaporan() { return tabelLaporan; }

    /**
     * Mengambil laporan terpilih.
     *
     * @return laporan terpilih
     */
    public Laporan getLaporanTerpilih() { return tabelLaporan.getSelectionModel().getSelectedItem(); }
    /**
     * Mengambil rth terpilih.
     *
     * @return rth terpilih
     */
    public RTH getRthTerpilih() { return tabelRth.getSelectionModel().getSelectedItem(); }
    /**
     * Mengambil status dipilih.
     *
     * @return status dipilih
     */
    public String getStatusDipilih() { return cbStatus.getValue(); }

    // ===== Perintah tampilan =====
    /**
     * Mengubah statistik.
     *
     * @param totalRth total rth
     * @param diterima diterima
     * @param diproses diproses
     * @param selesai selesai
     */
    public void setStatistik(int totalRth, int diterima, int diproses, int selesai) {
        lbTotalRth.setText(String.valueOf(totalRth));
        lbDiterima.setText(String.valueOf(diterima));
        lbDiproses.setText(String.valueOf(diproses));
        lbSelesai.setText(String.valueOf(selesai));
    }

    /**
     * Menampilkan laporan.
     *
     * @param laporan laporan
     */
    public void tampilkanLaporan(List<Laporan> laporan) {
        tabelLaporan.getItems().setAll(laporan);
        tampilkanDetailLaporan(null);
    }

    /**
     * Menampilkan rth.
     *
     * @param daftar daftar
     */
    public void tampilkanRth(List<RTH> daftar) {
        tabelRth.getItems().setAll(daftar);
    }

    /**
     * Menampilkan rincian dan foto sebuah laporan.
     *
     * @param laporan laporan yang ditampilkan; null mengosongkan kotak detail
     */
    public void tampilkanDetailLaporan(Laporan laporan) {
        kotakFoto.getChildren().clear();
        if (laporan == null) {
            taDetail.clear();
            cbStatus.setValue(null);
            return;
        }
        taDetail.setText(laporan.getRingkasan() + "\n\nIsi laporan:\n" + laporan.getKeterangan());
        cbStatus.setValue(laporan.getStatus());
        kotakFoto.getChildren().add(Tema.foto(laporan.getFoto(), LEBAR_FOTO_DETAIL, TINGGI_FOTO_DETAIL));
    }

    /**
     * Meminta kondisi baru lewat kotak dialog.
     *
     * @param rth RTH yang kondisinya akan diubah
     * @return kondisi yang diketik, atau kosong jika dibatalkan
     */
    public Optional<String> mintaKondisiBaru(RTH rth) {
        TextInputDialog dialog = new TextInputDialog(rth.getKondisi());
        dialog.setTitle("Ubah Kondisi");
        dialog.setHeaderText("Kondisi " + rth.getNama());
        dialog.setContentText("Kondisi baru:");
        Tema.pasang(dialog.getDialogPane());
        return dialog.showAndWait();
    }

    // ===== Penyusunan layout =====
    private VBox kartuStat(String judul, Label angka) {
        angka.getStyleClass().add("stat-angka");
        Label lj = new Label(judul);
        lj.getStyleClass().add("stat-label");
        VBox k = new VBox(JARAK_STAT, angka, lj);
        k.getStyleClass().add("kartu");
        k.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(k, Priority.ALWAYS);
        return k;
    }

    private <T> void tambahKolom(TableView<T> tabel, String judul, double lebar, Function<T, String> isi) {
        TableColumn<T, String> kolom = new TableColumn<>(judul);
        kolom.setPrefWidth(lebar);
        kolom.setCellValueFactory(c -> new SimpleStringProperty(isi.apply(c.getValue())));
        tabel.getColumns().add(kolom);
    }

    private Tab buatTabLaporan() {
        tambahKolom(tabelLaporan, "Kode", LEBAR_KODE, l -> l.getKode());
        tambahKolom(tabelLaporan, "Tanggal", LEBAR_TANGGAL, l -> l.getTanggal());
        tambahKolom(tabelLaporan, "RTH", LEBAR_NAMA_RTH, l -> l.getRth().getNama());
        tambahKolom(tabelLaporan, "Kategori", LEBAR_KATEGORI_MASALAH, l -> l.getKategori());
        tambahKolom(tabelLaporan, "Status", LEBAR_STATUS, l -> l.getStatus());

        taDetail.setEditable(false);
        taDetail.setWrapText(true);
        taDetail.setPrefRowCount(BARIS_DETAIL);
        taDetail.setStyle("-fx-font-family: 'Consolas', 'Courier New', monospace;");

        kotakFoto.setAlignment(Pos.CENTER);
        cbStatus.getItems().addAll(StatusLaporan.SEMUA);
        cbStatus.setMaxWidth(Double.MAX_VALUE);
        btnHapusLaporan.getStyleClass().add("tombol-bahaya");
        btnMuatLaporan.getStyleClass().add("tombol-sekunder");

        Label judulDetail = new Label("Detail Laporan");
        judulDetail.getStyleClass().add("kartu-judul");
        Label judulStatus = new Label("Ubah status");
        judulStatus.getStyleClass().add("label-form");

        VBox kanan = new VBox(JARAK_KECIL, judulDetail, kotakFoto, taDetail, judulStatus, cbStatus,
                new HBox(JARAK_TOMBOL, btnSimpanStatus, btnHapusLaporan));
        kanan.setPadding(new Insets(BATAS_PANEL_DETAIL));
        kanan.setPrefWidth(LEBAR_PANEL_DETAIL);

        ScrollPane gulung = new ScrollPane(kanan);
        gulung.setFitToWidth(true);
        gulung.setPrefWidth(LEBAR_GULUNG);
        gulung.setStyle("-fx-background-color: transparent;");

        HBox isi = new HBox(JARAK_KONTEN, tabelLaporan, gulung);
        HBox.setHgrow(tabelLaporan, Priority.ALWAYS);

        VBox konten = new VBox(JARAK_KECIL, new HBox(btnMuatLaporan), isi);
        konten.setPadding(new Insets(BATAS_TAB));
        VBox.setVgrow(isi, Priority.ALWAYS);
        return new Tab("Laporan Masuk", konten);
    }

    private Tab buatTabRth() {
        tambahKolom(tabelRth, "ID", LEBAR_ID, r -> String.valueOf(r.getId()));
        tambahKolom(tabelRth, "Nama", LEBAR_NAMA_DATA_RTH, r -> r.getNama());
        tambahKolom(tabelRth, "Kategori", LEBAR_KATEGORI_RTH, r -> r.getKategori());
        tambahKolom(tabelRth, "Kecamatan", LEBAR_KECAMATAN, r -> r.getKecamatan());
        tambahKolom(tabelRth, "Kondisi", LEBAR_KONDISI, r -> r.getKondisi());

        btnUbahKondisi.getStyleClass().add("tombol-sekunder");
        btnHapusRth.getStyleClass().add("tombol-bahaya");

        HBox tombol = new HBox(JARAK_KECIL, btnTambahRth, btnUbahKondisi, btnHapusRth);
        VBox konten = new VBox(JARAK_KECIL, tombol, tabelRth);
        konten.setPadding(new Insets(BATAS_TAB));
        VBox.setVgrow(tabelRth, Priority.ALWAYS);
        return new Tab("Data RTH", konten);
    }
}