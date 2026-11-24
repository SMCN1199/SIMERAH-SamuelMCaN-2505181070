package model;

import java.io.Serializable;

// Dibantu AI untuk menyusun kelas domain Kopdes beserta perhitungan jarak Haversine
public class Kopdes implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String idKopdes;
    private String namaKopdes;
    private String alamat;
    private double latitude;
    private double longitude;
    private String jamOperasional;

    public Kopdes(String idKopdes, String namaKopdes, String alamat,
                  double latitude, double longitude, String jamOperasional) {
        this.idKopdes = idKopdes;
        this.namaKopdes = namaKopdes;
        this.alamat = alamat;
        this.latitude = latitude;
        this.longitude = longitude;
        this.jamOperasional = jamOperasional;
    }

    public double hitungJarakKe(double latUser, double lonUser) {
        final double R = 6371.0; // Radius bumi dalam kilometer
        double dLat = Math.toRadians(this.latitude - latUser);
        double dLon = Math.toRadians(this.longitude - lonUser);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                 + Math.cos(Math.toRadians(latUser)) * Math.cos(Math.toRadians(this.latitude))
                 * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    public String getIdKopdes() { return idKopdes; }
    public String getNamaKopdes() { return namaKopdes; }
    public String getAlamat() { return alamat; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getJamOperasional() { return jamOperasional; }

    public void setNamaKopdes(String namaKopdes) { this.namaKopdes = namaKopdes; }
    public void setAlamat(String alamat) { this.alamat = alamat; }
    public void setKoordinat(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }
    public void setJamOperasional(String jamOperasional) { this.jamOperasional = jamOperasional; }

    @Override
    public String toString() {
        return namaKopdes + " (" + alamat + ")";
    }
}