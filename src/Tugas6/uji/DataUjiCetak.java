package Tugas6.uji;

import Tugas6.dao.BarangDAO;
import Tugas6.dao.DaoException;
import Tugas6.dao.JdbcBarangDAO;
import Tugas6.dao.Koneksi;
import Tugas6.model.Barang;

import java.util.ArrayList;
import java.util.List;

/**
 * Membuat dan menghapus data uji (kode berawalan UJI-) lewat DAO supaya laporan melebihi satu halaman.
 * Pemakaian: argumen "isi" (tambah 70 barang) atau "bersihkan" (hapus semua barang berawalan UJI-).
 */
public class DataUjiCetak {
    static final String AWALAN = "UJI-";
    private static final String[] KATEGORI = {"Elektronik", "Alat Tulis", "Perabot", "Kebersihan"};
    private static final String NAMA_PANJANG =
            "Kabel Ekstensi Heavy Duty Panjang 10 Meter Merek Terkenal Edisi Khusus Tahan Air";

    public static List<Barang> buat(int n) {
        List<Barang> hasil = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            String nama = (i % 9 == 0) ? NAMA_PANJANG + " " + i : "Barang Uji Cetak " + i;
            double harga = 1500 + (i * 1237) % 90000 + (i % 2 == 0 ? 0.5 : 0);
            if (i == 7) harga = 12345678.90; // harga besar untuk menguji lebar kolom
            hasil.add(new Barang(String.format("%s%03d", AWALAN, i), nama, KATEGORI[i % 4], 5 + (i * 7) % 50, harga));
        }
        return hasil;
    }

    public static void main(String[] args) throws DaoException {
        if (args.length == 0 || !(args[0].equals("isi") || args[0].equals("bersihkan"))) {
            System.err.println("Pakai argumen: isi | bersihkan");
            return;
        }
        BarangDAO dao = new JdbcBarangDAO(new Koneksi());
        if (args[0].equals("isi")) {
            int ok = 0;
            for (Barang b : buat(70)) {
                try { dao.simpan(b); ok++; }
                catch (DaoException e) {
                    if (e.getJenis() != DaoException.Jenis.DUPLIKAT) throw e; // sudah ada dari isian sebelumnya
                }
            }
            System.out.println(ok + " barang uji ditambahkan. Jumlah barang sekarang: " + dao.semua().size());
        } else {
            int hapus = 0;
            for (Barang b : dao.cari(AWALAN)) {
                if (b.getKode().startsWith(AWALAN)) { dao.hapus(b.getKode()); hapus++; }
            }
            System.out.println(hapus + " barang uji dihapus. Jumlah barang sekarang: " + dao.semua().size());
        }
    }
}