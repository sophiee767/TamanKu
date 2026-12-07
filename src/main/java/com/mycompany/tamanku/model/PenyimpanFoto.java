package com.mycompany.tamanku.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

/** Menyimpan foto laporan ke sebuah folder, dengan nama file sesuai kode laporan. */
public class PenyimpanFoto {

    private static final List<String> EKSTENSI_DIIZINKAN = List.of(".jpg", ".jpeg", ".png", ".gif");

    private final Path folder;

    /**
     * Membuat penyimpan foto.
     *
     * @param folder folder tujuan penyimpanan foto
     */
    public PenyimpanFoto(Path folder) {
        this.folder = folder;
    }

    /**
     * Menyalin foto ke folder penyimpanan.
     *
     * @param sumber file foto yang dipilih pengguna
     * @param kode kode laporan, dipakai sebagai nama file baru
     * @return lokasi file hasil salinan
     * @throws IllegalArgumentException jika jenis file bukan jpg, jpeg, png, atau gif
     * @throws IOException jika foto gagal disalin
     */
    public String simpan(Path sumber, String kode) throws IOException {
        String ekstensi = ekstensiDari(sumber.getFileName().toString());
        if (!EKSTENSI_DIIZINKAN.contains(ekstensi)) {
            throw new IllegalArgumentException("Foto harus berupa file jpg, jpeg, png, atau gif.");
        }
        Files.createDirectories(folder);
        Path tujuan = folder.resolve(kode + ekstensi);
        Files.copy(sumber, tujuan, StandardCopyOption.REPLACE_EXISTING);
        return tujuan.toString();
    }

    /**
     * Menghapus file foto. Tidak melakukan apa pun jika lokasi kosong atau file tidak ada.
     *
     * @param lokasi lokasi file foto
     */
    public void hapus(String lokasi) {
        if (lokasi == null || lokasi.isEmpty()) {
            return;
        }
        try {
            Files.deleteIfExists(Path.of(lokasi));
        } catch (IOException e) {
            System.err.println("Foto tidak dapat dihapus: " + lokasi);
        }
    }

    private static String ekstensiDari(String namaFile) {
        int titik = namaFile.lastIndexOf('.');
        return titik < 0 ? "" : namaFile.substring(titik).toLowerCase();
    }
}