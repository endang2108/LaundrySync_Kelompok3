package model;

public class Pelanggan {

    private int id_pelanggan;
    private String nama_pelanggan;

    public int getIdPelanggan() {
        return id_pelanggan;
    }

    public String getNamaPelanggan() {
        return nama_pelanggan;
    }

    @Override
    public String toString() {
        return nama_pelanggan;
    }
}