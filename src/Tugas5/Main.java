package Tugas5;

import Tugas5.dao.BarangDAO;
import Tugas5.dao.InMemoryBarangDAO;
import Tugas5.dao.JdbcBarangDAO;
import Tugas5.dao.Koneksi;
import Tugas5.gui.InventarisFrame;
import Tugas5.model.Barang;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.util.List;

/**
 * Satu-satunya tempat yang memilih implementasi DAO.
 * Argumen "jdbc" atau "memori" memilih langsung; tanpa argumen, muncul dialog pilihan.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String mode = args.length > 0 ? args[0].toLowerCase() : tanyaMode();
            BarangDAO dao;
            if (mode.equals("jdbc")) {
                dao = new JdbcBarangDAO(new Koneksi());
            } else if (mode.equals("memori")) {
                dao = new InMemoryBarangDAO(dataContoh());
            } else {
                System.err.println("Mode tidak dikenal: " + mode + " (pakai: jdbc atau memori)");
                return;
            }
            InventarisFrame frame = new InventarisFrame(dao);
            frame.setVisible(true);
            frame.muatData();
        });
    }

    private static String tanyaMode() {
        Object[] opsi = {"JDBC (MySQL)", "Lokal (In-Memory)"};
        int pilih = JOptionPane.showOptionDialog(null, "Pilih sumber penyimpanan data:",
                "Mode Penyimpanan DAO", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, opsi, opsi[0]);
        if (pilih < 0) System.exit(0); // dialog ditutup
        return pilih == 0 ? "jdbc" : "memori";
    }

    // Ganti isinya dengan data di sql/schema.sql kalau mau tampilan awal identik dengan mode jdbc.
    private static List<Barang> dataContoh() {
        return List.of(
                new Barang("ELK-001", "Kabel HDMI 2m", "Elektronik", 15, 45000),
                new Barang("ATK-001", "Pulpen Gel Hitam", "Alat Tulis", 120, 3500),
                new Barang("PRB-001", "Kursi Lipat", "Perabot", 8, 175000),
                new Barang("KBR-001", "Sabun Cuci Tangan 500ml", "Kebersihan", 30, 18500));
    }
}