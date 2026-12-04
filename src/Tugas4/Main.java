package Tugas4;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            InventarisFrame frame = new InventarisFrame(new BarangDAO());
            frame.setVisible(true);
            frame.muatData(); 
        });
    }
}