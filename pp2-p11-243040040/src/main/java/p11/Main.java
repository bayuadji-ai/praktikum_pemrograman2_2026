package p11;

import java.sql.*;

public class Main {
    public static void main(String[] args) {
        String sql = "SELECT nama, stok FROM barang "
                + "WHERE stok < ? ORDER BY id";
        try (Connection c = Db.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, 5);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    System.out.println(rs.getString("nama") + " "
                            + rs.getInt("stok"));
            }
        } catch (SQLException e) {
            System.err.println("Query gagal; SQLState=" + e.getSQLState());
            System.err.println(e.getErrorCode() + " : " + e.getMessage());
        } catch (IllegalStateException e) {
            System.err.println(e.getMessage());
        }
    }
}