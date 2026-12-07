# TamanKu

Aplikasi desktop **JavaFX** untuk informasi dan pelaporan kondisi **Ruang Terbuka Hijau (RTH)** di Kota Bandar Lampung.
Proyek akhir mata kuliah Pemrograman Berorientasi Objek (PBO), Universitas Lampung.

## Deskripsi singkat

- **Warga** melihat daftar RTH (18 lokasi), mencari dan memfilter berdasarkan jenis, melihat detail, lalu
  melaporkan masalah (fasilitas rusak, sampah menumpuk, dan sebagainya) lengkap dengan foto.
  Setiap laporan mendapat kode (contoh: `LP001`) dan statusnya dapat dipantau di tab **Laporan Saya**.
- **Admin** melihat semua laporan, mengubah statusnya (Diterima, Diproses, Selesai), menghapus laporan,
  serta mengelola data RTH (tambah, ubah kondisi, hapus).

Data disimpan di **berkas teks** (tanpa database server), jadi aplikasi bisa langsung dijalankan.

## Akun demo

| Peran | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Warga | `warga` | `warga123` |

Warga baru dapat mendaftar sendiri di tab **Daftar Warga** pada layar login. Akun admin tidak dapat dibuat dari aplikasi.
Password disimpan dalam bentuk hash (PBKDF2), bukan teks asli.

## Struktur proyek (arsitektur MVC)

```
TamanKu
├── data_rth.txt                      data 18 RTH (ikut di repository)
├── pom.xml
├── README.md
└── src
    ├── main/java/com/mycompany/tamanku
    │   ├── MainFX.java               titik masuk program
    │   ├── TamanKuFX.java            class aplikasi JavaFX (kecil, hanya memanggil AppController)
    │   ├── model/                    MODEL: data, aturan, dan penyimpanan berkas teks
    │   │   ├── RTH, TamanKota, HutanKota      data RTH (inheritance)
    │   │   ├── Laporan, User                  data laporan dan akun
    │   │   ├── KategoriRTH, StatusLaporan, KategoriMasalah   konstanta
    │   │   ├── Validator                      aturan validasi input
    │   │   ├── PasswordHasher                 pengamanan password
    │   │   ├── FilterRTH                      logika pencarian dan filter
    │   │   ├── PenyimpanFoto                  menyimpan foto laporan
    │   │   ├── BerkasTeks                     pembaca/penulis berkas teks
    │   │   └── RthRepository, LaporanRepository, UserRepository   penyimpanan data
    │   ├── view/                     VIEW: tampilan JavaFX tanpa logika bisnis
    │   │   ├── LoginView, WargaView, AdminView, KerangkaView
    │   │   ├── FormLaporanView, FormTambahRthView
    │   │   └── Tema                           tema hijau, pop up, dan penampil foto
    │   └── controller/               CONTROLLER: penghubung View dan Model
    │       ├── AppController                  perpindahan layar dan penyiapan data
    │       ├── LoginController, WargaController, AdminController
    │       └── FormLaporanController
    └── test/java/com/mycompany/tamanku/model   unit test JUnit 5
```

Alur kerja: pengguna menekan tombol di **View**, **Controller** menangkap event (`setOnAction`),
memeriksa input lewat `Validator`, memanggil **Model** (repository), lalu hasilnya ditampilkan kembali ke View.

## Berkas data

| Berkas | Isi | Dibuat |
|---|---|---|
| `data_rth.txt` | data RTH | sudah ada di repository |
| `data_users.txt` | akun (password berupa hash) | otomatis saat pertama dijalankan |
| `data_laporan.txt` | laporan warga | otomatis saat pertama dijalankan |
| `foto_laporan/` | foto laporan (nama file = kode laporan) | otomatis saat ada foto |

Format tiap baris: kolom dipisah tanda `|`. Baris kosong dan baris berawalan `#` diabaikan.
Berkas dibaca dan ditulis dari folder tempat program dijalankan (folder proyek).

## Prasyarat

- JDK 17 atau lebih baru
- Maven 3.9 atau lebih baru (sudah termasuk di NetBeans)
- Koneksi internet saat pertama kali build, untuk mengunduh JavaFX dan JUnit

## Cara menjalankan program

**NetBeans:** buka folder proyek lewat *File > Open Project*, klik kanan proyek, pilih *Clean and Build*,
lalu *Run* (F5).

**Terminal:**

```
mvn clean compile exec:java
```

(Titik masuk program: `com.mycompany.tamanku.MainFX`.)

## Cara menjalankan pengujian

**NetBeans:** klik kanan proyek, lalu pilih *Test* (Alt+F6).

**Terminal:**

```
mvn test
```

Pengujian mencakup lapisan Model: validasi input, pengamanan password, pencarian dan filter RTH,
penyimpanan RTH, akun, dan laporan, penyimpanan foto, serta pembacaan berkas teks.
Setiap kelas diuji untuk skenario normal, kasus batas, dan exception.

## Catatan pengembangan

- Kode ditulis dengan nama bermakna, konstanta bernama (tanpa angka mentah), dan satu tanggung jawab per class.
- Seluruh class dan method publik memiliki Javadoc. Dokumentasi HTML dapat dibuat dengan `mvn javadoc:javadoc`.
- Kesalahan baca/tulis berkas dibungkus `UncheckedIOException`, input tidak valid memakai `IllegalArgumentException`;
  keduanya ditangkap di Controller dan ditampilkan sebagai pop up, sehingga program tidak berhenti mendadak.
