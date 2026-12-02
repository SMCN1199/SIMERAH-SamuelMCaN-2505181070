package gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.border.TitledBorder;
import model.Kopdes;

// Dibantu AI untuk membuat panel visualisasi peta koordinat 2D sebaran Kopdes dan titik warga
public class PetaSebaranPanel extends JPanel {
    private List<Kopdes> daftarKopdes = new ArrayList<>();
    private Kopdes kopdesTerpilih;
    private double latWarga = 3.5650;
    private double lonWarga = 98.6560;
    private String namaLokasiWarga = "Lokasi Warga";

    public PetaSebaranPanel() {
        setPreferredSize(new Dimension(360, 210));
        setBackground(new Color(248, 250, 252));
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 190, 200)),
                "Peta Sebaran Koordinat Kopdes");
        border.setTitleFont(new Font("SansSerif", Font.BOLD, 12));
        border.setTitleColor(new Color(30, 41, 59));
        setBorder(border);
    }

    public void perbaruiData(List<Kopdes> daftarKopdes, Kopdes kopdesTerpilih,
                            double latWarga, double lonWarga, String namaLokasiWarga) {
        this.daftarKopdes = (daftarKopdes != null) ? daftarKopdes : new ArrayList<>();
        this.kopdesTerpilih = kopdesTerpilih;
        this.latWarga = latWarga;
        this.lonWarga = lonWarga;
        this.namaLokasiWarga = namaLokasiWarga;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int pad = 28;
        int w = getWidth() - (pad * 2);
        int h = getHeight() - (pad * 2) - 8;
        if (w <= 0 || h <= 0) return;

        g2.setColor(new Color(226, 232, 240));
        for (int i = 0; i <= 4; i++) {
            int gx = pad + (w * i / 4);
            int gy = pad + 8 + (h * i / 4);
            g2.drawLine(gx, pad + 8, gx, pad + 8 + h);
            g2.drawLine(pad, gy, pad + w, gy);
        }

        double minLat = latWarga, maxLat = latWarga;
        double minLon = lonWarga, maxLon = lonWarga;
        for (Kopdes k : daftarKopdes) {
            minLat = Math.min(minLat, k.getLatitude());
            maxLat = Math.max(maxLat, k.getLatitude());
            minLon = Math.min(minLon, k.getLongitude());
            maxLon = Math.max(maxLon, k.getLongitude());
        }
        double rentangLat = Math.max(0.02, (maxLat - minLat) * 1.3);
        double rentangLon = Math.max(0.02, (maxLon - minLon) * 1.3);
        double tengahLat = (minLat + maxLat) / 2.0;
        double tengahLon = (minLon + maxLon) / 2.0;

        int xWarga = pad + (int) (((lonWarga - (tengahLon - rentangLon / 2.0)) / rentangLon) * w);
        int yWarga = pad + 8 + h - (int) (((latWarga - (tengahLat - rentangLat / 2.0)) / rentangLat) * h);

        for (Kopdes k : daftarKopdes) {
            int xK = pad + (int) (((k.getLongitude() - (tengahLon - rentangLon / 2.0)) / rentangLon) * w);
            int yK = pad + 8 + h - (int) (((k.getLatitude() - (tengahLat - rentangLat / 2.0)) / rentangLat) * h);

            boolean terpilih = (kopdesTerpilih != null && kopdesTerpilih.getIdKopdes().equals(k.getIdKopdes()));
            if (terpilih) {
                g2.setColor(new Color(185, 28, 28));
                g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{5}, 0));
                g2.drawLine(xWarga, yWarga, xK, yK);
                g2.setStroke(new BasicStroke(1.0f));
                g2.fillOval(xK - 7, yK - 7, 14, 14);
                g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            } else {
                g2.setColor(new Color(220, 80, 80));
                g2.fillOval(xK - 5, yK - 5, 10, 10);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            }
            String labelSingkat = k.getNamaKopdes().replace("Kopdes Merah Putih ", "");
            g2.setColor(new Color(30, 41, 59));
            g2.drawString(labelSingkat, xK + 8, yK + 4);
        }

        g2.setColor(new Color(29, 78, 216));
        g2.fillOval(xWarga - 6, yWarga - 6, 12, 12);
        g2.setColor(Color.WHITE);
        g2.drawOval(xWarga - 6, yWarga - 6, 12, 12);
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.setColor(new Color(29, 78, 216));
        String labelWarga = namaLokasiWarga.split("/")[0].trim();
        g2.drawString("Anda (" + labelWarga + ")", xWarga + 8, yWarga - 4);
    }
}