package basisdata;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Dibantu AI untuk menerapkan Singleton Pattern pada pengelolaan koneksi JDBC MySQL.
// Pola Singleton dipilih agar seluruh kelas DAO berbagi satu pengelola koneksi database yang terpusat dan hemat sumber daya.
// Skenario perubahan 1: Administrator memindahkan server MySQL ke komputer lain cukup dengan mengubah alamat URL di satu tempat tanpa menyentuh kelas DAO.
// Skenario perubahan 2: Sistem ditambahkan pengecekan ulang koneksi otomatis saat koneksi terputus tanpa mengubah kode pada lapisan transaksi maupun GUI.
public class KoneksiDB {
    private static KoneksiDB instance;
    private Connection koneksi;

    private final String url = "jdbc:mysql://localhost:3306/simerah_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    private final String user = "simerah_user";
    private final String password = "simerah123";

    private KoneksiDB() {
    }

    public static synchronized KoneksiDB getInstance() {
        if (instance == null) {
            instance = new KoneksiDB();
        }
        return instance;
    }

    public synchronized Connection getConnection() throws SQLException {
        if (koneksi == null || koneksi.isClosed() || !koneksi.isValid(2)) {
            koneksi = DriverManager.getConnection(url, user, password);
        }
        return koneksi;
    }
}