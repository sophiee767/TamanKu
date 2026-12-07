package com.mycompany.tamanku.controller;

import com.mycompany.tamanku.model.Laporan;
import com.mycompany.tamanku.model.LaporanRepository;
import com.mycompany.tamanku.model.PenyimpanFoto;
import com.mycompany.tamanku.model.RTH;
import com.mycompany.tamanku.model.User;
import com.mycompany.tamanku.model.Validator;
import com.mycompany.tamanku.view.FormLaporanView;
import com.mycompany.tamanku.view.Tema;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * CONTROLLER formulir laporan: memeriksa isian, menyimpan laporan ke Model, dan menyalin foto
 * yang dipilih lewat tombol Pilih Foto.
 */
public class FormLaporanController {

    private static final String KONTAK_KOSONG = "-";
    private static final String PESAN_FOTO_GAGAL =
            "\n\n(Foto gagal disimpan, laporan dikirim tanpa foto.)";

    private final FormLaporanView view;
    private final RTH rth;
    private final User pelapor;
    private final LaporanRepository laporanRepository;
    private final PenyimpanFoto penyimpanFoto;
    private final Runnable setelahKirim;

    private File fotoDipilih;

    /**
     * Membuat controller dan memasang event pada view.
     *
     * @param view tampilan formulir
     * @param rth RTH yang dilaporkan
     * @param pelapor akun warga yang sedang login
     * @param laporanRepository penyimpanan laporan
     * @param penyimpanFoto penyimpan file foto
     * @param setelahKirim aksi yang dijalankan setelah laporan berhasil dikirim
     */
    public FormLaporanController(FormLaporanView view, RTH rth, User pelapor,
                                 LaporanRepository laporanRepository, PenyimpanFoto penyimpanFoto,
                                 Runnable setelahKirim) {
        this.view = view;
        this.rth = rth;
        this.pelapor = pelapor;
        this.laporanRepository = laporanRepository;
        this.penyimpanFoto = penyimpanFoto;
        this.setelahKirim = setelahKirim;
        pasangEvent();
    }

    /** Menampilkan formulir. */
    public void tampil() {
        view.tampil();
    }

    private void pasangEvent() {
        view.getBtnPilihFoto().setOnAction(e -> pilihFoto());
        view.getBtnKirim().setOnAction(e -> kirim());
        view.getBtnBatal().setOnAction(e -> view.tutup());
    }

    private void pilihFoto() {
        File file = view.pilihFile();
        if (file != null) {
            fotoDipilih = file;
            view.tampilkanFoto(file);
        }
    }

    private void kirim() {
        String keterangan = view.getKeterangan();
        String kontak = view.getKontak();
        try {
            Validator.validasiKeterangan(keterangan);
            Validator.validasiKontak(kontak);

            Laporan laporan = buatLaporan(keterangan, kontak);
            laporanRepository.simpan(laporan);
            String catatanFoto = simpanFotoLaporan(laporan);

            Tema.info("Laporan Terkirim", "Laporan Anda sudah diterima.\n\n"
                    + "KODE LAPORAN: " + laporan.getKode() + "\n"
                    + "Status awal: " + laporan.getStatus() + "\n\n"
                    + "Simpan kode ini atau lihat di tab Laporan Saya." + catatanFoto);
            view.tutup();
            setelahKirim.run();
        } catch (IllegalArgumentException ex) {
            Tema.peringatan(ex.getMessage());
        } catch (UncheckedIOException ex) {
            Tema.galatFile(ex);
        }
    }

    private Laporan buatLaporan(String keterangan, String kontak) {
        String nama = view.getNama().isEmpty() ? pelapor.getNama() : view.getNama();
        String kontakFinal = kontak.isEmpty() ? KONTAK_KOSONG : kontak;
        return new Laporan(rth, pelapor.getId(), view.getKategoriMasalah(), keterangan, nama, kontakFinal);
    }

    // Mengembalikan catatan tambahan untuk pesan sukses ("" jika foto aman atau tidak ada)
    private String simpanFotoLaporan(Laporan laporan) {
        if (fotoDipilih == null) {
            return "";
        }
        try {
            String lokasi = penyimpanFoto.simpan(fotoDipilih.toPath(), laporan.getKode());
            laporan.setFoto(lokasi);
            laporanRepository.perbarui(laporan);
            return "";
        } catch (IOException | IllegalArgumentException | UncheckedIOException ex) {
            return PESAN_FOTO_GAGAL;
        }
    }
}