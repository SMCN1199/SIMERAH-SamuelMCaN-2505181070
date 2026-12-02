package aturan;

import eksepsi.KuotaSubsidiException;
import model.Produk;

// Dibantu AI untuk mengimplementasikan strategi tarif warga Desil 3-4 (subsidi parsial 50%)
public class HargaDesilRentan implements AturanHarga {
    @Override
    public double hitungSubtotal(Produk produk, int qty) throws KuotaSubsidiException {
        // Faktor subsidi 0.5 (50% dari nilai potongan subsidi)
        return produk.hitungHargaAkhir(qty, 0.5);
    }

    @Override
    public String getLabelDesil() {
        return "Desil 3-4 (Rentan / Subsidi 50%)";
    }
}