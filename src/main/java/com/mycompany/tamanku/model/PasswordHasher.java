package com.mycompany.tamanku.model;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Mengamankan password dengan PBKDF2-SHA256. Password disimpan sebagai "salt:hash" (heksadesimal);
 * salt acak membuat dua password yang sama menghasilkan hash yang berbeda.
 */
public final class PasswordHasher {

    private static final int JUMLAH_ITERASI = 65536;
    private static final int PANJANG_KUNCI_BIT = 256;
    private static final int PANJANG_SALT_BYTE = 16;
    private static final String ALGORITMA = "PBKDF2WithHmacSHA256";
    private static final String PEMISAH = ":";

    private PasswordHasher() {
    }

    /**
     * Membuat hash dari password.
     *
     * @param password password asli
     * @return teks "salt:hash" yang aman disimpan
     */
    public static String hash(String password) {
        byte[] salt = new byte[PANJANG_SALT_BYTE];
        new SecureRandom().nextBytes(salt);
        HexFormat hex = HexFormat.of();
        return hex.formatHex(salt) + PEMISAH + hex.formatHex(turunkanKunci(password, salt));
    }

    /**
     * Memeriksa apakah password cocok dengan hash yang tersimpan.
     *
     * @param password password yang diketik
     * @param tersimpan hash "salt:hash" dari penyimpanan
     * @return true jika cocok; false jika tidak cocok atau format hash rusak
     */
    public static boolean cocok(String password, String tersimpan) {
        if (tersimpan == null) {
            return false;
        }
        String[] bagian = tersimpan.split(PEMISAH);
        if (bagian.length != 2) {
            return false;
        }
        try {
            HexFormat hex = HexFormat.of();
            byte[] salt = hex.parseHex(bagian[0]);
            byte[] seharusnya = hex.parseHex(bagian[1]);
            return MessageDigest.isEqual(turunkanKunci(password, salt), seharusnya);
        } catch (IllegalArgumentException e) {
            return false;   // isi hash bukan heksadesimal yang benar
        }
    }

    private static byte[] turunkanKunci(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, JUMLAH_ITERASI, PANJANG_KUNCI_BIT);
            return SecretKeyFactory.getInstance(ALGORITMA).generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("Gagal menghitung hash password", e);
        }
    }
}