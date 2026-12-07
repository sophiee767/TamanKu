package com.mycompany.tamanku.model;

import java.util.List;

/** Status yang mungkin dimiliki sebuah laporan, berurutan dari awal sampai akhir. */
public final class StatusLaporan {

    /** Laporan baru diterima. */
    public static final String DITERIMA = "Diterima";
    /** Laporan sedang ditangani. */
    public static final String DIPROSES = "Diproses";
    /** Laporan sudah selesai ditangani. */
    public static final String SELESAI = "Selesai";

    /** Semua status, berurutan. */
    public static final List<String> SEMUA = List.of(DITERIMA, DIPROSES, SELESAI);

    private StatusLaporan() {
    }
}