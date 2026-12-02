package model;

import aturan.HargaDesilPrioritas;
import basisdata.KopdesDAO;
import basisdata.StokDAO;
import basisdata.TransaksiDAO;
import berkas.PengeksporLaporan;
import java.nio.file.Path;
import java.util.List;
import layanan.KatalogKopdes;
import layanan.LayananSelfService;
import transaksi.TransaksiSelfService;

// Dibantu AI untuk menyusun kelas penguji konsol koneksi MySQL, DAO, dan ekspor berkas (Checkpoint 2)
public class Main {
    public static void main(String[] args) {
        System.out.println("=== UJI CHECKPOINT 2: MYSQL DAO & BERKAS SIMERAH ===\n");

        try {
            KopdesDAO kopdesDAO = new KopdesDAO();
            StokDAO stokDAO = new StokDAO();
            TransaksiDAO transaksiDAO = new TransaksiDAO();

            // 1. Muat data Kopdes & Stok dari MySQL ke KatalogKopdes
            KatalogKopdes katalog = new KatalogKopdes();
            katalog.muatUlangKopdes(kopdesDAO.ambilSemua());
            katalog.muatUlangStok(stokDAO.ambilSemua());

            System.out.println("1. Data Kopdes berhasil dimuat dari MySQL:");
            for (Kopdes k : katalog.urutKopdesTerdekat(3.5650, 98.6560)) {
                System.out.printf("   - %-33s (%.2f km)%n", k.getNamaKopdes(), k.hitungJarakKe(3.5650, 98.6560));
            }

            // 2. Uji Transaksi & Simpan ke MySQL
            Kopdes kopdesPilihan = katalog.cariKopdesById("KPD-02");
            List<StokKopdes> stokKpd02 = katalog.daftarStokDiKopdes("KPD-02");
            StokKopdes stokPertama = stokKpd02.get(0);

            LayananSelfService layanan = new LayananSelfService();
            TransaksiSelfService trx = layanan.buatTransaksiBaru(
                    kopdesPilihan, "Rahmat Hidayat", new HargaDesilPrioritas());
            layanan.tambahKeKeranjang(trx, stokPertama, 1);
            layanan.selesaikanCheckout(trx, katalog);

            // Simpan ke tabel transaksi & detail_transaksi MySQL
            transaksiDAO.simpanTransaksi(trx);
            System.out.println("\n2. Transaksi berhasil disimpan ke MySQL:\n" + trx.toRingkasanTeks());

            // 3. Uji Ekspor Struk & Laporan CSV ke berkas lokal
            PengeksporLaporan pengekspor = new PengeksporLaporan();
            pengekspor.simpanStrukTunggal(Path.of("struk_uji.txt"), trx);
            pengekspor.eksporKeCsv(Path.of("laporan_stok_uji.csv"),
                    "ID_STOK,NAMA_KOPDES,KODE_PRODUK,NAMA_PRODUK,STOK", katalog.semuaStok());

            System.out.println("3. Berkas 'struk_uji.txt' dan 'laporan_stok_uji.csv' berhasil dibuat!");
        } catch (Exception e) {
            System.out.println("Terjadi galat saat uji Checkpoint 2: " + e.getMessage());
            e.printStackTrace();
        }
    }
}