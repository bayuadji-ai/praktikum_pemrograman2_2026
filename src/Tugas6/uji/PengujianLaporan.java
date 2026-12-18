package Tugas6.uji;

import Tugas6.dao.BarangDAO;
import Tugas6.dao.DaoException;
import Tugas6.dao.InMemoryBarangDAO;
import Tugas6.dao.JdbcBarangDAO;
import Tugas6.dao.Koneksi;
import Tugas6.laporan.LaporanInventaris;
import Tugas6.laporan.LaporanPrintable;
import Tugas6.laporan.LaporanService;
import Tugas6.model.Barang;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.io.File;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Pengujian laporan tanpa GUI. Mode "jdbc" (default) membandingkan angka laporan dengan SQL langsung ke MySQL;
 * mode "memori" memakai data bangkitan sehingga bisa dijalankan tanpa MySQL.
 * Halaman setiap skenario disimpan sebagai PNG pada folder laporan-uji/ sebagai bukti tampilan.
 */
public class PengujianLaporan {
    private static final PageFormat PF = LaporanPrintable.halamanA4();
    private static final double SKALA_PNG = 2.0;
    private static int gagal = 0;

    static void cek(String nama, boolean ok, String detail) {
        System.out.printf("[%s] %s%s%n", ok ? "LULUS" : "GAGAL", nama, detail.isEmpty() ? "" : "  -> " + detail);
        if (!ok) gagal++;
    }

    static boolean sama(BigDecimal a, BigDecimal b) { return a.compareTo(b) == 0; }

    public static void main(String[] args) throws Exception {
        boolean jdbc = args.length == 0 || args[0].equals("jdbc");
        BarangDAO dao;
        if (jdbc) {
            dao = new JdbcBarangDAO(new Koneksi());
            try { dao.semua(); }
            catch (DaoException e) { System.err.println("MySQL tidak terjangkau: " + e.getMessage()); return; }
        } else {
            List<Barang> awal = new ArrayList<>(DataUjiCetak.buat(70));
            awal.add(new Barang("ELK-001", "Kabel HDMI 2m", "Elektronik", 15, 45000));
            dao = new InMemoryBarangDAO(awal);
        }
        System.out.println("Mode: " + (jdbc ? "JDBC (MySQL)" : "memori") + "\n");
        LaporanService svc = new LaporanService(dao);
        new File("laporan-uji").mkdirs();

        // 1. semua kategori
        LaporanInventaris semua = svc.buat(LaporanInventaris.SEMUA);
        BigDecimal totalDao = BigDecimal.ZERO;
        for (Barang b : dao.semua()) totalDao = totalDao.add(LaporanInventaris.nilai(b));
        cek("Semua kategori: total laporan = jumlah nilai data DAO", sama(semua.getTotalNilai(), totalDao),
                LaporanInventaris.rupiah(semua.getTotalNilai()) + " (" + semua.getBarang().size() + " baris)");
        if (jdbc) {
            BigDecimal[] sql = sqlTotal(null);
            cek("Semua kategori: total dan jumlah baris sama dengan SQL langsung",
                    sama(semua.getTotalNilai(), sql[0]) && semua.getBarang().size() == sql[1].intValue(),
                    "SQL SUM = " + LaporanInventaris.rupiah(sql[0]) + ", COUNT = " + sql[1]);
        }
        periksaTataLetak("semua kategori", semua);
        simpanPng("semua-kategori", semua);

        // 2. satu kategori, dan jumlah per kategori harus sama dengan total semua
        BigDecimal jumlahKategori = BigDecimal.ZERO;
        int barisKategori = 0;
        for (String k : svc.kategoriTersedia()) {
            LaporanInventaris lap = svc.buat(k);
            jumlahKategori = jumlahKategori.add(lap.getTotalNilai());
            barisKategori += lap.getBarang().size();
            boolean semuaSesuai = lap.getBarang().stream().allMatch(b -> b.getKategori().equalsIgnoreCase(k));
            cek("Kategori " + k + ": semua baris bertipe kategori itu", semuaSesuai,
                    lap.getBarang().size() + " baris, " + LaporanInventaris.rupiah(lap.getTotalNilai()));
            if (jdbc) {
                BigDecimal[] sql = sqlTotal(k);
                cek("Kategori " + k + ": total dan jumlah baris sama dengan SQL langsung",
                        sama(lap.getTotalNilai(), sql[0]) && lap.getBarang().size() == sql[1].intValue(),
                        "SQL SUM = " + LaporanInventaris.rupiah(sql[0]) + ", COUNT = " + sql[1]);
            }
            periksaTataLetak("kategori " + k, lap);
            simpanPng("kategori-" + k.replace(' ', '_'), lap);
        }
        cek("Jumlah total semua kategori = total laporan semua kategori",
                sama(jumlahKategori, semua.getTotalNilai()) && barisKategori == semua.getBarang().size(),
                LaporanInventaris.rupiah(jumlahKategori));

        // 3. data kosong
        LaporanInventaris kosong = svc.buat("zzz-kategori-tidak-ada");
        cek("Data kosong: tidak ada baris, total 0, tetap 1 halaman",
                kosong.kosong() && sama(kosong.getTotalNilai(), BigDecimal.ZERO)
                        && new LaporanPrintable(kosong).jumlahHalaman(PF) == 1, "");
        periksaTataLetak("data kosong", kosong);
        simpanPng("data-kosong", kosong);

        // 4. minimal 60 baris, lebih dari satu halaman, judul kolom berulang
        LaporanPrintable besar = new LaporanPrintable(semua);
        int halaman = besar.jumlahHalaman(PF);
        cek("Minimal 60 baris", semua.getBarang().size() >= 60,
                semua.getBarang().size() >= 60 ? semua.getBarang().size() + " baris"
                        : "hanya " + semua.getBarang().size() + " baris; jalankan DataUjiCetak isi dulu");
        cek("Laporan lebih dari satu halaman", halaman > 1, halaman + " halaman, baris per halaman: "
                + java.util.Arrays.toString(besar.barisPerHalaman(PF)));
        boolean headerDiSemua = true;
        for (int i = 0; i < halaman; i++) {
            BufferedImage img = render(besar, i);
            int px = (int) ((PF.getImageableX() + 2) * SKALA_PNG);
            int py = (int) ((besar.yJudulKolom(PF, i) + 2) * SKALA_PNG);
            if ((img.getRGB(px, py) & 0xFFFFFF) != 0xD9D9D9) headerDiSemua = false;
        }
        cek("Judul kolom tergambar pada setiap halaman", headerDiSemua, "");

        // 5. ubah barang lalu buat laporan ulang
        Barang uji = new Barang("ZT6-001", "Barang uji ubah", "Elektronik", 3, 1000);
        try {
            dao.simpan(uji);
            BigDecimal sebelum = svc.buat("Elektronik").getTotalNilai();
            dao.ubah("ZT6-001", new Barang("ZT6-001", "Barang uji ubah", "Elektronik", 8, 1250.50));
            LaporanInventaris sesudah = svc.buat("Elektronik");
            BigDecimal selisih = new BigDecimal("8").multiply(new BigDecimal("1250.50"))
                    .subtract(new BigDecimal("3").multiply(new BigDecimal("1000")));
            cek("Ubah barang lalu cetak ulang: total berubah sesuai selisih",
                    sama(sesudah.getTotalNilai().subtract(sebelum), selisih),
                    "selisih " + LaporanInventaris.rupiah(sesudah.getTotalNilai().subtract(sebelum))
                            + ", seharusnya " + LaporanInventaris.rupiah(selisih));
        } finally {
            try { dao.hapus("ZT6-001"); } catch (DaoException ignore) { /* bersih */ }
        }

        System.out.println("\n" + (gagal == 0 ? "SEMUA PENGUJIAN LULUS." : gagal + " PENGUJIAN GAGAL."));
        System.out.println("Gambar halaman tersimpan di folder laporan-uji/");
        if (gagal != 0) System.exit(1);
    }

