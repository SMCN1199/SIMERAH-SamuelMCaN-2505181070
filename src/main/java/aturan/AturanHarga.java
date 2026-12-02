package aturan;

import eksepsi.KuotaSubsidiException;
import model.Produk;

// Dibantu AI untuk menerapkan Strategy Pattern berbasis kelompok Desil kesejahteraan warga.
// Pola Strategy dipilih agar kebijakan penyaluran subsidi tiap kelompok desil terpisah dari kelas transaksi dan antarmuka.
// Skenario perubahan 1: Pemerintah desa memperluas cakupan subsidi penuh hingga Desil 3 saat terjadi lonjakan harga pangan.
// Skenario perubahan 2: Koperasi menambah skema harga khusus kelompok tani atau pelaku UMKM desa tanpa mengubah alur kasir mandiri.
public interface AturanHarga {
    double hitungSubtotal(Produk produk, int qty) throws KuotaSubsidiException;
    String getLabelDesil();
}