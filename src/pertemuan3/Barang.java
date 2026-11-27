package pertemuan3;

public final class Barang {
    private final long id;
    private final String nama;
    private final int stok;

    public Barang(long id, String nama, int stok) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID harus positif.");
        }
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama wajib diisi.");
        }
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        this.id = id;
        this.nama = nama.trim();
        this.stok = stok;
    }

    public long getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public int getStok() {
        return stok;
    }
}
