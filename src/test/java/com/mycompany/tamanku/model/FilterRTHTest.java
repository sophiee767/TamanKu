package com.mycompany.tamanku.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Pengujian pencarian dan filter pada {@link FilterRTH}. */
public class FilterRTHTest {

    private List<RTH> daftar;

    @BeforeEach
    void siapkanData() {
        daftar = List.of(
                new TamanKota(1, "Lungsir", "Taman Kota", "Teluk Betung Utara", "-", "-", "-", "Baik", "-"),
                new TamanKota(2, "Taman Dipangga", "Taman Kota", "Teluk Betung Selatan", "-", "-", "-", "Baik", "-"),
                new HutanKota(3, "Hutan Kera", "Hutan Kota", "Teluk Betung Utara", "-", "-", "-", "Baik", "-"),
                new RTH(4, "TPU Kamboja", KategoriRTH.TAMAN_PEMAKAMAN, "TPU", "Tanjung Senang", "-", "-", "-", "Baik", "-"));
    }

    @Test
    void tanpaFilterMengembalikanSemua() {
        assertEquals(4, FilterRTH.saring(daftar, "", FilterRTH.SEMUA_JENIS).size());
        assertEquals(4, FilterRTH.saring(daftar, null, null).size());
    }

    @Test
    void cariNamaTidakPeduliHurufBesarKecil() {
        List<RTH> hasil = FilterRTH.saring(daftar, "LUNG", FilterRTH.SEMUA_JENIS);
        assertEquals(1, hasil.size());
        assertEquals("Lungsir", hasil.get(0).getNama());
    }

    @Test
    void filterKategoriHanyaMengembalikanKategoriItu() {
        List<RTH> hasil = FilterRTH.saring(daftar, "", KategoriRTH.TAMAN_KOTA);
        assertEquals(2, hasil.size());
        for (RTH rth : hasil) {
            assertEquals(KategoriRTH.TAMAN_KOTA, rth.getKategori());
        }
    }

    @Test
    void namaDanKategoriDigabungkan() {
        List<RTH> hasil = FilterRTH.saring(daftar, "taman", KategoriRTH.TAMAN_KOTA);
        assertEquals(1, hasil.size());
        assertEquals("Taman Dipangga", hasil.get(0).getNama());
    }

    @Test
    void tidakAdaYangCocokMengembalikanDaftarKosong() {
        assertTrue(FilterRTH.saring(daftar, "tidak ada", FilterRTH.SEMUA_JENIS).isEmpty());
        assertTrue(FilterRTH.saring(daftar, "lungsir", KategoriRTH.HUTAN_KOTA).isEmpty());
    }

    @Test
    void daftarKosongTetapAman() {
        assertTrue(FilterRTH.saring(List.of(), "apa saja", KategoriRTH.TAMAN_KOTA).isEmpty());
    }
}