package Tugas5.dao;

/** Kegagalan akses data yang tidak bergantung pada teknologi penyimpanan (JDBC, memori, dll). */
public class DaoException extends Exception {

    public enum Jenis { DUPLIKAT, TIDAK_DITEMUKAN, KONEKSI, LAINNYA }

    private final Jenis jenis;

    public DaoException(Jenis jenis, String pesan, Throwable sebab) {
        super(pesan, sebab);
        this.jenis = jenis;
    }

    public Jenis getJenis() { return jenis; }
}