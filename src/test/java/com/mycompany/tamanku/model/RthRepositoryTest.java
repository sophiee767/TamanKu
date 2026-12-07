package com.mycompany.tamanku.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Pengujian penyimpanan data RTH pada {@link RthRepository} (berkas teks). */
public class RthRepositoryTest {

    @TempDir
    Path folder;

    private Path berkas;
    private RthRepository repo;

    @BeforeEach
    void siapkan() {
        berkas = folder.resolve("data_rth.txt");
        repo = new RthRepository(berkas);
        repo.siapkan();
    }

    private RTH contoh(String nama, String kategori) {
        return new RTH(0, nama, kategori, kategori, "Kedaton", "Jl. A", "06.00", "Bangku", "Baik", "-");
    }

    @Test
    void siapkanMembuatBerkasKosong() {
        assertTrue(Files.exists(berkas));
        assertTrue(repo.ambilSemua().isEmpty());
    }

    @Test
    void tambahMemberiIdBerurutan() {
        RTH pertama = repo.tambah(contoh("Taman A", KategoriRTH.TAMAN_KOTA));
        RTH kedua = repo.tambah(contoh("Taman B", KategoriRTH.TAMAN_KOTA));
        assertEquals(1, pertama.getId());
        assertEquals(2, kedua.getId());
        assertEquals(2, repo.ambilSemua().size());
    }

    @Test
    void kategoriMenentukanJenisObject() {
        assertInstanceOf(TamanKota.class, repo.tambah(contoh("A", KategoriRTH.TAMAN_KOTA)));
        assertInstanceOf(HutanKota.class, repo.tambah(contoh("B", KategoriRTH.HUTAN_KOTA)));
        RTH biasa = repo.tambah(contoh("C", KategoriRTH.JALUR_HIJAU));
        assertEquals(RTH.class, biasa.getClass());
    }

    @Test
    void dataTetapAdaSetelahDibacaUlangDariBerkas() {
        repo.tambah(contoh("Taman A", KategoriRTH.TAMAN_KOTA));
        RthRepository bacaUlang = new RthRepository(berkas);
        List<RTH> hasil = bacaUlang.ambilSemua();
        assertEquals(1, hasil.size());
        assertEquals("Taman A", hasil.get(0).getNama());
        assertEquals("Kedaton", hasil.get(0).getKecamatan());
    }

    @Test
    void idBaruTidakMemakaiUlangIdTerbesar() {
        repo.tambah(contoh("A", KategoriRTH.TAMAN_KOTA));
        RTH kedua = repo.tambah(contoh("B", KategoriRTH.TAMAN_KOTA));
        repo.hapus(1);
        RTH ketiga = repo.tambah(contoh("C", KategoriRTH.TAMAN_KOTA));
        assertEquals(2, kedua.getId());
        assertEquals(3, ketiga.getId());
    }

    @Test
    void cariBerdasarkanId() {
        RTH tersimpan = repo.tambah(contoh("Taman A", KategoriRTH.TAMAN_KOTA));
        assertTrue(repo.cari(tersimpan.getId()).isPresent());
        assertFalse(repo.cari(99).isPresent());
    }

    @Test
    void ubahKondisiTersimpanDiBerkas() {
        RTH tersimpan = repo.tambah(contoh("Taman A", KategoriRTH.TAMAN_KOTA));
        repo.ubahKondisi(tersimpan.getId(), "Rusak ringan");
        assertEquals("Rusak ringan", new RthRepository(berkas).cari(tersimpan.getId()).get().getKondisi());
    }

    @Test
    void ubahKondisiIdTidakAdaMelemparException() {
        assertThrows(IllegalArgumentException.class, () -> repo.ubahKondisi(99, "Baik"));
    }

    @Test
    void hapusMenghilangkanRth() {
        RTH tersimpan = repo.tambah(contoh("Taman A", KategoriRTH.TAMAN_KOTA));
        repo.hapus(tersimpan.getId());
        assertTrue(repo.ambilSemua().isEmpty());
    }

    @Test
    void hapusIdTidakAdaMelemparException() {
        assertThrows(IllegalArgumentException.class, () -> repo.hapus(99));
    }

    @Test
    void tandaPemisahDiIsiDataDibersihkan() {
        RTH tersimpan = repo.tambah(contoh("Taman | Baru", KategoriRTH.TAMAN_KOTA));
        assertEquals("Taman / Baru", tersimpan.getNama());
        assertEquals(1, new RthRepository(berkas).ambilSemua().size());
    }

    @Test
    void barisRusakDilewatiTanpaMenggagalkanPembacaan() throws IOException {
        Files.write(berkas, List.of(
                "# judul",
                "1|Taman A|Taman Kota|Taman Kota|Kedaton|Jl. A|06.00|Bangku|Baik|-",
                "ini bukan data yang benar",
                "abc|Taman B|Taman Kota|Taman Kota|Kedaton|Jl. B|06.00|Bangku|Baik|-",
                "",
                "2|Taman C|Hutan Kota|Hutan Kota|Kemiling|Jl. C|06.00|Pohon|Baik|-"));
        List<RTH> hasil = repo.ambilSemua();
        assertEquals(2, hasil.size());
        assertEquals("Taman C", hasil.get(1).getNama());
    }

    @Test
    void daftarDiurutkanMenurutId() throws IOException {
        Files.write(berkas, List.of(
                "3|C|Taman Kota|Taman Kota|K|A|J|F|Baik|-",
                "1|A|Taman Kota|Taman Kota|K|A|J|F|Baik|-",
                "2|B|Taman Kota|Taman Kota|K|A|J|F|Baik|-"));
        List<RTH> hasil = repo.ambilSemua();
        assertEquals("A", hasil.get(0).getNama());
        assertEquals("C", hasil.get(2).getNama());
    }

    @Test
    void berkasBelumAdaDibacaSebagaiKosong() {
        RthRepository tanpaBerkas = new RthRepository(folder.resolve("tidak_ada.txt"));
        assertTrue(tanpaBerkas.ambilSemua().isEmpty());
    }
}