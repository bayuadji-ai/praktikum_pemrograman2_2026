# Tugas 5 – Refaktorisasi Akses Data dengan DAO: Aplikasi Inventaris Barang

IF21W0508 – Praktikum Pemrograman II
Nama: **Bayu Adji Prakoso** · NPM: **243040040** · Kelas: **B**

## Deskripsi

Lanjutan dari Tugas 4. Seluruh fungsi aplikasi (muat, tambah, ubah, hapus, cari, validasi input, format
rupiah, pesan kesalahan) dipertahankan. Yang diubah adalah **struktur kode**: akses data dipisahkan dari
antarmuka melalui pola **DAO (Data Access Object)**.

- `BarangDAO` menjadi **interface** yang mendefinisikan kontrak akses data.
- `JdbcBarangDAO` mengimplementasikan kontrak tersebut dengan MySQL melalui JDBC (logika dari Tugas 4).
- `InMemoryBarangDAO` mengimplementasikan kontrak yang sama dengan penyimpanan di memori, sebagai
  pengganti untuk membuktikan polimorfisme.
- Kelas GUI hanya mengenal interface `BarangDAO`; tidak ada SQL, `Connection`, maupun `import java.sql`
  di lapisan GUI.

Versi Tugas 4 tetap disimpan di folder `src/Tugas4` dan git tag `tugas4`. Rincian perubahan ada di
`CHANGELOG.md`.

## Lingkungan

| Komponen    | Versi                                                           |
| ----------- | --------------------------------------------------------------- |
| Bahasa      | Java                                                            |
| JDK         | 25                                                              |
| IDE         | Visual Studio Code + Extension Pack for Java                    |
| DBMS        | MySQL via Laragon                                               |
| Driver JDBC | MySQL Connector/J 26.10.0 (`lib/mysql-connector-j-26.10.0.jar`) |
| Library GUI | Java Swing                                                      |

## Struktur proyek

```
pp2_2026/
├── lib/
│   └── mysql-connector-j-26.10.0.jar
├── sql/
│   └── schema.sql                      database, tabel, dan data awal (tidak berubah dari Tugas 4)
├── src/
│   ├── module-info.java                requires java.desktop & java.sql
│   ├── Tugas3/                         versi sebelumnya (tidak diubah)
│   ├── Tugas4/                         versi sebelumnya (tidak diubah)
│   └── Tugas5/
│       ├── Main.java                   titik masuk; satu-satunya tempat memilih implementasi DAO
│       ├── model/
│       │   └── Barang.java             objek data + perhitungan nilai persediaan
│       ├── dao/
│       │   ├── BarangDAO.java          interface kontrak akses data
│       │   ├── DaoException.java       kegagalan akses data (DUPLIKAT, TIDAK_DITEMUKAN, KONEKSI, LAINNYA)
│       │   ├── Koneksi.java            pengelola koneksi (membaca db.properties)
│       │   ├── JdbcBarangDAO.java      implementasi MySQL/JDBC
│       │   └── InMemoryBarangDAO.java  implementasi di memori
│       ├── service/
│       │   ├── InventarisService.java  validasi input + pesan kesalahan untuk pengguna
│       │   └── ValidasiException.java
│       ├── gui/
│       │   ├── InventarisFrame.java    form, tabel, pencarian, event CRUD
│       │   └── BarangTableModel.java
│       ├── uji/
│       │   └── SkenarioUji.java        skenario yang sama dijalankan pada kedua DAO lalu dibandingkan
│       └── README.md
├── db.properties.example
├── CHANGELOG.md
├── .classpath
└── .gitignore
```

## Arsitektur

Arah ketergantungan: GUI → interface `BarangDAO` ← implementasi. GUI tidak mengetahui implementasi mana
yang dipakai.

```
InventarisFrame (gui)
      │  memanggil
      ▼
 BarangDAO  «interface»
      ▲                ▲
      │ implements     │ implements
JdbcBarangDAO     InMemoryBarangDAO
      │
      ▼
   Koneksi ──► MySQL (inventaris_db.barang)
```

