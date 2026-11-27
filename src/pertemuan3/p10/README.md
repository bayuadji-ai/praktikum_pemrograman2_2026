# Praktikum Pemrograman II - Modul 10: JTable

Proyek: `pp2-p10-[NIM]`
Mata kuliah: IF21W0508 - Praktikum Pemrograman II

## Deskripsi

Program Java Swing sederhana yang menampilkan daftar barang dalam `JTable` dan membuktikan bahwa **indeks view berbeda dari indeks model** setelah tabel diurutkan. Tujuan modul ini adalah memisahkan model data dari tampilan `JTable`.

## Capaian

- Memisahkan model data (`TableModel`) dari tampilan (`JTable`).
- Memahami peran `getColumnClass` terhadap pengurutan kolom.
- Mengonversi indeks view ke indeks model dengan `convertRowIndexToModel`.

## Struktur Proyek

```
pp2-p10-[NIM]/
└── src/
    └── pertemuan3/
        └── p10/
            └── Main.java
```

## Cara Menjalankan

1. Buka proyek di IDE (NetBeans atau IDE Java lainnya).
2. Pastikan JDK terpasang.
3. Jalankan kelas `Main` (`pertemuan3.p10.Main`).
   Atau lewat terminal dari folder `src`:

```
javac pertemuan3/p10/Main.java
java pertemuan3.p10.Main
```

## Fitur

- Tabel dengan kolom **ID**, **Nama**, dan **Stok**.
- Pengurutan kolom dengan mengklik header (`setAutoCreateRowSorter`).
- Tombol **Lihat ID** untuk menampilkan ID baris yang dipilih.
- Sel tabel bersifat hanya-baca (tidak dapat diedit).

## Data Contoh

| ID  | Nama      | Stok |
| --- | --------- | ---- |
| 1   | Buku      | 100  |
| 2   | Pensil    | 20   |
| 3   | Penghapus | 3    |

## Komponen Utama Kode

| Bagian                         | Fungsi                                                                               |
| ------------------------------ | ------------------------------------------------------------------------------------ |
| `DefaultTableModel`            | Menyediakan data untuk `JTable`.                                                     |
| `isCellEditable`               | Mengembalikan `false` sehingga sel tidak dapat diedit.                               |
| `getColumnClass`               | Menentukan tipe kolom (ID dan Stok `Integer`, Nama `String`) yang dipakai penyortir. |
| `setAutoCreateRowSorter(true)` | Mengaktifkan pengurutan lewat header kolom.                                          |
| `getSelectedRow()`             | Mengembalikan indeks **view** (posisi di layar), `-1` jika tidak ada pilihan.        |
| `convertRowIndexToModel()`     | Mengubah indeks view menjadi indeks **model** sebelum membaca data.                  |
| `SwingUtilities.invokeLater`   | Menjalankan pembuatan GUI di Event Dispatch Thread (EDT).                            |

## Eksperimen

1. **Sorting dan pemilihan baris.** Klik header Stok untuk mengurutkan, pilih baris, lalu tekan **Lihat ID**. ID yang tampil harus sesuai dengan baris yang dipilih.
2. **Tanpa konversi indeks.** Baris `convertRowIndexToModel` diganti sementara dengan `int modelRow = viewRow;`. Setelah pengurutan, ID yang tampil menjadi salah (contoh: memilih Penghapus menampilkan ID 1 milik Buku). Kode kemudian dikembalikan.
3. **Tipe kolom Stok.** Dengan tipe `Integer`, pengurutan menaik menghasilkan 3, 20, 100 (numerik). Dengan tipe `String`, hasilnya 100, 20, 3 (per karakter). Kode kemudian dikembalikan ke `Integer`.

## Hasil Pengujian

| No  | Kasus                          | Hasil yang Diharapkan         | Hasil Aktual                  | Bukti    |
| --- | ------------------------------ | ----------------------------- | ----------------------------- | -------- |
| 1   | Tampilan awal                  | Tabel sesuai urutan data awal | Urutan Stok 100, 20, 3        | Gambar 1 |
| 2   | Sorting stok 3, 20, 100        | Urutan numerik benar          | 3, 20, 100                    | Gambar 2 |
| 3   | Pilih baris setelah sorting    | ID sesuai baris tampilan      | Penghapus -> ID 3             | Gambar 3 |
| 4   | Tanpa `convertRowIndexToModel` | Salah baris (risiko terbukti) | Penghapus -> ID 1 (Buku)      | Gambar 4 |
| 5   | Stok bertipe String            | Urutan teks                   | 100, 20, 3                    | Gambar 5 |
| 6   | Tidak ada pilihan              | Baris -1 tidak diproses       | Tidak ada dialog, tidak error | Gambar 6 |
| 7   | Klik dua kali sel              | Sel tidak dapat diedit        | Sel tidak masuk mode edit     | Gambar 7 |
