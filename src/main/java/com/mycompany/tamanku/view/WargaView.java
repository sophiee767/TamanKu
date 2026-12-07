package com.mycompany.tamanku.view;

import com.mycompany.tamanku.model.FilterRTH;
import com.mycompany.tamanku.model.KategoriRTH;
import com.mycompany.tamanku.model.Laporan;
import com.mycompany.tamanku.model.RTH;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * VIEW sisi warga: tab Daftar RTH, Laporan Saya, dan Informasi &amp; Edukasi.
 * Class ini hanya menyusun dan menampilkan; pencarian, penyimpanan, dan aksi tombol ada di WargaController.
 */
public class WargaView {

    private static final double BATAS_TAB = 18;
    private static final double JARAK = 10;
    private static final double JARAK_KARTU = 14;
    private static final double JARAK_ISI_KARTU = 6;
    private static final double JARAK_DETAIL = 12;
    private static final double LEBAR_CARI = 300;
    private static final double LEBAR_JENIS = 230;
    private static final double LEBAR_POPUP_DETAIL = 620;
    private static final double TINGGI_TABEL_SAYA = 180;
    private static final double TINGGI_DETAIL_SAYA = 200;
    private static final double LEBAR_FOTO_SAYA = 210;
    private static final double LEBAR_GAMBAR_SAYA = 200;
    private static final double TINGGI_GAMBAR_SAYA = 190;
    private static final double LEBAR_KOLOM_KODE = 80;
    private static final double LEBAR_KOLOM_TANGGAL = 100;
    private static final double LEBAR_KOLOM_RTH = 260;
    private static final double LEBAR_KOLOM_KATEGORI = 160;
    private static final double LEBAR_KOLOM_STATUS = 90;

    private final TabPane tabPane;

    // Tab Daftar RTH
    private final ListView<String> listView = new ListView<>();
    private final TextField tfCari = new TextField();
    private final ComboBox<String> cbJenis = new ComboBox<>();
    private final Label lbJumlah = new Label();
    private final Button btnCari = new Button("Cari / Filter");
    private final Button btnDetail = new Button("Lihat Detail");

    // Tab Laporan Saya
    private final TableView<Laporan> tabelSaya = new TableView<>();
    private final TextArea taSaya = new TextArea();
    private final VBox fotoSaya = new VBox();
    private final Button btnMuat = new Button("Muat Ulang");
    private final Tab tabLaporanSaya;

    /**
     * Membuat objek WargaView.
     */
    public WargaView() {
        Tab tabDaftar = buatTabDaftar();
        tabLaporanSaya = buatTabLaporanSaya();
        tabPane = new TabPane(tabDaftar, tabLaporanSaya, buatTabEdukasi());
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
    }

    /**
     * Mengambil view.
     *
     * @return view
     */
    public Node getView() {
        return tabPane;
    }

    // ===== Komponen dan data yang dibutuhkan controller =====
    /**
     * Mengambil btn cari.
     *
     * @return btn cari
     */
    public Button getBtnCari() { return btnCari; }
    /**
     * Mengambil btn detail.
     *
     * @return btn detail
     */
    public Button getBtnDetail() { return btnDetail; }
    /**
     * Mengambil btn muat.
     *
     * @return btn muat
     */
    public Button getBtnMuat() { return btnMuat; }
    /**
     * Mengambil tab laporan saya.
     *
     * @return tab laporan saya
     */
    public Tab getTabLaporanSaya() { return tabLaporanSaya; }
    /**
     * Mengambil tabel saya.
     *
     * @return tabel saya
     */
    public TableView<Laporan> getTabelSaya() { return tabelSaya; }

    /**
     * Mengambil kata cari.
     *
     * @return kata cari
     */
    public String getKataCari() { return tfCari.getText(); }
    /**
     * Mengambil kategori dipilih.
     *
     * @return kategori dipilih
     */
    public String getKategoriDipilih() { return cbJenis.getValue(); }
    /**
     * Mengambil indeks terpilih.
     *
     * @return indeks terpilih
     */
    public int getIndeksTerpilih() { return listView.getSelectionModel().getSelectedIndex(); }

