package model;

// Dibantu AI untuk mengimplementasikan turunan ProdukReguler dengan keringanan harga kelompok Desil
public class ProdukReguler extends Produk {
    private static final long serialVersionUID = 1L;

    private final double persenKeringananDesil;

    public ProdukReguler(String kodeProduk, String namaProduk, double hargaDasar,
                         String satuan, double persenKeringananDesil) {
        super(kodeProduk, namaProduk, hargaDasar, satuan);
        this.persenKeringananDesil = persenKeringananDesil;
    }

    @Override
    public double hitungHargaAkhir(int qty, double faktorSubsidi) {
        double total = hargaDasar * qty;
        double faktorValid = Math.max(0.0, Math.min(1.0, faktorSubsidi));
        if (faktorValid > 0 && persenKeringananDesil > 0) {
            total -= total * ((persenKeringananDesil * faktorValid) / 100.0);
        }
        return total;
    }

    @Override
    public String getJenisProduk() {
        return "Reguler";
    }

    public double getPersenKeringananDesil() { return persenKeringananDesil; }
}