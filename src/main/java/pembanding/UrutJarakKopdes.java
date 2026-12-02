package pembanding;

import java.util.Comparator;
import model.Kopdes;

// Dibantu AI untuk membuat Comparator pengurutan Kopdes terdekat berdasarkan koordinat warga
public class UrutJarakKopdes implements Comparator<Kopdes> {
    private final double latUser;
    private final double lonUser;

    public UrutJarakKopdes(double latUser, double lonUser) {
        this.latUser = latUser;
        this.lonUser = lonUser;
    }

    @Override
    public int compare(Kopdes k1, Kopdes k2) {
        double jarak1 = k1.hitungJarakKe(latUser, lonUser);
        double jarak2 = k2.hitungJarakKe(latUser, lonUser);
        return Double.compare(jarak1, jarak2);
    }
}