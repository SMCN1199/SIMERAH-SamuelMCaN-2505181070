package pembanding;

import java.util.Comparator;
import model.StokKopdes;

// Dibantu AI untuk membuat Comparator pengurutan katalog stok berdasarkan nama produk
public class UrutNamaProduk implements Comparator<StokKopdes> {
    @Override
    public int compare(StokKopdes s1, StokKopdes s2) {
        return s1.getProduk().getNamaProduk().compareToIgnoreCase(s2.getProduk().getNamaProduk());
    }
}