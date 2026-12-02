package basisdata;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Kopdes;

// Dibantu AI untuk menyusun kelas KopdesDAO dengan PreparedStatement dan try-with-resources
public class KopdesDAO {

    public void tambah(Kopdes kopdes) throws SQLException {
        String sql = "INSERT INTO kopdes (id_kopdes, nama_kopdes, alamat, latitude, longitude, jam_operasional) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kopdes.getIdKopdes());
            ps.setString(2, kopdes.getNamaKopdes());
            ps.setString(3, kopdes.getAlamat());
            ps.setDouble(4, kopdes.getLatitude());
            ps.setDouble(5, kopdes.getLongitude());
            ps.setString(6, kopdes.getJamOperasional());
            ps.executeUpdate();
        }
    }

    public List<Kopdes> ambilSemua() throws SQLException {
        List<Kopdes> daftar = new ArrayList<>();
        String sql = "SELECT id_kopdes, nama_kopdes, alamat, latitude, longitude, jam_operasional "
                   + "FROM kopdes ORDER BY id_kopdes ASC";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(petakanBaris(rs));
            }
        }
        return daftar;
    }

    public Kopdes cariById(String idKopdes) throws SQLException {
        String sql = "SELECT id_kopdes, nama_kopdes, alamat, latitude, longitude, jam_operasional "
                   + "FROM kopdes WHERE id_kopdes = ?";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idKopdes);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return petakanBaris(rs);
                }
            }
        }
        return null;
    }

    public void ubah(Kopdes kopdes) throws SQLException {
        String sql = "UPDATE kopdes SET nama_kopdes = ?, alamat = ?, latitude = ?, longitude = ?, jam_operasional = ? "
                   + "WHERE id_kopdes = ?";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kopdes.getNamaKopdes());
            ps.setString(2, kopdes.getAlamat());
            ps.setDouble(3, kopdes.getLatitude());
            ps.setDouble(4, kopdes.getLongitude());
            ps.setString(5, kopdes.getJamOperasional());
            ps.setString(6, kopdes.getIdKopdes());
            ps.executeUpdate();
        }
    }

    public void hapus(String idKopdes) throws SQLException {
        String sql = "DELETE FROM kopdes WHERE id_kopdes = ?";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idKopdes);
            ps.executeUpdate();
        }
    }

    private Kopdes petakanBaris(ResultSet rs) throws SQLException {
        return new Kopdes(
                rs.getString("id_kopdes"),
                rs.getString("nama_kopdes"),
                rs.getString("alamat"),
                rs.getDouble("latitude"),
                rs.getDouble("longitude"),
                rs.getString("jam_operasional")
        );
    }
}