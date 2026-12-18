package Tugas6.dao;

import Tugas6.model.Barang;

import java.util.List;
import java.util.Optional;

/**
 * Kontrak akses data barang. Semua implementasi wajib berperilaku sama:
 * <ul>
 *   <li>{@link #simpan}: DUPLIKAT bila kode sudah dipakai.</li>
 *   <li>{@link #ubah}: TIDAK_DITEMUKAN bila kodeLama tidak ada; DUPLIKAT bila kode baru
 *       dipakai barang lain.</li>
 *   <li>{@link #hapus}: TIDAK_DITEMUKAN bila kode tidak ada.</li>
 *   <li>{@link #cariByKode}: Optional kosong bila tidak ada (bukan exception).</li>
 *   <li>{@link #semua} dan {@link #cari}: daftar kosong bila tidak ada hasil, urut menurut kode.</li>
 *   <li>Semua method boleh melempar KONEKSI (sumber data tidak terjangkau) atau LAINNYA.</li>
 * </ul>
 */
public interface BarangDAO {
    void simpan(Barang barang) throws DaoException;

    void ubah(String kodeLama, Barang barang) throws DaoException;

    void hapus(String kode) throws DaoException;

    Optional<Barang> cariByKode(String kode) throws DaoException;

    List<Barang> semua() throws DaoException;

    /** Mencari barang yang kode ATAU namanya mengandung kata (tanpa membedakan huruf besar/kecil). */
    List<Barang> cari(String kata) throws DaoException;

        /** Barang pada satu kategori (tanpa membedakan huruf besar/kecil), urut menurut kode. */
    List<Barang> perKategori(String kategori) throws DaoException;

    /** Kategori yang dipakai data, tanpa duplikat, urut abjad. */
    List<String> daftarKategori() throws DaoException;

}