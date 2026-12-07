package com.mycompany.tamanku.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Pengujian penyimpanan dan pengelolaan laporan pada {@link LaporanRepository}. */
public class LaporanRepositoryTest {

    private static final int ID_WARGA_A = 2;
    private static final int ID_WARGA_B = 3;

    @TempDir
    Path folder;

    private RthRepository rthRepo;
    private LaporanRepository repo;
    private Path berkasLaporan;
    private RTH taman;

    @BeforeEach
    void siapkan() {
        rthRepo = new RthRepository(folder.resolve("data_rth.txt"));
        rthRepo.siapkan();
        taman = rthRepo.tambah(new RTH(0, "Taman A", KategoriRTH.TAMAN_KOTA, "Taman Kota",
                "Kedaton", "Jl. A", "06.00", "Bangku", "Baik", "-"));
        berkasLaporan = folder.resolve("data_laporan.txt");
        repo = new LaporanRepository(berkasLaporan, rthRepo);
        repo.siapkan();
    }

    private Laporan laporanBaru(int userId, String keterangan) {
        return new Laporan(taman, userId, KategoriMasalah.FASILITAS_RUSAK, keterangan, "Sofia", "081234567890");
    }

    @Test
    void laporanBaruBerstatusDiterimaDanBerTanggal() {
        Laporan l = laporanBaru(ID_WARGA_A, "Bangku rusak");
        assertEquals(StatusLaporan.DITERIMA, l.getStatus());
        assertFalse(l.getTanggal().isEmpty());
        assertEquals("", l.getFoto());
    }

    @Test
    void simpanMemberiKodeBerurutan() {
        Laporan pertama = repo.simpan(laporanBaru(ID_WARGA_A, "Satu"));
        Laporan kedua = repo.simpan(laporanBaru(ID_WARGA_A, "Dua"));
        assertEquals("LP001", pertama.getKode());
        assertEquals("LP002", kedua.getKode());
        assertEquals(2, kedua.getId());
    }

    @Test
    void kodeBerikutnyaMelanjutkanDariIdTerbesar() {
        repo.simpan(laporanBaru(ID_WARGA_A, "Satu"));
        repo.simpan(laporanBaru(ID_WARGA_A, "Dua"));
        repo.hapus("LP001");
        Laporan ketiga = repo.simpan(laporanBaru(ID_WARGA_A, "Tiga"));
        assertEquals("LP003", ketiga.getKode());
    }

    @Test
    void laporanTersimpanLengkapDiBerkas() {
        repo.simpan(laporanBaru(ID_WARGA_A, "Bangku rusak"));
        Laporan terbaca = new LaporanRepository(berkasLaporan, rthRepo).cari("LP001").orElseThrow();
        assertEquals("Bangku rusak", terbaca.getKeterangan());
        assertEquals("Taman A", terbaca.getRth().getNama());
        assertEquals(KategoriMasalah.FASILITAS_RUSAK, terbaca.getKategori());
        assertEquals(ID_WARGA_A, terbaca.getUserId());
        assertEquals("", terbaca.getFoto());
    }

    @Test
    void cariTidakPeduliHurufBesarKecil() {
        repo.simpan(laporanBaru(ID_WARGA_A, "Satu"));
        assertTrue(repo.cari("lp001").isPresent());
        assertFalse(repo.cari("LP999").isPresent());
    }

    @Test
    void ambilSemuaUrutTerbaruDiAtas() {
        repo.simpan(laporanBaru(ID_WARGA_A, "Satu"));
        repo.simpan(laporanBaru(ID_WARGA_B, "Dua"));
        List<Laporan> semua = repo.ambilSemua();
        assertEquals("LP002", semua.get(0).getKode());
        assertEquals("LP001", semua.get(1).getKode());
    }

    @Test
    void ambilMilikHanyaLaporanSatuWarga() {
        repo.simpan(laporanBaru(ID_WARGA_A, "Satu"));
        repo.simpan(laporanBaru(ID_WARGA_B, "Dua"));
        repo.simpan(laporanBaru(ID_WARGA_A, "Tiga"));
        List<Laporan> milikA = repo.ambilMilik(ID_WARGA_A);
        assertEquals(2, milikA.size());
        assertEquals(1, repo.ambilMilik(ID_WARGA_B).size());
        assertTrue(repo.ambilMilik(99).isEmpty());
    }

