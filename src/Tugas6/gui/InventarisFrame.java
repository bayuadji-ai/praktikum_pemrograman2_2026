package Tugas6.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;
import Tugas6.dao.BarangDAO;
import Tugas6.dao.DaoException;
import Tugas6.model.Barang;
import Tugas6.service.InventarisService;
import Tugas6.service.ValidasiException;
import Tugas6.laporan.LaporanInventaris; 
import Tugas6.laporan.LaporanService;
import Tugas6.laporan.PratinjauDialog;

public class InventarisFrame extends JFrame {
    private final BarangDAO dao;
    private final LaporanService laporanService;
    private final BarangTableModel model = new BarangTableModel();
    private final JTable tabel = new JTable(model);

    private final JTextField txtKode = new JTextField(15);
    private final JTextField txtNama = new JTextField(15);
    private final JComboBox<String> cmbKategori =
            new JComboBox<>(new String[]{"Elektronik", "Alat Tulis", "Perabot", "Kebersihan"});
    private final JTextField txtJumlah = new JTextField(15);
    private final JTextField txtHarga = new JTextField(15);
    private final JTextField txtCari = new JTextField(20);
    private final JLabel lblStatus = new JLabel();
    private final JComboBox<String> cmbLaporan = new JComboBox<>(new String[]{LaporanInventaris.SEMUA});

