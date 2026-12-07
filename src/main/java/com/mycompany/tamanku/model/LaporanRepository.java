package com.mycompany.tamanku.model;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Penyimpanan data laporan di berkas teks. Format satu baris:
 * id|kode|rth_id|user_id|kategori|keterangan|nama_pelapor|kontak|foto|status|tanggal
 */
public class LaporanRepository {

    private static final String JUDUL =
            "# id|kode|rth_id|user_id|kategori|keterangan|nama_pelapor|kontak|foto|status|tanggal";
    private static final int JUMLAH_KOLOM = 11;
    private static final String NAMA_RTH_DIHAPUS = "(RTH sudah dihapus)";
    private static final String FORMAT_KODE = "LP%03d";

    private static final int KOLOM_ID = 0;
    private static final int KOLOM_KODE = 1;
    private static final int KOLOM_RTH_ID = 2;
    private static final int KOLOM_USER_ID = 3;
    private static final int KOLOM_KATEGORI = 4;
    private static final int KOLOM_KETERANGAN = 5;
    private static final int KOLOM_NAMA_PELAPOR = 6;
    private static final int KOLOM_KONTAK = 7;
    private static final int KOLOM_FOTO = 8;
    private static final int KOLOM_STATUS = 9;
    private static final int KOLOM_TANGGAL = 10;

    private final Path berkas;
    private final RthRepository rthRepository;

    /**
     * Membuat repository.
     *
     * @param berkas lokasi berkas data laporan
     * @param rthRepository sumber data RTH untuk melengkapi tiap laporan
     */
    public LaporanRepository(Path berkas, RthRepository rthRepository) {
        this.berkas = berkas;
        this.rthRepository = rthRepository;
    }

    /** Membuat berkas data (hanya baris judul) jika belum ada. */
    public void siapkan() {
        BerkasTeks.pastikanAda(berkas, JUDUL);
    }

    /**
     * Menyimpan laporan baru. Id (nomor terbesar yang ada + 1) dan kode laporan
     * (LP001, LP002, ...) dibuat otomatis lalu dituliskan ke object laporan.
     *
     * @param laporan laporan baru
     * @return laporan yang sama, kini lengkap dengan id dan kode
     */
    public synchronized Laporan simpan(Laporan laporan) {
        List<Laporan> semua = bacaSemua();
        int idBaru = 1;
        for (Laporan l : semua) {
            idBaru = Math.max(idBaru, l.getId() + 1);
        }
        laporan.tetapkanIdentitas(idBaru, String.format(FORMAT_KODE, idBaru));
        semua.add(laporan);
        tulisSemua(semua);
        return laporan;
    }

    /**
     * Menyimpan perubahan pada laporan yang sudah ada (dicari lewat id).
     *
     * @param laporan laporan yang sudah diubah
     * @throws IllegalArgumentException jika laporan belum pernah disimpan
     */
    public synchronized void perbarui(Laporan laporan) {
        List<Laporan> semua = bacaSemua();
        for (int i = 0; i < semua.size(); i++) {
            if (semua.get(i).getId() == laporan.getId()) {
                semua.set(i, laporan);
                tulisSemua(semua);
                return;
            }
        }
        throw new IllegalArgumentException("Laporan " + laporan.getKode() + " tidak ditemukan.");
    }

    /**
     * Mengubah status laporan.
     *
     * @param kode kode laporan
     * @param statusBaru salah satu dari {@link StatusLaporan#SEMUA}
     * @throws IllegalArgumentException jika status tidak dikenal atau kode tidak ditemukan
     */
    public synchronized void ubahStatus(String kode, String statusBaru) {
        if (!StatusLaporan.SEMUA.contains(statusBaru)) {
            throw new IllegalArgumentException("Status \"" + statusBaru + "\" tidak dikenal.");
        }
        Laporan laporan = cari(kode).orElseThrow(
                () -> new IllegalArgumentException("Laporan " + kode + " tidak ditemukan."));
        laporan.setStatus(statusBaru);
        perbarui(laporan);
    }

    /**
     * Menghapus laporan.
     *
     * @param kode kode laporan
     * @throws IllegalArgumentException jika kode tidak ditemukan
     */
    public synchronized void hapus(String kode) {
        List<Laporan> semua = bacaSemua();
        boolean ada = semua.removeIf(l -> l.getKode().equalsIgnoreCase(kode));
        if (!ada) {
            throw new IllegalArgumentException("Laporan " + kode + " tidak ditemukan.");
        }
        tulisSemua(semua);
    }

