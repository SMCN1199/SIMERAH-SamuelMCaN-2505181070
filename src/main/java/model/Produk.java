package model;

import eksepsi.KuotaSubsidiException;
import java.io.Serializable;

// Dibantu AI untuk merancang kelas induk abstrak Produk guna penerapan polimorfisme berbasis Desil
public abstract class Produk implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String kodeProduk;
    protected String namaProduk;
    protected double hargaDasar;
    protected String satuan;

    public Produk(String kodeProduk, String namaProduk, double hargaDasar, String satuan) {
        this.kodeProduk = kodeProduk;
        this.namaProduk = namaProduk;
        this.hargaDasar = hargaDasar;
        this.satuan = satuan;
    }

    public abstract double hitungHargaAkhir(int qty, double faktorSubsidi) throws KuotaSubsidiException;

    public abstract String getJenisProduk();

    public String getKodeProduk() { return kodeProduk; }
    public String getNamaProduk() { return namaProduk; }
    public double getHargaDasar() { return hargaDasar; }
    public String getSatuan() { return satuan; }

    public void setNamaProduk(String namaProduk) { this.namaProduk = namaProduk; }
    public void setHargaDasar(double hargaDasar) { this.hargaDasar = hargaDasar; }
    public void setSatuan(String satuan) { this.satuan = satuan; }

    @Override
    public String toString() {
        return kodeProduk + " - " + namaProduk + " (Rp " + (long) hargaDasar + "/" + satuan + ")";
    }
}