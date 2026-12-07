package com.mycompany.tamanku.controller;

import com.mycompany.tamanku.model.LaporanRepository;
import com.mycompany.tamanku.model.PenyimpanFoto;
import com.mycompany.tamanku.model.RthRepository;
import com.mycompany.tamanku.model.User;
import com.mycompany.tamanku.model.UserRepository;
import com.mycompany.tamanku.view.AdminView;
import com.mycompany.tamanku.view.KerangkaView;
import com.mycompany.tamanku.view.LoginView;
import com.mycompany.tamanku.view.Tema;
import com.mycompany.tamanku.view.WargaView;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * CONTROLLER utama: menyiapkan data, lalu mengatur perpindahan antara layar login,
 * layar warga, dan layar admin. Peran ditentukan oleh data akun (bukan pilihan pengguna).
 */
public class AppController {

    private static final Path BERKAS_RTH = Path.of("data_rth.txt");
    private static final Path BERKAS_USERS = Path.of("data_users.txt");
    private static final Path BERKAS_LAPORAN = Path.of("data_laporan.txt");
    private static final Path FOLDER_FOTO = Path.of("foto_laporan");

    private static final String JUDUL_JENDELA = "TamanKu - Informasi dan Pelaporan RTH Kota Bandar Lampung";
    private static final double LEBAR_JENDELA = 960;
    private static final double TINGGI_JENDELA = 680;
    private static final double LEBAR_MINIMUM = 800;
    private static final double TINGGI_MINIMUM = 560;
    private static final String PERAN_ADMIN = "Admin";
    private static final String PERAN_WARGA = "Warga";

    private final Stage stage;
    private final UserRepository users = new UserRepository(BERKAS_USERS);
    private final RthRepository rthRepository = new RthRepository(BERKAS_RTH);
    private final LaporanRepository laporanRepository = new LaporanRepository(BERKAS_LAPORAN, rthRepository);
    private final PenyimpanFoto penyimpanFoto = new PenyimpanFoto(FOLDER_FOTO);

    /**
     * Membuat controller utama.
     *
     * @param stage jendela utama aplikasi
     */
    public AppController(Stage stage) {
        this.stage = stage;
    }

    /** Menyiapkan berkas data lalu menampilkan layar login. */
    public void mulai() {
        stage.setTitle(JUDUL_JENDELA);
        stage.setMinWidth(LEBAR_MINIMUM);
        stage.setMinHeight(TINGGI_MINIMUM);
        try {
            users.siapkan();
            rthRepository.siapkan();
            laporanRepository.siapkan();
        } catch (UncheckedIOException ex) {
            Tema.galatFile(ex);
            Platform.exit();
            return;
        }
        tampilkanLogin();
        stage.show();
    }

    private void tampilkanLogin() {
        LoginView loginView = new LoginView();
        new LoginController(loginView, users, this::tampilkanAplikasi);
        pasangLayar(KerangkaView.layarLogin(loginView.getView()));
    }

    private void tampilkanAplikasi(User user) {
        KerangkaView kerangka;
        if (user.isAdmin()) {
            AdminView adminView = new AdminView();
            new AdminController(adminView, rthRepository, laporanRepository, penyimpanFoto);
            kerangka = KerangkaView.layarUtama(user.getNama(), PERAN_ADMIN, true, adminView.getView());
        } else {
            WargaView wargaView = new WargaView();
            new WargaController(wargaView, user, rthRepository, laporanRepository, penyimpanFoto);
            kerangka = KerangkaView.layarUtama(user.getNama(), PERAN_WARGA, false, wargaView.getView());
        }
        kerangka.getBtnKeluar().setOnAction(e -> tampilkanLogin());
        pasangLayar(kerangka);
    }

    private void pasangLayar(KerangkaView kerangka) {
        Scene scene = new Scene(kerangka.getRoot(), LEBAR_JENDELA, TINGGI_JENDELA);
        Tema.pasang(scene);
        stage.setScene(scene);
    }
}