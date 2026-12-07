package com.mycompany.tamanku.controller;

import com.mycompany.tamanku.model.FilterRTH;
import com.mycompany.tamanku.model.Laporan;
import com.mycompany.tamanku.model.LaporanRepository;
import com.mycompany.tamanku.model.PenyimpanFoto;
import com.mycompany.tamanku.model.RTH;
import com.mycompany.tamanku.model.RthRepository;
import com.mycompany.tamanku.model.User;
import com.mycompany.tamanku.view.FormLaporanView;
import com.mycompany.tamanku.view.Tema;
import com.mycompany.tamanku.view.WargaView;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

/**
 * CONTROLLER sisi warga: mengatur pencarian RTH, pop up detail, pembukaan formulir laporan,
 * dan daftar Laporan Saya. Data diambil dari Model, hasilnya dikirim ke {@link WargaView}.
 */
public class WargaController {

    private final WargaView view;
    private final User user;
    private final RthRepository rthRepository;
    private final LaporanRepository laporanRepository;
    private final PenyimpanFoto penyimpanFoto;

    private List<RTH> semuaRth = new ArrayList<>();
    private List<RTH> sedangTampil = new ArrayList<>();

    /**
     * Membuat controller, memasang event, dan memuat data awal.
     *
     * @param view tampilan warga
     * @param user akun warga yang sedang login
     * @param rthRepository penyimpanan data RTH
     * @param laporanRepository penyimpanan laporan
     * @param penyimpanFoto penyimpan file foto
     */
    public WargaController(WargaView view, User user, RthRepository rthRepository,
                           LaporanRepository laporanRepository, PenyimpanFoto penyimpanFoto) {
        this.view = view;
        this.user = user;
        this.rthRepository = rthRepository;
        this.laporanRepository = laporanRepository;
        this.penyimpanFoto = penyimpanFoto;
        pasangEvent();
        muatRth();
        muatLaporanSaya();
    }

    private void pasangEvent() {
        view.getBtnCari().setOnAction(e -> perbaruiDaftar());
        view.getBtnDetail().setOnAction(e -> lihatDetail());
        view.getBtnMuat().setOnAction(e -> muatLaporanSaya());
        view.getTabelSaya().getSelectionModel().selectedItemProperty()
                .addListener((obs, lama, terpilih) -> view.tampilkanDetailLaporan(terpilih));
        view.getTabLaporanSaya().setOnSelectionChanged(e -> {
            if (view.getTabLaporanSaya().isSelected()) {
                muatLaporanSaya();
            }
        });
    }

    private void muatRth() {
        try {
            semuaRth = rthRepository.ambilSemua();
        } catch (UncheckedIOException ex) {
            Tema.galatFile(ex);
        }
        perbaruiDaftar();
    }

    private void perbaruiDaftar() {
        sedangTampil = FilterRTH.saring(semuaRth, view.getKataCari(), view.getKategoriDipilih());
        List<String> baris = new ArrayList<>();
        for (RTH rth : sedangTampil) {
            baris.add(rth.getRingkas());
        }
        view.tampilkanDaftar(baris,
                "Menampilkan " + sedangTampil.size() + " dari " + semuaRth.size() + " RTH");
    }

    private void lihatDetail() {
        int indeks = view.getIndeksTerpilih();
        if (indeks < 0 || indeks >= sedangTampil.size()) {
            Tema.peringatan("Pilih salah satu RTH dari daftar terlebih dahulu.");
            return;
        }
        RTH rth = sedangTampil.get(indeks);
        if (view.tampilkanDetailRth(rth)) {
            bukaFormLaporan(rth);
        }
    }

    private void bukaFormLaporan(RTH rth) {
        FormLaporanView formView = new FormLaporanView(rth, user.getNama(), user.getKontak());
        new FormLaporanController(formView, rth, user, laporanRepository, penyimpanFoto,
                this::muatLaporanSaya).tampil();
    }

    private void muatLaporanSaya() {
        try {
            view.tampilkanLaporanSaya(laporanRepository.ambilMilik(user.getId()));
        } catch (UncheckedIOException ex) {
            Tema.galatFile(ex);
        }
    }
}