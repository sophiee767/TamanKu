package com.mycompany.tamanku.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Pengujian data akun, login, dan pendaftaran pada {@link UserRepository}. */
public class UserRepositoryTest {

    @TempDir
    Path folder;

    private Path berkas;
    private UserRepository repo;

    @BeforeEach
    void siapkan() {
        berkas = folder.resolve("data_users.txt");
        repo = new UserRepository(berkas);
        repo.siapkan();
    }

    @Test
    void akunBawaanAdminDanWargaDibuat() {
        Optional<User> admin = repo.login("admin", "admin123");
        Optional<User> warga = repo.login("warga", "warga123");
        assertTrue(admin.isPresent());
        assertTrue(admin.get().isAdmin());
        assertTrue(warga.isPresent());
        assertFalse(warga.get().isAdmin());
    }

    @Test
    void siapkanDuaKaliTidakMenggandakanAkunBawaan() throws IOException {
        repo.siapkan();
        long jumlahBaris = Files.readAllLines(berkas).stream().filter(b -> !b.startsWith("#")).count();
        assertEquals(2, jumlahBaris);
    }

    @Test
    void passwordTidakDisimpanSebagaiTeksAsli() throws IOException {
        String isiBerkas = Files.readString(berkas);
        assertFalse(isiBerkas.contains("admin123"));
        assertFalse(isiBerkas.contains("warga123"));
    }

    @Test
    void passwordSalahDitolak() {
        assertFalse(repo.login("admin", "salah").isPresent());
    }

    @Test
    void usernameTidakAdaDitolak() {
        assertFalse(repo.login("tidakada", "admin123").isPresent());
    }

    @Test
    void usernameTidakPeduliHurufBesarKecil() {
        assertTrue(repo.login("ADMIN", "admin123").isPresent());
    }

    @Test
    void daftarWargaLaluBisaLogin() {
        repo.daftarWarga("sofia", "rahasia1", "Nur Elia Sofia", "081234567890");
        User user = repo.login("sofia", "rahasia1").orElseThrow();
        assertEquals("Nur Elia Sofia", user.getNama());
        assertEquals("081234567890", user.getKontak());
        assertEquals(User.ROLE_WARGA, user.getRole());
        assertFalse(user.isAdmin());
    }

    @Test
    void akunBaruMendapatIdBerikutnya() {
        repo.daftarWarga("sofia", "rahasia1", "Sofia", "");
        assertEquals(3, repo.login("sofia", "rahasia1").orElseThrow().getId());
    }

    @Test
    void usernameSudahDipakaiMelemparException() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> repo.daftarWarga("warga", "rahasia1", "Orang Lain", ""));
        assertTrue(e.getMessage().contains("sudah dipakai"));
    }

    @Test
    void usernameKembarBedaHurufBesarKecilJugaDitolak() {
        assertThrows(IllegalArgumentException.class,
                () -> repo.daftarWarga("WARGA", "rahasia1", "Orang Lain", ""));
    }

    @Test
    void akunTetapAdaSetelahDibacaUlangDariBerkas() {
        repo.daftarWarga("sofia", "rahasia1", "Sofia", "");
        UserRepository bacaUlang = new UserRepository(berkas);
        assertTrue(bacaUlang.login("sofia", "rahasia1").isPresent());
    }
}
