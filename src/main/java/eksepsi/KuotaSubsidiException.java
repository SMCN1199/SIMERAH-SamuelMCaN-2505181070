package eksepsi;

// Dibantu AI untuk membuat kelas turunan eksepsi pembatasan kuota pembelian produk subsidi
public class KuotaSubsidiException extends KopdesException {
    private static final long serialVersionUID = 1L;

    public KuotaSubsidiException(String namaProduk, int kuotaMaksimal) {
        super("Pembelian " + namaProduk + " melebihi batas kuota subsidi maksimal (" + kuotaMaksimal + " per transaksi).");
    }
}