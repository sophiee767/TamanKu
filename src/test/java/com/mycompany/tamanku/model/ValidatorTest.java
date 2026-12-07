package com.mycompany.tamanku.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** Pengujian aturan validasi input pada {@link Validator}. */
public class ValidatorTest {

    // ===== validasiLogin =====
    @Test
    void loginLengkapTidakMelempar() {
        assertDoesNotThrow(() -> Validator.validasiLogin("admin", "admin123"));
    }

    @Test
    void loginKosongMelemparException() {
        assertThrows(IllegalArgumentException.class, () -> Validator.validasiLogin("", "abc"));
        assertThrows(IllegalArgumentException.class, () -> Validator.validasiLogin("admin", "  "));
        assertThrows(IllegalArgumentException.class, () -> Validator.validasiLogin(null, null));
    }

    // ===== validasiUsername =====
    @Test
    void usernameValidDiterima() {
        assertDoesNotThrow(() -> Validator.validasiUsername("sofia_01"));
        assertDoesNotThrow(() -> Validator.validasiUsername("a.b"));
    }

    @Test
    void usernameBatasPanjangTigaSampaiTigaPuluh() {
        assertDoesNotThrow(() -> Validator.validasiUsername("abc"));
        assertDoesNotThrow(() -> Validator.validasiUsername("a".repeat(30)));
        assertThrows(IllegalArgumentException.class, () -> Validator.validasiUsername("ab"));
        assertThrows(IllegalArgumentException.class, () -> Validator.validasiUsername("a".repeat(31)));
    }

    @Test
    void usernameDenganKarakterTerlarangDitolak() {
        assertThrows(IllegalArgumentException.class, () -> Validator.validasiUsername("nama saya"));
        assertThrows(IllegalArgumentException.class, () -> Validator.validasiUsername("user|1"));
        assertThrows(IllegalArgumentException.class, () -> Validator.validasiUsername(""));
    }

    // ===== validasiPassword =====
    @Test
    void passwordMinimalEnamKarakterDiterima() {
        assertDoesNotThrow(() -> Validator.validasiPassword("123456", "123456"));
    }

    @Test
    void passwordLimaKarakterDitolak() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> Validator.validasiPassword("12345", "12345"));
        assertEquals("Password minimal 6 karakter.", e.getMessage());
    }

    @Test
    void passwordTidakSamaDenganPengulangannyaDitolak() {
        assertThrows(IllegalArgumentException.class,
                () -> Validator.validasiPassword("123456", "654321"));
    }

    @Test
    void passwordKosongDitolak() {
        assertThrows(IllegalArgumentException.class, () -> Validator.validasiPassword("", ""));
        assertThrows(IllegalArgumentException.class, () -> Validator.validasiPassword(null, null));
    }

    // ===== validasiKontak =====
    @Test
    void kontakKosongBolehDiabaikan() {
        assertDoesNotThrow(() -> Validator.validasiKontak(""));
        assertDoesNotThrow(() -> Validator.validasiKontak(null));
    }

    @Test
    void kontakDelapanSampaiLimaBelasDigitDiterima() {
        assertDoesNotThrow(() -> Validator.validasiKontak("12345678"));
        assertDoesNotThrow(() -> Validator.validasiKontak("081234567890123"));
    }

    @Test
    void kontakDiLuarBatasAtauBukanAngkaDitolak() {
        assertThrows(IllegalArgumentException.class, () -> Validator.validasiKontak("1234567"));
        assertThrows(IllegalArgumentException.class, () -> Validator.validasiKontak("1234567890123456"));
        assertThrows(IllegalArgumentException.class, () -> Validator.validasiKontak("0812abc890"));
        assertThrows(IllegalArgumentException.class, () -> Validator.validasiKontak("+628123456789"));
    }

    // ===== validasiKeterangan =====
    @Test
    void keteranganTerisiDiterima() {
        assertDoesNotThrow(() -> Validator.validasiKeterangan("Bangku taman rusak"));
    }

    @Test
    void keteranganKosongDitolak() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> Validator.validasiKeterangan("   "));
        assertEquals("Keterangan wajib diisi.", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> Validator.validasiKeterangan(null));
    }

    // ===== validasiNama & validasiDataRth =====
    @Test
    void namaKosongDitolak() {
        assertThrows(IllegalArgumentException.class, () -> Validator.validasiNama(""));
        assertDoesNotThrow(() -> Validator.validasiNama("Sofia"));
    }

    @Test
    void dataRthWajibNamaKecamatanDanAlamat() {
        assertDoesNotThrow(() -> Validator.validasiDataRth("Taman A", "Kedaton", "Jl. A"));
        assertThrows(IllegalArgumentException.class, () -> Validator.validasiDataRth("", "Kedaton", "Jl. A"));
        assertThrows(IllegalArgumentException.class, () -> Validator.validasiDataRth("Taman A", "", "Jl. A"));
        assertThrows(IllegalArgumentException.class, () -> Validator.validasiDataRth("Taman A", "Kedaton", " "));
    }
}