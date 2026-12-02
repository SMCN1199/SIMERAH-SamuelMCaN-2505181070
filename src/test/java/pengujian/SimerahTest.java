package pengujian;

import aturan.HargaDesilPrioritas;
import aturan.HargaDesilRentan;
import aturan.HargaUmum;
import eksepsi.KuotaSubsidiException;
import eksepsi.StokTidakCukupException;
import java.util.List;
import layanan.KatalogKopdes;
import layanan.LayananSelfService;
import model.Kopdes;
import model.ProdukReguler;
import model.ProdukSubsidi;
import model.StokKopdes;
import org.junit.jupiter.api.Test;
import transaksi.TransaksiSelfService;

import static org.junit.jupiter.api.Assertions.*;

// Dibantu AI untuk menyusun pengujian unit otomatis (JUnit 5) terhadap logika jarak, Desil, dan validasi stok
public class SimerahTest {

    @Test
    public void testUrutKopdesTerdekatHaversine() {
        KatalogKopdes katalog = new KatalogKopdes();
        Kopdes merdeka = new Kopdes("KPD-01", "Kopdes Merdeka", "Medan Barat", 3.5912, 98.6775, "08.00-17.00");
        Kopdes padangBulan = new Kopdes("KPD-02", "Kopdes Padang Bulan", "Medan Baru", 3.5585, 98.6532, "08.00-18.00");
        Kopdes tembung = new Kopdes("KPD-03", "Kopdes Tembung", "Medan Tembung", 3.5945, 98.7180, "07.30-16.30");

        katalog.tambahKopdes(merdeka);
        katalog.tambahKopdes(padangBulan);
        katalog.tambahKopdes(tembung);

        // Titik warga di sekitar USU / Padang Bulan
        List<Kopdes> hasil = katalog.urutKopdesTerdekat(3.5650, 98.6560);
        assertEquals("KPD-02", hasil.get(0).getIdKopdes(), "Kopdes Padang Bulan harus berada di urutan pertama");
        assertEquals("KPD-03", hasil.get(2).getIdKopdes(), "Kopdes Tembung harus berada di urutan terjauh");
    }

    @Test
    public void testStrategiTarifBerbasisDesil() throws Exception {
        ProdukSubsidi beras = new ProdukSubsidi("PRD-01", "Beras SPHP 5kg", 65000, "karung", 2, 10000);

        double bayarDesil1 = new HargaDesilPrioritas().hitungSubtotal(beras, 1);
        double bayarDesil3 = new HargaDesilRentan().hitungSubtotal(beras, 1);
        double bayarUmum = new HargaUmum().hitungSubtotal(beras, 1);

        assertEquals(55000, bayarDesil1, 0.01, "Desil 1-2 mendapat potongan penuh Rp 10.000");
        assertEquals(60000, bayarDesil3, 0.01, "Desil 3-4 mendapat potongan 50% (Rp 5.000)");
        assertEquals(65000, bayarUmum, 0.01, "Desil 5+ / Umum membayar harga normal");
    }

    @Test
    public void testValidasiKuotaDanStokSelfService() throws Exception {
        KatalogKopdes katalog = new KatalogKopdes();
        LayananSelfService layanan = new LayananSelfService();

        Kopdes kpd = new Kopdes("KPD-02", "Kopdes Padang Bulan", "Medan Baru", 3.5585, 98.6532, "08.00-18.00");
        ProdukSubsidi beras = new ProdukSubsidi("PRD-01", "Beras SPHP 5kg", 65000, "karung", 2, 10000);
        ProdukReguler gula = new ProdukReguler("PRD-03", "Gula Pasir 1kg", 17500, "bungkus", 10.0);

        StokKopdes stokBeras = new StokKopdes("STK-01", kpd, beras, 10);
        StokKopdes stokGula = new StokKopdes("STK-02", kpd, gula, 3);
        katalog.tambahKopdes(kpd);
        katalog.tambahStok(stokBeras);
        katalog.tambahStok(stokGula);

        TransaksiSelfService trx = layanan.buatTransaksiBaru(kpd, "Budi Santoso", new HargaDesilPrioritas());

        // Melebihi kuota maksimal subsidi (maks 2) harus melempar KuotaSubsidiException
        assertThrows(KuotaSubsidiException.class, () -> layanan.tambahKeKeranjang(trx, stokBeras, 3));

        // Melebihi stok tersedia (stok 3) harus melempar StokTidakCukupException
        assertThrows(StokTidakCukupException.class, () -> layanan.tambahKeKeranjang(trx, stokGula, 5));

        // Transaksi valid memotong stok secara otomatis
        layanan.tambahKeKeranjang(trx, stokBeras, 2);
        layanan.selesaikanCheckout(trx, katalog);
        assertEquals(8, stokBeras.getJumlahStok());
        assertTrue(trx.getKodeTransaksi().startsWith("KMP-"));
    }
}