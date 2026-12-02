package transaksi;

import aturan.AturanHarga;
import eksepsi.KuotaSubsidiException;
import java.io.Serializable;
import model.Produk;

// Dibantu AI untuk menyusun kelas DetailTransaksi dengan injeksi Strategy Pattern AturanHarga
public class DetailTransaksi implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Produk produk;
    private final int jumlah;
    private final double subtotal;

    public DetailTransaksi(Produk produk, int jumlah, AturanHarga aturanHarga) throws KuotaSubsidiException {
        this.produk = produk;
        this.jumlah = jumlah;
        this.subtotal = aturanHarga.hitungSubtotal(produk, jumlah);
    }

    public Produk getProduk() { return produk; }
    public int getJumlah() { return jumlah; }
    public double getSubtotal() { return subtotal; }

    public String toBarisStruk() {
        return String.format("%-20s x%-3d = Rp %.0f", produk.getNamaProduk(), jumlah, subtotal);
    }
}