    @Test
    void ubahStatusTersimpan() {
        repo.simpan(laporanBaru(ID_WARGA_A, "Satu"));
        repo.ubahStatus("LP001", StatusLaporan.DIPROSES);
        assertEquals(StatusLaporan.DIPROSES, repo.cari("LP001").orElseThrow().getStatus());
    }

    @Test
    void ubahStatusDenganNilaiTidakDikenalMelemparException() {
        repo.simpan(laporanBaru(ID_WARGA_A, "Satu"));
        assertThrows(IllegalArgumentException.class, () -> repo.ubahStatus("LP001", "Dibatalkan"));
    }

    @Test
    void ubahStatusKodeTidakAdaMelemparException() {
        assertThrows(IllegalArgumentException.class,
                () -> repo.ubahStatus("LP999", StatusLaporan.SELESAI));
    }

    @Test
    void hapusMenghilangkanLaporan() {
        repo.simpan(laporanBaru(ID_WARGA_A, "Satu"));
        repo.hapus("LP001");
        assertTrue(repo.ambilSemua().isEmpty());
    }

    @Test
    void hapusKodeTidakAdaMelemparException() {
        assertThrows(IllegalArgumentException.class, () -> repo.hapus("LP999"));
    }

    @Test
    void hitungStatusMenjumlahPerStatus() {
        repo.simpan(laporanBaru(ID_WARGA_A, "Satu"));
        repo.simpan(laporanBaru(ID_WARGA_A, "Dua"));
        repo.simpan(laporanBaru(ID_WARGA_A, "Tiga"));
        repo.ubahStatus("LP002", StatusLaporan.DIPROSES);
        repo.ubahStatus("LP003", StatusLaporan.SELESAI);
        assertEquals(1, repo.hitungStatus(StatusLaporan.DITERIMA));
        assertEquals(1, repo.hitungStatus(StatusLaporan.DIPROSES));
        assertEquals(1, repo.hitungStatus(StatusLaporan.SELESAI));
    }

    @Test
    void perbaruiMenyimpanFotoBaru() {
        Laporan l = repo.simpan(laporanBaru(ID_WARGA_A, "Satu"));
        l.setFoto("foto_laporan/LP001.jpg");
        repo.perbarui(l);
        assertEquals("foto_laporan/LP001.jpg", repo.cari("LP001").orElseThrow().getFoto());
    }

    @Test
    void perbaruiLaporanBelumTersimpanMelemparException() {
        Laporan belumTersimpan = laporanBaru(ID_WARGA_A, "Belum disimpan");
        assertThrows(IllegalArgumentException.class, () -> repo.perbarui(belumTersimpan));
    }

    @Test
    void adaUntukRthMemeriksaKeberadaanLaporan() {
        assertFalse(repo.adaUntukRth(taman.getId()));
        repo.simpan(laporanBaru(ID_WARGA_A, "Satu"));
        assertTrue(repo.adaUntukRth(taman.getId()));
        assertFalse(repo.adaUntukRth(99));
    }

    @Test
    void laporanDariRthYangDihapusTetapTerbaca() {
        repo.simpan(laporanBaru(ID_WARGA_A, "Satu"));
        rthRepo.hapus(taman.getId());
        Laporan l = repo.cari("LP001").orElseThrow();
        assertEquals("(RTH sudah dihapus)", l.getRth().getNama());
    }

    @Test
    void keteranganDenganBarisBaruTidakMerusakBerkas() {
        repo.simpan(laporanBaru(ID_WARGA_A, "Baris satu\nBaris dua | ada garis"));
        Laporan terbaca = repo.cari("LP001").orElseThrow();
        assertEquals("Baris satu Baris dua / ada garis", terbaca.getKeterangan());
    }

    @Test
    void ringkasanMemuatKodeDanStatus() {
        Laporan l = repo.simpan(laporanBaru(ID_WARGA_A, "Satu"));
        String ringkasan = l.getRingkasan();
        assertTrue(ringkasan.contains("LP001"));
        assertTrue(ringkasan.contains("Diterima"));
        assertTrue(ringkasan.contains("Tidak ada foto"));
    }
}