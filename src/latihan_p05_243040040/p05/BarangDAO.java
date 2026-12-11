package latihan_p05_243040040.p05;

import java.sql.*;
import java.util.*;

/**
 * DAO untuk tabel barang: tambah, semua, ubah, hapus, simulasiRollback.
 * Sesuai Gambar 1 dan Gambar 2 Modul 12.
 */
public class BarangDAO {
    private void valid(String nama, int stok) {
        if (nama == null || nama.isBlank() || nama.length() > 100
                || stok < 0) throw new IllegalArgumentException("Data salah");
    }

    public int tambah(String nama, int stok) throws SQLException {
        valid(nama, stok);
        try (Connection c = Db.buka();
             PreparedStatement p = c.prepareStatement(
                     "INSERT INTO barang(nama,stok) VALUES (?,?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, nama.trim()); p.setInt(2, stok);
            p.executeUpdate();
            try (ResultSet r = p.getGeneratedKeys()) {
                if (r.next()) return r.getInt(1);
                throw new SQLException("ID tidak tersedia");
            }
        }
    }

    public List<Object[]> semua() throws SQLException {
        List<Object[]> hasil = new ArrayList<>();
        try (Connection c = Db.buka();
             PreparedStatement p = c.prepareStatement(
                     "SELECT id,nama,stok FROM barang ORDER BY id");
             ResultSet r = p.executeQuery()) {
            while (r.next()) hasil.add(new Object[]{r.getInt(1),
                    r.getString(2), r.getInt(3)});
        }
        return hasil;
    }

    public void ubah(int id, String nama, int stok) throws SQLException {
        valid(nama, stok);
        try (Connection c = Db.buka(); PreparedStatement p = c.prepareStatement(
                "UPDATE barang SET nama=?,stok=? WHERE id=?")) {
            p.setString(1, nama.trim()); p.setInt(2, stok); p.setInt(3, id);
            if (p.executeUpdate() != 1) throw new SQLException("ID tidak ada");
        }
    }

    public void hapus(int id) throws SQLException {
        try (Connection c = Db.buka(); PreparedStatement p = c.prepareStatement(
                "DELETE FROM barang WHERE id=?")) {
            p.setInt(1, id);
            if (p.executeUpdate() != 1) throw new SQLException("ID tidak ada");
        }
    }

    public void simulasiRollback(int id) throws SQLException {
        try (Connection c = Db.buka()) {
            c.setAutoCommit(false);
            try (PreparedStatement p = c.prepareStatement(
                    "UPDATE barang SET stok=stok+1 WHERE id=?")) {
                p.setInt(1, id);
                if (p.executeUpdate() != 1) throw new SQLException("ID tidak ada");
            } finally {
                c.rollback(); // latihan pembatalan, tidak melakukan commit
            }
        }
    }
}
