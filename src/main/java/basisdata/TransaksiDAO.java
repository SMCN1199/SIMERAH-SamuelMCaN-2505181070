package basisdata;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import transaksi.DetailTransaksi;
import transaksi.TransaksiSelfService;

// Dibantu AI untuk menyusun kelas TransaksiDAO dengan transaksi SQL atomik (commit/rollback)
public class TransaksiDAO {

    public void simpanTransaksi(TransaksiSelfService trx) throws SQLException {
        String sqlHeader = "INSERT INTO transaksi (kode_transaksi, waktu_transaksi, id_kopdes, nama_pembeli, kategori_desil, total_bayar) "
                         + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO detail_transaksi (kode_transaksi, kode_produk, jumlah, subtotal) "
                         + "VALUES (?, ?, ?, ?)";
        String sqlPotongStok = "UPDATE stok_kopdes SET jumlah_stok = jumlah_stok - ? "
                             + "WHERE id_kopdes = ? AND kode_produk = ?";

        Connection conn = KoneksiDB.getInstance().getConnection();
        boolean autoCommitAwal = conn.getAutoCommit();
        conn.setAutoCommit(false);

        try (PreparedStatement psHeader = conn.prepareStatement(sqlHeader);
             PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
             PreparedStatement psStok = conn.prepareStatement(sqlPotongStok)) {

            // 1. Simpan header transaksi
            psHeader.setString(1, trx.getKodeTransaksi());
            psHeader.setTimestamp(2, Timestamp.valueOf(trx.getWaktuTransaksi()));
            psHeader.setString(3, trx.getKopdes().getIdKopdes());
            psHeader.setString(4, trx.getNamaPembeli());
            psHeader.setString(5, trx.getAturanHarga().getLabelDesil());
            psHeader.setDouble(6, trx.hitungTotalBayar());
            psHeader.executeUpdate();

            // 2. Simpan rincian item dan kurangi stok di database
            for (DetailTransaksi d : trx.getDaftarDetail()) {
                psDetail.setString(1, trx.getKodeTransaksi());
                psDetail.setString(2, d.getProduk().getKodeProduk());
                psDetail.setInt(3, d.getJumlah());
                psDetail.setDouble(4, d.getSubtotal());
                psDetail.addBatch();

                psStok.setInt(1, d.getJumlah());
                psStok.setString(2, trx.getKopdes().getIdKopdes());
                psStok.setString(3, d.getProduk().getKodeProduk());
                psStok.addBatch();
            }
            psDetail.executeBatch();
            psStok.executeBatch();

            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(autoCommitAwal);
        }
    }

    public List<String[]> ambilRingkasanRiwayat() throws SQLException {
        List<String[]> daftar = new ArrayList<>();
        String sql = "SELECT t.kode_transaksi, t.waktu_transaksi, k.nama_kopdes, t.nama_pembeli, t.kategori_desil, t.total_bayar "
                   + "FROM transaksi t JOIN kopdes k ON t.id_kopdes = k.id_kopdes "
                   + "ORDER BY t.waktu_transaksi DESC";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new String[]{
                    rs.getString("kode_transaksi"),
                    rs.getString("waktu_transaksi"),
                    rs.getString("nama_kopdes"),
                    rs.getString("nama_pembeli"),
                    rs.getString("kategori_desil"),
                    String.format("Rp %.0f", rs.getDouble("total_bayar"))
                });
            }
        }
        return daftar;
    }

    public int ambilNomorUrutBerikutnya() throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM transaksi";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total") + 1;
            }
        }
        return 1;
    }
}