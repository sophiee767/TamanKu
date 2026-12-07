package com.mycompany.tamanku.controller;

import com.mycompany.tamanku.model.Laporan;
import com.mycompany.tamanku.model.LaporanRepository;
import com.mycompany.tamanku.model.PenyimpanFoto;
import com.mycompany.tamanku.model.RTH;
import com.mycompany.tamanku.model.RthRepository;
import com.mycompany.tamanku.model.StatusLaporan;
import com.mycompany.tamanku.model.Validator;
import com.mycompany.tamanku.view.AdminView;
import com.mycompany.tamanku.view.FormTambahRthView;
import com.mycompany.tamanku.view.Tema;
import java.io.UncheckedIOException;
import java.util.Optional;

/**
 * CONTROLLER sisi admin: mengelola laporan (ubah status, hapus) dan data RTH
 * (tambah, ubah kondisi, hapus). Data diambil dari Model, hasilnya dikirim ke {@link AdminView}.
 */
public class AdminController {

    private static final String ISIAN_KOSONG = "-";
    private static final String KONDISI_AWAL = "Baik";

    private final AdminView view;
    private final RthRepository rthRepository;
    private final LaporanRepository laporanRepository;
    private final PenyimpanFoto penyimpanFoto;

    /**
     * Membuat controller, memasang event, dan memuat data awal.
     *
     * @param view tampilan admin
     * @param rthRepository penyimpanan data RTH
     * @param laporanRepository penyimpanan laporan
     * @param penyimpanFoto penyimpan file foto (untuk menghapus foto saat laporan dihapus)
     */
    public AdminController(AdminView view, RthRepository rthRepository,
                           LaporanRepository laporanRepository, PenyimpanFoto penyimpanFoto) {
        this.view = view;
        this.rthRepository = rthRepository;
        this.laporanRepository = laporanRepository;
        this.penyimpanFoto = penyimpanFoto;
        pasangEvent();
        muatSemua();
    }

    private void pasangEvent() {
        view.getBtnSimpanStatus().setOnAction(e -> simpanStatus());
        view.getBtnHapusLaporan().setOnAction(e -> hapusLaporan());
        view.getBtnMuatLaporan().setOnAction(e -> muatLaporan());
        view.getTabelLaporan().getSelectionModel().selectedItemProperty()
                .addListener((obs, lama, terpilih) -> view.tampilkanDetailLaporan(terpilih));
        view.getBtnTambahRth().setOnAction(e -> bukaFormTambahRth());
        view.getBtnUbahKondisi().setOnAction(e -> ubahKondisi());
        view.getBtnHapusRth().setOnAction(e -> hapusRth());
    }

    private void muatSemua() {
        muatLaporan();
        muatRth();
    }

    private void muatLaporan() {
        try {
            view.tampilkanLaporan(laporanRepository.ambilSemua());
            muatStatistik();
        } catch (UncheckedIOException ex) {
            Tema.galatFile(ex);
        }
    }

    private void muatRth() {
        try {
            view.tampilkanRth(rthRepository.ambilSemua());
            muatStatistik();
        } catch (UncheckedIOException ex) {
            Tema.galatFile(ex);
        }
    }

    private void muatStatistik() {
        view.setStatistik(rthRepository.ambilSemua().size(),
                laporanRepository.hitungStatus(StatusLaporan.DITERIMA),
                laporanRepository.hitungStatus(StatusLaporan.DIPROSES),
                laporanRepository.hitungStatus(StatusLaporan.SELESAI));
    }

    // ===== Laporan =====
    private void simpanStatus() {
        Laporan laporan = view.getLaporanTerpilih();
        String statusBaru = view.getStatusDipilih();
        if (laporan == null) {
            Tema.peringatan("Pilih laporan dari tabel terlebih dahulu.");
            return;
        }
        if (statusBaru == null) {
            Tema.peringatan("Pilih status baru terlebih dahulu.");
            return;
        }
        try {
            laporanRepository.ubahStatus(laporan.getKode(), statusBaru);
            Tema.info("Status Diperbarui",
                    "Status laporan " + laporan.getKode() + " menjadi " + statusBaru + ".");
            muatLaporan();
        } catch (IllegalArgumentException ex) {
            Tema.peringatan(ex.getMessage());
        } catch (UncheckedIOException ex) {
            Tema.galatFile(ex);
        }
    }

