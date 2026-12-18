package Tugas6.laporan;

import java.awt.HeadlessException;
import java.awt.print.PageFormat;
import java.awt.print.PrinterAbortException;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;

/** Menjalankan pekerjaan cetak lewat dialog cetak sistem (printer fisik atau printer virtual PDF). */
public final class CetakLaporan {
    public enum Status { SELESAI, DIBATALKAN, GAGAL }

    public record Hasil(Status status, String pesan) { }

    private CetakLaporan() { }

    public static Hasil cetak(LaporanPrintable printable, PageFormat pf) {
        try {
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setJobName("Laporan Inventaris Barang");
            job.setPageable(printable.buatBook(pf));
            if (!job.printDialog()) {
                return new Hasil(Status.DIBATALKAN, "Pencetakan dibatalkan pada dialog cetak. Tidak ada yang dicetak.");
            }
            job.print();
            return new Hasil(Status.SELESAI, "Laporan dikirim ke printer / berkas PDF yang dipilih.");
        } catch (PrinterAbortException e) {
            return new Hasil(Status.DIBATALKAN, "Pencetakan dibatalkan saat berjalan.");
        } catch (PrinterException e) {
            return new Hasil(Status.GAGAL, "Gagal mencetak: " + e.getMessage());
        } catch (HeadlessException e) {
            return new Hasil(Status.GAGAL, "Dialog cetak tidak tersedia (lingkungan tanpa layar).");
        }
    }
}