    private static void periksaTataLetak(String nama, LaporanInventaris lap) {
        LaporanPrintable p = new LaporanPrintable(lap);
        List<String> masalah = p.periksa(PF);
        cek("Tata letak " + nama + ": tidak ada kolom terpotong dan total tercetak", masalah.isEmpty(),
                masalah.isEmpty() ? p.jumlahHalaman(PF) + " halaman" : masalah.toString());
    }

    private static BufferedImage render(LaporanPrintable p, int halaman) {
        int w = (int) Math.ceil(PF.getWidth() * SKALA_PNG), h = (int) Math.ceil(PF.getHeight() * SKALA_PNG);
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, w, h);
        g.scale(SKALA_PNG, SKALA_PNG);
        p.print(g, PF, halaman);
        g.dispose();
        return img;
    }

    private static void simpanPng(String nama, LaporanInventaris lap) throws Exception {
        LaporanPrintable p = new LaporanPrintable(lap);
        for (int i = 0; i < p.jumlahHalaman(PF); i++) {
            ImageIO.write(render(p, i), "png", new File("laporan-uji/" + nama + "-hal" + (i + 1) + ".png"));
        }
    }

    /** Total nilai dan jumlah baris langsung dari MySQL, tanpa lewat DAO. kategori null = semua. */
    private static BigDecimal[] sqlTotal(String kategori) throws SQLException {
        String sql = "SELECT COALESCE(SUM(jumlah * harga), 0), COUNT(*) FROM barang"
                + (kategori == null ? "" : " WHERE kategori = ?");
        try (Connection c = new Koneksi().buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (kategori != null) ps.setString(1, kategori);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new BigDecimal[]{rs.getBigDecimal(1), BigDecimal.valueOf(rs.getLong(2))};
            }
        }
    }
}