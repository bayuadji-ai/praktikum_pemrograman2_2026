package Tugas6.laporan;

import Tugas6.model.Barang;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.LineMetrics;
import java.awt.geom.Rectangle2D;
import java.awt.print.Book;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.util.ArrayList;
import java.util.List;

/**
 * Menggambar laporan per halaman. Objek yang sama dipakai untuk pratinjau (digambar ke layar)
 * dan untuk pencetakan (digambar ke printer), sehingga hasilnya identik.
 * Lebar kolom dihitung dari isi data, nama barang dibungkus bila panjang, dan judul kolom,
 * nomor halaman, serta total digambar pada setiap halaman yang membutuhkannya.
 */
public class LaporanPrintable implements Printable {
    private static final FontRenderContext FRC = new FontRenderContext(null, true, true);
    private static final double PAD_X = 4, PAD_Y = 2.5, AMAN = 1.03, NAMA_MIN = 90;
    private static final String[] JUDUL_KOLOM = {"Kode", "Nama", "Kategori", "Jumlah", "Harga (Rp)", "Nilai Persediaan (Rp)"};
    private static final boolean[] RATA_KANAN = {false, false, false, true, true, true};
    private static final int NAMA = 1;
    private static final Color ABU_HEADER = new Color(0xD9, 0xD9, 0xD9);

    private final LaporanInventaris laporan;
    private final List<String[]> sel = new ArrayList<>();
    private Layout cache;

    public LaporanPrintable(LaporanInventaris laporan) {
        this.laporan = laporan;
        for (Barang b : laporan.getBarang()) {
            sel.add(new String[]{b.getKode(), b.getNama(), b.getKategori(),
                    LaporanInventaris.angka(b.getJumlah()),
                    LaporanInventaris.rupiah(b.getHarga()),
                    LaporanInventaris.rupiah(LaporanInventaris.nilai(b))});
        }
    }

    /** Kertas A4 potret dengan margin 40 pt. Tidak membutuhkan printer terpasang. */
    public static PageFormat halamanA4() {
        Paper p = new Paper();
        p.setSize(595.28, 841.89);
        p.setImageableArea(40, 40, 595.28 - 80, 841.89 - 80);
        PageFormat pf = new PageFormat();
        pf.setPaper(p);
        pf.setOrientation(PageFormat.PORTRAIT);
        return pf;
    }

    public LaporanInventaris getLaporan() { return laporan; }

    public int jumlahHalaman(PageFormat pf) { return layout(pf).halaman.size(); }

    /** Memberi tahu dialog cetak berapa halaman yang akan dicetak. */
    public Book buatBook(PageFormat pf) {
        Book book = new Book();
        book.append(this, pf, jumlahHalaman(pf));
        return book;
    }

    public int[] barisPerHalaman(PageFormat pf) {
        Layout l = layout(pf);
        int[] hasil = new int[l.halaman.size()];
        for (int i = 0; i < hasil.length; i++) hasil[i] = l.halaman.get(i).baris.size();
        return hasil;
    }

    /** Posisi y (relatif terhadap tepi atas kertas) baris judul kolom pada halaman idx. */
    public double yJudulKolom(PageFormat pf, int idx) {
        return pf.getImageableY() + layout(pf).halaman.get(idx).yHeader;
    }

    /** Pemeriksaan tata letak; daftar kosong berarti tidak ada masalah. */
    public List<String> periksa(PageFormat pf) {
        Layout l = layout(pf);
        List<String> masalah = new ArrayList<>();
        double jumlahLebar = 0;
        for (double w : l.lebar) jumlahLebar += w;
        if (jumlahLebar > l.w + 0.01) masalah.add("Lebar kolom (" + jumlahLebar + ") melebihi area cetak (" + l.w + ")");
        int totalBaris = 0;
        for (Halaman h : l.halaman) {
            totalBaris += h.baris.size();
            if (h.tinggiTerpakai > l.h + 0.01) masalah.add("Isi halaman melebihi tinggi area cetak");
        }
        if (totalBaris != sel.size()) masalah.add("Jumlah baris tercetak " + totalBaris + " berbeda dari data " + sel.size());
        for (Baris r : l.baris) {
            for (int j = 0; j < JUDUL_KOLOM.length; j++) {
                double terlebar = 0;
                if (j == NAMA) {
                    for (String g : r.namaGaris) terlebar = Math.max(terlebar, lebar(l.fBody, g));
                } else {
                    terlebar = lebar(l.fBody, r.teks[j]);
                }
                if (terlebar + 2 * PAD_X > l.lebar[j] + 0.01) {
                    masalah.add("Teks '" + r.teks[j] + "' terpotong pada kolom " + JUDUL_KOLOM[j]);
                }
            }
        }
        if (!l.halaman.get(l.halaman.size() - 1).memuatTotal) masalah.add("Total tidak tercetak");
        return masalah;
    }

