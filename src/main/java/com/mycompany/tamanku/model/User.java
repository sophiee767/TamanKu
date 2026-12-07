package com.mycompany.tamanku.model;

/**
 * Data akun yang sedang login (encapsulation: atribut private + getter).
 * Peran ditentukan oleh data akun, bukan oleh pilihan di layar login.
 */
public class User {

    /** Peran admin. */
    public static final String ROLE_ADMIN = "admin";
    /** Peran warga. */
    public static final String ROLE_WARGA = "warga";

    private final int id;
    private final String username;
    private final String nama;
    private final String kontak;
    private final String role;

    /**
     * Membuat data akun.
     *
     * @param id nomor unik akun
     * @param username nama pengguna untuk login
     * @param nama nama lengkap
     * @param kontak nomor HP (boleh kosong atau null)
     * @param role peran akun, {@link #ROLE_ADMIN} atau {@link #ROLE_WARGA}
     */
    public User(int id, String username, String nama, String kontak, String role) {
        this.id = id;
        this.username = username;
        this.nama = nama;
        this.kontak = kontak == null ? "" : kontak;
        this.role = role;
    }

    /**
     * Mengambil id.
     *
     * @return id
     */
    public int getId() { return id; }
    /**
     * Mengambil username.
     *
     * @return username
     */
    public String getUsername() { return username; }
    /**
     * Mengambil nama.
     *
     * @return nama
     */
    public String getNama() { return nama; }
    /**
     * Mengambil kontak.
     *
     * @return kontak
     */
    public String getKontak() { return kontak; }
    /**
     * Mengambil role.
     *
     * @return role
     */
    public String getRole() { return role; }

    /**
     * Apakah akun ini admin?
     *
     * @return true jika perannya admin
     */
    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }
}