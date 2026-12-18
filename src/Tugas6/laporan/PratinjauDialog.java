package Tugas6.laporan;

import javax.swing.*;
import java.awt.*;
import java.awt.print.PageFormat;

/** Pratinjau laporan: halaman digambar oleh LaporanPrintable yang sama dengan yang dipakai untuk mencetak. */
public class PratinjauDialog extends JDialog {
    private static final int[] ZOOM = {60, 80, 100, 125};

    private final LaporanPrintable printable;
    private final PageFormat pf = LaporanPrintable.halamanA4();
    private final int jumlahHalaman;
    private int halaman = 0;
    private double skala = 0.8;

    private final HalamanPanel panel = new HalamanPanel();
    private final JLabel lblHalaman = new JLabel();
    private final JLabel lblStatus = new JLabel(" ");
    private final JButton btnSebelum = new JButton("< Sebelumnya");
    private final JButton btnBerikut = new JButton("Berikutnya >");

    public PratinjauDialog(Frame pemilik, LaporanInventaris laporan) {
        super(pemilik, "Pratinjau Laporan Inventaris", true);
        this.printable = new LaporanPrintable(laporan);
        this.jumlahHalaman = printable.jumlahHalaman(pf);

        JComboBox<String> cmbZoom = new JComboBox<>();
        for (int z : ZOOM) cmbZoom.addItem(z + "%");
        cmbZoom.setSelectedItem("80%");
        cmbZoom.addActionListener(e -> {
            String t = (String) cmbZoom.getSelectedItem();
            skala = Integer.parseInt(t.replace("%", "")) / 100.0;
            panel.revalidate();
            panel.repaint();
        });

        JButton btnCetak = new JButton("Cetak...");
        JButton btnTutup = new JButton("Tutup");
        btnSebelum.addActionListener(e -> pindah(-1));
        btnBerikut.addActionListener(e -> pindah(+1));
        btnCetak.addActionListener(e -> cetak());
        btnTutup.addActionListener(e -> dispose());

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.add(btnSebelum);
        bar.add(lblHalaman);
        bar.add(btnBerikut);
        bar.add(new JLabel("   Perbesaran:"));
        bar.add(cmbZoom);
        bar.add(Box.createHorizontalStrut(20));
        bar.add(btnCetak);
        bar.add(btnTutup);

        if (laporan.kosong()) {
            btnCetak.setEnabled(false);
            lblStatus.setText("Tidak ada data untuk parameter \"" + laporan.getParameter()
                    + "\". Laporan kosong tidak dapat dicetak.");
        }

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBorder(BorderFactory.createEmptyBorder(4, 10, 6, 10));
        bawah.add(lblStatus, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(bar, BorderLayout.NORTH);
        add(new JScrollPane(panel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
        perbaruiNavigasi();
        setSize(760, Math.min(820, Toolkit.getDefaultToolkit().getScreenSize().height - 80));
        setLocationRelativeTo(pemilik);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void pindah(int arah) {
        halaman = Math.max(0, Math.min(jumlahHalaman - 1, halaman + arah));
        perbaruiNavigasi();
        panel.repaint();
    }

    private void perbaruiNavigasi() {
        lblHalaman.setText("Halaman " + (halaman + 1) + " dari " + jumlahHalaman);
        btnSebelum.setEnabled(halaman > 0);
        btnBerikut.setEnabled(halaman < jumlahHalaman - 1);
    }

    private void cetak() {
        CetakLaporan.Hasil hasil = CetakLaporan.cetak(printable, pf);
        lblStatus.setText(hasil.pesan());
        if (hasil.status() == CetakLaporan.Status.GAGAL) {
            JOptionPane.showMessageDialog(this, hasil.pesan(), "Cetak Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Panel yang menggambar satu halaman pada skala tertentu. */
    private final class HalamanPanel extends JPanel {
        private static final int TEPI = 20;

        HalamanPanel() { setBackground(new Color(110, 110, 110)); }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension((int) (pf.getWidth() * skala) + 2 * TEPI, (int) (pf.getHeight() * skala) + 2 * TEPI);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int pw = (int) (pf.getWidth() * skala), ph = (int) (pf.getHeight() * skala);
            int ox = Math.max(TEPI, (getWidth() - pw) / 2);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setColor(Color.WHITE);
                g2.fillRect(ox, TEPI, pw, ph);
                g2.translate(ox, TEPI);
                g2.scale(skala, skala);
                g2.setClip(0, 0, (int) pf.getWidth(), (int) pf.getHeight());
                printable.print(g2, pf, halaman);
            } finally {
                g2.dispose();
            }
        }
    }
}