    // =========================================================================
    // Pencetakan / penggambaran
    // =========================================================================

    @Override
    public int print(Graphics g, PageFormat pf, int idx) {
        Layout l = layout(pf);
        if (idx < 0 || idx >= l.halaman.size()) return NO_SUCH_PAGE;
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.translate(pf.getImageableX(), pf.getImageableY());
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g2.setStroke(new BasicStroke(0.5f));
            gambar(g2, l, idx);
        } finally {
            g2.dispose();
        }
        return PAGE_EXISTS;
    }

    private void gambar(Graphics2D g2, Layout l, int idx) {
        Halaman h = l.halaman.get(idx);
        g2.setColor(Color.BLACK);
        double y = 0;

        if (idx == 0) {
            g2.setFont(l.fJudul);
            teksTengah(g2, laporan.getJudul(), l.w / 2, y + l.ascJudul, l.fJudul);
            y += l.lineJudul + 4;
            g2.setFont(l.fInfo);
            g2.drawString("Tanggal cetak : " + LaporanInventaris.tanggal(laporan.getTanggalCetak()), 0, (float) (y + l.ascInfo));
            y += l.lineInfo + 1;
            g2.drawString("Parameter kategori : " + laporan.getParameter(), 0, (float) (y + l.ascInfo));
            y += l.lineInfo + 8;
        } else {
            g2.setFont(l.fInfoTebal);
            g2.drawString(laporan.getJudul() + " - " + laporan.getParameter() + " (lanjutan)", 0, (float) (y + l.ascInfo));
            y += l.lineInfo + 8;
        }

        // judul kolom, diulang pada setiap halaman
        g2.setColor(ABU_HEADER);
        g2.fill(new Rectangle2D.Double(0, y, l.w, l.tinggiHeader));
        g2.setColor(Color.BLACK);
        g2.setFont(l.fHeader);
        for (int j = 0; j < JUDUL_KOLOM.length; j++) {
            g2.draw(new Rectangle2D.Double(l.kiri[j], y, l.lebar[j], l.tinggiHeader));
            teksSel(g2, JUDUL_KOLOM[j], l, j, y + PAD_Y + l.ascHeader, l.fHeader, RATA_KANAN[j]);
        }
        y += l.tinggiHeader;

        g2.setFont(l.fBody);
        if (sel.isEmpty() && idx == 0) {
            g2.draw(new Rectangle2D.Double(0, y, l.w, l.tinggiBaris1));
            teksTengah(g2, "Tidak ada data barang untuk parameter ini.", l.w / 2, y + PAD_Y + l.ascBody, l.fBody);
            y += l.tinggiBaris1;
        }
        for (Baris r : h.baris) {
            for (int j = 0; j < JUDUL_KOLOM.length; j++) {
                g2.draw(new Rectangle2D.Double(l.kiri[j], y, l.lebar[j], r.tinggi));
                if (j == NAMA) {
                    for (int k = 0; k < r.namaGaris.size(); k++) {
                        g2.drawString(r.namaGaris.get(k), (float) (l.kiri[j] + PAD_X),
                                (float) (y + PAD_Y + l.ascBody + k * l.lineBody));
                    }
                } else {
                    teksSel(g2, r.teks[j], l, j, y + PAD_Y + l.ascBody, l.fBody, RATA_KANAN[j]);
                }
            }
            y += r.tinggi;
        }

        if (h.memuatTotal) {
            double lebarLabel = l.kiri[5];
            g2.setFont(l.fHeader);
            g2.draw(new Rectangle2D.Double(0, y, lebarLabel, l.tinggiBaris1));
            g2.draw(new Rectangle2D.Double(l.kiri[5], y, l.lebar[5], l.tinggiBaris1));
            String label = "TOTAL NILAI PERSEDIAAN";
            g2.drawString(label, (float) (lebarLabel - PAD_X - lebar(l.fHeader, label)), (float) (y + PAD_Y + l.ascHeader));
            teksSel(g2, LaporanInventaris.rupiah(laporan.getTotalNilai()), l, 5, y + PAD_Y + l.ascHeader, l.fHeader, true);
            y += l.tinggiBaris1 + 6;
            g2.setFont(l.fBody);
            g2.drawString("Jumlah barang : " + LaporanInventaris.angka(sel.size()), 0, (float) (y + l.ascBody));
        }

        // kaki halaman: parameter di kiri, nomor halaman di kanan
        g2.setFont(l.fFooter);
        double yf = l.h - l.tinggiFooter + 6 + l.ascFooter;
        g2.draw(new java.awt.geom.Line2D.Double(0, l.h - l.tinggiFooter + 3, l.w, l.h - l.tinggiFooter + 3));
        g2.drawString("Inventaris Barang - " + laporan.getParameter(), 0, (float) yf);
        String nomor = "Halaman " + (idx + 1) + " dari " + l.halaman.size();
        g2.drawString(nomor, (float) (l.w - lebar(l.fFooter, nomor)), (float) yf);
    }

    private static void teksTengah(Graphics2D g2, String s, double xTengah, double yBase, Font f) {
        g2.setFont(f);
        g2.drawString(s, (float) (xTengah - lebar(f, s) / 2), (float) yBase);
    }

    private static void teksSel(Graphics2D g2, String s, Layout l, int j, double yBase, Font f, boolean kanan) {
        g2.setFont(f);
        double x = kanan ? l.kiri[j] + l.lebar[j] - PAD_X - lebar(f, s) : l.kiri[j] + PAD_X;
        g2.drawString(s, (float) x, (float) yBase);
    }

    // =========================================================================
    // Tata letak dan pemisahan halaman
    // =========================================================================

    private static final class Baris {
        final String[] teks;
        List<String> namaGaris;
        double tinggi;
        Baris(String[] teks) { this.teks = teks; }
    }

    private static final class Halaman {
        final List<Baris> baris = new ArrayList<>();
        boolean memuatTotal;
        double yHeader;
        double tinggiTerpakai;
    }

    private static final class Layout {
        double x, y, w, h;
        Font fJudul, fInfo, fInfoTebal, fHeader, fBody, fFooter;
        double lineJudul, ascJudul, lineInfo, ascInfo, lineBody, ascBody, ascHeader, lineHeader, lineFooter, ascFooter;
        double tinggiHeader, tinggiBaris1, tinggiFooter;
        double[] lebar, kiri;
        final List<Baris> baris = new ArrayList<>();
        final List<Halaman> halaman = new ArrayList<>();
    }

    private Layout layout(PageFormat pf) {
        if (cache != null && cache.x == pf.getImageableX() && cache.y == pf.getImageableY()
                && cache.w == pf.getImageableWidth() && cache.h == pf.getImageableHeight()) {
            return cache;
        }
        cache = hitung(pf);
        return cache;
    }

    private Layout hitung(PageFormat pf) {
        Layout l = new Layout();
        l.x = pf.getImageableX();
        l.y = pf.getImageableY();
        l.w = pf.getImageableWidth();
        l.h = pf.getImageableHeight();

        // perkecil huruf sedikit demi sedikit bila kolom angka menyisakan terlalu sedikit lebar untuk nama
        for (double ukuran = 9; ; ukuran -= 0.5) {
            siapkanFont(l, ukuran);
            hitungKolom(l);
            if (l.lebar[NAMA] >= NAMA_MIN || ukuran <= 6) break;
        }

        l.baris.clear();
        for (String[] t : sel) {
            Baris r = new Baris(t);
            r.namaGaris = bungkus(t[NAMA], l.fBody, l.lebar[NAMA] - 2 * PAD_X);
            r.tinggi = r.namaGaris.size() * l.lineBody + 2 * PAD_Y;
            l.baris.add(r);
        }
        paginasi(l);
        return l;
    }

    private static void siapkanFont(Layout l, double ukuran) {
        l.fJudul = new Font(Font.SANS_SERIF, Font.BOLD, 1).deriveFont((float) (ukuran + 6));
        l.fInfo = new Font(Font.SANS_SERIF, Font.PLAIN, 1).deriveFont((float) (ukuran + 0.5));
        l.fInfoTebal = l.fInfo.deriveFont(Font.BOLD);
        l.fHeader = new Font(Font.SANS_SERIF, Font.BOLD, 1).deriveFont((float) ukuran);
        l.fBody = new Font(Font.SANS_SERIF, Font.PLAIN, 1).deriveFont((float) ukuran);
        l.fFooter = new Font(Font.SANS_SERIF, Font.PLAIN, 1).deriveFont((float) (ukuran - 1));

        LineMetrics m = l.fJudul.getLineMetrics("Ag", FRC);
        l.lineJudul = m.getHeight(); l.ascJudul = m.getAscent();
        m = l.fInfo.getLineMetrics("Ag", FRC);
        l.lineInfo = m.getHeight(); l.ascInfo = m.getAscent();
        m = l.fBody.getLineMetrics("Ag", FRC);
        l.lineBody = m.getHeight(); l.ascBody = m.getAscent();
        m = l.fHeader.getLineMetrics("Ag", FRC);
        l.lineHeader = m.getHeight(); l.ascHeader = m.getAscent();
        m = l.fFooter.getLineMetrics("Ag", FRC);
        l.lineFooter = m.getHeight(); l.ascFooter = m.getAscent();

        l.tinggiHeader = l.lineHeader + 2 * PAD_Y;
        l.tinggiBaris1 = Math.max(l.lineBody, l.lineHeader) + 2 * PAD_Y;
        l.tinggiFooter = l.lineFooter + 10;
    }

    private void hitungKolom(Layout l) {
        int n = JUDUL_KOLOM.length;
        l.lebar = new double[n];
        l.kiri = new double[n];
        double tetap = 0;
        for (int j = 0; j < n; j++) {
            if (j == NAMA) continue;
            double terlebar = lebar(l.fHeader, JUDUL_KOLOM[j]);
            for (String[] t : sel) terlebar = Math.max(terlebar, lebar(l.fBody, t[j]));
            if (j == n - 1) terlebar = Math.max(terlebar, lebar(l.fHeader, LaporanInventaris.rupiah(laporan.getTotalNilai())));
            l.lebar[j] = terlebar + 2 * PAD_X;
            tetap += l.lebar[j];
        }
        l.lebar[NAMA] = l.w - tetap;
        double x = 0;
        for (int j = 0; j < n; j++) {
            l.kiri[j] = x;
            x += l.lebar[j];
        }
    }

    private void paginasi(Layout l) {
        double atasPertama = l.lineJudul + 4 + l.lineInfo + 1 + l.lineInfo + 8;
        double atasLanjut = l.lineInfo + 8;
        double tinggiTotal = l.tinggiBaris1 + 6 + l.lineBody + 2;
        double badan = l.h - l.tinggiFooter;

        Halaman h = new Halaman();
        l.halaman.add(h);
        h.yHeader = atasPertama;
        double sisa = badan - atasPertama - l.tinggiHeader;
        double terpakai = atasPertama + l.tinggiHeader;
        if (l.baris.isEmpty()) {
            sisa -= l.tinggiBaris1;
            terpakai += l.tinggiBaris1;
        }

        for (Baris r : l.baris) {
            if (r.tinggi > sisa && !h.baris.isEmpty()) {
                h.tinggiTerpakai = terpakai + l.tinggiFooter;
                h = new Halaman();
                l.halaman.add(h);
                h.yHeader = atasLanjut;
                sisa = badan - atasLanjut - l.tinggiHeader;
                terpakai = atasLanjut + l.tinggiHeader;
            }
            h.baris.add(r);
            sisa -= r.tinggi;
            terpakai += r.tinggi;
        }

        if (tinggiTotal > sisa && h.baris.size() > 1) {
            // pindahkan baris terakhir ke halaman baru agar total tidak berdiri sendiri
            Baris terakhir = h.baris.remove(h.baris.size() - 1);
            h.tinggiTerpakai = terpakai - terakhir.tinggi + l.tinggiFooter;
            h = new Halaman();
            l.halaman.add(h);
            h.yHeader = atasLanjut;
            h.baris.add(terakhir);
            terpakai = atasLanjut + l.tinggiHeader + terakhir.tinggi;
        } else if (tinggiTotal > sisa) {
            h.tinggiTerpakai = terpakai + l.tinggiFooter;
            h = new Halaman();
            l.halaman.add(h);
            h.yHeader = atasLanjut;
            terpakai = atasLanjut + l.tinggiHeader;
        }
        h.memuatTotal = true;
        h.tinggiTerpakai = terpakai + tinggiTotal + l.tinggiFooter;
    }

    // =========================================================================
    // Pengukuran dan pembungkusan teks
    // =========================================================================

    private static double lebar(Font f, String s) {
        return f.getStringBounds(s, FRC).getWidth() * AMAN;
    }

    private static List<String> bungkus(String teks, Font f, double maks) {
        List<String> garis = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String kata : teks.trim().split("\\s+")) {
            while (lebar(f, kata) > maks && kata.length() > 1) {
                int n = kata.length();
                while (n > 1 && lebar(f, kata.substring(0, n)) > maks) n--;
                if (cur.length() > 0) { garis.add(cur.toString()); cur.setLength(0); }
                garis.add(kata.substring(0, n));
                kata = kata.substring(n);
            }
            String coba = cur.length() == 0 ? kata : cur + " " + kata;
            if (cur.length() == 0 || lebar(f, coba) <= maks) {
                cur.setLength(0);
                cur.append(coba);
            } else {
                garis.add(cur.toString());
                cur.setLength(0);
                cur.append(kata);
            }
        }
        if (cur.length() > 0 || garis.isEmpty()) garis.add(cur.toString());
        return garis;
    }
}