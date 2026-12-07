package com.mycompany.tamanku.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Pengujian class data: {@link RTH}, subclass-nya, dan {@link User}. */
public class ModelTest {

    @Test
    void subclassMewarisiRthDanMengisiKategoriOtomatis() {
        RTH taman = new TamanKota(1, "Lungsir", "Taman Kota", "Teluk Betung Utara",
                "Jl. A", "24 Jam", "Kuliner", "Baik", "Ramai");
        RTH hutan = new HutanKota(2, "Hutan Kera", "Hutan Kota", "Teluk Betung Utara",
                "Jl. B", "07.00", "Jalur", "Baik", "Alami");
        assertEquals(KategoriRTH.TAMAN_KOTA, taman.getKategori());
        assertEquals(KategoriRTH.HUTAN_KOTA, hutan.getKategori());
        assertTrue(taman instanceof RTH);
    }

    @Test
    void ringkasMemuatNamaKategoriDanKecamatan() {
        RTH taman = new TamanKota(1, "Lungsir", "Taman Kota", "Kedaton", "Jl. A", "24 Jam", "-", "Baik", "-");
        String ringkas = taman.getRingkas();
        assertTrue(ringkas.contains("Lungsir"));
        assertTrue(ringkas.contains("Taman Kota"));
        assertTrue(ringkas.contains("Kec. Kedaton"));
    }

    @Test
    void infoMemuatSemuaBagianDetail() {
        RTH rth = new RTH(1, "Nama", "Jalur Hijau", "Jenis X", "Kec", "Alamat Y", "Jam Z", "Fas W", "Kond V", "Cat U");
        String info = rth.getInfo();
        for (String bagian : new String[]{"Jenis X", "Kec", "Alamat Y", "Jam Z", "Fas W", "Kond V", "Cat U"}) {
            assertTrue(info.contains(bagian), "Info harus memuat " + bagian);
        }
    }

    @Test
    void setKondisiMengubahKondisi() {
        RTH rth = new RTH(1, "Nama", "Jalur Hijau", "J", "K", "A", "J", "F", "Baik", "C");
        rth.setKondisi("Rusak");
        assertEquals("Rusak", rth.getKondisi());
    }

    @Test
    void userAdminDanWarga() {
        User admin = new User(1, "admin", "Administrator", "", User.ROLE_ADMIN);
        User warga = new User(2, "warga", "Warga", "0812345678", User.ROLE_WARGA);
        assertTrue(admin.isAdmin());
        assertFalse(warga.isAdmin());
    }

    @Test
    void kontakNullMenjadiKosong() {
        User user = new User(1, "x", "X", null, User.ROLE_WARGA);
        assertEquals("", user.getKontak());
    }

    @Test
    void daftarKonstantaLengkap() {
        assertEquals(5, KategoriRTH.SEMUA.size());
        assertEquals(3, StatusLaporan.SEMUA.size());
        assertEquals(5, KategoriMasalah.SEMUA.size());
    }
}