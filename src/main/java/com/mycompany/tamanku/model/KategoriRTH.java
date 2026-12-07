package com.mycompany.tamanku.model;

import java.util.List;

/**
 * Daftar kategori RTH yang dikenal aplikasi.
 * Dipakai di model, view, dan controller agar tulisan kategori tidak diulang di banyak tempat.
 */
public final class KategoriRTH {

    /** Kategori taman kota. */
    public static final String TAMAN_KOTA = "Taman Kota";
    /** Kategori hutan kota. */
    public static final String HUTAN_KOTA = "Hutan Kota";
    /** Kategori lapangan dan alun-alun. */
    public static final String LAPANGAN_ALUN_ALUN = "Lapangan dan Alun-alun";
    /** Kategori jalur hijau. */
    public static final String JALUR_HIJAU = "Jalur Hijau";
    /** Kategori taman pemakaman. */
    public static final String TAMAN_PEMAKAMAN = "Taman Pemakaman";

    /** Semua kategori, sesuai urutan tampil di pilihan. */
    public static final List<String> SEMUA = List.of(
            TAMAN_KOTA, HUTAN_KOTA, LAPANGAN_ALUN_ALUN, JALUR_HIJAU, TAMAN_PEMAKAMAN);

    private KategoriRTH() {
    }
}
