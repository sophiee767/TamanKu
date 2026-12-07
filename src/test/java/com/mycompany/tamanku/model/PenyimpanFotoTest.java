package com.mycompany.tamanku.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Pengujian penyimpanan foto laporan pada {@link PenyimpanFoto}. */
public class PenyimpanFotoTest {

    @TempDir
    Path folder;

    private PenyimpanFoto penyimpan;
    private Path fotoAsli;

    @BeforeEach
    void siapkan() throws IOException {
        penyimpan = new PenyimpanFoto(folder.resolve("foto_laporan"));
        fotoAsli = folder.resolve("kamera_001.JPG");
        Files.writeString(fotoAsli, "isi-foto-palsu");
    }

    @Test
    void fotoDisalinDenganNamaKode() throws IOException {
        String lokasi = penyimpan.simpan(fotoAsli, "LP001");
        assertTrue(lokasi.endsWith("LP001.jpg"));
        assertEquals("isi-foto-palsu", Files.readString(Path.of(lokasi)));
    }

    @Test
    void folderTujuanDibuatOtomatis() throws IOException {
        assertFalse(Files.exists(folder.resolve("foto_laporan")));
        penyimpan.simpan(fotoAsli, "LP001");
        assertTrue(Files.isDirectory(folder.resolve("foto_laporan")));
    }

    @Test
    void fileAsliTidakHilang() throws IOException {
        penyimpan.simpan(fotoAsli, "LP001");
        assertTrue(Files.exists(fotoAsli));
    }

    @Test
    void ekstensiNonGambarDitolak() throws IOException {
        Path dokumen = folder.resolve("catatan.txt");
        Files.writeString(dokumen, "bukan foto");
        assertThrows(IllegalArgumentException.class, () -> penyimpan.simpan(dokumen, "LP001"));
    }

    @Test
    void fileTanpaEkstensiDitolak() throws IOException {
        Path polos = folder.resolve("tanpa_ekstensi");
        Files.writeString(polos, "x");
        assertThrows(IllegalArgumentException.class, () -> penyimpan.simpan(polos, "LP001"));
    }

    @Test
    void fileSumberTidakAdaMelemparIOException() {
        Path hilang = folder.resolve("hilang.png");
        assertThrows(NoSuchFileException.class, () -> penyimpan.simpan(hilang, "LP001"));
    }

    @Test
    void hapusMenghilangkanFileFoto() throws IOException {
        String lokasi = penyimpan.simpan(fotoAsli, "LP001");
        penyimpan.hapus(lokasi);
        assertFalse(Files.exists(Path.of(lokasi)));
    }

    @Test
    void hapusDenganLokasiKosongAtauTidakAdaTidakError() {
        assertDoesNotThrow(() -> penyimpan.hapus(""));
        assertDoesNotThrow(() -> penyimpan.hapus(null));
        assertDoesNotThrow(() -> penyimpan.hapus(folder.resolve("tidak_ada.jpg").toString()));
    }
}