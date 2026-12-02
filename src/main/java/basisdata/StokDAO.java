package basisdata;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Kopdes;
import model.Produk;
import model.StokKopdes;

// Dibantu AI untuk menyusun kelas StokDAO dengan relasi foreign key ke Kopdes dan Produk
public class StokDAO {
    private final KopdesDAO kopdesDAO = new KopdesDAO();
    private final ProdukDAO produkDAO = new ProdukDAO();

    public void tambah(StokKopdes stok) throws SQLException {
        String sql = "INSERT INTO stok_kopdes (id_stok, id_kopdes, kode_produk, jumlah_stok) VALUES (?, ?, ?, ?)";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, stok.getIdStok());
            ps.setString(2, stok.getKopdes().getIdKopdes());
            ps.setString(3, stok.getProduk().getKodeProduk());
            ps.setInt(4, stok.getJumlahStok());
            ps.executeUpdate();
        }
    }

    public List<StokKopdes> ambilSemua() throws SQLException {
        List<StokKopdes> daftar = new ArrayList<>();
        String sql = "SELECT id_stok, id_kopdes, kode_produk, jumlah_stok FROM stok_kopdes ORDER BY id_stok ASC";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                StokKopdes stok = petakanBaris(rs);
                if (stok != null) {
                    daftar.add(stok);
                }
            }
        }
        return daftar;
    }

    public void perbaruiJumlahStok(String idStok, int jumlahBaru) throws SQLException {
        String sql = "UPDATE stok_kopdes SET jumlah_stok = ? WHERE id_stok = ?";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jumlahBaru);
            ps.setString(2, idStok);
            ps.executeUpdate();
        }
    }

    public void hapus(String idStok) throws SQLException {
        String sql = "DELETE FROM stok_kopdes WHERE id_stok = ?";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idStok);
            ps.executeUpdate();
        }
    }

    private StokKopdes petakanBaris(ResultSet rs) throws SQLException {
        String idStok = rs.getString("id_stok");
        String idKopdes = rs.getString("id_kopdes");
        String kodeProduk = rs.getString("kode_produk");
        int jumlah = rs.getInt("jumlah_stok");

        Kopdes kopdes = kopdesDAO.cariById(idKopdes);
        Produk produk = produkDAO.cariByKode(kodeProduk);
        if (kopdes == null || produk == null) {
            return null;
        }
        return new StokKopdes(idStok, kopdes, produk, jumlah);
    }
}