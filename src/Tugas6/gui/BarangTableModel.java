package Tugas6.gui;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

import Tugas6.model.Barang;

public class BarangTableModel extends AbstractTableModel {
    private final String[] kolom = {"Kode", "Nama", "Kategori", "Jumlah", "Harga", "Nilai Persediaan"};
    private final Class<?>[] tipe = {String.class, String.class, String.class, Integer.class, Double.class, Double.class};
    private List<Barang> data = new ArrayList<>();

    public void setData(List<Barang> baru) {
        this.data = new ArrayList<>(baru);
        fireTableDataChanged();
    }

    public List<Barang> getData() { return data; }

    @Override public int getRowCount() { return data.size(); }
    @Override public int getColumnCount() { return kolom.length; }
    @Override public String getColumnName(int c) { return kolom[c]; }
    @Override public Class<?> getColumnClass(int c) { return tipe[c]; }
    @Override public boolean isCellEditable(int r, int c) { return false; }

    @Override
    public Object getValueAt(int r, int c) {
        Barang b = data.get(r);
        switch (c) {
            case 0: return b.getKode();
            case 1: return b.getNama();
            case 2: return b.getKategori();
            case 3: return b.getJumlah();
            case 4: return b.getHarga();
            default: return b.getNilaiPersediaan();
        }
    }

    public Barang getBarang(int r) { return data.get(r); }

    public int cariBaris(String kode) {
        for (int i = 0; i < data.size(); i++) {
            if (data.get(i).getKode().equalsIgnoreCase(kode)) return i;
        }
        return -1;
    }
}