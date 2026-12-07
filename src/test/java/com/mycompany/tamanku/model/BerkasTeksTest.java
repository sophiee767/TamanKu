package com.mycompany.tamanku.model;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Pengujian pembaca/penulis berkas teks pada {@link BerkasTeks}. */
public class BerkasTeksTest {

    private static final String JUDUL = "# a|b|c";

    @TempDir
    Path folder;

    @Test
    void tulisLaluBacaMenghasilkanDataSama() {
        Path berkas = folder.resolve("data.txt");
        List<String[]> data = new ArrayList<>();
        data.add(new String[]{"1", "satu", "A"});
        data.add(new String[]{"2", "dua", "B"});
        BerkasTeks.tulis(berkas, JUDUL, data);

        List<String[]> hasil = BerkasTeks.baca(berkas, 3);
        assertEquals(2, hasil.size());
        assertArrayEquals(new String[]{"2", "dua", "B"}, hasil.get(1));
    }

    @Test
    void berkasBelumAdaMenghasilkanDaftarKosong() {
        assertTrue(BerkasTeks.baca(folder.resolve("tidak_ada.txt"), 3).isEmpty());
    }

    @Test
    void pastikanAdaMembuatBerkasHanyaJikaBelumAda() throws IOException {
        Path berkas = folder.resolve("baru.txt");
        BerkasTeks.pastikanAda(berkas, JUDUL);
        assertTrue(Files.exists(berkas));

        Files.writeString(berkas, "isi yang sudah ada");
        BerkasTeks.pastikanAda(berkas, JUDUL);
        assertEquals("isi yang sudah ada", Files.readString(berkas));
    }

    @Test
    void kolomKosongDiBelakangTetapTerbaca() throws IOException {
        Path berkas = folder.resolve("kosong.txt");
        Files.writeString(berkas, "1|dua|\n");
        List<String[]> hasil = BerkasTeks.baca(berkas, 3);
        assertEquals(1, hasil.size());
        assertEquals("", hasil.get(0)[2]);
    }

    @Test
    void karakterBomDiAwalBerkasDiabaikan() throws IOException {
        Path berkas = folder.resolve("bom.txt");
        Files.writeString(berkas, "\uFEFF# judul\n1|dua|tiga\n");
        assertEquals(1, BerkasTeks.baca(berkas, 3).size());
    }

    @Test
    void bersihkanMenggantiPemisahDanBarisBaru() {
        assertEquals("a / b c d", BerkasTeks.bersihkan("a | b\nc\rd"));
        assertEquals("-", BerkasTeks.bersihkan(null));
        assertEquals("spasi", BerkasTeks.bersihkan("  spasi  "));
    }

    @Test
    void menulisKeFolderYangTidakAdaMelemparUncheckedIOException() {
        Path tujuan = folder.resolve("folder_tidak_ada").resolve("data.txt");
        assertThrows(UncheckedIOException.class,
                () -> BerkasTeks.tulis(tujuan, JUDUL, new ArrayList<>()));
    }
}