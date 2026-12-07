package com.mycompany.tamanku.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * VIEW layar pertama aplikasi: tab Masuk (admin dan warga) dan tab Daftar (khusus warga).
 * Class ini hanya menyusun tampilan; aksi tombol dipasang oleh LoginController.
 */
public class LoginView {

    private static final double LEBAR_KARTU = 440;
    private static final double JARAK_FORM = 12;
    private static final double JARAK_FORM_DAFTAR = 10;
    private static final double BATAS_ISI = 18;
    private static final double BATAS_LUAR = 24;
    private static final double BATAS_KARTU = 8;

    private final TabPane tabs = new TabPane();
    private final Tab tabMasuk;

    private final TextField tfUserMasuk = new TextField();
    private final PasswordField pfPassMasuk = new PasswordField();
    private final Button btnMasuk = new Button("Masuk");

    private final TextField tfNama = new TextField();
    private final TextField tfKontak = new TextField();
    private final TextField tfUserDaftar = new TextField();
    private final PasswordField pfPassDaftar = new PasswordField();
    private final PasswordField pfPassDaftar2 = new PasswordField();
    private final Button btnDaftar = new Button("Daftar");

    private final Node root;

    /**
     * Membuat objek LoginView.
     */
    public LoginView() {
        tabMasuk = new Tab("Masuk", buatFormMasuk());
        Tab tabDaftar = new Tab("Daftar Warga", buatFormDaftar());
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().addAll(tabMasuk, tabDaftar);
        root = buatKartu();
    }

    /**
     * Mengambil view.
     *
     * @return view
     */
    public Node getView() {
        return root;
    }

    // ===== Data dan komponen yang dibutuhkan controller =====
    /**
     * Mengambil username masuk.
     *
     * @return username masuk
     */
    public String getUsernameMasuk() { return tfUserMasuk.getText().trim(); }
    /**
     * Mengambil password masuk.
     *
     * @return password masuk
     */
    public String getPasswordMasuk() { return pfPassMasuk.getText(); }
    /**
     * Mengambil btn masuk.
     *
     * @return btn masuk
     */
    public Button getBtnMasuk() { return btnMasuk; }
    /**
     * Mengambil pf pass masuk.
     *
     * @return pf pass masuk
     */
    public PasswordField getPfPassMasuk() { return pfPassMasuk; }

    /**
     * Mengambil nama daftar.
     *
     * @return nama daftar
     */
    public String getNamaDaftar() { return tfNama.getText().trim(); }
    /**
     * Mengambil kontak daftar.
     *
     * @return kontak daftar
     */
    public String getKontakDaftar() { return tfKontak.getText().trim(); }
    /**
     * Mengambil username daftar.
     *
     * @return username daftar
     */
    public String getUsernameDaftar() { return tfUserDaftar.getText().trim(); }
    /**
     * Mengambil password daftar.
     *
     * @return password daftar
     */
    public String getPasswordDaftar() { return pfPassDaftar.getText(); }
    /**
     * Mengambil ulang password daftar.
     *
     * @return ulang password daftar
     */
    public String getUlangPasswordDaftar() { return pfPassDaftar2.getText(); }
    /**
     * Mengambil btn daftar.
     *
     * @return btn daftar
     */
    public Button getBtnDaftar() { return btnDaftar; }

    // ===== Perintah tampilan =====
    /**
     * Menjalankan bersihkan password masuk.
     */
    public void bersihkanPasswordMasuk() {
        pfPassMasuk.clear();
    }

    /**
     * Menjalankan bersihkan form daftar.
     */
    public void bersihkanFormDaftar() {
        tfNama.clear();
        tfKontak.clear();
        tfUserDaftar.clear();
        pfPassDaftar.clear();
        pfPassDaftar2.clear();
    }

    /**
     * Memeriksa apakah i username masuk.
     *
     * @param username username
     */
    public void isiUsernameMasuk(String username) {
        tfUserMasuk.setText(username);
    }

    /**
     * Menampilkan tab masuk.
     */
    public void tampilkanTabMasuk() {
        tabs.getSelectionModel().select(tabMasuk);
    }

    // ===== Penyusunan layout =====
    private Node buatKartu() {
        VBox kartu = new VBox(tabs);
        kartu.getStyleClass().add("kartu");
        kartu.setMaxWidth(LEBAR_KARTU);
        kartu.setMaxHeight(Region.USE_PREF_SIZE);
        kartu.setPadding(new Insets(BATAS_KARTU));

        VBox pembungkus = new VBox(kartu);
        pembungkus.setAlignment(Pos.CENTER);
        pembungkus.setPadding(new Insets(BATAS_LUAR));
        return pembungkus;
    }

    private Node buatFormMasuk() {
        Label judul = new Label("Masuk ke TamanKu");
        judul.getStyleClass().add("judul-tab");
        Label petunjuk = new Label("Admin dan warga masuk dari sini.");
        petunjuk.getStyleClass().add("petunjuk");

        tfUserMasuk.setPromptText("Username");
        pfPassMasuk.setPromptText("Password");
        btnMasuk.setMaxWidth(Double.MAX_VALUE);

        Label demo = new Label("Akun demo:\nadmin / admin123\nwarga / warga123");
        demo.getStyleClass().add("petunjuk");

        VBox isi = new VBox(JARAK_FORM, judul, petunjuk, tfUserMasuk, pfPassMasuk, btnMasuk, demo);
        isi.setPadding(new Insets(BATAS_ISI));
        return isi;
    }

    private Node buatFormDaftar() {
        Label judul = new Label("Buat Akun Warga");
        judul.getStyleClass().add("judul-tab");
        Label petunjuk = new Label("Akun warga dipakai untuk mengirim dan memantau laporan RTH.");
        petunjuk.getStyleClass().add("petunjuk");

        tfNama.setPromptText("Nama lengkap");
        tfKontak.setPromptText("Nomor HP (opsional, angka saja)");
        tfUserDaftar.setPromptText("Username (huruf, angka, titik, atau _; min. 3 karakter)");
        pfPassDaftar.setPromptText("Password (min. 6 karakter)");
        pfPassDaftar2.setPromptText("Ulangi password");
        btnDaftar.setMaxWidth(Double.MAX_VALUE);

        VBox isi = new VBox(JARAK_FORM_DAFTAR, judul, petunjuk, tfNama, tfKontak, tfUserDaftar,
                pfPassDaftar, pfPassDaftar2, btnDaftar);
        isi.setPadding(new Insets(BATAS_ISI));
        return isi;
    }
}