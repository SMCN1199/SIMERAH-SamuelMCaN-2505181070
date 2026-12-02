package layanan;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Kopdes;
import model.StokKopdes;
import pembanding.UrutJarakKopdes;
import pembanding.UrutNamaProduk;

// Dibantu AI untuk menyusun kelas KatalogKopdes menggunakan Map dan List sesuai Syarat Teknis No. 3
public class KatalogKopdes {
    private final Map<String, Kopdes> mapKopdes = new HashMap<>();
    private final Map<String, StokKopdes> mapStok = new HashMap<>();

    public synchronized void tambahKopdes(Kopdes kopdes) {
        if (kopdes != null) {
            mapKopdes.put(kopdes.getIdKopdes(), kopdes);
        }
    }

    public synchronized void muatUlangKopdes(List<Kopdes> daftar) {
        mapKopdes.clear();
        for (Kopdes k : daftar) {
            tambahKopdes(k);
        }
    }

    public synchronized void tambahStok(StokKopdes stok) {
        if (stok != null) {
            mapStok.put(stok.getIdStok(), stok);
        }
    }

    public synchronized void muatUlangStok(List<StokKopdes> daftar) {
        mapStok.clear();
        for (StokKopdes s : daftar) {
            tambahStok(s);
        }
    }

    public synchronized Kopdes cariKopdesById(String idKopdes) {
        return mapKopdes.get(idKopdes);
    }

    public synchronized StokKopdes cariStokById(String idStok) {
        return mapStok.get(idStok);
    }

    public synchronized List<Kopdes> urutKopdesTerdekat(double latUser, double lonUser) {
        List<Kopdes> hasil = new ArrayList<>(mapKopdes.values());
        hasil.sort(new UrutJarakKopdes(latUser, lonUser));
        return hasil;
    }

    public synchronized List<StokKopdes> daftarStokDiKopdes(String idKopdes) {
        List<StokKopdes> hasil = new ArrayList<>();
        for (StokKopdes s : mapStok.values()) {
            if (s.getKopdes().getIdKopdes().equals(idKopdes)) {
                hasil.add(s);
            }
        }
        hasil.sort(new UrutNamaProduk());
        return hasil;
    }

    public synchronized List<StokKopdes> semuaStok() {
        List<StokKopdes> hasil = new ArrayList<>(mapStok.values());
        hasil.sort(new UrutNamaProduk());
        return hasil;
    }
}