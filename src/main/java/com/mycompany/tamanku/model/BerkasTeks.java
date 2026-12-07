package com.mycompany.tamanku.model;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Pembaca dan penulis berkas teks. Satu baris = satu data, kolomnya dipisah tanda "|".
 * Baris kosong dan baris berawalan "#" diabaikan saat dibaca.
 * Kegagalan baca/tulis dilaporkan sebagai {@link UncheckedIOException}.
 */
public final class BerkasTeks {

    private static final String PEMISAH = "|";
    private static final String PENANDA_KOMENTAR = "#";
    private static final String BOM = "\uFEFF";
    private static final String TEKS_KOSONG = "-";

    private BerkasTeks() {
    }

    /**
     * Membuat berkas berisi baris judul jika berkas belum ada.
     *
     * @param berkas lokasi berkas
     * @param judul baris judul (diawali tanda #)
     */
    public static void pastikanAda(Path berkas, String judul) {
        if (!Files.exists(berkas)) {
            tulis(berkas, judul, new ArrayList<>());
        }
    }

    /**
     * Membaca seluruh baris data. Baris dengan jumlah kolom yang salah dilewati.
     *
     * @param berkas lokasi berkas; jika belum ada, hasilnya daftar kosong
     * @param jumlahKolom jumlah kolom yang diharapkan pada tiap baris
     * @return daftar baris, tiap baris berupa array kolom
     */
    public static List<String[]> baca(Path berkas, int jumlahKolom) {
        List<String[]> hasil = new ArrayList<>();
        if (!Files.exists(berkas)) {
            return hasil;
        }
        try {
            for (String baris : Files.readAllLines(berkas, StandardCharsets.UTF_8)) {
                String bersih = baris.startsWith(BOM) ? baris.substring(BOM.length()) : baris;
                if (bersih.isBlank() || bersih.startsWith(PENANDA_KOMENTAR)) {
                    continue;
                }
                String[] kolom = bersih.split("\\" + PEMISAH, -1);
                if (kolom.length == jumlahKolom) {
                    hasil.add(kolom);
                } else {
                    System.err.println("Baris dilewati di " + berkas + " (kolom harus "
                            + jumlahKolom + "): " + bersih);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal membaca " + berkas, e);
        }
        return hasil;
    }

    /**
     * Menulis ulang seluruh isi berkas.
     *
     * @param berkas lokasi berkas
     * @param judul baris judul di bagian atas
     * @param semuaBaris seluruh data; isi kolom dibersihkan dari tanda "|" dan baris baru
     */
    public static void tulis(Path berkas, String judul, List<String[]> semuaBaris) {
        List<String> teks = new ArrayList<>();
        teks.add(judul);
        for (String[] kolom : semuaBaris) {
            teks.add(String.join(PEMISAH, bersihkanBaris(kolom)));
        }
        try {
            Files.write(berkas, teks, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal menulis " + berkas, e);
        }
    }

    /**
     * Membersihkan satu isi kolom supaya format berkas tidak rusak:
     * tanda "|" diganti "/", baris baru diganti spasi, null menjadi "-".
     *
     * @param teks isi kolom
     * @return isi kolom yang aman ditulis
     */
    public static String bersihkan(String teks) {
        if (teks == null) {
            return TEKS_KOSONG;
        }
        return teks.replace('|', '/').replace('\r', ' ').replace('\n', ' ').trim();
    }

    /**
     * Membersihkan seluruh kolom pada satu baris.
     *
     * @param kolom isi tiap kolom
     * @return array baru berisi kolom yang sudah dibersihkan
     */
    public static String[] bersihkanBaris(String[] kolom) {
        String[] hasil = new String[kolom.length];
        for (int i = 0; i < kolom.length; i++) {
            hasil[i] = bersihkan(kolom[i]);
        }
        return hasil;
    }
}