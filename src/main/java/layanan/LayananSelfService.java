package layanan;

import aturan.AturanHarga;
import eksepsi.DataTidakValidException;
import eksepsi.KuotaSubsidiException;
import eksepsi.StokTidakCukupException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.Kopdes;
import model.StokKopdes;
import transaksi.DetailTransaksi;
import transaksi.TransaksiSelfService;

// Dibantu AI untuk menyusun logika bisnis transaksi self-service berbasis kategori Desil dengan kode KMP
public class LayananSelfService {
    private final List<TransaksiSelfService> riwayatTransaksi = new ArrayList<>();
    private int nomorUrut = 1;

    public synchronized void setNomorUrut(int nomorUrut) {
        this.nomorUrut = Math.max(1, nomorUrut);
    }

    public synchronized TransaksiSelfService buatTransaksiBaru(Kopdes kopdes, String namaPembeli, AturanHarga aturanHarga)
            throws DataTidakValidException {
        if (kopdes == null) {
            throw new DataTidakValidException("Unit Kopdes", "Pilih unit Kopdes terlebih dahulu sebelum belanja.");
        }
        String kode = String.format("KMP-%04d", nomorUrut++);
        return new TransaksiSelfService(kode, kopdes, namaPembeli, aturanHarga);
    }

    public synchronized void tambahKeKeranjang(TransaksiSelfService transaksi, StokKopdes stok, int qty)
            throws StokTidakCukupException, KuotaSubsidiException, DataTidakValidException {
        if (qty > stok.getJumlahStok()) {
            throw new StokTidakCukupException(stok.getProduk().getNamaProduk(), qty, stok.getJumlahStok());
        }
        transaksi.tambahItem(stok.getProduk(), qty);
    }

    public synchronized void selesaikanCheckout(TransaksiSelfService transaksi, KatalogKopdes katalog)
            throws StokTidakCukupException, DataTidakValidException {
        if (transaksi.getDaftarDetail().isEmpty()) {
            throw new DataTidakValidException("Keranjang", "Keranjang belanja masih kosong.");
        }

        List<StokKopdes> stokTerpakai = new ArrayList<>();
        for (DetailTransaksi detail : transaksi.getDaftarDetail()) {
            StokKopdes cocok = cariStokProdukDiKopdes(katalog, transaksi.getKopdes().getIdKopdes(),
                    detail.getProduk().getKodeProduk());
            if (cocok == null || detail.getJumlah() > cocok.getJumlahStok()) {
                int tersedia = (cocok == null) ? 0 : cocok.getJumlahStok();
                throw new StokTidakCukupException(detail.getProduk().getNamaProduk(), detail.getJumlah(), tersedia);
            }
            stokTerpakai.add(cocok);
        }

        for (int i = 0; i < transaksi.getDaftarDetail().size(); i++) {
            int qty = transaksi.getDaftarDetail().get(i).getJumlah();
            stokTerpakai.get(i).kurangiStok(qty);
        }
        riwayatTransaksi.add(transaksi);
    }

    private StokKopdes cariStokProdukDiKopdes(KatalogKopdes katalog, String idKopdes, String kodeProduk) {
        for (StokKopdes s : katalog.daftarStokDiKopdes(idKopdes)) {
            if (s.getProduk().getKodeProduk().equals(kodeProduk)) {
                return s;
            }
        }
        return null;
    }

    public synchronized List<TransaksiSelfService> getRiwayatTransaksi() {
        return Collections.unmodifiableList(riwayatTransaksi);
    }
}