package Tugas3;

import javax.swing.table.AbstractTableModel;

public class BarangTableModel extends AbstractTableModel {
    private final String[] kolom = {"Kode", "Nama", "Kategori", "Jumlah", "Harga", "Nilai Persediaan"};
    private final Class<?>[] tipe = {String.class, String.class, String.class, Integer.class, Double.class, Double.class};
    private final InventarisService service;

    public BarangTableModel(InventarisService service) { this.service = service; }

    @Override public int getRowCount() { return service.jumlah(); }
    @Override public int getColumnCount() { return kolom.length; }
    @Override public String getColumnName(int c) { return kolom[c]; }
    @Override public Class<?> getColumnClass(int c) { return tipe[c]; } // biar sorting angka bener
    @Override public boolean isCellEditable(int r, int c) { return false; } // edit wajib lewat form

    @Override
    public Object getValueAt(int r, int c) {
        Barang b = service.get(r);
        switch (c) {
            case 0: return b.getKode();
            case 1: return b.getNama();
            case 2: return b.getKategori();
            case 3: return b.getJumlah();
            case 4: return b.getHarga();
            default: return b.getNilaiPersediaan();
        }
    }

    public Barang getBarang(int r) { return service.get(r); }

    // Semua perubahan lewat sini supaya event fireTable... selalu terkirim ke JTable
    public int tambah(Barang b) throws ValidasiException {
        int i = service.tambah(b);
        fireTableRowsInserted(i, i);
        return i;
    }

    public void ubah(int i, Barang b) throws ValidasiException {
        service.ubah(i, b);
        fireTableRowsUpdated(i, i);
    }

    public void hapus(int i) {
        service.hapus(i);
        fireTableRowsDeleted(i, i);
    }
}
