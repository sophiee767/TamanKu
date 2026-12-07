package com.mycompany.tamanku.model;

import java.util.List;

/** Jenis masalah yang dapat dilaporkan warga. */
public final class KategoriMasalah {

    /** Fasilitas RTH rusak. */
    public static final String FASILITAS_RUSAK = "Fasilitas rusak";
    /** Sampah menumpuk di RTH. */
    public static final String SAMPAH_MENUMPUK = "Sampah menumpuk";
    /** Lampu RTH mati. */
    public static final String LAMPU_MATI = "Lampu mati";
    /** Tanaman tidak terawat. */
    public static final String TANAMAN_TIDAK_TERAWAT = "Tanaman tidak terawat";
    /** Masalah lain. */
    public static final String LAINNYA = "Lainnya";

    /** Semua kategori masalah. */
    public static final List<String> SEMUA = List.of(
            FASILITAS_RUSAK, SAMPAH_MENUMPUK, LAMPU_MATI, TANAMAN_TIDAK_TERAWAT, LAINNYA);

    private KategoriMasalah() {
    }
}