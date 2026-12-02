package aturan;

import eksepsi.KuotaSubsidiException;
import model.Produk;

// Dibantu AI untuk mengimplementasikan strategi tarif warga Desil 1-2 (penerima manfaat subsidi penuh)
public class HargaDesilPrioritas implements AturanHarga {
    @Override
    public double hitungSubtotal(Produk produk, int qty) throws KuotaSubsidiException {
        // Faktor subsidi 1.0 (100% potongan subsidi berlaku)
        return produk.hitungHargaAkhir(qty, 1.0);
    }

    @Override
    public String getLabelDesil() {
        return "Desil 1-2 (Prioritas Subsidi Penuh)";
    }
}