# Tugas 4 – Persistensi Basis Data melalui JDBC: Aplikasi Inventaris Barang

IF21W0508 – Praktikum Pemrograman II
Nama: **Bayu Adji Prakoso** · NPM: **243040040** · Kelas: **B**

## Deskripsi

Lanjutan dari Tugas 3. Penyimpanan data yang sebelumnya berada di memori (`ArrayList`) diganti
dengan basis data **MySQL** melalui **JDBC**. Data barang sekarang tetap tersimpan setelah
aplikasi ditutup. Semua operasi (muat, tambah, ubah, hapus, cari) menggunakan
`PreparedStatement`, dan tabel di aplikasi dimuat ulang dari basis data setiap kali operasi berhasil.

Versi Tugas 3 tetap disimpan di folder `src/Tugas3` dan git tag `tugas3`.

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
│   └── mysql-connector-j-26.10.0.jar   driver JDBC MySQL
├── sql/
│   └── schema.sql                      pembuatan database, tabel, dan data awal
├── src/
│   ├── module-info.java                requires java.desktop & java.sql
│   ├── Tugas3/                         versi sebelumnya (tidak diubah)
│   └── Tugas4/
│       ├── Barang.java                 objek data + perhitungan nilai persediaan
│       ├── ValidasiException.java      exception validasi input
│       ├── Koneksi.java                membaca db.properties dan membuat koneksi
│       ├── BarangDAO.java              SELECT, cari, INSERT, UPDATE, DELETE
│       ├── InventarisService.java      validasi input + penerjemahan error SQL
│       ├── BarangTableModel.java       TableModel berisi hasil query terakhir
│       ├── InventarisFrame.java        form, tabel, pencarian, event CRUD
│       ├── Main.java                   titik masuk aplikasi
│       └── README.md
├── db.properties.example               contoh konfigurasi koneksi
├── .classpath
└── .gitignore
```

## Persiapan basis data

1. Buka **Laragon** → **Start All**.
2. Klik **Database** untuk membuka HeidiSQL → **Open**.
3. Buka tab **Query**, salin isi `sql/schema.sql`, lalu tekan **F9**.
4. Pastikan basis data `inventaris_db` berisi tabel `barang` dengan 12 data:
   ```sql
   SELECT COUNT(*) FROM inventaris_db.barang;
   ```

Atau lewat Terminal Laragon dari folder `pp2_2026`:

```
mysql -u root < sql\schema.sql
```

### Rancangan tabel `barang`

| Kolom      | Tipe            | Batasan                         |
| ---------- | --------------- | ------------------------------- |
| `kode`     | `VARCHAR(20)`   | PRIMARY KEY, tidak boleh kosong |
| `nama`     | `VARCHAR(100)`  | NOT NULL                        |
| `kategori` | `VARCHAR(30)`   | NOT NULL                        |
| `jumlah`   | `INT`           | NOT NULL, ≥ 0                   |
| `harga`    | `DECIMAL(15,2)` | NOT NULL, ≥ 0                   |

Nilai persediaan (jumlah × harga) tidak disimpan di tabel karena dihitung oleh aplikasi.

## Konfigurasi koneksi

Kata sandi basis data **tidak ditulis di kode sumber**. Pengaturan koneksi dibaca dari file
`db.properties` di folder `pp2_2026` (sejajar dengan `.classpath`).

1. Salin `db.properties.example` lalu ubah namanya menjadi `db.properties`.
2. Sesuaikan isinya dengan MySQL di komputer Anda:
   ```
   db.url=jdbc:mysql://localhost:3306/inventaris_db?connectTimeout=3000
   db.user=root
   db.password=
   ```

## Cara menjalankan

**Lewat Visual Studio Code:**

1. Buka folder `pp2_2026`.
2. Pastikan `lib/mysql-connector-j-26.10.0.jar` terdaftar di `.classpath`
   (cek di panel **Java Projects → Referenced Libraries**).
3. Pastikan MySQL di Laragon sudah menyala dan `db.properties` sudah dibuat.
4. Buka `src/Tugas4/Main.java`, lalu klik **Run**.

**Lewat terminal** (dari folder `pp2_2026`, Windows PowerShell):

```
javac -d out -cp "lib/*" src/module-info.java src/Tugas4/*.java
java -cp "lib/*" --module-path out -m pp2_2026/Tugas4.Main
```

## Fitur

| Fitur         | Keterangan                                                            |
| ------------- | --------------------------------------------------------------------- |
| Muat data     | Saat dibuka, data diambil dari tabel `barang`                         |
| Tambah        | `INSERT` dengan `PreparedStatement`                                   |
| Ubah          | `UPDATE` berdasarkan kode lama; kode boleh diganti asal tidak bentrok |
| Hapus         | `DELETE` dengan dialog konfirmasi (default _Batal_)                   |
| Cari          | `LIKE` berparameter pada kode **atau** nama                           |
| Refresh tabel | Tabel selalu dimuat ulang dari basis data setelah operasi berhasil    |
| Urutkan       | Klik judul kolom                                                      |

## Penanganan kesalahan

| Kondisi                                                    | Perilaku aplikasi                                                                |
| ---------------------------------------------------------- | -------------------------------------------------------------------------------- |
| Input tidak valid (kode kosong, angka negatif/bukan angka) | Ditolak sebelum dikirim ke basis data                                            |
| Kode duplikat                                              | Ditolak oleh PRIMARY KEY, muncul pesan "Kode sudah dipakai"                      |
| Teks berisi tanda petik satu (`'`)                         | Tersimpan normal karena memakai `PreparedStatement`                              |
| MySQL mati saat operasi                                    | Pesan "Tidak dapat terhubung", **tidak ada** pesan berhasil, tabel tidak berubah |
| MySQL mati saat aplikasi dibuka                            | Pesan kesalahan, tabel dikosongkan                                               |

`Connection`, `PreparedStatement`, dan `ResultSet` dikelola dengan **try-with-resources**,
sehingga selalu ditutup, termasuk ketika terjadi kesalahan.
