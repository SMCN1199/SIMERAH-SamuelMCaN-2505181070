package eksepsi;

// Dibantu AI untuk menyusun kelas eksepsi induk buatan sendiri sesuai Syarat Teknis No. 4
public class KopdesException extends Exception {
    private static final long serialVersionUID = 1L;

    public KopdesException(String pesan) {
        super(pesan);
    }

    public KopdesException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}