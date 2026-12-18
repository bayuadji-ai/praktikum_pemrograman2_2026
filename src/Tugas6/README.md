# Tugas 6 – Fitur Cetak Laporan: Aplikasi Inventaris Barang

IF21W0508 – Praktikum Pemrograman II
Nama: **Bayu Adji Prakoso** · NPM: **243040040** · Kelas: **B**

## Deskripsi

Lanjutan dari Tugas 5. Seluruh fungsi aplikasi (muat, tambah, ubah, hapus, cari, validasi input, pemilihan
sumber data JDBC atau memori) dipertahankan. Yang ditambahkan adalah **laporan inventaris** yang dapat
dilihat lewat pratinjau dan dicetak melalui dialog cetak sistem dengan mekanisme **Java Printing**
(`java.awt.print`). Pencetakan ke PDF melalui printer virtual (misalnya _Microsoft Print to PDF_) dapat
dipakai.

- Data laporan diambil **lewat `BarangDAO`**, bukan langsung dari basis data, sehingga laporan bekerja
  pada `JdbcBarangDAO` maupun `InMemoryBarangDAO`.
- Parameter laporan: **Semua Kategori** atau **satu kategori**.
- Pratinjau dan pencetakan memakai **satu kelas penggambar yang sama** (`LaporanPrintable`), sehingga
  yang terlihat di pratinjau sama dengan yang dicetak.
- Laporan dengan data kosong dan pembatalan cetak ditangani tanpa kesalahan.

Versi Tugas 5 tetap disimpan di folder `src/Tugas5` dan git tag `tugas5`. Rincian perubahan ada di
`CHANGELOG.md`.

## Lingkungan

| Komponen    | Versi                                                               |
| ----------- | ------------------------------------------------------------------- |
| Bahasa      | Java                                                                |
| JDK         | 25                                                                  |
| IDE         | Visual Studio Code + Extension Pack for Java                        |
| DBMS        | MySQL via Laragon                                                   |
| Driver JDBC | MySQL Connector/J 26.10.0 (`lib/mysql-connector-j-26.10.0.jar`)     |
| Library GUI | Java Swing                                                          |
| Cetak       | Java Printing (`java.awt.print`: `Printable`, `Book`, `PrinterJob`) |

## Struktur proyek

```
pp2_2026/
├── lib/
│   └── mysql-connector-j-26.10.0.jar
├── sql/
│   └── schema.sql                      database, tabel, dan data awal (tidak berubah)
├── src/
│   ├── module-info.java                requires java.desktop & java.sql
│   ├── Tugas3/                         versi sebelumnya (tidak diubah)
│   ├── Tugas4/                         versi sebelumnya (tidak diubah)
│   ├── Tugas5/                         versi sebelumnya (tidak diubah)
│   └── Tugas6/
│       ├── Main.java                   titik masuk; memilih implementasi DAO
│       ├── model/
│       │   └── Barang.java
│       ├── dao/
│       │   ├── BarangDAO.java          + perKategori, daftarKategori (baru di Tugas 6)
│       │   ├── DaoException.java
│       │   ├── Koneksi.java
│       │   ├── JdbcBarangDAO.java
│       │   └── InMemoryBarangDAO.java
│       ├── service/
│       │   ├── InventarisService.java
│       │   └── ValidasiException.java
│       ├── laporan/                    paket baru
│       │   ├── LaporanInventaris.java  isi laporan: judul, tanggal, parameter, baris, total
│       │   ├── LaporanService.java     mengambil data lewat BarangDAO dan menyusun laporan
│       │   ├── LaporanPrintable.java   tata letak, pemisahan halaman, dan penggambaran (Printable)
│       │   ├── PratinjauDialog.java    jendela pratinjau
│       │   └── CetakLaporan.java       PrinterJob, dialog cetak, penanganan batal/gagal
│       ├── gui/
│       │   ├── InventarisFrame.java    + pilihan kategori dan tombol "Pratinjau & Cetak..."
│       │   └── BarangTableModel.java
│       ├── uji/
│       │   ├── SkenarioUji.java        membandingkan JDBC dan memori (+ perKategori, daftarKategori)
│       │   ├── DataUjiCetak.java       mengisi/menghapus 70 data uji agar laporan lebih dari 1 halaman
│       │   └── PengujianLaporan.java   pengujian laporan otomatis + PNG tiap halaman
│       └── README.md
├── db.properties.example
├── CHANGELOG.md
├── .classpath
└── .gitignore
```

## Arsitektur laporan

```
InventarisFrame (gui)
   │  tombol "Pratinjau & Cetak..."
   ▼
LaporanService ──► BarangDAO «interface» ──► JdbcBarangDAO ──► MySQL
   │                                    └──► InMemoryBarangDAO
   ▼
LaporanInventaris (data laporan)
   │
   ▼
PratinjauDialog ──┐
                  ├──► LaporanPrintable (satu penggambar yang sama)
CetakLaporan ─────┘
(PrinterJob + dialog cetak)
```

