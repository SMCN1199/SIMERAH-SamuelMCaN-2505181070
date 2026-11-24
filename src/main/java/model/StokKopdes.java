package model;

import eksepsi.DataTidakValidException;
import eksepsi.StokTidakCukupException;
import java.io.Serializable;

// Dibantu AI untuk merancang kelas StokKopdes yang mengimplementasikan interface Exportable
public class StokKopdes implements Exportable, Serializable {
    private static final long serialVersionUID = 1L;

    private final String idStok;
    private final Kopdes kopdes;
    private final Produk produk;
    private int jumlahStok;

    public StokKopdes(String idStok, Kopdes kopdes, Produk produk, int jumlahStok) {
        this.idStok = idStok;
        this.kopdes = kopdes;
        this.produk = produk;
        this.jumlahStok = jumlahStok;
    }

    public void kurangiStok(int qty) throws StokTidakCukupException {
        if (qty > jumlahStok) {
            throw new StokTidakCukupException(produk.getNamaProduk(), qty, jumlahStok);
        }
        this.jumlahStok -= qty;
    }

    public void tambahStok(int qty) throws DataTidakValidException {
        if (qty <= 0) {
            throw new DataTidakValidException("Jumlah Stok", "Jumlah penambahan stok harus lebih dari 0.");
        }
        this.jumlahStok += qty;
    }

    @Override
    public String toCsvRow() {
        return String.format("%s,%s,%s,%s,%d",
                idStok, kopdes.getNamaKopdes(), produk.getKodeProduk(),
                produk.getNamaProduk(), jumlahStok);
    }

    @Override
    public String toRingkasanTeks() {
        return String.format("[%s] %-22s | Stok: %d %s",
                kopdes.getNamaKopdes(), produk.getNamaProduk(), jumlahStok, produk.getSatuan());
    }

    public String getIdStok() { return idStok; }
    public Kopdes getKopdes() { return kopdes; }
    public Produk getProduk() { return produk; }
    public int getJumlahStok() { return jumlahStok; }
}