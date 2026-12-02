package kontrol;

import aturan.AturanHarga;
import basisdata.KopdesDAO;
import basisdata.ProdukDAO;
import basisdata.StokDAO;
import basisdata.TransaksiDAO;
import berkas.CadanganObjek;
import berkas.PengeksporLaporan;
import eksepsi.DataTidakValidException;
import eksepsi.KuotaSubsidiException;
import eksepsi.StokTidakCukupException;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import layanan.KatalogKopdes;
import layanan.LayananSelfService;
import model.Kopdes;
import model.Produk;
import model.ProdukReguler;
import model.ProdukSubsidi;
import model.StokKopdes;
import transaksi.TransaksiSelfService;

// Dibantu AI untuk menyusun Controller terpisah yang menghubungkan lapisan GUI, Layanan, DAO MySQL, dan Berkas
public class KontrolSimerah {
    private final KopdesDAO kopdesDAO = new KopdesDAO();
    private final ProdukDAO produkDAO = new ProdukDAO();
    private final StokDAO stokDAO = new StokDAO();
    private final TransaksiDAO transaksiDAO = new TransaksiDAO();

    private final KatalogKopdes katalog = new KatalogKopdes();
    private final LayananSelfService layananSelfService = new LayananSelfService();
    private final PengeksporLaporan pengeksporLaporan = new PengeksporLaporan();
    private final CadanganObjek cadanganObjek = new CadanganObjek();

    public void sinkronkanDariDatabase() throws SQLException {
        katalog.muatUlangKopdes(kopdesDAO.ambilSemua());
        katalog.muatUlangStok(stokDAO.ambilSemua());
        layananSelfService.setNomorUrut(transaksiDAO.ambilNomorUrutBerikutnya());
    }

    // --- Kueri Katalog & Jarak ---
    public List<Kopdes> ambilKopdesTerdekat(double latUser, double lonUser) {
        return katalog.urutKopdesTerdekat(latUser, lonUser);
    }

    public List<Kopdes> ambilSemuaKopdes() throws SQLException {
        return kopdesDAO.ambilSemua();
    }

    public List<Produk> ambilSemuaProduk() throws SQLException {
        return produkDAO.ambilSemua();
    }

    public List<StokKopdes> ambilStokDiKopdes(String idKopdes) {
        return katalog.daftarStokDiKopdes(idKopdes);
    }

    public List<StokKopdes> ambilSemuaStok() {
        return katalog.semuaStok();
    }

    public Kopdes cariKopdesById(String idKopdes) {
        return katalog.cariKopdesById(idKopdes);
    }

    public StokKopdes cariStokById(String idStok) {
        return katalog.cariStokById(idStok);
    }

    // --- CRUD Master Unit Kopdes ---
    public void tambahKopdes(String id, String nama, String alamat, double lat, double lon, String jam)
            throws DataTidakValidException, SQLException {
        if (id == null || id.isBlank() || nama == null || nama.isBlank() || alamat == null || alamat.isBlank()) {
            throw new DataTidakValidException("Data Kopdes", "ID, Nama, dan Alamat unit Kopdes wajib diisi.");
        }
        Kopdes baru = new Kopdes(id.trim(), nama.trim(), alamat.trim(), lat, lon,
                (jam == null || jam.isBlank()) ? "08.00 - 17.00" : jam.trim());
        kopdesDAO.tambah(baru);
        sinkronkanDariDatabase();
    }

    public void ubahKopdes(String id, String nama, String alamat, double lat, double lon, String jam)
            throws DataTidakValidException, SQLException {
        if (id == null || id.isBlank() || nama == null || nama.isBlank() || alamat == null || alamat.isBlank()) {
            throw new DataTidakValidException("Data Kopdes", "ID, Nama, dan Alamat unit Kopdes wajib diisi.");
        }
        Kopdes diubah = new Kopdes(id.trim(), nama.trim(), alamat.trim(), lat, lon, jam.trim());
        kopdesDAO.ubah(diubah);
        sinkronkanDariDatabase();
    }

    public void hapusKopdes(String idKopdes) throws SQLException {
        kopdesDAO.hapus(idKopdes);
        sinkronkanDariDatabase();
    }

    // --- CRUD Master Produk & Kelola Stok ---
    public void tambahProdukSubsidi(String kode, String nama, double harga, String satuan, int kuota, double potongan)
            throws DataTidakValidException, SQLException {
        validasiInputProduk(kode, nama, harga, satuan);
        Produk p = new ProdukSubsidi(kode.trim(), nama.trim(), harga, satuan.trim(), kuota, potongan);
        produkDAO.tambah(p);
    }

