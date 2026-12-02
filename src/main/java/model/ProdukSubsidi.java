package model;

import eksepsi.KuotaSubsidiException;

// Dibantu AI untuk mengimplementasikan turunan ProdukSubsidi dengan perhitungan potongan proporsional Desil
public class ProdukSubsidi extends Produk {
    private static final long serialVersionUID = 1L;

    private final int kuotaMaksimal;
    private final double potonganSubsidi;

    public ProdukSubsidi(String kodeProduk, String namaProduk, double hargaDasar,
                         String satuan, int kuotaMaksimal, double potonganSubsidi) {
        super(kodeProduk, namaProduk, hargaDasar, satuan);
        this.kuotaMaksimal = kuotaMaksimal;
        this.potonganSubsidi = potonganSubsidi;
    }

    @Override
    public double hitungHargaAkhir(int qty, double faktorSubsidi) throws KuotaSubsidiException {
        if (qty > kuotaMaksimal) {
            throw new KuotaSubsidiException(namaProduk, kuotaMaksimal);
        }
        double faktorValid = Math.max(0.0, Math.min(1.0, faktorSubsidi));
        double potonganEfektif = potonganSubsidi * faktorValid;
        double hargaBersih = Math.max(0, hargaDasar - potonganEfektif);
        return hargaBersih * qty;
    }

    @Override
    public String getJenisProduk() {
        return "Subsidi";
    }

    public int getKuotaMaksimal() { return kuotaMaksimal; }
    public double getPotonganSubsidi() { return potonganSubsidi; }
}