package com.mycompany.tamanku.model;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Penyimpanan data RTH di berkas teks. Format satu baris:
 * id|nama|kategori|jenis|kecamatan|alamat|jam_buka|fasilitas|kondisi|catatan
 */
public class RthRepository {

    private static final String JUDUL =
            "# id|nama|kategori|jenis|kecamatan|alamat|jam_buka|fasilitas|kondisi|catatan";
    private static final int JUMLAH_KOLOM = 10;

    private static final int KOLOM_ID = 0;
    private static final int KOLOM_NAMA = 1;
    private static final int KOLOM_KATEGORI = 2;
    private static final int KOLOM_JENIS = 3;
    private static final int KOLOM_KECAMATAN = 4;
    private static final int KOLOM_ALAMAT = 5;
    private static final int KOLOM_JAM_BUKA = 6;
    private static final int KOLOM_FASILITAS = 7;
    private static final int KOLOM_KONDISI = 8;
    private static final int KOLOM_CATATAN = 9;

    private final Path berkas;

    /**
     * Membuat repository.
     *
     * @param berkas lokasi berkas data RTH
     */
    public RthRepository(Path berkas) {
        this.berkas = berkas;
    }

    /** Membuat berkas data (hanya baris judul) jika belum ada. */
    public void siapkan() {
        BerkasTeks.pastikanAda(berkas, JUDUL);
    }

    /**
     * Mengambil semua RTH.
     *
     * @return daftar RTH, urut menurut id
     */
    public synchronized List<RTH> ambilSemua() {
        List<RTH> hasil = new ArrayList<>();
        for (String[] baris : bacaBaris()) {
            hasil.add(dariBaris(baris));
        }
        hasil.sort(Comparator.comparingInt(RTH::getId));
        return hasil;
    }

    /**
     * Mencari satu RTH berdasarkan id.
     *
     * @param id nomor RTH
     * @return RTH yang ditemukan, atau kosong jika tidak ada
     */
    public synchronized Optional<RTH> cari(int id) {
        for (String[] baris : bacaBaris()) {
            if (idDari(baris) == id) {
                return Optional.of(dariBaris(baris));
            }
        }
        return Optional.empty();
    }

    /**
     * Menambah RTH baru. Id dari parameter diabaikan; id baru dibuat otomatis
     * (id terbesar yang ada + 1).
     *
     * @param baru data RTH yang akan disimpan
     * @return RTH yang tersimpan, lengkap dengan id barunya
     */
    public synchronized RTH tambah(RTH baru) {
        List<String[]> semua = bacaBaris();
        int idBaru = 1;
        for (String[] baris : semua) {
            idBaru = Math.max(idBaru, idDari(baris) + 1);
        }
        String[] barisBaru = BerkasTeks.bersihkanBaris(keBaris(baru, idBaru));
        semua.add(barisBaru);
        BerkasTeks.tulis(berkas, JUDUL, semua);
        return dariBaris(barisBaru);
    }

    /**
     * Mengubah kondisi sebuah RTH.
     *
     * @param id nomor RTH
     * @param kondisi kondisi baru
     * @throws IllegalArgumentException jika id tidak ditemukan
     */
    public synchronized void ubahKondisi(int id, String kondisi) {
        List<String[]> semua = bacaBaris();
        for (String[] baris : semua) {
            if (idDari(baris) == id) {
                baris[KOLOM_KONDISI] = kondisi;
                BerkasTeks.tulis(berkas, JUDUL, semua);
                return;
            }
        }
        throw new IllegalArgumentException("RTH dengan id " + id + " tidak ditemukan.");
    }

    /**
     * Menghapus sebuah RTH.
     *
     * @param id nomor RTH
     * @throws IllegalArgumentException jika id tidak ditemukan
     */
    public synchronized void hapus(int id) {
        List<String[]> semua = bacaBaris();
        boolean ada = semua.removeIf(baris -> idDari(baris) == id);
        if (!ada) {
            throw new IllegalArgumentException("RTH dengan id " + id + " tidak ditemukan.");
        }
        BerkasTeks.tulis(berkas, JUDUL, semua);
    }

    // Baris yang id-nya bukan angka dilewati
    private List<String[]> bacaBaris() {
        List<String[]> hasil = new ArrayList<>();
        for (String[] baris : BerkasTeks.baca(berkas, JUMLAH_KOLOM)) {
            if (idValid(baris[KOLOM_ID])) {
                hasil.add(baris);
            } else {
                System.err.println("Baris RTH dilewati (id bukan angka): " + baris[KOLOM_ID]);
            }
        }
        return hasil;
    }

    private static boolean idValid(String teks) {
        try {
            Integer.parseInt(teks.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static int idDari(String[] baris) {
        return Integer.parseInt(baris[KOLOM_ID].trim());
    }

    private static String[] keBaris(RTH rth, int id) {
        return new String[]{String.valueOf(id), rth.getNama(), rth.getKategori(), rth.getJenis(),
            rth.getKecamatan(), rth.getAlamat(), rth.getJamBuka(), rth.getFasilitas(),
            rth.getKondisi(), rth.getCatatan()};
    }

    // Membuat object sesuai kategori (inheritance): TamanKota, HutanKota, atau RTH biasa
    private static RTH dariBaris(String[] f) {
        int id = idDari(f);
        String kategori = f[KOLOM_KATEGORI];
        if (KategoriRTH.TAMAN_KOTA.equals(kategori)) {
            return new TamanKota(id, f[KOLOM_NAMA], f[KOLOM_JENIS], f[KOLOM_KECAMATAN], f[KOLOM_ALAMAT],
                    f[KOLOM_JAM_BUKA], f[KOLOM_FASILITAS], f[KOLOM_KONDISI], f[KOLOM_CATATAN]);
        }
        if (KategoriRTH.HUTAN_KOTA.equals(kategori)) {
            return new HutanKota(id, f[KOLOM_NAMA], f[KOLOM_JENIS], f[KOLOM_KECAMATAN], f[KOLOM_ALAMAT],
                    f[KOLOM_JAM_BUKA], f[KOLOM_FASILITAS], f[KOLOM_KONDISI], f[KOLOM_CATATAN]);
        }
        return new RTH(id, f[KOLOM_NAMA], kategori, f[KOLOM_JENIS], f[KOLOM_KECAMATAN], f[KOLOM_ALAMAT],
                f[KOLOM_JAM_BUKA], f[KOLOM_FASILITAS], f[KOLOM_KONDISI], f[KOLOM_CATATAN]);
    }
}