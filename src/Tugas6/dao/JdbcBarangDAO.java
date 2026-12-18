package Tugas6.dao;

import Tugas6.dao.DaoException.Jenis;
import Tugas6.model.Barang;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class JdbcBarangDAO implements BarangDAO {
    private static final String SELECT = "SELECT kode, nama, kategori, jumlah, harga FROM barang";

    private final Koneksi koneksi;

    public JdbcBarangDAO(Koneksi koneksi) {
        this.koneksi = Objects.requireNonNull(koneksi);
    }

    @Override
    public List<Barang> semua() throws DaoException {
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement(SELECT + " ORDER BY kode");
             ResultSet rs = ps.executeQuery()) {
            return baca(rs);
        } catch (SQLException e) {
            throw terjemah(e);
        }
    }

    @Override
    public List<Barang> cari(String kata) throws DaoException {
        String sql = SELECT + " WHERE kode LIKE ? OR nama LIKE ? ORDER BY kode";
        String aman = kata.trim().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        String pola = "%" + aman + "%";
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            try (ResultSet rs = ps.executeQuery()) {
                return baca(rs);
            }
        } catch (SQLException e) {
            throw terjemah(e);
        }
    }


        @Override
    public List<Barang> perKategori(String kategori) throws DaoException {
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement(SELECT + " WHERE kategori = ? ORDER BY kode")) {
            ps.setString(1, kategori.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return baca(rs);
            }
        } catch (SQLException e) {
            throw terjemah(e);
        }
    }

    @Override
    public List<String> daftarKategori() throws DaoException {
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement("SELECT DISTINCT kategori FROM barang ORDER BY kategori");
             ResultSet rs = ps.executeQuery()) {
            List<String> hasil = new ArrayList<>();
            while (rs.next()) hasil.add(rs.getString(1));
            return hasil;
        } catch (SQLException e) {
            throw terjemah(e);
        }
    }

    @Override
    public Optional<Barang> cariByKode(String kode) throws DaoException {
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement(SELECT + " WHERE kode = ?")) {
            ps.setString(1, kode.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                List<Barang> hasil = baca(rs);
                return hasil.isEmpty() ? Optional.empty() : Optional.of(hasil.get(0));
            }
        } catch (SQLException e) {
            throw terjemah(e);
        }
    }

    @Override
    public void simpan(Barang b) throws DaoException {
        String sql = "INSERT INTO barang (kode, nama, kategori, jumlah, harga) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, b);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw terjemah(e);
        }
    }

    @Override
    public void ubah(String kodeLama, Barang b) throws DaoException {
        String sql = "UPDATE barang SET kode = ?, nama = ?, kategori = ?, jumlah = ?, harga = ? WHERE kode = ?";
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, b);
            ps.setString(6, kodeLama);
            if (ps.executeUpdate() == 0) throw tidakDitemukan(kodeLama);
        } catch (SQLException e) {
            throw terjemah(e);
        }
    }

    @Override
    public void hapus(String kode) throws DaoException {
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement("DELETE FROM barang WHERE kode = ?")) {
            ps.setString(1, kode);
            if (ps.executeUpdate() == 0) throw tidakDitemukan(kode);
        } catch (SQLException e) {
            throw terjemah(e);
        }
    }

    // ---------- bantuan ----------

    private static DaoException tidakDitemukan(String kode) {
        return new DaoException(Jenis.TIDAK_DITEMUKAN,
                "Barang " + kode + " tidak ditemukan (mungkin sudah dihapus).", null);
    }

    /** Menerjemahkan SQLException ke jenis kegagalan yang tidak bergantung pada JDBC. */
    private static DaoException terjemah(SQLException e) {
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        if (e.getErrorCode() == 1062) return new DaoException(Jenis.DUPLIKAT, e.getMessage(), e);
        if (state.startsWith("08")) return new DaoException(Jenis.KONEKSI, e.getMessage(), e);
        return new DaoException(Jenis.LAINNYA, e.getMessage(), e);
    }

    private void isiParameter(PreparedStatement ps, Barang b) throws SQLException {
        ps.setString(1, b.getKode());
        ps.setString(2, b.getNama());
        ps.setString(3, b.getKategori());
        ps.setInt(4, b.getJumlah());
        ps.setBigDecimal(5, BigDecimal.valueOf(b.getHarga()));
    }

    private List<Barang> baca(ResultSet rs) throws SQLException {
        List<Barang> hasil = new ArrayList<>();
        while (rs.next()) {
            hasil.add(new Barang(
                    rs.getString("kode"),
                    rs.getString("nama"),
                    rs.getString("kategori"),
                    rs.getInt("jumlah"),
                    rs.getBigDecimal("harga").doubleValue()));
        }
        return hasil;
    }
}