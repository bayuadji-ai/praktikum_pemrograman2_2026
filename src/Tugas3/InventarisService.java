package Tugas3;

import java.util.ArrayList;
import java.util.List;

public class InventarisService {
    private final List<Barang> daftar = new ArrayList<>();

    public int jumlah() { return daftar.size(); }
    public Barang get(int i) { return daftar.get(i); }

    public int cariIndeks(String kode) {
        String k = kode.trim().toUpperCase();
        for (int i = 0; i < daftar.size(); i++) {
            if (daftar.get(i).getKode().equals(k)) return i;
        }
        return -1;
    }

    public int tambah(Barang b) throws ValidasiException {
        if (cariIndeks(b.getKode()) >= 0)
            throw new ValidasiException("kode", "Kode " + b.getKode() + " sudah dipakai.");
        daftar.add(b);
        return daftar.size() - 1;
    }

    public void ubah(int i, Barang baru) throws ValidasiException {
        int bentrok = cariIndeks(baru.getKode());
        if (bentrok >= 0 && bentrok != i)
            throw new ValidasiException("kode", "Kode " + baru.getKode() + " sudah dipakai barang lain.");
        daftar.set(i, baru);
    }

    public void hapus(int i) { daftar.remove(i); }

    public double totalNilai() {
        double t = 0;
        for (Barang b : daftar) t += b.getNilaiPersediaan();
        return t;
    }

    // Ubah teks dari form jadi Barang + validasi semua field
    public static Barang dariInput(String kode, String nama, String kategori,
                                   String jumlah, String harga) throws ValidasiException {
        kode = kode.trim(); nama = nama.trim(); jumlah = jumlah.trim(); harga = harga.trim();

        if (kode.isEmpty()) throw new ValidasiException("kode", "Kode tidak boleh kosong.");
        if (kode.contains(" ")) throw new ValidasiException("kode", "Kode tidak boleh mengandung spasi.");
        if (nama.isEmpty()) throw new ValidasiException("nama", "Nama tidak boleh kosong.");

        if (jumlah.isEmpty()) throw new ValidasiException("jumlah", "Jumlah tidak boleh kosong.");
        if (jumlah.startsWith("-")) throw new ValidasiException("jumlah", "Jumlah tidak boleh negatif.");
        if (!jumlah.matches("\\d+"))
            throw new ValidasiException("jumlah", "Jumlah harus bilangan bulat (contoh: 10).");
        int j;
        try { j = Integer.parseInt(jumlah); }
        catch (NumberFormatException e) { throw new ValidasiException("jumlah", "Jumlah terlalu besar."); }

        if (harga.isEmpty()) throw new ValidasiException("harga", "Harga tidak boleh kosong.");
        if (harga.startsWith("-")) throw new ValidasiException("harga", "Harga tidak boleh negatif.");
        // regex ketat: nolak "NaN", "1e5", "15rb", "15.000,00"
        if (!harga.matches("\\d+(\\.\\d+)?"))
            throw new ValidasiException("harga", "Harga harus angka, desimal pakai titik (contoh: 12500.50).");
        double h = Double.parseDouble(harga);

        return new Barang(kode, nama, kategori, j, h);
    }

    public void isiDataAwal() {
        Object[][] d = {
            {"BRG001", "Laptop Lenovo IdeaPad 3", "Elektronik", 5, 7500000.0},
            {"BRG002", "Mouse Wireless Logitech", "Elektronik", 25, 175000.0},
            {"BRG003", "Monitor LED 24 inci", "Elektronik", 8, 1850000.0},
            {"BRG004", "Flashdisk 64 GB", "Elektronik", 40, 85000.0},
            {"BRG005", "Pulpen Gel Hitam", "Alat Tulis", 200, 3500.0},
            {"BRG006", "Kertas HVS A4 (rim)", "Alat Tulis", 30, 52000.0},
            {"BRG007", "Spidol Whiteboard", "Alat Tulis", 60, 9000.0},
            {"BRG008", "Map Plastik", "Alat Tulis", 0, 2500.0},
            {"BRG009", "Kursi Kantor", "Perabot", 12, 650000.0},
            {"BRG010", "Meja Lipat", "Perabot", 6, 425000.0},
            {"BRG011", "Sapu Ijuk", "Kebersihan", 15, 27500.0},
            {"BRG012", "Cairan Pembersih Lantai 1 L", "Kebersihan", 24, 18750.5},
        };
        for (Object[] r : d) {
            daftar.add(new Barang((String) r[0], (String) r[1], (String) r[2], (int) r[3], (double) r[4]));
        }
    }
}
