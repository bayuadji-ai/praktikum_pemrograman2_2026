package Tugas6.uji;

import Tugas6.dao.BarangDAO;
import Tugas6.dao.DaoException;
import Tugas6.dao.InMemoryBarangDAO;
import Tugas6.dao.JdbcBarangDAO;
import Tugas6.dao.Koneksi;
import Tugas6.model.Barang;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Bagian 2: skenario yang SAMA dijalankan lewat interface BarangDAO pada implementasi JDBC dan memori,
 * lalu hasil tiap langkah dibandingkan. Data uji berawalan ZT5- dan dibersihkan di akhir.
 */
public class SkenarioUji {

    static List<Barang> hanyaUji(List<Barang> l) {
        return l.stream().filter(b -> b.getKode().startsWith("ZT5-")).toList();
    }
    
    interface Aksi { Object jalankan() throws DaoException; }

    /** Hasil tiap langkah dicatat sebagai teks: nilai kembalian, atau GAGAL:jenis bila DaoException. */
    static String catat(Aksi a) {
        try {
            Object r = a.jalankan();
            return r == null ? "OK" : String.valueOf(r);
        } catch (DaoException e) {
            return "GAGAL:" + e.getJenis();
        }
    }

    static String ringkas(Optional<Barang> o) {
        return o.map(b -> b.getKode() + "|" + b.getNama() + "|" + b.getKategori() + "|"
                + b.getJumlah() + "|" + b.getHarga()).orElse("(kosong)");
    }

    static String kodeSaja(List<Barang> l) {
        return l.isEmpty() ? "(kosong)" : l.stream().map(Barang::getKode).collect(Collectors.joining(","));
    }

    /** Skenario CRUD + pencarian. Mengembalikan pasangan {nama langkah, hasil}. */
    static List<String[]> jalankan(BarangDAO dao) {
        Barang a = new Barang("ZT5-001", "Pulpen Uji ZT5", "Alat Tulis", 10, 2500.50);
        Barang b = new Barang("ZT5-002", "Kabel Uji ZT5", "Elektronik", 5, 15000);
        Barang aUbah = new Barang("ZT5-001", "Pulpen Uji ZT5", "Alat Tulis", 99, 3000);
        Barang aKodeBaru = new Barang("ZT5-003", "Pulpen Uji ZT5", "Alat Tulis", 99, 3000);
        Barang bentrok = new Barang("ZT5-002", "Pulpen Uji ZT5", "Alat Tulis", 99, 3000);
        List<String[]> r = new ArrayList<>();
        try {
            r.add(new String[]{"simpan ZT5-001", catat(() -> { dao.simpan(a); return null; })});
            r.add(new String[]{"simpan ZT5-002", catat(() -> { dao.simpan(b); return null; })});
            r.add(new String[]{"simpan ZT5-001 lagi (duplikat)", catat(() -> { dao.simpan(a); return null; })});
            r.add(new String[]{"cariByKode ZT5-001", catat(() -> ringkas(dao.cariByKode("ZT5-001")))});
            r.add(new String[]{"cariByKode zt5-001 (huruf kecil)", catat(() -> ringkas(dao.cariByKode("zt5-001")))});
            r.add(new String[]{"cariByKode ZT5-999 (tidak ada)", catat(() -> ringkas(dao.cariByKode("ZT5-999")))});
            r.add(new String[]{"cari \"ZT5\"", catat(() -> kodeSaja(dao.cari("ZT5")))});
            r.add(new String[]{"cari \"pulpen uji\" (huruf kecil)", catat(() -> kodeSaja(dao.cari("pulpen uji")))});
            r.add(new String[]{"cari \"ZT5%\" (% harus literal)", catat(() -> kodeSaja(dao.cari("ZT5%")))});
            r.add(new String[]{"cari \"zzz-tidak-ada\"", catat(() -> kodeSaja(dao.cari("zzz-tidak-ada")))});
            r.add(new String[]{"ubah ZT5-001 (jumlah, harga)", catat(() -> { dao.ubah("ZT5-001", aUbah); return null; })});
            r.add(new String[]{"cariByKode ZT5-001 setelah ubah", catat(() -> ringkas(dao.cariByKode("ZT5-001")))});
            r.add(new String[]{"perKategori Elektronik (data uji saja)", catat(() -> kodeSaja(hanyaUji(dao.perKategori("Elektronik"))))});
            r.add(new String[]{"perKategori elektronik (huruf kecil)", catat(() -> kodeSaja(hanyaUji(dao.perKategori("elektronik"))))});
            r.add(new String[]{"perKategori zzz-tidak-ada", catat(() -> kodeSaja(dao.perKategori("zzz-tidak-ada")))});
            r.add(new String[]{"daftarKategori memuat Alat Tulis", catat(() -> dao.daftarKategori().stream().anyMatch(k -> k.equalsIgnoreCase("Alat Tulis")))});
            r.add(new String[]{"ubah ZT5-001 -> kode ZT5-003", catat(() -> { dao.ubah("ZT5-001", aKodeBaru); return null; })});
            r.add(new String[]{"cariByKode ZT5-001 (kode lama)", catat(() -> ringkas(dao.cariByKode("ZT5-001")))});
            r.add(new String[]{"cariByKode ZT5-003 (kode baru)", catat(() -> ringkas(dao.cariByKode("ZT5-003")))});
            r.add(new String[]{"ubah ZT5-003 -> kode ZT5-002 (bentrok)", catat(() -> { dao.ubah("ZT5-003", bentrok); return null; })});
            r.add(new String[]{"ubah ZT5-777 (tidak ada)", catat(() -> { dao.ubah("ZT5-777", aUbah); return null; })});
            r.add(new String[]{"hapus ZT5-003", catat(() -> { dao.hapus("ZT5-003"); return null; })});
            r.add(new String[]{"hapus ZT5-003 lagi (tidak ada)", catat(() -> { dao.hapus("ZT5-003"); return null; })});
            r.add(new String[]{"cari \"ZT5\" setelah hapus", catat(() -> kodeSaja(dao.cari("ZT5")))});
        } finally {
            for (String k : new String[]{"ZT5-001", "ZT5-002", "ZT5-003"}) {
                try { dao.hapus(k); } catch (DaoException ignore) { /* sudah bersih */ }
            }
        }
        return r;
    }

