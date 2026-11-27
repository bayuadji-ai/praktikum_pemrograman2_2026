package pertemuan3.p10;

import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class Main {

    static void tampil() {
        Object[][] data = {
            {1, "Buku", 100},
            {2, "Pensil", 20},
            {3, "Penghapus", 3}
        };

        String[] namaKolom = {"ID", "Nama", "Stok"};

        DefaultTableModel model = new DefaultTableModel(data, namaKolom) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                switch (columnIndex) {
                    case 0:
                        return Integer.class;
                    case 1: 
                        return String.class;
                    case 2:
                        return Integer.class;
                    default:
                        return Object.class;
                }
            }
        };

        JTable tabel = new JTable(model);
        tabel.setAutoCreateRowSorter(true);

        JButton lihat = new JButton("Lihat ID");
        JFrame f = new JFrame("Daftar Barang");

        lihat.addActionListener(e -> {
            int viewRow = tabel.getSelectedRow();
            if (viewRow < 0) {
                return;
            }
            int modelRow = tabel.convertRowIndexToModel(viewRow);
            Object id = model.getValueAt(modelRow, 0);
            JOptionPane.showMessageDialog(f, "ID terpilih: " + id);
        });

        f.add(new JScrollPane(tabel), BorderLayout.CENTER);
        f.add(lihat, BorderLayout.SOUTH);
        f.setSize(500, 300);
        f.setLocationRelativeTo(null);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::tampil);
    }
}