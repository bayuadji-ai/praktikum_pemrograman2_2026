package Tugas6.dao;

import Tugas6.dao.DaoException.Jenis;
import Tugas6.model.Barang;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.Set;
import java.util.TreeSet;


/** Pengganti BarangDAO yang menyimpan data di memori; aturan duplikasi/tidak ditemukan sama dengan JDBC. */
public class InMemoryBarangDAO implements BarangDAO {
    private final Map<String, Barang> data = new TreeMap<>(); // kunci = kode huruf besar, otomatis urut
    private boolean koneksiPutus;

    public InMemoryBarangDAO() { }

    public InMemoryBarangDAO(Collection<Barang> awal) {
        for (Barang b : awal) data.put(kunci(b.getKode()), b);
    }

    /** Simulasi kesalahan koneksi untuk pengujian. */
    public void setKoneksiPutus(boolean putus) { this.koneksiPutus = putus; }

    @Override
    public void simpan(Barang b) throws DaoException {
        periksaKoneksi();
        String k = kunci(b.getKode());
        if (data.containsKey(k))
            throw new DaoException(Jenis.DUPLIKAT, "Kode " + b.getKode() + " sudah dipakai.", null);
        data.put(k, b);
    }

    @Override
    public void ubah(String kodeLama, Barang b) throws DaoException {
        periksaKoneksi();
        String lama = kunci(kodeLama), baru = kunci(b.getKode());
        if (!data.containsKey(lama)) throw tidakDitemukan(kodeLama);
        if (!lama.equals(baru) && data.containsKey(baru))
            throw new DaoException(Jenis.DUPLIKAT, "Kode " + b.getKode() + " sudah dipakai.", null);
        data.remove(lama);
        data.put(baru, b);
    }

    @Override
    public void hapus(String kode) throws DaoException {
        periksaKoneksi();
        if (data.remove(kunci(kode)) == null) throw tidakDitemukan(kode);
    }

    @Override
    public Optional<Barang> cariByKode(String kode) throws DaoException {
        periksaKoneksi();
        return Optional.ofNullable(data.get(kunci(kode)));
    }

    @Override
    public List<Barang> semua() throws DaoException {
        periksaKoneksi();
        return new ArrayList<>(data.values());
    }

    @Override
    public List<Barang> cari(String kata) throws DaoException {
        periksaKoneksi();
        String q = kata.trim().toLowerCase(Locale.ROOT);
        List<Barang> hasil = new ArrayList<>();
        for (Barang b : data.values()) {
            if (b.getKode().toLowerCase(Locale.ROOT).contains(q)
                    || b.getNama().toLowerCase(Locale.ROOT).contains(q)) hasil.add(b);
        }
        return hasil;
    }

        @Override
    public List<Barang> perKategori(String kategori) throws DaoException {
        periksaKoneksi();
        List<Barang> hasil = new ArrayList<>();
        for (Barang b : data.values()) {
            if (b.getKategori().equalsIgnoreCase(kategori.trim())) hasil.add(b);
        }
        return hasil;
    }

    @Override
    public List<String> daftarKategori() throws DaoException {
        periksaKoneksi();
        Set<String> kategori = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Barang b : data.values()) kategori.add(b.getKategori());
        return new ArrayList<>(kategori);
    }

    // ---------- bantuan ----------

    private static String kunci(String kode) { return kode.trim().toUpperCase(Locale.ROOT); }

    private void periksaKoneksi() throws DaoException {
        if (koneksiPutus)
            throw new DaoException(Jenis.KONEKSI, "Penyimpanan memori tidak dapat diakses (simulasi koneksi putus).", null);
    }

    private static DaoException tidakDitemukan(String kode) {
        return new DaoException(Jenis.TIDAK_DITEMUKAN,
                "Barang " + kode + " tidak ditemukan (mungkin sudah dihapus).", null);
    }
}