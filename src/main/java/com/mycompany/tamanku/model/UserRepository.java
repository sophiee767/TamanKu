package com.mycompany.tamanku.model;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Penyimpanan data akun (admin dan warga) di berkas teks. Format satu baris:
 * id|username|password|nama|kontak|role
 * Kolom password berisi hash (lihat {@link PasswordHasher}), bukan password asli.
 */
public class UserRepository {

    private static final String JUDUL = "# id|username|password|nama|kontak|role";
    private static final int JUMLAH_KOLOM = 6;

    private static final int KOLOM_ID = 0;
    private static final int KOLOM_USERNAME = 1;
    private static final int KOLOM_PASSWORD = 2;
    private static final int KOLOM_NAMA = 3;
    private static final int KOLOM_KONTAK = 4;
    private static final int KOLOM_ROLE = 5;

    private final Path berkas;

    /**
     * Membuat repository.
     *
     * @param berkas lokasi berkas data akun
     */
    public UserRepository(Path berkas) {
        this.berkas = berkas;
    }

    /** Membuat berkas akun dan mengisi akun bawaan (admin dan warga demo) jika belum ada akun. */
    public synchronized void siapkan() {
        BerkasTeks.pastikanAda(berkas, JUDUL);
        if (bacaBaris().isEmpty()) {
            tambahAkun("admin", "admin123", "Administrator", "", User.ROLE_ADMIN);
            tambahAkun("warga", "warga123", "Warga Demo", "", User.ROLE_WARGA);
        }
    }

    /**
     * Memeriksa username dan password.
     *
     * @param username username yang diketik (tidak peduli huruf besar/kecil)
     * @param password password yang diketik
     * @return akun yang cocok, atau kosong jika username/password salah
     */
    public synchronized Optional<User> login(String username, String password) {
        for (String[] baris : bacaBaris()) {
            if (baris[KOLOM_USERNAME].equalsIgnoreCase(username)
                    && PasswordHasher.cocok(password, baris[KOLOM_PASSWORD])) {
                return Optional.of(dariBaris(baris));
            }
        }
        return Optional.empty();
    }

    /**
     * Mendaftarkan akun warga baru. Peran selalu "warga"; akun admin tidak bisa dibuat dari sini.
     *
     * @param username username baru
     * @param password password baru
     * @param nama nama lengkap
     * @param kontak nomor HP (boleh kosong)
     * @throws IllegalArgumentException jika username sudah dipakai
     */
    public synchronized void daftarWarga(String username, String password, String nama, String kontak) {
        tambahAkun(username, password, nama, kontak, User.ROLE_WARGA);
    }

    private void tambahAkun(String username, String password, String nama, String kontak, String role) {
        List<String[]> semua = bacaBaris();
        int idBaru = 1;
        for (String[] baris : semua) {
            if (baris[KOLOM_USERNAME].equalsIgnoreCase(username)) {
                throw new IllegalArgumentException(
                        "Username \"" + username + "\" sudah dipakai. Coba username lain.");
            }
            idBaru = Math.max(idBaru, Integer.parseInt(baris[KOLOM_ID].trim()) + 1);
        }
        semua.add(new String[]{String.valueOf(idBaru), username, PasswordHasher.hash(password),
            nama, kontak, role});
        BerkasTeks.tulis(berkas, JUDUL, semua);
    }

    // Baris dengan id bukan angka dilewati
    private List<String[]> bacaBaris() {
        List<String[]> hasil = new ArrayList<>();
        for (String[] baris : BerkasTeks.baca(berkas, JUMLAH_KOLOM)) {
            try {
                Integer.parseInt(baris[KOLOM_ID].trim());
                hasil.add(baris);
            } catch (NumberFormatException e) {
                System.err.println("Baris akun dilewati (id bukan angka): " + baris[KOLOM_ID]);
            }
        }
        return hasil;
    }

    private static User dariBaris(String[] f) {
        return new User(Integer.parseInt(f[KOLOM_ID].trim()), f[KOLOM_USERNAME], f[KOLOM_NAMA],
                f[KOLOM_KONTAK], f[KOLOM_ROLE]);
    }
}