    public InventarisFrame(BarangDAO dao) {
        super("Inventaris Barang - Tugas 6 (DAO: " + dao.getClass().getSimpleName() + ")");
        this.dao = dao;
        this.laporanService = new LaporanService(dao);

        // ---- tabel
        tabel.setAutoCreateRowSorter(true);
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

        // ---- panel cari 
        JButton btnCari = new JButton("Cari");
        JButton btnSemua = new JButton("Tampilkan Semua");
        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelCari.add(new JLabel("Cari kode/nama:"));
        panelCari.add(txtCari);
        panelCari.add(btnCari);
        panelCari.add(btnSemua);

        JPanel kanan = new JPanel(new BorderLayout(5, 5));
        kanan.add(panelCari, BorderLayout.NORTH);
        kanan.add(new JScrollPane(tabel), BorderLayout.CENTER);

        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersihkan.addActionListener(e -> bersihkan());
        btnCari.addActionListener(e -> muatData());
        txtCari.addActionListener(e -> muatData()); // Enter di kotak cari
        btnSemua.addActionListener(e -> { txtCari.setText(""); muatData(); });

        // ---- susun
        JPanel isi = new JPanel(new BorderLayout(10, 10));
        isi.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        isi.add(form, BorderLayout.WEST);
        isi.add(kanan, BorderLayout.CENTER);
             JButton btnLaporan = new JButton("Pratinjau & Cetak...");
        btnLaporan.addActionListener(e -> laporan());
        JPanel panelLaporan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        panelLaporan.add(new JLabel("Laporan kategori:"));
        panelLaporan.add(cmbLaporan);
        panelLaporan.add(btnLaporan);
        JPanel bawah = new JPanel(new BorderLayout(10, 0));
        bawah.add(lblStatus, BorderLayout.CENTER);
        bawah.add(panelLaporan, BorderLayout.EAST);
        isi.add(bawah, BorderLayout.SOUTH);
        setContentPane(isi);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 520);
        setLocationRelativeTo(null);
    }

    // ================= ambil data dari DB =================
    public boolean muatData() {
        String kata = txtCari.getText().trim();
        try {
            List<Barang> hasil = kata.isEmpty() ? dao.semua() : dao.cari(kata);
            model.setData(hasil);
            updateStatus(kata);
            segarkanKategoriLaporan();
            return true;
        } catch (DaoException ex) {
            model.setData(List.of()); // jangan tampilkan data lama seolah-olah masih valid
            lblStatus.setText("Gagal memuat data dari basis data.");
            error(InventarisService.pesanError(ex));
            return false;
        }
    }

    // ================= aksi =================

    private void laporan() {
        LaporanInventaris lap;
        try {
            lap = laporanService.buat((String) cmbLaporan.getSelectedItem());
        } catch (DaoException ex) {
            error(InventarisService.pesanError(ex));
            return;
        }
        new PratinjauDialog(this, lap).setVisible(true);
    }

    /** Mengisi pilihan kategori laporan dari data (lewat DAO); pilihan sebelumnya dipertahankan. */
    private void segarkanKategoriLaporan() {
        Object dipilih = cmbLaporan.getSelectedItem();
        try {
            List<String> kategori = laporanService.kategoriTersedia();
            cmbLaporan.removeAllItems();
            cmbLaporan.addItem(LaporanInventaris.SEMUA);
            for (String k : kategori) cmbLaporan.addItem(k);
            if (dipilih != null) cmbLaporan.setSelectedItem(dipilih);
        } catch (DaoException ex) {
            // kesalahan akses data sudah dilaporkan oleh muatData; pilihan lama dibiarkan
        }
    }

    private void tambah() {
        Barang b = bacaForm();
        if (b == null) return;
        try {
            dao.simpan(b);
        } catch (DaoException ex) {
            error(InventarisService.pesanError(ex)); 
            return;
        }
        txtCari.setText("");
        muatData();
        pilihKode(b.getKode());
        info("Barang " + b.getKode() + " berhasil ditambahkan.");
    }

    private void ubah() {
        int i = barisTerpilih();
        if (i < 0) { warn("Pilih dulu baris yang mau diubah."); return; }
        Barang b = bacaForm();
        if (b == null) return;
        String kodeLama = model.getBarang(i).getKode();
        try {
            dao.ubah(kodeLama, b);
        } catch (DaoException ex) {
            error(InventarisService.pesanError(ex));
            return;
        }
        muatData();
        pilihKode(b.getKode());
        info("Barang " + b.getKode() + " berhasil diubah.");
    }

    private void hapus() {
        int i = barisTerpilih();
        if (i < 0) { warn("Pilih dulu baris yang mau dihapus."); return; }
        Barang b = model.getBarang(i);
        Object[] opsi = {"Hapus", "Batal"};
        int jawab = JOptionPane.showOptionDialog(this,
                "Yakin hapus " + b.getKode() + " - " + b.getNama() + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE,
                null, opsi, opsi[1]);
        if (jawab != 0) return;
        try {
            dao.hapus(b.getKode());
        } catch (DaoException ex) {
            error(InventarisService.pesanError(ex));
            return;
        }
        bersihkan();
        muatData();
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
            JTextField f = switch (ex.getField()) {
                case "kode" -> txtKode;
                case "nama" -> txtNama;
                case "jumlah" -> txtJumlah;
                default -> txtHarga;
            };
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Ditolak", JOptionPane.ERROR_MESSAGE);
            f.requestFocus();
            f.selectAll();
            return null;
        }
    }

    private int barisTerpilih() {
        int v = tabel.getSelectedRow();
        return v < 0 ? -1 : tabel.convertRowIndexToModel(v);
    }

    private void pilihKode(String kode) {
        int m = model.cariBaris(kode);
        if (m < 0) return;
        int v = tabel.convertRowIndexToView(m);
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

    private void updateStatus(String kata) {
        double total = 0;
        for (Barang b : model.getData()) total += b.getNilaiPersediaan();
        String ket = kata.isEmpty() ? "Jumlah barang: " : "Hasil pencarian \"" + kata + "\": ";
        lblStatus.setText(ket + model.getRowCount() + "   |   Total nilai persediaan: " + rp(total));
    }

    private void info(String s) { JOptionPane.showMessageDialog(this, s, "Berhasil", JOptionPane.INFORMATION_MESSAGE); }
    private void warn(String s) { JOptionPane.showMessageDialog(this, s, "Peringatan", JOptionPane.WARNING_MESSAGE); }
    private void error(String s) { JOptionPane.showMessageDialog(this, s, "Kesalahan Basis Data", JOptionPane.ERROR_MESSAGE); }

    private static String rp(double v) {
        return "Rp " + new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.forLanguageTag("id-ID"))).format(v);
    }
}
