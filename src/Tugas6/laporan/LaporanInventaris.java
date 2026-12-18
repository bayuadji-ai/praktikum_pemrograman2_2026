package Tugas6.laporan;

import Tugas6.model.Barang;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.util.List;

/** Isi laporan: judul, tanggal cetak, parameter, baris barang, dan total nilai persediaan. */
public final class LaporanInventaris {
    public static final String SEMUA = "Semua Kategori";

    private static final String[] BULAN = {"Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"};

    private final String judul;
    private final LocalDateTime tanggalCetak;
    private final String parameter;
    private final List<Barang> barang;
    private final BigDecimal totalNilai;

    public LaporanInventaris(String judul, LocalDateTime tanggalCetak, String parameter, List<Barang> barang) {
        this.judul = judul;
        this.tanggalCetak = tanggalCetak;
        this.parameter = parameter;
        this.barang = List.copyOf(barang);
        BigDecimal total = BigDecimal.ZERO;
        for (Barang b : this.barang) total = total.add(nilai(b));
        this.totalNilai = total;
    }

    /** Nilai persediaan satu barang dengan BigDecimal agar total tidak terkena galat pecahan. */
    public static BigDecimal nilai(Barang b) {
        return BigDecimal.valueOf(b.getHarga()).multiply(BigDecimal.valueOf(b.getJumlah()));
    }

    public String getJudul() { return judul; }
    public LocalDateTime getTanggalCetak() { return tanggalCetak; }
    public String getParameter() { return parameter; }
    public List<Barang> getBarang() { return barang; }
    public BigDecimal getTotalNilai() { return totalNilai; }
    public boolean kosong() { return barang.isEmpty(); }

    // ---------- format tampilan (tanpa bergantung pada locale JVM) ----------

    public static String rupiah(BigDecimal v) {
        return new DecimalFormat("#,##0.00", simbol()).format(v);
    }

    public static String rupiah(double v) {
        return new DecimalFormat("#,##0.00", simbol()).format(v);
    }

    public static String angka(long v) {
        return new DecimalFormat("#,##0", simbol()).format(v);
    }

    public static String tanggal(LocalDateTime t) {
        return String.format("%d %s %d, %02d:%02d", t.getDayOfMonth(), BULAN[t.getMonthValue() - 1],
                t.getYear(), t.getHour(), t.getMinute());
    }

    private static DecimalFormatSymbols simbol() {
        DecimalFormatSymbols s = new DecimalFormatSymbols();
        s.setGroupingSeparator('.');
        s.setDecimalSeparator(',');
        return s;
    }
}