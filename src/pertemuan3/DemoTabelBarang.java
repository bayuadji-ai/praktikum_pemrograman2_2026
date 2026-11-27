package pertemuan3;

import java.awt.BorderLayout;
import java.util.Arrays;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;

public class DemoTabelBarang {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(DemoTabelBarang::tampilkan);
    }

    private static void tampilkan() {
        BarangTableModel model = new BarangTableModel();
        model.setData(Arrays.asList(
                new Barang(101L, "Buku tulis", 20),
                new Barang(102L, "Pensil", 5),
                new Barang(103L, "Penghapus", 12)
        ));

        JTable tabel = new JTable(model);
        tabel.setAutoCreateRowSorter(true);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JLabel status = new JLabel("Pilih baris, lalu tekan Lihat pilihan.");
        JButton lihat = new JButton("Lihat pilihan");

        lihat.addActionListener(event -> {
            int barisView = tabel.getSelectedRow();
            if (barisView < 0) {
                status.setText("Pilih satu barang terlebih dahulu.");
                return;
            }
            int barisModel = tabel.convertRowIndexToModel(barisView);
            Barang terpilih = model.getBarang(barisModel);
            status.setText("ID: " + terpilih.getId() + " | Nama: " + terpilih.getNama());
        });

        JPanel bawah = new JPanel(new BorderLayout(8, 8));
        bawah.add(status, BorderLayout.CENTER);
        bawah.add(lihat, BorderLayout.EAST);

        JFrame frame = new JFrame("Daftar Barang di Memori");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new JScrollPane(tabel), BorderLayout.CENTER);
        frame.add(bawah, BorderLayout.SOUTH);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
