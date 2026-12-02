package berkas;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import model.Exportable;

// Dibantu AI untuk menyusun kelas PengeksporLaporan berbasis interface Exportable dan try-with-resources
public class PengeksporLaporan {

    public void eksporKeCsv(Path tujuan, String headerKolom, List<? extends Exportable> daftarData)
            throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(tujuan, StandardCharsets.UTF_8)) {
            if (headerKolom != null && !headerKolom.isBlank()) {
                writer.write(headerKolom);
                writer.newLine();
            }
            for (Exportable item : daftarData) {
                writer.write(item.toCsvRow());
                writer.newLine();
            }
        }
    }

    public void eksporKeTeks(Path tujuan, String judulLaporan, List<? extends Exportable> daftarData)
            throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(tujuan, StandardCharsets.UTF_8)) {
            writer.write("-----------------------------------------------");
            writer.newLine();
            writer.write(judulLaporan);
            writer.newLine();
            writer.write("-----------------------------------------------");
            writer.newLine();
            for (Exportable item : daftarData) {
                writer.write(item.toRingkasanTeks());
                writer.newLine();
            }
        }
    }

    public void simpanStrukTunggal(Path tujuan, Exportable transaksi) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(tujuan, StandardCharsets.UTF_8)) {
            writer.write(transaksi.toRingkasanTeks());
        }
    }
}