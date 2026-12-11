package Tugas5.service;

public class ValidasiException extends Exception {
    private final String field; // "kode", "nama", "jumlah", "harga"

    public ValidasiException(String field, String pesan) {
        super(pesan);
        this.field = field;
    }

    public String getField() { return field; }
}