    /** DAO yang sumber datanya tidak terjangkau: setiap operasi harus gagal dengan jenis KONEKSI. */
    static List<String[]> jalankanKoneksiGagal(BarangDAO rusak) {
        Barang a = new Barang("ZT5-001", "Pulpen Uji ZT5", "Alat Tulis", 10, 2500.50);
        List<String[]> r = new ArrayList<>();
        r.add(new String[]{"semua() saat koneksi gagal", catat(() -> rusak.semua())});
        r.add(new String[]{"cari() saat koneksi gagal", catat(() -> rusak.cari("x"))});
        r.add(new String[]{"cariByKode() saat koneksi gagal", catat(() -> rusak.cariByKode("ZT5-001"))});
        r.add(new String[]{"simpan() saat koneksi gagal", catat(() -> { rusak.simpan(a); return null; })});
        r.add(new String[]{"ubah() saat koneksi gagal", catat(() -> { rusak.ubah("ZT5-001", a); return null; })});
        r.add(new String[]{"hapus() saat koneksi gagal", catat(() -> { rusak.hapus("ZT5-001"); return null; })});
        return r;
    }

    static int bandingkan(String judul, List<String[]> jdbc, List<String[]> memori) {
        System.out.println("\n=== " + judul + " ===");
        System.out.printf("%-3s %-42s %-46s %-46s %s%n", "No", "Langkah", "JDBC", "MEMORI", "Hasil");
        int beda = 0;
        for (int i = 0; i < jdbc.size(); i++) {
            boolean sama = jdbc.get(i)[1].equals(memori.get(i)[1]);
            if (!sama) beda++;
            System.out.printf("%-3d %-42s %-46s %-46s %s%n", i + 1, jdbc.get(i)[0],
                    jdbc.get(i)[1], memori.get(i)[1], sama ? "SAMA" : "BEDA <<<<<");
        }
        return beda;
    }

    public static void main(String[] args) throws Exception {
        JdbcBarangDAO jdbc = new JdbcBarangDAO(new Koneksi());
        try {
            jdbc.semua(); // pastikan MySQL hidup sebelum membandingkan
        } catch (DaoException e) {
            System.err.println("MySQL tidak terjangkau, nyalakan dulu. Detail: " + e.getMessage());
            return;
        }

        int beda = bandingkan("Skenario CRUD dan pencarian",
                jalankan(jdbc), jalankan(new InMemoryBarangDAO()));

        // Koneksi gagal: JDBC diarahkan ke port yang tidak ada, memori diputus lewat simulasi.
        Path salah = Files.createTempFile("db-salah", ".properties");
        try {
            Files.writeString(salah, "db.url=jdbc:mysql://localhost:3399/inventaris_db?connectTimeout=3000\n"
                    + "db.user=root\ndb.password=\n");
            InMemoryBarangDAO putus = new InMemoryBarangDAO();
            putus.setKoneksiPutus(true);
            beda += bandingkan("Kesalahan koneksi",
                    jalankanKoneksiGagal(new JdbcBarangDAO(new Koneksi(salah.toString()))),
                    jalankanKoneksiGagal(putus));
        } finally {
            Files.deleteIfExists(salah);
        }

        System.out.println("\nKesimpulan: " + (beda == 0
                ? "SEMUA langkah memberi hasil sama pada kedua DAO."
                : beda + " langkah BEDA, periksa baris bertanda BEDA."));
        if (beda != 0) System.exit(1);
    }
}