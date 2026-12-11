package latihan_p05_243040040.p05;

import java.util.Arrays;

public class Main {
    public static void main(String[] args) throws Exception {
        BarangDAO dao = new BarangDAO();
        String nama = "Uji-" + System.currentTimeMillis();
        int id = dao.tambah(nama, 4);
        try {
            dao.ubah(id, nama, 9);
            dao.simulasiRollback(id);
            for (Object[] baris : dao.semua()) {
                System.out.println(Arrays.toString(baris));
            }
        } finally {
            dao.hapus(id); // hanya ID data uji yang dibuat di atas
        }
    }
}
