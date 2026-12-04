# Tugas 3 – Input Data dan JTable: Aplikasi Inventaris Barang

IF21W0508 – Praktikum Pemrograman II
Nama: **Bayu Adji Prakoso** · NIM: **243040040** · Kelas: **B**

## Deskripsi

Aplikasi desktop Java Swing untuk mencatat barang (kode, nama, kategori, jumlah, harga) beserta
**nilai persediaan = jumlah × harga**. Data disimpan sebagai objek `Barang` di dalam `ArrayList`
dan ditampilkan lewat `JTable` dengan `TableModel` buatan sendiri.
Data **belum** disimpan permanen (hilang saat aplikasi ditutup), sesuai ketentuan Tugas 3.

## Lingkungan

| Komponen    | Keterangan                           |
| ----------- | ------------------------------------ |
| Bahasa      | Java                                 |
| JDK         | 25                                   |
| IDE         | Visual Studio Code                   |
| Library GUI | Java Swing (tanpa library eksternal) |

## Struktur proyek

```
C:\Users\BAYU\Documents\Document\pp2_2026\
└── src\
    └── Tugas3\
        ├── Barang.java              objek data + perhitungan nilai persediaan
        ├── ValidasiException.java   exception validasi (membawa nama field yang salah)
        ├── InventarisService.java   ArrayList di memori, kode unik, validasi input, data awal
        ├── BarangTableModel.java    AbstractTableModel yang terhubung ke daftar barang
        ├── InventarisFrame.java     form, JTable, tombol, event
        ├── Main.java                titik masuk aplikasi
        └── README.md
```

## Komponen yang digunakan

| Komponen                | Fungsi                                                        |
| ----------------------- | ------------------------------------------------------------- |
| `JFrame`                | Jendela utama aplikasi                                        |
| `JPanel`                | Mengelompokkan form dan tombol                                |
| `JLabel`, `JTextField`  | Label dan input kode, nama, jumlah, harga                     |
| `JComboBox`             | Memilih kategori                                              |
| `JButton`               | Tombol Tambah, Ubah, Hapus, Bersihkan                         |
| `JTable`, `JScrollPane` | Menampilkan daftar barang                                     |
| `JOptionPane`           | Pesan berhasil, peringatan, kesalahan input, konfirmasi hapus |

Layout: `BorderLayout`, `GridBagLayout`, dan `GridLayout`, tanpa absolute positioning.
GUI dijalankan di Event Dispatch Thread lewat `SwingUtilities.invokeLater`.

## Cara menjalankan

1. Buka folder `pp2_2026` di Visual Studio Code.
2. Pastikan keenam file Java ada di `src\Tugas3` dan baris pertamanya `package Tugas4;`.
3. Buka `Main.java`, lalu klik **Run** di atas method `main`.

Lewat terminal (dari folder `src`):

```
javac -d out Tugas3\*.java
java -cp out Tugas3.Main
```

## Cara pakai

| Aksi                | Cara                                                          |
| ------------------- | ------------------------------------------------------------- |
| Tambah              | Isi form → **Tambah**. Baris baru langsung terpilih di tabel. |
| Pilih baris ke form | Klik baris di tabel → form otomatis terisi.                   |
| Ubah                | Pilih baris → ubah isi form → **Ubah**.                       |
| Hapus               | Pilih baris → **Hapus** → konfirmasi (default _Batal_).       |
| Bersihkan           | Mengosongkan form dan melepas pilihan baris.                  |
| Urutkan             | Klik judul kolom.                                             |

Status di bagian bawah menampilkan jumlah barang dan total nilai persediaan.
Data awal: 12 barang dalam 4 kategori (Elektronik, Alat Tulis, Perabot, Kebersihan).

## Aturan validasi

| Field    | Aturan                                                      | Contoh ditolak                      |
| -------- | ----------------------------------------------------------- | ----------------------------------- |
| Kode     | Wajib, tanpa spasi, **unik** (tidak peka huruf besar/kecil) | `""`, `BR 01`, `BRG001` (sudah ada) |
| Nama     | Wajib                                                       | `""`                                |
| Kategori | Dipilih dari daftar                                         | –                                   |
| Jumlah   | Bilangan bulat ≥ 0                                          | `-5`, `lima`, `2.5`                 |
| Harga    | Angka ≥ 0, desimal pakai titik                              | `-1000`, `15rb`, `15.000,00`        |

Ubah dan Hapus ditolak dengan peringatan kalau tidak ada baris yang dipilih.

## Rencana pengujian

| No  | Langkah                                                     | Hasil yang diharapkan                  |
| --- | ----------------------------------------------------------- | -------------------------------------- |
| 1   | Jalankan aplikasi                                           | 12 barang, total Rp 74.087.512         |
| 2   | Tambah BRG013 (Printer Epson L3210, Elektronik, 4, 2650000) | Baris baru muncul, nilai Rp 10.600.000 |
| 3   | Klik baris BRG005                                           | Form otomatis terisi                   |
| 4   | Ubah BRG005: jumlah 150, harga 4000                         | Nilai persediaan jadi Rp 600.000       |
| 5   | Pilih BRG008 → Hapus → **Batal**                            | Data tidak terhapus                    |
| 6   | Hapus BRG008 → **Hapus**                                    | BRG008 hilang dari tabel               |
| 7   | Tambah dengan kode BRG001                                   | Ditolak: kode duplikat                 |
| 8   | Tambah dengan kode kosong                                   | Ditolak                                |
| 9   | Tambah dengan jumlah `-5` dan `lima`                        | Keduanya ditolak                       |
| 10  | Tambah dengan harga `-1000` dan `15rb`                      | Keduanya ditolak                       |
| 11  | Pilih BRG002, ganti kode jadi BRG003 → Ubah                 | Ditolak: kode sudah dipakai            |
| 12  | Bersihkan → klik Ubah, lalu Hapus                           | Peringatan "Pilih dulu baris"          |
| 13  | Klik judul kolom Nilai Persediaan                           | Tabel terurut                          |