    // ===== Perintah tampilan =====

    /**
     * Mengisi daftar RTH dan memperbarui tulisan jumlahnya.
     *
     * @param baris teks tiap RTH
     * @param ringkasanJumlah tulisan jumlah RTH yang tampil
     */
    public void tampilkanDaftar(List<String> baris, String ringkasanJumlah) {
        listView.getItems().setAll(baris);
        lbJumlah.setText(ringkasanJumlah);
    }

    /**
     * Mengisi tabel Laporan Saya.
     *
     * @param laporan laporan milik warga yang login
     */
    public void tampilkanLaporanSaya(List<Laporan> laporan) {
        tabelSaya.getItems().setAll(laporan);
    }

    /**
     * Menampilkan rincian dan foto sebuah laporan.
     *
     * @param laporan laporan yang ditampilkan; null mengosongkan kotak detail
     */
    public void tampilkanDetailLaporan(Laporan laporan) {
        fotoSaya.getChildren().clear();
        if (laporan == null) {
            taSaya.clear();
            return;
        }
        taSaya.setText(laporan.getRingkasan());
        fotoSaya.getChildren().add(Tema.foto(laporan.getFoto(), LEBAR_GAMBAR_SAYA, TINGGI_GAMBAR_SAYA));
    }

    /**
     * Menampilkan pop up detail RTH.
     *
     * @param rth RTH yang ditampilkan
     * @return true jika pengguna menekan tombol Laporkan Masalah
     */
    public boolean tampilkanDetailRth(RTH rth) {
        ButtonType tombolLapor = new ButtonType("Laporkan Masalah");
        Alert popup = new Alert(Alert.AlertType.INFORMATION, rth.getInfo(), tombolLapor, ButtonType.CLOSE);
        popup.setTitle("Detail RTH");
        popup.setHeaderText(rth.getNama());
        popup.getDialogPane().setPrefWidth(LEBAR_POPUP_DETAIL);
        Tema.pasang(popup.getDialogPane());

        Optional<ButtonType> hasil = popup.showAndWait();
        return hasil.isPresent() && hasil.get() == tombolLapor;
    }

    // ===== Penyusunan layout =====
    private Tab buatTabDaftar() {
        Label judulTab = new Label("Daftar Ruang Terbuka Hijau");
        judulTab.getStyleClass().add("judul-tab");
        Label petunjuk = new Label(
                "Cari berdasarkan nama atau pilih jenis RTH, lalu pilih satu RTH untuk melihat detailnya.");
        petunjuk.getStyleClass().add("petunjuk");

        tfCari.setPromptText("Cari nama RTH...");
        tfCari.setPrefWidth(LEBAR_CARI);
        HBox.setHgrow(tfCari, Priority.ALWAYS);

        cbJenis.getItems().add(FilterRTH.SEMUA_JENIS);
        cbJenis.getItems().addAll(KategoriRTH.SEMUA);
        cbJenis.setValue(FilterRTH.SEMUA_JENIS);
        cbJenis.setPrefWidth(LEBAR_JENIS);

        listView.setPlaceholder(new Label("RTH tidak ditemukan."));
        lbJumlah.getStyleClass().add("jumlah");

        HBox atas = new HBox(JARAK, tfCari, cbJenis, btnCari);
        VBox isi = new VBox(JARAK, judulTab, petunjuk, atas, lbJumlah, listView, btnDetail);
        isi.setPadding(new Insets(BATAS_TAB));
        VBox.setVgrow(listView, Priority.ALWAYS);
        return new Tab("Daftar RTH", isi);
    }