| Kelas               | Tanggung jawab                                                                                                     |
| ------------------- | ------------------------------------------------------------------------------------------------------------------ |
| `LaporanService`    | Meminta data lewat `BarangDAO` (`semua()` atau `perKategori()`), menyusun `LaporanInventaris`                      |
| `LaporanInventaris` | Menyimpan judul, tanggal cetak, parameter, daftar barang, dan total nilai (`BigDecimal`); format angka dan tanggal |
| `LaporanPrintable`  | Menghitung lebar kolom, membungkus nama panjang, memecah halaman, dan menggambar tiap halaman                      |
| `PratinjauDialog`   | Menampilkan halaman hasil `LaporanPrintable`, navigasi halaman, perbesaran, tombol cetak                           |
| `CetakLaporan`      | Membuka dialog cetak, menjalankan `PrinterJob`, dan melaporkan hasil: selesai, dibatalkan, gagal                   |

### Perubahan pada `BarangDAO`

| Method                  | Hasil normal                                                                    | Kegagalan            |
| ----------------------- | ------------------------------------------------------------------------------- | -------------------- |
| `perKategori(kategori)` | daftar barang pada kategori itu (tanpa membedakan huruf besar/kecil), urut kode | `KONEKSI`, `LAINNYA` |
| `daftarKategori()`      | kategori yang dipakai data, tanpa duplikat, urut abjad                          | `KONEKSI`, `LAINNYA` |

Kedua implementasi (`JdbcBarangDAO` dengan `SELECT ... WHERE kategori = ?` dan `SELECT DISTINCT`,
`InMemoryBarangDAO` dengan penyaringan di memori) berperilaku sama dan dibandingkan pada `SkenarioUji`.

## Isi laporan

- **Judul**: Laporan Inventaris Barang.
- **Tanggal cetak** dan **parameter kategori** (Semua Kategori atau nama kategori), pada halaman pertama.
- **Tabel**: Kode, Nama, Kategori, Jumlah, Harga (Rp), Nilai Persediaan (Rp).
- **Total nilai persediaan** dan **jumlah barang**, pada halaman terakhir.
- **Judul kolom diulang** pada setiap halaman; **nomor halaman** ("Halaman x dari y") pada kaki halaman.
- Nilai persediaan dihitung dengan `BigDecimal` (`harga × jumlah`) dan dijumlahkan dengan `BigDecimal`
  agar total tidak terkena galat pecahan.
- Lebar kolom dihitung dari isi data dan nama barang yang panjang **dibungkus** ke baris berikutnya, sehingga
  tidak ada kolom yang terpotong. Bila kolom angka terlalu lebar, ukuran huruf diperkecil bertahap.
- Angka ditampilkan dengan pemisah ribuan titik dan dua angka desimal (contoh `12.345.678,90`).

## Persiapan basis data

Tidak ada perubahan skema dari Tugas 4. Basis data `inventaris_db` dan tabel `barang` dipakai apa adanya.

1. Buka **Laragon** → **Start All**.
2. Pastikan tabel `barang` berisi data:
   ```sql
   SELECT COUNT(*) FROM inventaris_db.barang;
   ```
   Jika belum ada, jalankan `sql/schema.sql`.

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
sudah dibuat, lalu jalankan `src/Tugas6/Main.java`.

**Lewat terminal** (dari folder `pp2_2026`, Windows PowerShell):

```
javac -d out -cp "lib/*" src/module-info.java src/Tugas6/*.java src/Tugas6/model/*.java src/Tugas6/dao/*.java src/Tugas6/service/*.java src/Tugas6/gui/*.java src/Tugas6/laporan/*.java src/Tugas6/uji/*.java
java -cp "lib/*" --module-path out -m pp2_2026/Tugas6.Main
```

### Memilih sumber data

| Cara                          | Hasil                                                        |
| ----------------------------- | ------------------------------------------------------------ |
| Jalankan `Main` tanpa argumen | Muncul dialog: **JDBC (MySQL)** atau **Lokal (In-Memory)**   |
| Argumen `jdbc`                | Langsung memakai `JdbcBarangDAO`                             |
| Argumen `memori`              | `InMemoryBarangDAO` dengan 4 data contoh                     |
| Argumen `memori-kosong`       | `InMemoryBarangDAO` tanpa data, untuk menguji laporan kosong |

Contoh: `java -cp "lib/*" --module-path out -m pp2_2026/Tugas6.Main memori-kosong`.

### Mencetak laporan

1. Di kanan bawah jendela, pilih **Laporan kategori** (_Semua Kategori_ atau satu kategori). Daftar
   kategori diambil dari data lewat `BarangDAO.daftarKategori()` dan diperbarui setiap data dimuat ulang.
2. Klik **Pratinjau & Cetak...**. Jendela pratinjau terbuka; gunakan **Sebelumnya/Berikutnya** untuk
   berpindah halaman dan **Perbesaran** untuk mengubah ukuran tampilan.
