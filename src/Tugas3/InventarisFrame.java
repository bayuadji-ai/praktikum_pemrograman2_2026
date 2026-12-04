package Tugas3;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class InventarisFrame extends JFrame {
    private final InventarisService service;
    private final BarangTableModel model;
    private final JTable tabel;

    private final JTextField txtKode = new JTextField(15);
    private final JTextField txtNama = new JTextField(15);
    private final JComboBox<String> cmbKategori =
            new JComboBox<>(new String[]{"Elektronik", "Alat Tulis", "Perabot", "Kebersihan"});
    private final JTextField txtJumlah = new JTextField(15);
    private final JTextField txtHarga = new JTextField(15);
    private final JLabel lblStatus = new JLabel();

    public InventarisFrame(InventarisService service) {
        super("Inventaris Barang - Tugas 3");
        this.service = service;
        this.model = new BarangTableModel(service);
        this.tabel = new JTable(model);

        // ---- tabel
        tabel.setAutoCreateRowSorter(true); // klik header = urutkan
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        DefaultTableCellRenderer rupiah = new DefaultTableCellRenderer() {
            @Override protected void setValue(Object v) { setText(rp((Double) v)); }
        };
        rupiah.setHorizontalAlignment(SwingConstants.RIGHT);
        tabel.getColumnModel().getColumn(4).setCellRenderer(rupiah);
        tabel.getColumnModel().getColumn(5).setCellRenderer(rupiah);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiFormDariTabel();
        });
        model.addTableModelListener(e -> SwingUtilities.invokeLater(this::updateStatus));

        // ---- form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Data Barang"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        String[] label = {"Kode", "Nama", "Kategori", "Jumlah", "Harga (Rp)"};
        JComponent[] input = {txtKode, txtNama, cmbKategori, txtJumlah, txtHarga};
        for (int i = 0; i < label.length; i++) {
            g.gridx = 0; g.gridy = i; form.add(new JLabel(label[i]), g);
            g.gridx = 1; g.fill = GridBagConstraints.HORIZONTAL; form.add(input[i], g);
            g.fill = GridBagConstraints.NONE;
        }
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersihkan = new JButton("Bersihkan");
        JPanel tombol = new JPanel(new GridLayout(2, 2, 5, 5));
        tombol.add(btnTambah); tombol.add(btnUbah); tombol.add(btnHapus); tombol.add(btnBersihkan);
        g.gridx = 0; g.gridy = label.length; g.gridwidth = 2; g.fill = GridBagConstraints.HORIZONTAL;
        form.add(tombol, g);
        g.gridy++; g.weighty = 1; form.add(Box.createGlue(), g);

        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersihkan.addActionListener(e -> bersihkan());

        // ---- susun
        JPanel isi = new JPanel(new BorderLayout(10, 10));
        isi.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        isi.add(form, BorderLayout.WEST);
        isi.add(new JScrollPane(tabel), BorderLayout.CENTER);
        isi.add(lblStatus, BorderLayout.SOUTH);
        setContentPane(isi);

        updateStatus();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 500);
        setLocationRelativeTo(null);
    }

    // ================= aksi =================

    private void tambah() {
        Barang b = bacaForm();
        if (b == null) return;
        try {
            int i = model.tambah(b);
            pilihBaris(i);
            info("Barang " + b.getKode() + " berhasil ditambahkan.");
        } catch (ValidasiException ex) {
            tolak(ex);
        }
    }

    private void ubah() {
        int i = barisTerpilih();
        if (i < 0) { warn("Pilih dulu baris yang mau diubah."); return; }
        Barang b = bacaForm();
        if (b == null) return;
        try {
            model.ubah(i, b);
            pilihBaris(i);
            info("Barang " + b.getKode() + " berhasil diubah.");
        } catch (ValidasiException ex) {
            tolak(ex);
        }
    }

    private void hapus() {
        int i = barisTerpilih();
        if (i < 0) { warn("Pilih dulu baris yang mau dihapus."); return; }
        Barang b = model.getBarang(i);
        Object[] opsi = {"Hapus", "Batal"};
        int jawab = JOptionPane.showOptionDialog(this,
                "Yakin hapus " + b.getKode() + " - " + b.getNama() + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE,
                null, opsi, opsi[1]); // default Batal
        if (jawab != 0) return;
        model.hapus(i);
        bersihkan();
        info("Barang " + b.getKode() + " berhasil dihapus.");
    }

    private void bersihkan() {
        tabel.clearSelection();
        txtKode.setText(""); txtNama.setText(""); txtJumlah.setText(""); txtHarga.setText("");
        cmbKategori.setSelectedIndex(0);
        txtKode.requestFocus();
    }

    // ================= bantuan =================

    private Barang bacaForm() {
        try {
            return InventarisService.dariInput(txtKode.getText(), txtNama.getText(),
                    (String) cmbKategori.getSelectedItem(), txtJumlah.getText(), txtHarga.getText());
        } catch (ValidasiException ex) {
            tolak(ex);
            return null;
        }
    }

    private void tolak(ValidasiException ex) {
        JTextField f = switch (ex.getField()) {
            case "kode" -> txtKode;
            case "nama" -> txtNama;
            case "jumlah" -> txtJumlah;
            default -> txtHarga;
        };
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Ditolak", JOptionPane.ERROR_MESSAGE);
        f.requestFocus();
        f.selectAll();
    }

    // indeks VIEW (yang keliatan) -> indeks MODEL (di list). Wajib karena tabel bisa diurutkan.
    private int barisTerpilih() {
        int v = tabel.getSelectedRow();
        return v < 0 ? -1 : tabel.convertRowIndexToModel(v);
    }

    private void pilihBaris(int iModel) {
        int v = tabel.convertRowIndexToView(iModel);
        tabel.setRowSelectionInterval(v, v);
        tabel.scrollRectToVisible(tabel.getCellRect(v, 0, true));
    }

    private void isiFormDariTabel() {
        int i = barisTerpilih();
        if (i < 0) return;
        Barang b = model.getBarang(i);
        txtKode.setText(b.getKode());
        txtNama.setText(b.getNama());
        cmbKategori.setSelectedItem(b.getKategori());
        txtJumlah.setText(String.valueOf(b.getJumlah()));
        txtHarga.setText(BigDecimal.valueOf(b.getHarga()).stripTrailingZeros().toPlainString());
    }

    private void updateStatus() {
        lblStatus.setText("Jumlah barang: " + service.jumlah()
                + "   |   Total nilai persediaan: " + rp(service.totalNilai()));
    }

    private void info(String s) { JOptionPane.showMessageDialog(this, s, "Berhasil", JOptionPane.INFORMATION_MESSAGE); }
    private void warn(String s) { JOptionPane.showMessageDialog(this, s, "Peringatan", JOptionPane.WARNING_MESSAGE); }

    private static String rp(double v) {
        return "Rp " + new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.forLanguageTag("id-ID"))).format(v);
    }
}
