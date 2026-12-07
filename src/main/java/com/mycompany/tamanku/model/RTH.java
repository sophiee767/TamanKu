package com.mycompany.tamanku.model;

/**
 * Superclass yang menyimpan data satu Ruang Terbuka Hijau (RTH).
 * Semua atribut bersifat private (encapsulation) dan diakses lewat getter/setter.
 * {@link TamanKota} dan {@link HutanKota} mewarisi class ini.
 */
public class RTH {
    private final int id;
    private final String nama;
    private final String kategori;   // dipakai untuk filter, misalnya "Taman Kota"
    private final String jenis;      // keterangan jenis yang tampil di halaman detail
    private final String kecamatan;
    private final String alamat;
    private final String jamBuka;
    private final String fasilitas;
    private String kondisi;
    private final String catatan;

    /**
     * Membuat data RTH.
     *
     * @param id nomor unik RTH
     * @param nama nama RTH
     * @param kategori kategori RTH (lihat {@link KategoriRTH})
     * @param jenis keterangan jenis RTH
     * @param kecamatan kecamatan lokasi RTH
     * @param alamat alamat RTH
     * @param jamBuka jam buka RTH
     * @param fasilitas fasilitas yang tersedia
     * @param kondisi kondisi RTH saat ini
     * @param catatan catatan tambahan
     */
    public RTH(int id, String nama, String kategori, String jenis, String kecamatan,
               String alamat, String jamBuka, String fasilitas, String kondisi, String catatan) {
        this.id = id;
        this.nama = nama;
        this.kategori = kategori;
        this.jenis = jenis;
        this.kecamatan = kecamatan;
        this.alamat = alamat;
        this.jamBuka = jamBuka;
        this.fasilitas = fasilitas;
        this.kondisi = kondisi;
        this.catatan = catatan;
    }

    /**
     * Mengambil id.
     *
     * @return id
     */
    public int getId() { return id; }
    /**
     * Mengambil nama.
     *
     * @return nama
     */
    public String getNama() { return nama; }
    /**
     * Mengambil kategori.
     *
     * @return kategori
     */
    public String getKategori() { return kategori; }
    /**
     * Mengambil jenis.
     *
     * @return jen
     */
    public String getJenis() { return jenis; }
    /**
     * Mengambil kecamatan.
     *
     * @return kecamatan
     */
    public String getKecamatan() { return kecamatan; }
    /**
     * Mengambil alamat.
     *
     * @return alamat
     */
    public String getAlamat() { return alamat; }
    /**
     * Mengambil jam buka.
     *
     * @return jam buka
     */
    public String getJamBuka() { return jamBuka; }
    /**
     * Mengambil fasilitas.
     *
     * @return fasilitas
     */
    public String getFasilitas() { return fasilitas; }
    /**
     * Mengambil kondisi.
     *
     * @return kondi
     */
    public String getKondisi() { return kondisi; }
    /**
     * Mengambil catatan.
     *
     * @return catatan
     */
    public String getCatatan() { return catatan; }

    /**
     * Mengubah kondisi RTH.
     *
     * @param kondisi kondisi baru
     */
    public void setKondisi(String kondisi) {
        this.kondisi = kondisi;
    }

    /**
     * Satu baris ringkas untuk daftar RTH.
     *
     * @return teks berisi nama, kategori, dan kecamatan
     */
    public String getRingkas() {
        return nama + "  |  " + kategori + "  |  Kec. " + kecamatan;
    }

    /**
     * Informasi lengkap untuk halaman detail.
     *
     * @return teks beberapa baris berisi seluruh data RTH
     */
    public String getInfo() {
        return "Jenis RTH : " + jenis + "\n"
             + "Kecamatan : " + kecamatan + "\n"
             + "Alamat    : " + alamat + "\n"
             + "Jam buka  : " + jamBuka + "\n"
             + "Fasilitas : " + fasilitas + "\n"
             + "Kondisi   : " + kondisi + "\n"
             + "Catatan   : " + catatan;
    }
}