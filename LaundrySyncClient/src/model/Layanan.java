package model;

public class Layanan {

    private int id_layanan;
    private String nama_layanan;
    private double tarif;
    private String satuan;
    private String status;

    public int getIdLayanan() {
        return id_layanan;
    }

    public String getNamaLayanan() {
        return nama_layanan;
    }

    public double getTarif() {
        return tarif;
    }

    public String getSatuan() {
        return satuan;
    }

    public String getStatus() {
        return status;
    }
    @Override
public String toString() {
    return nama_layanan;
}
}