package eksepsi;

// Dibantu AI untuk membuat kelas turunan eksepsi validasi ketersediaan stok barang di Kopdes
public class StokTidakCukupException extends KopdesException {
    private static final long serialVersionUID = 1L;

    public StokTidakCukupException(String namaProduk, int diminta, int tersedia) {
        super("Stok " + namaProduk + " tidak mencukupi. Diminta: " + diminta + ", tersedia: " + tersedia + ".");
    }
}