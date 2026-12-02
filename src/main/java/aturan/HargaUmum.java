package aturan;

import eksepsi.KuotaSubsidiException;
import model.Produk;

// Dibantu AI untuk mengimplementasikan strategi tarif warga Desil 5+ / Umum (tanpa potongan subsidi)
public class HargaUmum implements AturanHarga {
    @Override
    public double hitungSubtotal(Produk produk, int qty) throws KuotaSubsidiException {
        // Faktor subsidi 0.0 (membayar harga dasar normal)
        return produk.hitungHargaAkhir(qty, 0.0);
    }

    @Override
    public String getLabelDesil() {
        return "Desil 5+ / Umum (Non-Subsidi)";
    }
}