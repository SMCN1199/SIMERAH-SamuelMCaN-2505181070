package model;

import eksepsi.KopdesException;
import java.util.List;

// Dibantu AI untuk menyusun kelas penguji konsol blok pondasi (eksepsi & model)
public class Main {
    public static void main(String[] args) {
        System.out.println("=== UJI BLOK PONDASI SIMERAH (MODEL & EKSEPSI) ===\n");

        // 1. Uji Entitas Kopdes & Perhitungan Jarak Haversine
        Kopdes kopdesA = new Kopdes("KPD-01", "Kopdes Merah Putih Merdeka",
                "Jl. Merdeka No. 10, Medan", 3.5912, 98.6775, "08.00 - 17.00");
        double jarakKm = kopdesA.hitungJarakKe(3.5850, 98.6700);
        System.out.printf("1. Lokasi: %s | Jarak ke warga: %.2f km%n%n",
                kopdesA.getNamaKopdes(), jarakKm);

        // 2. Uji Polimorfisme Produk (Tanpa instanceof)
        Produk berasSubsidi = new ProdukSubsidi("PRD-01", "Beras SPHP 5kg", 65000, "karung", 2, 10000);
        Produk minyakReguler = new ProdukReguler("PRD-02", "Minyak Goreng 2L", 36000, "pouch", 5.0);

        List<Produk> katalog = List.of(berasSubsidi, minyakReguler);
        System.out.println("2. Uji Polimorfisme Harga (Pembeli: Anggota Koperasi, Qty: 2):");
        for (Produk p : katalog) {
            try {
                double total = p.hitungHargaAkhir(2, true);
                System.out.printf("   - [%s] %s -> Total: Rp %.0f%n",
                        p.getJenisProduk(), p.getNamaProduk(), total);
            } catch (KopdesException e) {
                System.out.println("   - Gagal: " + e.getMessage());
            }
        }

        // 3. Uji Custom Exception (Kuota Subsidi Terlampaui)
        System.out.println("\n3. Uji Eksepsi Kuota Subsidi (Beli 3 karung, maks 2):");
        try {
            berasSubsidi.hitungHargaAkhir(3, true);
        } catch (KopdesException e) {
            System.out.println("   - Berhasil ditolak sistem: " + e.getMessage());
        }

        // 4. Uji StokKopdes & Interface Exportable
        System.out.println("\n4. Uji StokKopdes & Pengurangan Stok:");
        StokKopdes stokBeras = new StokKopdes("STK-001", kopdesA, berasSubsidi, 10);
        System.out.println("   - Awal  : " + stokBeras.toRingkasanTeks());
        try {
            stokBeras.kurangiStok(2);
            System.out.println("   - Sisa  : " + stokBeras.toRingkasanTeks());
            System.out.println("   - CSV   : " + stokBeras.toCsvRow());
            // Uji beli melebihi sisa stok (minta 20, sisa 8)
            stokBeras.kurangiStok(20);
        } catch (KopdesException e) {
            System.out.println("   - Berhasil ditolak sistem: " + e.getMessage());
        }
    }
}