    private Tab buatTabLaporanSaya() {
        Label judulTab = new Label("Laporan Saya");
        judulTab.getStyleClass().add("judul-tab");
        Label petunjuk = new Label(
                "Semua laporan yang pernah kamu kirim. Pilih satu baris untuk melihat detail dan fotonya.");
        petunjuk.getStyleClass().add("petunjuk");
        tambahKolom("Kode", LEBAR_KOLOM_KODE, l -> l.getKode());
        tambahKolom("Tanggal", LEBAR_KOLOM_TANGGAL, l -> l.getTanggal());
        tambahKolom("RTH", LEBAR_KOLOM_RTH, l -> l.getRth().getNama());
        tambahKolom("Kategori", LEBAR_KOLOM_KATEGORI, l -> l.getKategori());
        tambahKolom("Status", LEBAR_KOLOM_STATUS, l -> l.getStatus());
        tabelSaya.setPlaceholder(new Label("Belum ada laporan. Kirim dari tab Daftar RTH."));
        tabelSaya.setPrefHeight(TINGGI_TABEL_SAYA);
        VBox.setVgrow(tabelSaya, Priority.ALWAYS);

        taSaya.setEditable(false);
        taSaya.setWrapText(true);
        taSaya.setStyle("-fx-font-family: 'Consolas', 'Courier New', monospace;");
        HBox.setHgrow(taSaya, Priority.ALWAYS);

        btnMuat.getStyleClass().add("tombol-sekunder");

        fotoSaya.setPrefWidth(LEBAR_FOTO_SAYA);
        fotoSaya.setMinWidth(LEBAR_FOTO_SAYA);
        HBox detail = new HBox(JARAK_DETAIL, taSaya, fotoSaya);
        detail.setMinHeight(TINGGI_DETAIL_SAYA);
        detail.setPrefHeight(TINGGI_DETAIL_SAYA);
        detail.setMaxHeight(TINGGI_DETAIL_SAYA);

        VBox isi = new VBox(JARAK, judulTab, petunjuk, new HBox(btnMuat), tabelSaya, detail);
        isi.setPadding(new Insets(BATAS_TAB));
        return new Tab("Laporan Saya", isi);
    }

    private void tambahKolom(String judul, double lebar, Function<Laporan, String> isi) {
        TableColumn<Laporan, String> kolom = new TableColumn<>(judul);
        kolom.setPrefWidth(lebar);
        kolom.setCellValueFactory(c -> new SimpleStringProperty(isi.apply(c.getValue())));
        tabelSaya.getColumns().add(kolom);
    }

    private Tab buatTabEdukasi() {
        Label judulTab = new Label("Informasi dan Edukasi RTH");
        judulTab.getStyleClass().add("judul-tab");

        VBox manfaat = kartu("Manfaat RTH",
                "- Menjaga kualitas udara dan menurunkan suhu kota\n"
              + "- Menyerap air hujan sehingga mengurangi genangan\n"
              + "- Tempat warga berolahraga dan bersantai");
        VBox jenis = kartu("Jenis RTH",
                "Taman kota, hutan kota, lapangan dan alun-alun, jalur hijau, taman pemakaman");
        VBox tips = kartu("Tips Menjaga RTH",
                "- Buang sampah pada tempatnya\n"
              + "- Jangan merusak tanaman dan fasilitas\n"
              + "- Laporkan kerusakan lewat TamanKu");

        VBox isi = new VBox(JARAK_KARTU, judulTab, manfaat, jenis, tips);
        isi.setPadding(new Insets(BATAS_TAB));
        return new Tab("Informasi & Edukasi", isi);
    }

    private VBox kartu(String judul, String isi) {
        Label lj = new Label(judul);
        lj.getStyleClass().add("kartu-judul");
        Label li = new Label(isi);
        li.setWrapText(true);
        VBox k = new VBox(JARAK_ISI_KARTU, lj, li);
        k.getStyleClass().add("kartu");
        return k;
    }
}