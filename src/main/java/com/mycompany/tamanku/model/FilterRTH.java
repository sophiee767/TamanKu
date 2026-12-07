package com.mycompany.tamanku.model;

import java.util.ArrayList;
import java.util.List;

/** Logika pencarian dan penyaringan daftar RTH (dipakai tampilan warga). */
public final class FilterRTH {

    /** Pilihan filter yang berarti "tanpa filter kategori". */
    public static final String SEMUA_JENIS = "Semua jenis";

    private FilterRTH() {
    }

    /**
     * Menyaring RTH berdasarkan potongan nama dan kategori.
     *
     * @param semua daftar RTH yang akan disaring
     * @param kata potongan nama yang dicari (tidak peduli huruf besar/kecil; null atau kosong = semua)
     * @param kategori kategori yang dipilih, atau {@link #SEMUA_JENIS} / null untuk semua kategori
     * @return daftar RTH yang cocok, urutannya sama dengan daftar asal
     */
    public static List<RTH> saring(List<RTH> semua, String kata, String kategori) {
        String kataKecil = kata == null ? "" : kata.trim().toLowerCase();
        List<RTH> hasil = new ArrayList<>();
        for (RTH rth : semua) {
            if (cocokNama(rth, kataKecil) && cocokKategori(rth, kategori)) {
                hasil.add(rth);
            }
        }
        return hasil;
    }

    private static boolean cocokNama(RTH rth, String kataKecil) {
        return rth.getNama().toLowerCase().contains(kataKecil);
    }

    private static boolean cocokKategori(RTH rth, String kategori) {
        return kategori == null || SEMUA_JENIS.equals(kategori) || rth.getKategori().equals(kategori);
    }
}