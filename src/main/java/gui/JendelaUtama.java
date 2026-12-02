package gui;

import aturan.AturanHarga;
import aturan.HargaDesilPrioritas;
import aturan.HargaDesilRentan;
import aturan.HargaUmum;
import eksepsi.KopdesException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.net.URI;
import java.nio.file.Path;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import kontrol.KontrolSimerah;
import model.Kopdes;
import model.StokKopdes;
import transaksi.DetailTransaksi;
import transaksi.TransaksiSelfService;

// Dibantu AI untuk menyusun antarmuka desktop Java Swing SIMERAH dengan proporsi tata letak presisi
public class JendelaUtama extends JFrame {
    private static final Font FONT_REGULAR = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 12);
    private static final Font FONT_JUDUL_PANEL = new Font("SansSerif", Font.BOLD, 13);

    private final KontrolSimerah kontrol = new KontrolSimerah();

    private record LokasiWarga(String nama, double lat, double lon) {
        @Override
        public String toString() { return nama; }
    }

    private final LokasiWarga[] daftarLokasiWarga = {
        new LokasiWarga("Padang Bulan / USU (Medan Baru)", 3.5650, 98.6560),
        new LokasiWarga("Kesawan / Lapangan Merdeka (Medan Barat)", 3.5915, 98.6780),
        new LokasiWarga("Tembung / Letda Sujono (Medan Tembung)", 3.5950, 98.7165),
        new LokasiWarga("Amplas / Sisingamangaraja (Medan Amplas)", 3.5425, 98.7100),
        new LokasiWarga("Helvetia / Sumarsono (Medan Helvetia)", 3.6060, 98.6460)
    };

    // Komponen Tab 1: Self-Service Warga
    private JComboBox<LokasiWarga> cbLokasiWarga;
    private PetaSebaranPanel panelPeta;
    private DefaultTableModel modelTabelKopdes;
    private JTable tabelKopdes;
    private DefaultTableModel modelTabelProduk;
    private JTable tabelProduk;
    private JTextField txtNamaWarga;
    private JComboBox<String> cbKategoriDesil;
    private JSpinner spnQtyBeli;
    private DefaultTableModel modelTabelKeranjang;
    private JLabel lblTotalBayar;
    private JTextArea areaStruk;

    private Kopdes kopdesTerpilih;
    private TransaksiSelfService transaksiAktif;

    // Komponen Tab 2: Kelola Kopdes & Stok (CRUD Admin)
    private JTextField txtIdKopdes, txtNamaKopdes, txtAlamatKopdes, txtLatKopdes, txtLonKopdes, txtJamKopdes;
    private DefaultTableModel modelTabelAdminKopdes;
    private JTable tabelAdminKopdes;
    private DefaultTableModel modelTabelAdminStok;
    private JTable tabelAdminStok;
    private JSpinner spnTambahStok;

    // Komponen Tab 3: Riwayat & Laporan
    private DefaultTableModel modelTabelRiwayat;

    public JendelaUtama() {
        setTitle("SIMERAH - Sistem Informasi Koperasi Desa Merah Putih");
        setSize(1340, 780);
        setMinimumSize(new Dimension(1180, 700));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(buatHeaderAplikasi(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(FONT_BOLD);
        tabs.addTab("1. Kios Self-Service Warga", buatTabSelfService());
        tabs.addTab("2. Kelola Unit Kopdes & Stok (CRUD)", buatTabAdminCrud());
        tabs.addTab("3. Riwayat Transaksi & Laporan", buatTabRiwayatLaporan());
        add(tabs, BorderLayout.CENTER);

        muatAwalDariDatabase();
    }

    private TitledBorder buatJudulKotak(String judul) {
        TitledBorder tb = BorderFactory.createTitledBorder(judul);
        tb.setTitleFont(FONT_JUDUL_PANEL);
        return tb;
    }

    private void rapikanTabel(JTable tabel, int[] lebarKolom) {
        tabel.setFont(FONT_REGULAR);
        tabel.setRowHeight(26);
        tabel.getTableHeader().setFont(FONT_BOLD);
        tabel.setFillsViewportHeight(true);
        if (lebarKolom != null) {
            for (int i = 0; i < lebarKolom.length && i < tabel.getColumnCount(); i++) {
                tabel.getColumnModel().getColumn(i).setPreferredWidth(lebarKolom[i]);
            }
        }
    }

    private JPanel buatHeaderAplikasi() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(165, 24, 24));
        header.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel judul = new JLabel("SIMERAH — Koperasi Desa Merah Putih");
        judul.setForeground(Color.WHITE);
        judul.setFont(new Font("SansSerif", Font.BOLD, 18));

        JLabel subjudul = new JLabel("Layanan Mandiri Pangan Desa • Penentuan Jarak Terdekat • Tarif Berbasis Desil");
        subjudul.setForeground(new Color(255, 230, 230));
        subjudul.setFont(FONT_REGULAR);

        JPanel teks = new JPanel(new GridLayout(2, 1, 0, 2));
        teks.setOpaque(false);
        teks.add(judul);
        teks.add(subjudul);
        header.add(teks, BorderLayout.WEST);

        JButton btnSegarkan = new JButton("Segarkan Data DB");
        btnSegarkan.setFont(FONT_BOLD);
        btnSegarkan.addActionListener(e -> muatAwalDariDatabase());
        header.add(btnSegarkan, BorderLayout.EAST);

        return header;
    }

    // ==================== TAB 1: KIOS SELF-SERVICE ====================
    private JPanel buatTabSelfService() {
        JPanel utama = new JPanel(new GridLayout(1, 3, 12, 10));
        utama.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // KOLOM 1: Lokasi Warga, Peta Sebaran, & Daftar Kopdes Terdekat
        JPanel kolKiri = new JPanel(new BorderLayout(8, 8));
        kolKiri.setBorder(buatJudulKotak("Langkah 1: Pilih Lokasi & Unit Kopdes"));

        JPanel panelLokasi = new JPanel(new BorderLayout(6, 4));
        JLabel lblLokasi = new JLabel("Lokasi Warga:");
        lblLokasi.setFont(FONT_BOLD);
        panelLokasi.add(lblLokasi, BorderLayout.WEST);
        cbLokasiWarga = new JComboBox<>(daftarLokasiWarga);
        cbLokasiWarga.setFont(FONT_REGULAR);
        cbLokasiWarga.addActionListener(e -> perbaruiUrutanKopdes());
        panelLokasi.add(cbLokasiWarga, BorderLayout.CENTER);
        kolKiri.add(panelLokasi, BorderLayout.NORTH);

        JPanel tengahKiri = new JPanel(new BorderLayout(6, 8));
        panelPeta = new PetaSebaranPanel();
        tengahKiri.add(panelPeta, BorderLayout.NORTH);

        modelTabelKopdes = new DefaultTableModel(new String[]{"ID", "Unit Kopdes", "Jarak", "Jam Buka"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelKopdes = new JTable(modelTabelKopdes);
        rapikanTabel(tabelKopdes, new int[]{60, 195, 65, 95});
        tabelKopdes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelKopdes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) pilihKopdesDariTabel();
        });
        tengahKiri.add(new JScrollPane(tabelKopdes), BorderLayout.CENTER);
        kolKiri.add(tengahKiri, BorderLayout.CENTER);

        JButton btnBukaMaps = new JButton("Buka Titik Kopdes di OpenStreetMap");
        btnBukaMaps.setFont(FONT_BOLD);
        btnBukaMaps.addActionListener(e -> bukaOpenStreetMap());
        kolKiri.add(btnBukaMaps, BorderLayout.SOUTH);

        // KOLOM 2: Identitas Desil & Katalog Stok Barang
        JPanel kolTengah = new JPanel(new BorderLayout(8, 8));
        kolTengah.setBorder(buatJudulKotak("Langkah 2: Identitas Warga & Pilih Barang"));

        JPanel formWarga = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNamaWarga = new JTextField();
        txtNamaWarga.setFont(FONT_REGULAR);
        tambahBarisForm(formWarga, gbc, 0, "Nama Warga:", txtNamaWarga);

        cbKategoriDesil = new JComboBox<>(new String[]{
            "Desil 1-2 (Prioritas Subsidi Penuh)",
            "Desil 3-4 (Rentan / Subsidi 50%)",
            "Desil 5+ / Umum (Non-Subsidi)"
        });
        cbKategoriDesil.setFont(FONT_REGULAR);
        tambahBarisForm(formWarga, gbc, 1, "Kelompok Desil:", cbKategoriDesil);

        JButton btnMulaiSesi = new JButton("Reset / Transaksi Baru");
        btnMulaiSesi.setFont(FONT_REGULAR);
        btnMulaiSesi.addActionListener(e -> mulaiAtauResetKeranjang());
        tambahBarisForm(formWarga, gbc, 2, "Sesi Belanja:", btnMulaiSesi);
        kolTengah.add(formWarga, BorderLayout.NORTH);

        modelTabelProduk = new DefaultTableModel(new String[]{"ID", "Produk", "Jenis", "Harga Dasar", "Stok"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelProduk = new JTable(modelTabelProduk);
        rapikanTabel(tabelProduk, new int[]{55, 145, 70, 90, 75});
        tabelProduk.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        kolTengah.add(new JScrollPane(tabelProduk), BorderLayout.CENTER);

        JPanel panelTambahItem = new JPanel(new BorderLayout(8, 4));
        JPanel kiriQty = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        JLabel lblQty = new JLabel("Jumlah:");
        lblQty.setFont(FONT_BOLD);
        kiriQty.add(lblQty);
        spnQtyBeli = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        spnQtyBeli.setFont(FONT_BOLD);
        spnQtyBeli.setPreferredSize(new Dimension(65, 28));
        kiriQty.add(spnQtyBeli);
        panelTambahItem.add(kiriQty, BorderLayout.WEST);

        JButton btnTambahKeranjang = new JButton("+ Tambah ke Keranjang");
        btnTambahKeranjang.setFont(FONT_BOLD);
        btnTambahKeranjang.setBackground(new Color(22, 101, 52));
        btnTambahKeranjang.setForeground(Color.WHITE);
        btnTambahKeranjang.addActionListener(e -> aksiTambahKeKeranjang());
        panelTambahItem.add(btnTambahKeranjang, BorderLayout.CENTER);
        kolTengah.add(panelTambahItem, BorderLayout.SOUTH);

        // KOLOM 3: Keranjang Belanja, Checkout & Struk Digital
        JPanel kolKanan = new JPanel(new BorderLayout(8, 8));
        kolKanan.setBorder(buatJudulKotak("Langkah 3: Keranjang & Struk Self-Service"));

        modelTabelKeranjang = new DefaultTableModel(new String[]{"Produk", "Qty", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabelKeranjang = new JTable(modelTabelKeranjang);
        rapikanTabel(tabelKeranjang, new int[]{185, 55, 110});
        JScrollPane scrollKeranjang = new JScrollPane(tabelKeranjang);
        scrollKeranjang.setPreferredSize(new Dimension(320, 175));
        kolKanan.add(scrollKeranjang, BorderLayout.NORTH);

        areaStruk = new JTextArea();
        areaStruk.setEditable(false);
        areaStruk.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaStruk.setMargin(new Insets(8, 8, 8, 8));
        areaStruk.setText("Silakan pilih unit Kopdes, isi nama warga,\nlalu klik '+ Tambah ke Keranjang'...");
        kolKanan.add(new JScrollPane(areaStruk), BorderLayout.CENTER);

        JPanel panelCheckout = new JPanel(new BorderLayout(8, 4));
        lblTotalBayar = new JLabel("TOTAL: Rp 0");
        lblTotalBayar.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblTotalBayar.setForeground(new Color(220, 38, 38));
        panelCheckout.add(lblTotalBayar, BorderLayout.WEST);

        JButton btnCheckout = new JButton("Bayar & Simpan");
        btnCheckout.setBackground(new Color(165, 24, 24));
        btnCheckout.setForeground(Color.WHITE);
        btnCheckout.setFont(FONT_BOLD);
        btnCheckout.addActionListener(e -> aksiSelesaikanCheckout());
        panelCheckout.add(btnCheckout, BorderLayout.EAST);
        kolKanan.add(panelCheckout, BorderLayout.SOUTH);

        utama.add(kolKiri);
        utama.add(kolTengah);
        utama.add(kolKanan);
        return utama;
    }

    // ==================== TAB 2: KELOLA KOPDES & STOK (CRUD) ====================
    private JPanel buatTabAdminCrud() {
        JPanel utama = new JPanel(new GridLayout(1, 2, 12, 12));
        utama.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelKopdes = new JPanel(new BorderLayout(8, 8));
        panelKopdes.setBorder(buatJudulKotak("Manajemen Titik Unit Kopdes (CRUD Database)"));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtIdKopdes = new JTextField();
        txtNamaKopdes = new JTextField();
        txtAlamatKopdes = new JTextField();
        txtLatKopdes = new JTextField();
        txtLonKopdes = new JTextField();
        txtJamKopdes = new JTextField("08.00 - 17.00");

        for (JTextField tf : new JTextField[]{txtIdKopdes, txtNamaKopdes, txtAlamatKopdes, txtLatKopdes, txtLonKopdes, txtJamKopdes}) {
            tf.setFont(FONT_REGULAR);
        }

        tambahBarisForm(form, gbc, 0, "ID Kopdes (mis. KPD-06):", txtIdKopdes);
        tambahBarisForm(form, gbc, 1, "Nama Unit Kopdes:", txtNamaKopdes);
        tambahBarisForm(form, gbc, 2, "Alamat Lengkap:", txtAlamatKopdes);
        tambahBarisForm(form, gbc, 3, "Latitude (GPS):", txtLatKopdes);
        tambahBarisForm(form, gbc, 4, "Longitude (GPS):", txtLonKopdes);
        tambahBarisForm(form, gbc, 5, "Jam Operasional:", txtJamKopdes);

        JPanel tombolCrud = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton btnTambahKpd = new JButton("Tambah Baru");
        JButton btnUbahKpd = new JButton("Simpan Perubahan");
        JButton btnHapusKpd = new JButton("Hapus Unit");
        for (JButton b : new JButton[]{btnTambahKpd, btnUbahKpd, btnHapusKpd}) {
            b.setFont(FONT_BOLD);
        }

        btnTambahKpd.addActionListener(e -> aksiTambahKopdes());
        btnUbahKpd.addActionListener(e -> aksiUbahKopdes());
        btnHapusKpd.addActionListener(e -> aksiHapusKopdes());

        tombolCrud.add(btnTambahKpd);
        tombolCrud.add(btnUbahKpd);
        tombolCrud.add(btnHapusKpd);

        JPanel atasKiri = new JPanel(new BorderLayout());
        atasKiri.add(form, BorderLayout.CENTER);
        atasKiri.add(tombolCrud, BorderLayout.SOUTH);
        panelKopdes.add(atasKiri, BorderLayout.NORTH);

        modelTabelAdminKopdes = new DefaultTableModel(
                new String[]{"ID", "Nama Kopdes", "Alamat", "Latitude", "Longitude", "Jam"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelAdminKopdes = new JTable(modelTabelAdminKopdes);
        rapikanTabel(tabelAdminKopdes, new int[]{60, 175, 180, 75, 75, 85});
        tabelAdminKopdes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiFormKopdesDariTabel();
        });
        panelKopdes.add(new JScrollPane(tabelAdminKopdes), BorderLayout.CENTER);

        JPanel panelStok = new JPanel(new BorderLayout(8, 8));
        panelStok.setBorder(buatJudulKotak("Inventaris Stok Barang per Unit Kopdes"));

        modelTabelAdminStok = new DefaultTableModel(
                new String[]{"ID Stok", "Unit Kopdes", "Kode", "Nama Produk", "Jenis", "Stok"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelAdminStok = new JTable(modelTabelAdminStok);
        rapikanTabel(tabelAdminStok, new int[]{65, 185, 65, 145, 70, 55});
        panelStok.add(new JScrollPane(tabelAdminStok), BorderLayout.CENTER);

        JPanel panelRestock = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JLabel lblRestock = new JLabel("Tambah Stok Baris Terpilih:");
        lblRestock.setFont(FONT_BOLD);
        panelRestock.add(lblRestock);
        spnTambahStok = new JSpinner(new SpinnerNumberModel(10, 1, 1000, 5));
        spnTambahStok.setFont(FONT_BOLD);
        spnTambahStok.setPreferredSize(new Dimension(75, 28));
        panelRestock.add(spnTambahStok);
        JButton btnRestock = new JButton("+ Simpan Stok ke MySQL");
        btnRestock.setFont(FONT_BOLD);
        btnRestock.addActionListener(e -> aksiTambahStok());
        panelRestock.add(btnRestock);
        panelStok.add(panelRestock, BorderLayout.SOUTH);

        utama.add(panelKopdes);
        utama.add(panelStok);
        return utama;
    }

    // ==================== TAB 3: RIWAYAT & EKSPOR LAPORAN ====================
    private JPanel buatTabRiwayatLaporan() {
        JPanel utama = new JPanel(new BorderLayout(10, 10));
        utama.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modelTabelRiwayat = new DefaultTableModel(
                new String[]{"Kode Transaksi", "Waktu", "Unit Kopdes", "Nama Warga", "Kategori Desil", "Total Bayar"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabelRiwayat = new JTable(modelTabelRiwayat);
        rapikanTabel(tabelRiwayat, new int[]{110, 150, 230, 170, 220, 120});
        utama.add(new JScrollPane(tabelRiwayat), BorderLayout.CENTER);

        JPanel panelEkspor = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnEksporCsv = new JButton("Ekspor Laporan Stok (.CSV)");
        JButton btnEksporTxt = new JButton("Ekspor Laporan Stok (.TXT)");
        btnEksporCsv.setFont(FONT_BOLD);
        btnEksporTxt.setFont(FONT_BOLD);

        btnEksporCsv.addActionListener(e -> aksiEksporBerkas(true));
        btnEksporTxt.addActionListener(e -> aksiEksporBerkas(false));

        panelEkspor.add(btnEksporCsv);
        panelEkspor.add(btnEksporTxt);
        utama.add(panelEkspor, BorderLayout.SOUTH);

        return utama;
    }

    // ==================== LOGIKA PENGHUBUNG KE CONTROLLER ====================
    private void muatAwalDariDatabase() {
        try {
            kontrol.sinkronkanDariDatabase();
            perbaruiUrutanKopdes();
            muatTabelAdmin();
            muatTabelRiwayat();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data dari MySQL:\n" + ex.getMessage(),
                    "Kesalahan Koneksi Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void perbaruiUrutanKopdes() {
        LokasiWarga lokasi = (LokasiWarga) cbLokasiWarga.getSelectedItem();
        if (lokasi == null) return;

        List<Kopdes> urut = kontrol.ambilKopdesTerdekat(lokasi.lat(), lokasi.lon());
        modelTabelKopdes.setRowCount(0);
        for (Kopdes k : urut) {
            double jarak = k.hitungJarakKe(lokasi.lat(), lokasi.lon());
            modelTabelKopdes.addRow(new Object[]{
                k.getIdKopdes(), k.getNamaKopdes(), String.format("%.2f km", jarak), k.getJamOperasional()
            });
        }

        if (!urut.isEmpty()) {
            tabelKopdes.setRowSelectionInterval(0, 0);
            kopdesTerpilih = urut.get(0);
            muatProdukDiKopdes(kopdesTerpilih.getIdKopdes());
        }
        panelPeta.perbaruiData(urut, kopdesTerpilih, lokasi.lat(), lokasi.lon(), lokasi.nama());
    }

    private void pilihKopdesDariTabel() {
        int baris = tabelKopdes.getSelectedRow();
        if (baris >= 0) {
            String id = modelTabelKopdes.getValueAt(baris, 0).toString();
            kopdesTerpilih = kontrol.cariKopdesById(id);
            muatProdukDiKopdes(id);

            LokasiWarga lokasi = (LokasiWarga) cbLokasiWarga.getSelectedItem();
            if (lokasi != null) {
                panelPeta.perbaruiData(kontrol.ambilKopdesTerdekat(lokasi.lat(), lokasi.lon()),
                        kopdesTerpilih, lokasi.lat(), lokasi.lon(), lokasi.nama());
            }
            transaksiAktif = null;
            modelTabelKeranjang.setRowCount(0);
            lblTotalBayar.setText("TOTAL: Rp 0");
        }
    }

    private void muatProdukDiKopdes(String idKopdes) {
        modelTabelProduk.setRowCount(0);
        for (StokKopdes s : kontrol.ambilStokDiKopdes(idKopdes)) {
            modelTabelProduk.addRow(new Object[]{
                s.getIdStok(),
                s.getProduk().getNamaProduk(),
                s.getProduk().getJenisProduk(),
                String.format("Rp %.0f", s.getProduk().getHargaDasar()),
                s.getJumlahStok() + " " + s.getProduk().getSatuan()
            });
        }
    }

    private AturanHarga ambilAturanDesilTerpilih() {
        int idx = cbKategoriDesil.getSelectedIndex();
        return switch (idx) {
            case 0 -> new HargaDesilPrioritas();
            case 1 -> new HargaDesilRentan();
            default -> new HargaUmum();
        };
    }

    private void mulaiAtauResetKeranjang() {
        transaksiAktif = null;
        modelTabelKeranjang.setRowCount(0);
        lblTotalBayar.setText("TOTAL: Rp 0");
        areaStruk.setText("Keranjang direset. Siap untuk transaksi baru.");
    }

    private void aksiTambahKeKeranjang() {
        int baris = tabelProduk.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih produk pada katalog terlebih dahulu.");
            return;
        }
        try {
            if (transaksiAktif == null) {
                transaksiAktif = kontrol.mulaiTransaksi(
                        kopdesTerpilih, txtNamaWarga.getText(), ambilAturanDesilTerpilih());
            }
            String idStok = modelTabelProduk.getValueAt(baris, 0).toString();
            StokKopdes stok = kontrol.cariStokById(idStok);
            int qty = (int) spnQtyBeli.getValue();

            kontrol.tambahItemKeranjang(transaksiAktif, stok, qty);
            perbaruiTampilanKeranjang();
        } catch (KopdesException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Pembelian", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void perbaruiTampilanKeranjang() {
        modelTabelKeranjang.setRowCount(0);
        if (transaksiAktif != null) {
            for (DetailTransaksi d : transaksiAktif.getDaftarDetail()) {
                modelTabelKeranjang.addRow(new Object[]{
                    d.getProduk().getNamaProduk(),
                    d.getJumlah(),
                    String.format("Rp %.0f", d.getSubtotal())
                });
            }
            lblTotalBayar.setText(String.format("TOTAL: Rp %.0f", transaksiAktif.hitungTotalBayar()));
            areaStruk.setText(transaksiAktif.toRingkasanTeks());
        }
    }

    private void aksiSelesaikanCheckout() {
        if (transaksiAktif == null || transaksiAktif.getDaftarDetail().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang belanja masih kosong.");
            return;
        }
        try {
            kontrol.selesaikanDanSimpanTransaksi(transaksiAktif);
            String strukFinal = transaksiAktif.toRingkasanTeks();
            areaStruk.setText(strukFinal);

            JOptionPane.showMessageDialog(this,
                    "Transaksi " + transaksiAktif.getKodeTransaksi() + " berhasil disimpan ke database!",
                    "Transaksi Berhasil", JOptionPane.INFORMATION_MESSAGE);

            transaksiAktif = null;
            modelTabelKeranjang.setRowCount(0);
            lblTotalBayar.setText("TOTAL: Rp 0");
            txtNamaWarga.setText("");

            muatAwalDariDatabase();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memproses transaksi:\n" + ex.getMessage(),
                    "Kesalahan Transaksi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void bukaOpenStreetMap() {
        if (kopdesTerpilih == null) return;
        try {
            String url = String.format(java.util.Locale.US,
                    "https://www.openstreetmap.org/?mlat=%.6f&mlon=%.6f#map=16/%.6f/%.6f",
                    kopdesTerpilih.getLatitude(), kopdesTerpilih.getLongitude(),
                    kopdesTerpilih.getLatitude(), kopdesTerpilih.getLongitude());
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(url));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Tidak dapat membuka peramban: " + ex.getMessage());
        }
    }

    private void muatTabelAdmin() throws Exception {
        modelTabelAdminKopdes.setRowCount(0);
        for (Kopdes k : kontrol.ambilSemuaKopdes()) {
            modelTabelAdminKopdes.addRow(new Object[]{
                k.getIdKopdes(), k.getNamaKopdes(), k.getAlamat(),
                k.getLatitude(), k.getLongitude(), k.getJamOperasional()
            });
        }

        modelTabelAdminStok.setRowCount(0);
        for (StokKopdes s : kontrol.ambilSemuaStok()) {
            modelTabelAdminStok.addRow(new Object[]{
                s.getIdStok(), s.getKopdes().getNamaKopdes(),
                s.getProduk().getKodeProduk(), s.getProduk().getNamaProduk(),
                s.getProduk().getJenisProduk(), s.getJumlahStok()
            });
        }
    }

    private void isiFormKopdesDariTabel() {
        int r = tabelAdminKopdes.getSelectedRow();
        if (r >= 0) {
            txtIdKopdes.setText(modelTabelAdminKopdes.getValueAt(r, 0).toString());
            txtNamaKopdes.setText(modelTabelAdminKopdes.getValueAt(r, 1).toString());
            txtAlamatKopdes.setText(modelTabelAdminKopdes.getValueAt(r, 2).toString());
            txtLatKopdes.setText(modelTabelAdminKopdes.getValueAt(r, 3).toString());
            txtLonKopdes.setText(modelTabelAdminKopdes.getValueAt(r, 4).toString());
            txtJamKopdes.setText(modelTabelAdminKopdes.getValueAt(r, 5).toString());
        }
    }

    private void aksiTambahKopdes() {
        try {
            double lat = Double.parseDouble(txtLatKopdes.getText().trim());
            double lon = Double.parseDouble(txtLonKopdes.getText().trim());
            kontrol.tambahKopdes(txtIdKopdes.getText(), txtNamaKopdes.getText(),
                    txtAlamatKopdes.getText(), lat, lon, txtJamKopdes.getText());
            muatAwalDariDatabase();
            JOptionPane.showMessageDialog(this, "Unit Kopdes baru berhasil ditambahkan.");
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Latitude dan Longitude harus berupa angka desimal.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menambah Kopdes: " + ex.getMessage());
        }
    }

    private void aksiUbahKopdes() {
        try {
            double lat = Double.parseDouble(txtLatKopdes.getText().trim());
            double lon = Double.parseDouble(txtLonKopdes.getText().trim());
            kontrol.ubahKopdes(txtIdKopdes.getText(), txtNamaKopdes.getText(),
                    txtAlamatKopdes.getText(), lat, lon, txtJamKopdes.getText());
            muatAwalDariDatabase();
            JOptionPane.showMessageDialog(this, "Data unit Kopdes berhasil diperbarui.");
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Latitude dan Longitude harus berupa angka desimal.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah Kopdes: " + ex.getMessage());
        }
    }

    private void aksiHapusKopdes() {
        int r = tabelAdminKopdes.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Pilih unit Kopdes pada tabel untuk dihapus.");
            return;
        }
        String id = modelTabelAdminKopdes.getValueAt(r, 0).toString();
        int konfirm = JOptionPane.showConfirmDialog(this,
                "Hapus unit Kopdes " + id + " beserta seluruh stoknya?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirm == JOptionPane.YES_OPTION) {
            try {
                kontrol.hapusKopdes(id);
                muatAwalDariDatabase();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus: " + ex.getMessage());
            }
        }
    }

    private void aksiTambahStok() {
        int r = tabelAdminStok.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris stok pada tabel terlebih dahulu.");
            return;
        }
        try {
            String idStok = modelTabelAdminStok.getValueAt(r, 0).toString();
            int tambahan = (int) spnTambahStok.getValue();
            kontrol.tambahJumlahStok(idStok, tambahan);
            muatAwalDariDatabase();
            JOptionPane.showMessageDialog(this, "Stok berhasil ditambahkan ke MySQL.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menambah stok: " + ex.getMessage());
        }
    }

    private void muatTabelRiwayat() throws Exception {
        modelTabelRiwayat.setRowCount(0);
        for (String[] baris : kontrol.ambilRiwayatTransaksiDB()) {
            modelTabelRiwayat.addRow(baris);
        }
    }

    private void aksiEksporBerkas(boolean isCsv) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File(isCsv ? "laporan_stok_simerah.csv" : "laporan_stok_simerah.txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                Path tujuan = chooser.getSelectedFile().toPath();
                if (isCsv) {
                    kontrol.eksporStokKeCsv(tujuan);
                } else {
                    kontrol.eksporStokKeTeks(tujuan);
                }
                JOptionPane.showMessageDialog(this, "Laporan berhasil diekspor ke:\n" + tujuan);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengekspor laporan: " + ex.getMessage());
            }
        }
    }

    private void tambahBarisForm(JPanel panel, GridBagConstraints gbc, int baris, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = baris;
        gbc.weightx = 0.35;
        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_BOLD);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(field, gbc);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new JendelaUtama().setVisible(true));
    }
}