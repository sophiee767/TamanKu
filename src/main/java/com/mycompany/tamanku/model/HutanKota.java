package com.mycompany.tamanku.model;

/** Subclass dari {@link RTH}: RTH berkategori Hutan Kota (kategori terisi otomatis). */
public class HutanKota extends RTH {

    /**
     * Membuat data Hutan Kota.
     *
     * @param id nomor unik RTH
     * @param nama nama RTH
     * @param jenis keterangan jenis RTH
     * @param kecamatan kecamatan lokasi
     * @param alamat alamat RTH
     * @param jamBuka jam buka
     * @param fasilitas fasilitas yang tersedia
     * @param kondisi kondisi RTH saat ini
     * @param catatan catatan tambahan
     */
    public HutanKota(int id, String nama, String jenis, String kecamatan, String alamat,
                     String jamBuka, String fasilitas, String kondisi, String catatan) {
        super(id, nama, KategoriRTH.HUTAN_KOTA, jenis, kecamatan, alamat, jamBuka,
                fasilitas, kondisi, catatan);
    }
}