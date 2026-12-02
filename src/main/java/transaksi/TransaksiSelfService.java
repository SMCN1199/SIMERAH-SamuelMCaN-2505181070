package transaksi;

import aturan.AturanHarga;
import eksepsi.DataTidakValidException;
import eksepsi.KuotaSubsidiException;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.Exportable;
import model.Kopdes;
import model.Produk;

// Dibantu AI untuk menyusun kelas TransaksiSelfService berbasis kelompok Desil warga
public class TransaksiSelfService implements Exportable, Serializable {
    private static final long serialVersionUID = 1L;

    private final String kodeTransaksi;
    private final LocalDateTime waktuTransaksi;
    private final Kopdes kopdes;
    private final String namaPembeli;
    private final AturanHarga aturanHarga;
    private final List<DetailTransaksi> daftarDetail = new ArrayList<>();

    public TransaksiSelfService(String kodeTransaksi, Kopdes kopdes, String namaPembeli, AturanHarga aturanHarga)
            throws DataTidakValidException {
        if (namaPembeli == null || namaPembeli.isBlank()) {
            throw new DataTidakValidException("Nama Pembeli", "Nama warga wajib diisi pada kios self-service.");
        }
        if (aturanHarga == null) {
            throw new DataTidakValidException("Kategori Desil", "Kategori Desil warga wajib dipilih.");
        }
        this.kodeTransaksi = kodeTransaksi;
        this.waktuTransaksi = LocalDateTime.now();
        this.kopdes = kopdes;
        this.namaPembeli = namaPembeli.trim();
        this.aturanHarga = aturanHarga;
    }

    public void tambahItem(Produk produk, int qty) throws KuotaSubsidiException, DataTidakValidException {
        if (qty <= 0) {
            throw new DataTidakValidException("Jumlah Beli", "Jumlah pembelian minimal 1 item.");
        }
        daftarDetail.add(new DetailTransaksi(produk, qty, aturanHarga));
    }

    public double hitungTotalBayar() {
        double total = 0;
        for (DetailTransaksi d : daftarDetail) {
            total += d.getSubtotal();
        }
        return total;
    }

    @Override
    public String toCsvRow() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return String.format("%s,%s,%s,%s,%s,%.0f",
                kodeTransaksi, waktuTransaksi.format(fmt), kopdes.getNamaKopdes(),
                namaPembeli, aturanHarga.getLabelDesil(), hitungTotalBayar());
    }

    @Override
    public String toRingkasanTeks() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        StringBuilder sb = new StringBuilder();
        sb.append("STRUK SELF-SERVICE KOPDES MERAH PUTIH \n");
        sb.append("No. Transaksi : ").append(kodeTransaksi).append("\n");
        sb.append("Waktu         : ").append(waktuTransaksi.format(fmt)).append("\n");
        sb.append("Unit Kopdes   : ").append(kopdes.getNamaKopdes()).append("\n");
        sb.append("Warga         : ").append(namaPembeli).append("\n");
        sb.append("Kategori      : ").append(aturanHarga.getLabelDesil()).append("\n");
        sb.append("---------------------------------------------\n");
        for (DetailTransaksi d : daftarDetail) {
            sb.append(d.toBarisStruk()).append("\n");
        }
        sb.append("---------------------------------------------\n");
        sb.append(String.format("TOTAL BAYAR   : Rp %.0f%n", hitungTotalBayar()));
        return sb.toString();
    }

    public String getKodeTransaksi() { return kodeTransaksi; }
    public LocalDateTime getWaktuTransaksi() { return waktuTransaksi; }
    public Kopdes getKopdes() { return kopdes; }
    public String getNamaPembeli() { return namaPembeli; }
    public AturanHarga getAturanHarga() { return aturanHarga; }
    public List<DetailTransaksi> getDaftarDetail() { return Collections.unmodifiableList(daftarDetail); }
}