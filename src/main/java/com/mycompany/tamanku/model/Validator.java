package com.mycompany.tamanku.model;

import java.util.regex.Pattern;

/**
 * Aturan validasi input. Setiap method melempar {@link IllegalArgumentException}
 * berisi pesan yang siap ditampilkan ke pengguna jika input tidak valid.
 */
public final class Validator {

    /** Panjang minimal password. */
    public static final int PANJANG_MIN_PASSWORD = 6;

    private static final Pattern POLA_USERNAME = Pattern.compile("[A-Za-z0-9_.]{3,30}");
    private static final Pattern POLA_KONTAK = Pattern.compile("\\d{8,15}");

    private Validator() {
    }

    private static boolean kosong(String teks) {
        return teks == null || teks.isBlank();
    }

    /**
     * Memeriksa kolom login.
     *
     * @param username username yang diketik
     * @param password password yang diketik
     * @throws IllegalArgumentException jika salah satunya kosong
     */
    public static void validasiLogin(String username, String password) {
        if (kosong(username) || kosong(password)) {
            throw new IllegalArgumentException("Username dan password wajib diisi.");
        }
    }

    /**
     * Memeriksa nama lengkap.
     *
     * @param nama nama yang diketik
     * @throws IllegalArgumentException jika kosong
     */
    public static void validasiNama(String nama) {
        if (kosong(nama)) {
            throw new IllegalArgumentException("Nama wajib diisi.");
        }
    }

    /**
     * Memeriksa username untuk pendaftaran.
     *
     * @param username username yang diketik
     * @throws IllegalArgumentException jika kosong atau tidak sesuai aturan
     *         (huruf, angka, titik, atau garis bawah; 3-30 karakter)
     */
    public static void validasiUsername(String username) {
        if (kosong(username)) {
            throw new IllegalArgumentException("Username wajib diisi.");
        }
        if (!POLA_USERNAME.matcher(username).matches()) {
            throw new IllegalArgumentException(
                    "Username hanya boleh huruf, angka, titik, atau garis bawah (3-30 karakter).");
        }
    }

    /**
     * Memeriksa password dan pengulangannya.
     *
     * @param password password yang diketik
     * @param ulangPassword isi kolom ulangi password
     * @throws IllegalArgumentException jika kosong, kurang dari
     *         {@value #PANJANG_MIN_PASSWORD} karakter, atau tidak sama dengan pengulangannya
     */
    public static void validasiPassword(String password, String ulangPassword) {
        if (kosong(password)) {
            throw new IllegalArgumentException("Password wajib diisi.");
        }
        if (password.length() < PANJANG_MIN_PASSWORD) {
            throw new IllegalArgumentException(
                    "Password minimal " + PANJANG_MIN_PASSWORD + " karakter.");
        }
        if (!password.equals(ulangPassword)) {
            throw new IllegalArgumentException("Ulangi password tidak sama dengan password.");
        }
    }

    /**
     * Memeriksa nomor HP. Kolom ini boleh kosong.
     *
     * @param kontak nomor HP yang diketik
     * @throws IllegalArgumentException jika diisi tetapi bukan 8-15 digit angka
     */
    public static void validasiKontak(String kontak) {
        if (kosong(kontak)) {
            return;
        }
        if (!POLA_KONTAK.matcher(kontak).matches()) {
            throw new IllegalArgumentException("Kontak harus berupa angka (nomor HP, 8-15 digit).");
        }
    }

    /**
     * Memeriksa keterangan laporan.
     *
     * @param keterangan isi keterangan
     * @throws IllegalArgumentException jika kosong
     */
    public static void validasiKeterangan(String keterangan) {
        if (kosong(keterangan)) {
            throw new IllegalArgumentException("Keterangan wajib diisi.");
        }
    }

    /**
     * Memeriksa kolom wajib pada formulir tambah RTH.
     *
     * @param nama nama RTH
     * @param kecamatan kecamatan RTH
     * @param alamat alamat RTH
     * @throws IllegalArgumentException jika salah satunya kosong
     */
    public static void validasiDataRth(String nama, String kecamatan, String alamat) {
        if (kosong(nama) || kosong(kecamatan) || kosong(alamat)) {
            throw new IllegalArgumentException("Nama RTH, kecamatan, dan alamat wajib diisi.");
        }
    }
}