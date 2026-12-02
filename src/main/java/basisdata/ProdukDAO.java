package basisdata;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Produk;
import model.ProdukReguler;
import model.ProdukSubsidi;

// Dibantu AI untuk menyusun kelas ProdukDAO dengan pemetaan polimorfik ProdukSubsidi dan ProdukReguler
public class ProdukDAO {

    public void tambah(Produk produk) throws SQLException {
        String sql = "INSERT INTO produk (kode_produk, nama_produk, jenis_produk, harga_dasar, satuan, "
                   + "kuota_maksimal, potongan_subsidi, persen_keringanan_desil) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameterProduk(ps, produk);
            ps.executeUpdate();
        }
    }

    public List<Produk> ambilSemua() throws SQLException {
        List<Produk> daftar = new ArrayList<>();
        String sql = "SELECT kode_produk, nama_produk, jenis_produk, harga_dasar, satuan, "
                   + "kuota_maksimal, potongan_subsidi, persen_keringanan_desil "
                   + "FROM produk ORDER BY kode_produk ASC";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(petakanBaris(rs));
            }
        }
        return daftar;
    }

    public Produk cariByKode(String kodeProduk) throws SQLException {
        String sql = "SELECT kode_produk, nama_produk, jenis_produk, harga_dasar, satuan, "
                   + "kuota_maksimal, potongan_subsidi, persen_keringanan_desil "
                   + "FROM produk WHERE kode_produk = ?";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeProduk);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return petakanBaris(rs);
                }
            }
        }
        return null;
    }

    public void ubah(Produk produk) throws SQLException {
        String sql = "UPDATE produk SET nama_produk = ?, jenis_produk = ?, harga_dasar = ?, satuan = ?, "
                   + "kuota_maksimal = ?, potongan_subsidi = ?, persen_keringanan_desil = ? "
                   + "WHERE kode_produk = ?";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, produk.getNamaProduk());
            if (produk instanceof ProdukSubsidi sub) {
                ps.setString(2, "SUBSIDI");
                ps.setDouble(3, sub.getHargaDasar());
                ps.setString(4, sub.getSatuan());
                ps.setInt(5, sub.getKuotaMaksimal());
                ps.setDouble(6, sub.getPotonganSubsidi());
                ps.setDouble(7, 0);
            } else if (produk instanceof ProdukReguler reg) {
                ps.setString(2, "REGULER");
                ps.setDouble(3, reg.getHargaDasar());
                ps.setString(4, reg.getSatuan());
                ps.setInt(5, 0);
                ps.setDouble(6, 0);
                ps.setDouble(7, reg.getPersenKeringananDesil());
            }
            ps.setString(8, produk.getKodeProduk());
            ps.executeUpdate();
        }
    }

    public void hapus(String kodeProduk) throws SQLException {
        String sql = "DELETE FROM produk WHERE kode_produk = ?";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeProduk);
            ps.executeUpdate();
        }
    }

    private void isiParameterProduk(PreparedStatement ps, Produk produk) throws SQLException {
        ps.setString(1, produk.getKodeProduk());
        ps.setString(2, produk.getNamaProduk());
        if (produk instanceof ProdukSubsidi sub) {
            ps.setString(3, "SUBSIDI");
            ps.setDouble(4, sub.getHargaDasar());
            ps.setString(5, sub.getSatuan());
            ps.setInt(6, sub.getKuotaMaksimal());
            ps.setDouble(7, sub.getPotonganSubsidi());
            ps.setDouble(8, 0);
        } else if (produk instanceof ProdukReguler reg) {
            ps.setString(3, "REGULER");
            ps.setDouble(4, reg.getHargaDasar());
            ps.setString(5, reg.getSatuan());
            ps.setInt(6, 0);
            ps.setDouble(7, 0);
            ps.setDouble(8, reg.getPersenKeringananDesil());
        }
    }

    private Produk petakanBaris(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode_produk");
        String nama = rs.getString("nama_produk");
        String jenis = rs.getString("jenis_produk");
        double harga = rs.getDouble("harga_dasar");
        String satuan = rs.getString("satuan");

        if ("SUBSIDI".equalsIgnoreCase(jenis)) {
            int kuota = rs.getInt("kuota_maksimal");
            double potongan = rs.getDouble("potongan_subsidi");
            return new ProdukSubsidi(kode, nama, harga, satuan, kuota, potongan);
        } else {
            double persen = rs.getDouble("persen_keringanan_desil");
            return new ProdukReguler(kode, nama, harga, satuan, persen);
        }
    }
}