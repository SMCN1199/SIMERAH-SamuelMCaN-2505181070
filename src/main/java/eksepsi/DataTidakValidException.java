package eksepsi;

// Dibantu AI untuk membuat kelas turunan eksepsi validasi masukan pengguna
public class DataTidakValidException extends KopdesException {
    private static final long serialVersionUID = 1L;
    private final String namaKolom;

    public DataTidakValidException(String namaKolom, String pesan) {
        super(pesan);
        this.namaKolom = namaKolom;
    }

    public String getNamaKolom() {
        return namaKolom;
    }
}