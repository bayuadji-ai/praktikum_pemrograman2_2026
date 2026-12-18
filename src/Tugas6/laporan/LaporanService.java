package Tugas6.laporan;

import Tugas6.dao.BarangDAO;
import Tugas6.dao.DaoException;
import Tugas6.model.Barang;

import java.time.LocalDateTime;
import java.util.List;

/** Menyusun laporan dari data yang diambil lewat BarangDAO (tidak tahu JDBC maupun memori). */
public class LaporanService {
    private final BarangDAO dao;

    public LaporanService(BarangDAO dao) {
        this.dao = dao;
    }

    public List<String> kategoriTersedia() throws DaoException {
        return dao.daftarKategori();
    }

    /** kategori null atau {@link LaporanInventaris#SEMUA} berarti semua kategori. */
    public LaporanInventaris buat(String kategori) throws DaoException {
        boolean semua = kategori == null || kategori.equals(LaporanInventaris.SEMUA);
        List<Barang> data = semua ? dao.semua() : dao.perKategori(kategori);
        return new LaporanInventaris("Laporan Inventaris Barang", LocalDateTime.now(),
                semua ? LaporanInventaris.SEMUA : kategori, data);
    }
}