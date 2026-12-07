package com.mycompany.tamanku.model;

import java.io.File;
import java.time.LocalDate;

/**
 * Satu laporan kondisi RTH dari warga.
 * Atribut private; sebagian bisa diubah lewat setter (status, foto).
 */
public class Laporan {

    private static final String TANPA_FOTO = "Tidak ada foto";

    private int id;
    private String kode;
    private final RTH rth;
    private final int userId;
    private final String kategori;
    private final String keterangan;
    private final String namaPelapor;
    private final String kontak;
    private String foto;      // lokasi file foto (kosong jika tidak ada)
    private String status;
    private final String tanggal;

    /**
     * Membuat laporan baru. Id dan kode diisi oleh repository saat laporan disimpan,
     * status awalnya otomatis {@link StatusLaporan#DITERIMA}, dan tanggalnya hari ini.
     *
     * @param rth RTH yang dilaporkan
     * @param userId id akun warga pelapor
     * @param kategori kategori masalah (lihat {@link KategoriMasalah})
     * @param keterangan isi laporan
     * @param namaPelapor nama pelapor
     * @param kontak kontak pelapor
     */
    public Laporan(RTH rth, int userId, String kategori, String keterangan,
                   String namaPelapor, String kontak) {
        this(0, "", rth, userId, kategori, keterangan, namaPelapor, kontak, "",
                StatusLaporan.DITERIMA, LocalDate.now().toString());
    }

    /**
     * Membuat laporan lengkap, misalnya saat dibaca dari berkas data.
     *
     * @param id nomor unik laporan
     * @param kode kode laporan, misalnya LP001
     * @param rth RTH yang dilaporkan
     * @param userId id akun warga pelapor
     * @param kategori kategori masalah
     * @param keterangan isi laporan
     * @param namaPelapor nama pelapor
     * @param kontak kontak pelapor
     * @param foto lokasi file foto, kosong jika tidak ada
     * @param status status laporan
     * @param tanggal tanggal laporan (format yyyy-MM-dd)
     */
    public Laporan(int id, String kode, RTH rth, int userId, String kategori, String keterangan,
                   String namaPelapor, String kontak, String foto, String status, String tanggal) {
        this.id = id;
        this.kode = kode;
        this.rth = rth;
        this.userId = userId;
        this.kategori = kategori;
        this.keterangan = keterangan;
        this.namaPelapor = namaPelapor;
        this.kontak = kontak;
        this.foto = foto;
        this.status = status;
        this.tanggal = tanggal;
    }

    /**
     * Mengambil id.
     *
     * @return id
     */
    public int getId() { return id; }
    /**
     * Mengambil kode.
     *
     * @return kode
     */
    public String getKode() { return kode; }
    /**
     * Mengambil rth.
     *
     * @return rth
     */
    public RTH getRth() { return rth; }
    /**
     * Mengambil user id.
     *
     * @return user id
     */
    public int getUserId() { return userId; }
    /**
     * Mengambil kategori.
     *
     * @return kategori
     */
    public String getKategori() { return kategori; }
    /**
     * Mengambil keterangan.
     *
     * @return keterangan
     */
    public String getKeterangan() { return keterangan; }
    /**
     * Mengambil nama pelapor.
     *
     * @return nama pelapor
     */
    public String getNamaPelapor() { return namaPelapor; }
    /**
     * Mengambil kontak.
     *
     * @return kontak
     */
    public String getKontak() { return kontak; }
    /**
     * Mengambil foto.
     *
     * @return foto
     */
    public String getFoto() { return foto; }
    /**
     * Mengambil status.
     *
     * @return status
     */
    public String getStatus() { return status; }
    /**
     * Mengambil tanggal.
     *
     * @return tanggal
     */
    public String getTanggal() { return tanggal; }

    /**
     * Mengubah status laporan.
     *
     * @param status status baru
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Mengubah lokasi foto laporan.
     *
     * @param foto lokasi file foto
     */
    public void setFoto(String foto) {
        this.foto = foto;
    }

    /** Dipanggil repository saat laporan disimpan untuk pertama kali. */
    void tetapkanIdentitas(int id, String kode) {
        this.id = id;
        this.kode = kode;
    }

    /**
     * Ringkasan laporan untuk ditampilkan.
     *
     * @return teks beberapa baris berisi rincian laporan
     */
    public String getRingkasan() {
        String namaFoto = foto.isEmpty() ? TANPA_FOTO : new File(foto).getName();
        return "Kode laporan : " + kode + "\n"
             + "Tanggal      : " + tanggal + "\n"
             + "RTH          : " + rth.getNama() + "\n"
             + "Kategori     : " + kategori + "\n"
             + "Keterangan   : " + keterangan + "\n"
             + "Pelapor      : " + namaPelapor + " (" + kontak + ")\n"
             + "Foto         : " + namaFoto + "\n"
             + "STATUS       : " + status;
    }
}