    /**
     * Mencari laporan berdasarkan kode.
     *
     * @param kode kode laporan (tidak peduli huruf besar/kecil)
     * @return laporan yang ditemukan, atau kosong jika tidak ada
     */
    public synchronized Optional<Laporan> cari(String kode) {
        for (Laporan l : bacaSemua()) {
            if (l.getKode().equalsIgnoreCase(kode)) {
                return Optional.of(l);
            }
        }
        return Optional.empty();
    }

    /**
     * Mengambil semua laporan (untuk admin).
     *
     * @return daftar laporan, yang terbaru di urutan pertama
     */
    public synchronized List<Laporan> ambilSemua() {
        List<Laporan> hasil = bacaSemua();
        hasil.sort((a, b) -> Integer.compare(b.getId(), a.getId()));
        return hasil;
    }

    /**
     * Mengambil laporan milik satu warga.
     *
     * @param userId id akun warga
     * @return daftar laporan milik warga itu, yang terbaru di urutan pertama
     */
    public synchronized List<Laporan> ambilMilik(int userId) {
        List<Laporan> hasil = new ArrayList<>();
        for (Laporan l : ambilSemua()) {
            if (l.getUserId() == userId) {
                hasil.add(l);
            }
        }
        return hasil;
    }

    /**
     * Menghitung jumlah laporan dengan status tertentu.
     *
     * @param status status yang dihitung
     * @return jumlah laporan
     */
    public synchronized int hitungStatus(String status) {
        int jumlah = 0;
        for (Laporan l : bacaSemua()) {
            if (l.getStatus().equals(status)) {
                jumlah++;
            }
        }
        return jumlah;
    }

    /**
     * Apakah sebuah RTH masih punya laporan?
     *
     * @param rthId nomor RTH
     * @return true jika ada laporan untuk RTH itu
     */
    public synchronized boolean adaUntukRth(int rthId) {
        for (Laporan l : bacaSemua()) {
            if (l.getRth().getId() == rthId) {
                return true;
            }
        }
        return false;
    }

    private List<Laporan> bacaSemua() {
        Map<Integer, RTH> petaRth = new HashMap<>();
        for (RTH rth : rthRepository.ambilSemua()) {
            petaRth.put(rth.getId(), rth);
        }
        List<Laporan> hasil = new ArrayList<>();
        for (String[] f : BerkasTeks.baca(berkas, JUMLAH_KOLOM)) {
            try {
                hasil.add(dariBaris(f, petaRth));
            } catch (NumberFormatException e) {
                System.err.println("Baris laporan dilewati (id bukan angka): " + f[KOLOM_ID]);
            }
        }
        return hasil;
    }

    private void tulisSemua(List<Laporan> semua) {
        List<String[]> baris = new ArrayList<>();
        for (Laporan l : semua) {
            baris.add(keBaris(l));
        }
        BerkasTeks.tulis(berkas, JUDUL, baris);
    }

    private static String[] keBaris(Laporan l) {
        return new String[]{String.valueOf(l.getId()), l.getKode(), String.valueOf(l.getRth().getId()),
            String.valueOf(l.getUserId()), l.getKategori(), l.getKeterangan(), l.getNamaPelapor(),
            l.getKontak(), l.getFoto(), l.getStatus(), l.getTanggal()};
    }

    private static Laporan dariBaris(String[] f, Map<Integer, RTH> petaRth) {
        int rthId = Integer.parseInt(f[KOLOM_RTH_ID].trim());
        RTH rth = petaRth.get(rthId);
        if (rth == null) {
            rth = new RTH(rthId, NAMA_RTH_DIHAPUS, "-", "-", "-", "-", "-", "-", "-", "-");
        }
        String foto = "-".equals(f[KOLOM_FOTO]) ? "" : f[KOLOM_FOTO];
        return new Laporan(Integer.parseInt(f[KOLOM_ID].trim()), f[KOLOM_KODE], rth,
                Integer.parseInt(f[KOLOM_USER_ID].trim()), f[KOLOM_KATEGORI], f[KOLOM_KETERANGAN],
                f[KOLOM_NAMA_PELAPOR], f[KOLOM_KONTAK], foto, f[KOLOM_STATUS], f[KOLOM_TANGGAL]);
    }
}