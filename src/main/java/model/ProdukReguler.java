package model;

// Dibantu AI untuk mengimplementasikan turunan ProdukReguler dengan skema diskon anggota koperasi
public class ProdukReguler extends Produk {
    private static final long serialVersionUID = 1L;

    private final double persenDiskonAnggota;

    public ProdukReguler(String kodeProduk, String namaProduk, double hargaDasar,
                         String satuan, double persenDiskonAnggota) {
        super(kodeProduk, namaProduk, hargaDasar, satuan);
        this.persenDiskonAnggota = persenDiskonAnggota;
    }

    @Override
    public double hitungHargaAkhir(int qty, boolean isAnggota) {
        double total = hargaDasar * qty;
        if (isAnggota && persenDiskonAnggota > 0) {
            total -= total * (persenDiskonAnggota / 100.0);
        }
        return total;
    }

    @Override
    public String getJenisProduk() {
        return "Reguler";
    }

    public double getPersenDiskonAnggota() { return persenDiskonAnggota; }
}