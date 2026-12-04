package Tugas4;

import java.sql.SQLException;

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

    public static String pesanError(SQLException e) {
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        if (e.getErrorCode() == 1062) return "Kode sudah dipakai barang lain.";
        if (state.startsWith("08")) return "Tidak dapat terhubung ke basis data.\nPastikan server MySQL menyala.\n\nDetail: " + e.getMessage();
        return "Operasi basis data gagal.\n\nDetail: " + e.getMessage();
    }
}