    public void tambahProdukReguler(String kode, String nama, double harga, String satuan, double persenKeringanan)
            throws DataTidakValidException, SQLException {
        validasiInputProduk(kode, nama, harga, satuan);
        Produk p = new ProdukReguler(kode.trim(), nama.trim(), harga, satuan.trim(), persenKeringanan);
        produkDAO.tambah(p);
    }

    public void hapusProduk(String kodeProduk) throws SQLException {
        produkDAO.hapus(kodeProduk);
        sinkronkanDariDatabase();
    }

    public void tambahStokBaru(String idStok, String idKopdes, String kodeProduk, int jumlahAwal)
            throws DataTidakValidException, SQLException {
        if (idStok == null || idStok.isBlank() || jumlahAwal < 0) {
            throw new DataTidakValidException("Stok Kopdes", "ID Stok wajib diisi dan jumlah tidak boleh negatif.");
        }
        Kopdes k = kopdesDAO.cariById(idKopdes);
        Produk p = produkDAO.cariByKode(kodeProduk);
        if (k == null || p == null) {
            throw new DataTidakValidException("Referensi", "Unit Kopdes atau Produk tidak ditemukan di database.");
        }
        stokDAO.tambah(new StokKopdes(idStok.trim(), k, p, jumlahAwal));
        sinkronkanDariDatabase();
    }

    public void tambahJumlahStok(String idStok, int tambahanQty)
            throws DataTidakValidException, SQLException {
        StokKopdes stok = katalog.cariStokById(idStok);
        if (stok == null) {
            throw new DataTidakValidException("ID Stok", "Data stok tidak ditemukan.");
        }
        stok.tambahStok(tambahanQty);
        stokDAO.perbaruiJumlahStok(idStok, stok.getJumlahStok());
        sinkronkanDariDatabase();
    }

    private void validasiInputProduk(String kode, String nama, double harga, String satuan)
            throws DataTidakValidException {
        if (kode == null || kode.isBlank() || nama == null || nama.isBlank() || satuan == null || satuan.isBlank()) {
            throw new DataTidakValidException("Data Produk", "Kode, Nama, dan Satuan produk wajib diisi.");
        }
        if (harga <= 0) {
            throw new DataTidakValidException("Harga Dasar", "Harga produk harus lebih dari Rp 0.");
        }
    }

    // --- Alur Transaksi Self-Service ---
    public TransaksiSelfService mulaiTransaksi(Kopdes kopdes, String namaWarga, AturanHarga aturanHarga)
            throws DataTidakValidException {
        return layananSelfService.buatTransaksiBaru(kopdes, namaWarga, aturanHarga);
    }

    public void tambahItemKeranjang(TransaksiSelfService trx, StokKopdes stok, int qty)
            throws StokTidakCukupException, KuotaSubsidiException, DataTidakValidException {
        layananSelfService.tambahKeKeranjang(trx, stok, qty);
    }

    public void selesaikanDanSimpanTransaksi(TransaksiSelfService trx)
            throws StokTidakCukupException, DataTidakValidException, SQLException {
        layananSelfService.selesaikanCheckout(trx, katalog);
        transaksiDAO.simpanTransaksi(trx);
        sinkronkanDariDatabase();
    }

    // --- Riwayat & Ekspor Berkas ---
    public List<String[]> ambilRiwayatTransaksiDB() throws SQLException {
        return transaksiDAO.ambilRingkasanRiwayat();
    }

    public void simpanStrukTransaksi(Path tujuan, TransaksiSelfService trx) throws IOException {
        pengeksporLaporan.simpanStrukTunggal(tujuan, trx);
    }

    public void eksporStokKeCsv(Path tujuan) throws IOException {
        pengeksporLaporan.eksporKeCsv(tujuan,
                "ID_STOK,NAMA_KOPDES,KODE_PRODUK,NAMA_PRODUK,STOK", katalog.semuaStok());
    }

    public void eksporStokKeTeks(Path tujuan) throws IOException {
        pengeksporLaporan.eksporKeTeks(tujuan,
                "LAPORAN INVENTARIS STOK KOPDES MERAH PUTIH", katalog.semuaStok());
    }

    public void cadangkanStokBiner(Path tujuan) throws IOException {
        cadanganObjek.simpanDaftar(tujuan, katalog.semuaStok());
    }
}