package model;

public class Transaksi {

    private int id_transaksi;
    private String kode_transaksi;
    private String nama_pelanggan;
    private String nama_layanan;
    private String tanggal;
    private double berat;
    private double tarif;
    private double total_biaya;

    public int getIdTransaksi() {
        return id_transaksi;
    }

    public String getKodeTransaksi() {
        return kode_transaksi;
    }

    public String getNamaPelanggan() {
        return nama_pelanggan;
    }

    public String getNamaLayanan() {
        return nama_layanan;
    }

    public String getTanggal() {
        return tanggal;
    }

    public double getBerat() {
        return berat;
    }

    public double getTarif() {
        return tarif;
    }

    public double getTotalBiaya() {
        return total_biaya;
    }
}