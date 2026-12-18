package Tugas6.service;

import Tugas6.dao.DaoException;
import Tugas6.model.Barang;

public class InventarisService {

    public static Barang dariInput(String kode, String nama, String kategori,
                                   String jumlah, String harga) throws ValidasiException {
        kode = kode.trim(); nama = nama.trim(); jumlah = jumlah.trim(); harga = harga.trim();

        if (kode.isEmpty()) throw new ValidasiException("kode", "Kode tidak boleh kosong.");
        if (kode.contains(" ")) throw new ValidasiException("kode", "Kode tidak boleh mengandung spasi.");
        if (kode.length() > 20) throw new ValidasiException("kode", "Kode maksimal 20 karakter.");
        if (nama.isEmpty()) throw new ValidasiException("nama", "Nama tidak boleh kosong.");
        if (nama.length() > 100) throw new ValidasiException("nama", "Nama maksimal 100 karakter.");

        if (jumlah.isEmpty()) throw new ValidasiException("jumlah", "Jumlah tidak boleh kosong.");
        if (jumlah.startsWith("-")) throw new ValidasiException("jumlah", "Jumlah tidak boleh negatif.");
        if (!jumlah.matches("\\d+"))
            throw new ValidasiException("jumlah", "Jumlah harus bilangan bulat (contoh: 10).");
        int j;
        try { j = Integer.parseInt(jumlah); }
        catch (NumberFormatException e) { throw new ValidasiException("jumlah", "Jumlah terlalu besar."); }

        if (harga.isEmpty()) throw new ValidasiException("harga", "Harga tidak boleh kosong.");
        if (harga.startsWith("-")) throw new ValidasiException("harga", "Harga tidak boleh negatif.");
        if (!harga.matches("\\d{1,13}(\\.\\d{1,2})?"))
            throw new ValidasiException("harga", "Harga harus angka, maks. 2 angka desimal pakai titik (contoh: 12500.50).");
        double h = Double.parseDouble(harga);

        return new Barang(kode, nama, kategori, j, h);
    }

    public static String pesanError(DaoException e) {
        return switch (e.getJenis()) {
            case DUPLIKAT -> "Kode sudah dipakai barang lain.";
            case KONEKSI -> "Tidak dapat terhubung ke basis data.\nPastikan server MySQL menyala.\n\nDetail: " + e.getMessage();
            default -> "Operasi basis data gagal.\n\nDetail: " + e.getMessage();
        };
    }
}