| Kelas               | Tanggung jawab                                                                        |
| ------------------- | ------------------------------------------------------------------------------------- |
| `Barang`            | Menyimpan data barang; menghitung nilai persediaan                                    |
| `BarangDAO`         | Mendefinisikan operasi data dan aturan hasil/kegagalannya                             |
| `JdbcBarangDAO`     | Menjalankan SQL (`PreparedStatement`), menerjemahkan `SQLException` ke `DaoException` |
| `InMemoryBarangDAO` | Menyimpan data di `TreeMap`; aturan duplikasi dan tidak ditemukan sama dengan JDBC    |
| `Koneksi`           | Membuka koneksi; satu-satunya kelas yang tahu lokasi dan kredensial basis data        |
| `InventarisService` | Validasi input form; menyusun pesan kesalahan dari `DaoException`                     |
| `InventarisFrame`   | Menampilkan data dan memanggil `BarangDAO`; tidak berisi SQL                          |
| `Main`              | Memilih implementasi DAO dan menyuntikkannya ke `InventarisFrame` lewat constructor   |

## Kontrak `BarangDAO`

| Method                   | Hasil normal                                                                                | Kegagalan                                                                                  |
| ------------------------ | ------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------ |
| `simpan(barang)`         | data tersimpan                                                                              | `DUPLIKAT` bila kode sudah dipakai                                                         |
| `ubah(kodeLama, barang)` | data berubah                                                                                | `TIDAK_DITEMUKAN` bila `kodeLama` tidak ada; `DUPLIKAT` bila kode baru dipakai barang lain |
| `hapus(kode)`            | data terhapus                                                                               | `TIDAK_DITEMUKAN` bila kode tidak ada                                                      |
| `cariByKode(kode)`       | `Optional<Barang>`                                                                          | kosong bila tidak ada (bukan exception)                                                    |
| `semua()`                | daftar urut kode                                                                            | daftar kosong bila tidak ada data                                                          |
| `cari(kata)`             | daftar urut kode (kode **atau** nama mengandung `kata`, tanpa membedakan huruf besar/kecil) | daftar kosong bila tidak ada hasil                                                         |

Semua method dapat melempar `KONEKSI` (sumber data tidak terjangkau) atau `LAINNYA`.

## Persiapan basis data

Tidak ada perubahan dari Tugas 4. Basis data `inventaris_db` dan tabel `barang` dipakai apa adanya.

1. Buka **Laragon** → **Start All**.
2. Pastikan basis data `inventaris_db` berisi tabel `barang` dengan 12 data:
   ```sql
   SELECT COUNT(*) FROM inventaris_db.barang;
   ```
   Jika belum ada, jalankan `sql/schema.sql` (lihat README Tugas 4).

Tabel `barang`: `kode` (`VARCHAR(20)`, PRIMARY KEY), `nama`, `kategori`, `jumlah` (≥ 0), `harga` (≥ 0).
Batasan PRIMARY KEY pada `kode` yang menegakkan aturan duplikasi pada implementasi JDBC.

## Konfigurasi koneksi

Kata sandi **tidak ditulis di kode sumber**. Pengaturan dibaca dari `db.properties` di folder `pp2_2026`.

1. Salin `db.properties.example` menjadi `db.properties`.
2. Sesuaikan isinya:
   ```
   db.url=jdbc:mysql://localhost:3306/inventaris_db?connectTimeout=3000
   db.user=root
   db.password=
   ```

## Cara menjalankan

**Lewat Visual Studio Code:** buka folder `pp2_2026`, pastikan MySQL Laragon menyala dan `db.properties`
sudah dibuat, lalu jalankan `src/Tugas5/Main.java`.

**Lewat terminal** (dari folder `pp2_2026`, Windows PowerShell):

```
javac -d out -cp "lib/*" src/module-info.java src/Tugas5/*.java src/Tugas5/model/*.java src/Tugas5/dao/*.java src/Tugas5/service/*.java src/Tugas5/gui/*.java src/Tugas5/uji/*.java
java -cp "lib/*" --module-path out -m pp2_2026/Tugas5.Main
```

### Memilih sumber data

