package Tugas4;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BarangDAO {
    private static final String SELECT = "SELECT kode, nama, kategori, jumlah, harga FROM barang";

    public List<Barang> semua() throws SQLException {
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(SELECT + " ORDER BY kode");
             ResultSet rs = ps.executeQuery()) {
            return baca(rs);
        }
    }

    public List<Barang> cari(String kata) throws SQLException {
        String sql = SELECT + " WHERE kode LIKE ? OR nama LIKE ? ORDER BY kode";
        String aman = kata.trim().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        String pola = "%" + aman + "%";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            try (ResultSet rs = ps.executeQuery()) {
                return baca(rs);
            }
        }
    }

    public void tambah(Barang b) throws SQLException {
        String sql = "INSERT INTO barang (kode, nama, kategori, jumlah, harga) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, b);
            ps.executeUpdate();
        }
    }

    public void ubah(String kodeLama, Barang b) throws SQLException {
        String sql = "UPDATE barang SET kode = ?, nama = ?, kategori = ?, jumlah = ?, harga = ? WHERE kode = ?";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, b);
            ps.setString(6, kodeLama);
            if (ps.executeUpdate() == 0)
                throw new SQLException("Barang " + kodeLama + " tidak ditemukan (mungkin sudah dihapus).");
        }
    }

    public void hapus(String kode) throws SQLException {
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement("DELETE FROM barang WHERE kode = ?")) {
            ps.setString(1, kode);
            if (ps.executeUpdate() == 0)
                throw new SQLException("Barang " + kode + " tidak ditemukan (mungkin sudah dihapus).");
        }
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