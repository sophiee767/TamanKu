package com.mycompany.tamanku.controller;

import com.mycompany.tamanku.model.User;
import com.mycompany.tamanku.model.UserRepository;
import com.mycompany.tamanku.model.Validator;
import com.mycompany.tamanku.view.LoginView;
import com.mycompany.tamanku.view.Tema;
import java.io.UncheckedIOException;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * CONTROLLER layar login: menerima klik tombol Masuk dan Daftar dari {@link LoginView},
 * memeriksa input lewat {@link Validator}, lalu memakai {@link UserRepository} (Model).
 */
public class LoginController {

    private final LoginView view;
    private final UserRepository users;
    private final Consumer<User> setelahLogin;

    /**
     * Membuat controller dan memasang event pada view.
     *
     * @param view tampilan login
     * @param users penyimpanan data akun
     * @param setelahLogin aksi yang dijalankan dengan akun yang berhasil login
     */
    public LoginController(LoginView view, UserRepository users, Consumer<User> setelahLogin) {
        this.view = view;
        this.users = users;
        this.setelahLogin = setelahLogin;
        pasangEvent();
    }

    private void pasangEvent() {
        view.getBtnMasuk().setOnAction(e -> masuk());
        view.getPfPassMasuk().setOnAction(e -> masuk());
        view.getBtnDaftar().setOnAction(e -> daftar());
    }

    private void masuk() {
        String username = view.getUsernameMasuk();
        String password = view.getPasswordMasuk();
        try {
            Validator.validasiLogin(username, password);
            Optional<User> akun = users.login(username, password);
            if (akun.isPresent()) {
                setelahLogin.accept(akun.get());
                return;
            }
            Tema.peringatan("Username atau password salah.");
            view.bersihkanPasswordMasuk();
        } catch (IllegalArgumentException ex) {
            Tema.peringatan(ex.getMessage());
        } catch (UncheckedIOException ex) {
            Tema.galatFile(ex);
        }
    }

    private void daftar() {
        String nama = view.getNamaDaftar();
        String kontak = view.getKontakDaftar();
        String username = view.getUsernameDaftar();
        String password = view.getPasswordDaftar();
        try {
            Validator.validasiNama(nama);
            Validator.validasiUsername(username);
            Validator.validasiPassword(password, view.getUlangPasswordDaftar());
            Validator.validasiKontak(kontak);
            users.daftarWarga(username, password, nama, kontak);

            Tema.info("Pendaftaran Berhasil", "Akun \"" + username + "\" sudah dibuat.\nSilakan masuk.");
            view.bersihkanFormDaftar();
            view.isiUsernameMasuk(username);
            view.tampilkanTabMasuk();
        } catch (IllegalArgumentException ex) {
            Tema.peringatan(ex.getMessage());
        } catch (UncheckedIOException ex) {
            Tema.galatFile(ex);
        }
    }
}