| Cara                          | Hasil                                                      |
| ----------------------------- | ---------------------------------------------------------- |
| Jalankan `Main` tanpa argumen | Muncul dialog: **JDBC (MySQL)** atau **Lokal (In-Memory)** |
| Argumen `jdbc`                | Langsung memakai `JdbcBarangDAO`                           |
| Argumen `memori`              | Langsung memakai `InMemoryBarangDAO`                       |

Contoh: `java -cp "lib/*" --module-path out -m pp2_2026/Tugas5.Main memori`.
Judul jendela menampilkan DAO yang sedang aktif.

Mode memori dimulai dengan 4 data contoh dan **tidak menyimpan** apa pun setelah aplikasi ditutup.

### Menjalankan skenario uji

```
java -cp "lib/*" --module-path out -m pp2_2026/Tugas5.uji.SkenarioUji
```

Skenario yang sama dijalankan lewat interface `BarangDAO` pada `JdbcBarangDAO` dan `InMemoryBarangDAO`,
lalu hasil tiap langkah dibandingkan (`SAMA` / `BEDA`). Data uji berawalan `ZT5-` dan dihapus kembali
di akhir. MySQL harus menyala.

## Fitur

Tidak berubah dari Tugas 4: muat data, tambah, ubah (kode boleh diganti asal tidak bentrok), hapus dengan
dialog konfirmasi (default _Batal_), cari kode/nama, urut dengan klik judul kolom, status jumlah dan total
nilai persediaan.

## Penanganan kesalahan

Pesan untuk pengguna sama dengan Tugas 4. Perbedaannya, GUI kini menerima `DaoException`, bukan
`SQLException`.

| Kondisi                             | Jenis             | Perilaku aplikasi                                                            |
| ----------------------------------- | ----------------- | ---------------------------------------------------------------------------- |
| Input tidak valid                   | (validasi)        | Ditolak sebelum menyentuh DAO                                                |
| Kode duplikat                       | `DUPLIKAT`        | Pesan "Kode sudah dipakai barang lain."                                      |
| Ubah/hapus barang yang sudah hilang | `TIDAK_DITEMUKAN` | Pesan "Operasi basis data gagal" beserta detail                              |
| MySQL mati / konfigurasi hilang     | `KONEKSI`         | Pesan "Tidak dapat terhubung", tidak ada pesan berhasil, tabel tidak berubah |
| Kesalahan lain                      | `LAINNYA`         | Pesan "Operasi basis data gagal" beserta detail                              |

`Connection`, `PreparedStatement`, dan `ResultSet` dikelola dengan **try-with-resources**.

## Hasil pengujian

`SkenarioUji` dijalankan pada MySQL Laragon dengan hasil **seluruh langkah SAMA** antara kedua DAO:

| Kelompok           | Langkah | Cakupan                                                                                                                                                                                       |
| ------------------ | ------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| CRUD dan pencarian | 20      | simpan, simpan duplikat, cariByKode (ada, huruf kecil, tidak ada), cari (kode, nama, `%` literal, tanpa hasil), ubah (isi, ganti kode, kode bentrok, tidak ada), hapus (berhasil, kedua kali) |
| Kesalahan koneksi  | 6       | `semua`, `cari`, `cariByKode`, `simpan`, `ubah`, `hapus` semuanya `KONEKSI`                                                                                                                   |

Tangkapan layar GUI pada kedua mode dan bukti tidak ada regresi terhadap Tugas 4 ada di laporan.

## Batasan

- Kesetaraan hasil pencarian huruf besar/kecil pada JDBC bergantung pada _collation_ tabel (`_ci`).
- Urutan `ORDER BY kode` pada MySQL mengikuti _collation_, sedangkan mode memori mengikuti urutan
  `String`; untuk kode seperti `ELK-001` keduanya sama.
- Uji koneksi gagal pada JDBC diarahkan ke port yang tidak aktif (3399); pada mode memori disimulasikan
  lewat `setKoneksiPutus(true)`.
- Data awal mode memori adalah contoh dan tidak sama dengan isi `sql/schema.sql`.