3. Klik **Cetak...** untuk membuka dialog cetak sistem. Pilih printer, atau printer virtual seperti
   _Microsoft Print to PDF_ untuk menyimpan sebagai PDF, lalu cetak.

Data laporan diambil ulang setiap kali tombol **Pratinjau & Cetak...** diklik, sehingga perubahan barang
langsung tercermin pada laporan berikutnya.

### Menangani data kosong dan pembatalan

| Kondisi                                  | Perilaku                                                                                                                         |
| ---------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------- |
| Tidak ada data untuk parameter laporan   | Pratinjau menampilkan "Tidak ada data barang untuk parameter ini", total 0, tombol **Cetak...** nonaktif dengan pesan penjelasan |
| Pengguna menekan Batal pada dialog cetak | Tidak ada yang dicetak; status "Pencetakan dibatalkan pada dialog cetak" ditampilkan, tanpa pesan kesalahan                      |
| Pencetakan dibatalkan saat berjalan      | Ditangani sebagai pembatalan (`PrinterAbortException`)                                                                           |
| Printer gagal / kesalahan cetak          | Dialog "Cetak Gagal" berisi alasan; aplikasi tetap berjalan                                                                      |
| MySQL mati saat laporan dibuat           | Pesan "Tidak dapat terhubung ke basis data" seperti pada operasi lain; pratinjau tidak dibuka                                    |

## Pengujian

Pengujian dijalankan lewat terminal dari folder `pp2_2026`. **Pasang data uji lebih dulu** agar ada minimal
60 baris, dan **bersihkan di akhir** supaya isi tabel kembali seperti semula.

```
java -cp "lib/*" --module-path out -m pp2_2026/Tugas6.uji.DataUjiCetak isi
java -cp "lib/*" --module-path out -m pp2_2026/Tugas6.uji.PengujianLaporan jdbc
java -cp "lib/*" --module-path out -m pp2_2026/Tugas6.uji.SkenarioUji
java -cp "lib/*" --module-path out -m pp2_2026/Tugas6.uji.DataUjiCetak bersihkan
```

`PengujianLaporan` juga dapat dijalankan tanpa MySQL dengan argumen `memori`.

| Pengujian                                    | Yang diperiksa                                                                                                     |
| -------------------------------------------- | ------------------------------------------------------------------------------------------------------------------ |
| Semua kategori dan tiap kategori             | Total dan jumlah baris laporan sama dengan `SELECT SUM(jumlah * harga), COUNT(*)` langsung ke MySQL                |
| Konsistensi                                  | Jumlah total semua kategori sama dengan total laporan Semua Kategori                                               |
| Data kosong                                  | Tidak ada baris, total 0, laporan tetap satu halaman                                                               |
| Minimal 60 baris                             | Laporan lebih dari satu halaman; jumlah baris tercetak sama dengan data                                            |
| Judul kolom berulang                         | Judul kolom tergambar pada setiap halaman                                                                          |
| Tata letak                                   | Tidak ada teks yang melebihi lebar kolomnya, kolom tidak melewati area cetak, total tercetak pada halaman terakhir |
| Ubah barang lalu cetak ulang                 | Total berubah sesuai selisih nilai barang yang diubah                                                              |
| `SkenarioUji` (perbandingan JDBC dan memori) | Hasil `perKategori` dan `daftarKategori` sama pada kedua DAO, di samping skenario CRUD dan koneksi dari Tugas 5    |

`PengujianLaporan` menyimpan setiap halaman laporan sebagai gambar PNG di folder `laporan-uji/`. Gambar ini
membantu memeriksa tampilan, tetapi **bukan pengganti** pengujian dialog cetak dan pembatalan yang
dilakukan manual lewat GUI. Bukti uji lengkap dan tangkapan layar ada di laporan ringkas.

## Batasan

- Kertas yang dipakai pada pratinjau adalah A4 potret dengan margin 40 pt. Bila printer yang dipilih
  memiliki area cetak berbeda, tata letak dihitung ulang sehingga jumlah halaman dapat berbeda dari pratinjau.
- Laporan kosong tidak dapat dicetak (tombol **Cetak...** dinonaktifkan).
- Kategori yang tidak punya data tidak muncul pada pilihan laporan karena daftar diambil dari data.
- Tanggal cetak memakai jam sistem komputer.
- Angka pada laporan memakai dua desimal tetap, sedangkan tabel di GUI memakai `#,##0.##`; nilainya sama.
- Mode `memori` memakai 4 data contoh yang tidak sama dengan isi `sql/schema.sql`.

## Versi sebelumnya

| Versi   | Lokasi                         |
| ------- | ------------------------------ |
| Tugas 5 | `src/Tugas5`, git tag `tugas5` |
| Tugas 4 | `src/Tugas4`, git tag `tugas4` |
| Tugas 3 | `src/Tugas3`, git tag `tugas3` |
