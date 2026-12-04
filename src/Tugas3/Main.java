package Tugas3;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            InventarisService service = new InventarisService();
            service.isiDataAwal();
            new InventarisFrame(service).setVisible(true);
        });
    }
}
