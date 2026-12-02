package model;

import aturan.HargaDesilPrioritas;
import aturan.HargaDesilRentan;
import aturan.HargaUmum;
import eksepsi.KopdesException;
import java.util.List;
import layanan.KatalogKopdes;
import layanan.LayananSelfService;
import transaksi.TransaksiSelfService;

// Dibantu AI untuk menyusun kelas penguji konsol skema tarif berbasis Desil warga
public class Main {
    public static void main(String[] args) {
        System.out.println(" UJI SKEMA DESIL KOPDES MERAH PUTIH \n");

        KatalogKopdes katalog = new KatalogKopdes();
        LayananSelfService layanan = new LayananSelfService();

        Kopdes kopdesPadangBulan = new Kopdes("KPD-02", "Kopdes Merah Putih Padang Bulan",
                "Jl. Jamin Ginting Km 4, Medan", 3.5585, 98.6532, "08.00 - 18.00");
        katalog.tambahKopdes(kopdesPadangBulan);

        Produk berasSubsidi = new ProdukSubsidi("PRD-01", "Beras SPHP 5kg", 65000, "karung", 2, 10000);
        Produk minyakReguler = new ProdukReguler("PRD-02", "Minyak Goreng 2L", 36000, "pouch", 10.0);

        StokKopdes stokBeras = new StokKopdes("STK-01", kopdesPadangBulan, berasSubsidi, 30);
        StokKopdes stokMinyak = new StokKopdes("STK-02", kopdesPadangBulan, minyakReguler, 30);
        katalog.tambahStok(stokBeras);
        katalog.tambahStok(stokMinyak);

        try {
            // Simulasi 1: Warga Desil 1-2 (Potongan penuh Rp 10.000/karung + diskon 10% reguler)
            TransaksiSelfService trx1 = layanan.buatTransaksiBaru(kopdesPadangBulan, "Budi Santoso", new HargaDesilPrioritas());
            layanan.tambahKeKeranjang(trx1, stokBeras, 1);
            layanan.tambahKeKeranjang(trx1, stokMinyak, 1);
            layanan.selesaikanCheckout(trx1, katalog);
            System.out.println(trx1.toRingkasanTeks());

            // Simulasi 2: Warga Desil 3-4 (Potongan 50% = Rp 5.000/karung + diskon 5% reguler)
            TransaksiSelfService trx2 = layanan.buatTransaksiBaru(kopdesPadangBulan, "Siti Aminah", new HargaDesilRentan());
            layanan.tambahKeKeranjang(trx2, stokBeras, 1);
            layanan.tambahKeKeranjang(trx2, stokMinyak, 1);
            layanan.selesaikanCheckout(trx2, katalog);
            System.out.println(trx2.toRingkasanTeks());

            // Simulasi 3: Warga Desil 5+ / Umum (Harga normal penuh)
            TransaksiSelfService trx3 = layanan.buatTransaksiBaru(kopdesPadangBulan, "Andi Wijaya", new HargaUmum());
            layanan.tambahKeKeranjang(trx3, stokBeras, 1);
            layanan.tambahKeKeranjang(trx3, stokMinyak, 1);
            layanan.selesaikanCheckout(trx3, katalog);
            System.out.println(trx3.toRingkasanTeks());

        } catch (KopdesException e) {
            System.out.println("Galat: " + e.getMessage());
        }
    }
}