    private void hapusLaporan() {
        Laporan laporan = view.getLaporanTerpilih();
        if (laporan == null) {
            Tema.peringatan("Pilih laporan dari tabel terlebih dahulu.");
            return;
        }
        if (!Tema.konfirmasi("Hapus laporan " + laporan.getKode() + "?")) {
            return;
        }
        try {
            laporanRepository.hapus(laporan.getKode());
            penyimpanFoto.hapus(laporan.getFoto());
            muatLaporan();
        } catch (IllegalArgumentException ex) {
            Tema.peringatan(ex.getMessage());
        } catch (UncheckedIOException ex) {
            Tema.galatFile(ex);
        }
    }

    // ===== Data RTH =====
    private void bukaFormTambahRth() {
        FormTambahRthView form = new FormTambahRthView();
        form.getBtnSimpan().setOnAction(e -> simpanRthBaru(form));
        form.getBtnBatal().setOnAction(e -> form.tutup());
        form.tampil();
    }

    private void simpanRthBaru(FormTambahRthView form) {
        try {
            Validator.validasiDataRth(form.getNama(), form.getKecamatan(), form.getAlamat());
            RTH baru = buatRthDariForm(form);
            rthRepository.tambah(baru);

            Tema.info("Berhasil", "RTH \"" + baru.getNama() + "\" berhasil ditambahkan.");
            form.tutup();
            muatRth();
        } catch (IllegalArgumentException ex) {
            Tema.peringatan(ex.getMessage());
        } catch (UncheckedIOException ex) {
            Tema.galatFile(ex);
        }
    }

    // Isian kosong diganti nilai bawaan; id 0 diganti repository saat disimpan
    private RTH buatRthDariForm(FormTambahRthView form) {
        String kategori = form.getKategori();
        String jenis = isianAtauBawaan(form.getJenis(), kategori);
        return new RTH(0, form.getNama(), kategori, jenis, form.getKecamatan(), form.getAlamat(),
                isianAtauBawaan(form.getJamBuka(), ISIAN_KOSONG),
                isianAtauBawaan(form.getFasilitas(), ISIAN_KOSONG),
                isianAtauBawaan(form.getKondisi(), KONDISI_AWAL),
                isianAtauBawaan(form.getCatatan(), ISIAN_KOSONG));
    }

    private static String isianAtauBawaan(String isian, String bawaan) {
        return isian.isEmpty() ? bawaan : isian;
    }

    private void ubahKondisi() {
        RTH rth = view.getRthTerpilih();
        if (rth == null) {
            Tema.peringatan("Pilih RTH dari tabel terlebih dahulu.");
            return;
        }
        Optional<String> kondisiBaru = view.mintaKondisiBaru(rth);
        if (kondisiBaru.isEmpty() || kondisiBaru.get().isBlank()) {
            return;
        }
        try {
            rth.setKondisi(kondisiBaru.get().trim());
            rthRepository.ubahKondisi(rth.getId(), rth.getKondisi());
            muatRth();
        } catch (IllegalArgumentException ex) {
            Tema.peringatan(ex.getMessage());
        } catch (UncheckedIOException ex) {
            Tema.galatFile(ex);
        }
    }

    private void hapusRth() {
        RTH rth = view.getRthTerpilih();
        if (rth == null) {
            Tema.peringatan("Pilih RTH dari tabel terlebih dahulu.");
            return;
        }
        if (laporanRepository.adaUntukRth(rth.getId())) {
            Tema.peringatan("RTH ini masih memiliki laporan, jadi tidak dapat dihapus.");
            return;
        }
        if (!Tema.konfirmasi("Hapus RTH \"" + rth.getNama() + "\"?")) {
            return;
        }
        try {
            rthRepository.hapus(rth.getId());
            muatRth();
        } catch (IllegalArgumentException ex) {
            Tema.peringatan(ex.getMessage());
        } catch (UncheckedIOException ex) {
            Tema.galatFile(ex);
        }
    }
}