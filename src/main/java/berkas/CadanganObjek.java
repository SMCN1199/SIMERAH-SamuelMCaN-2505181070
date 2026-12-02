package berkas;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Dibantu AI untuk menyusun kelas CadanganObjek menggunakan serialisasi Java (ObjectOutputStream/ObjectInputStream)
public class CadanganObjek {

    public <T extends Serializable> void simpanDaftar(Path tujuan, List<T> daftarObjek) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(tujuan))) {
            oos.writeObject(new ArrayList<>(daftarObjek));
        }
    }

    @SuppressWarnings("unchecked")
    public <T extends Serializable> List<T> muatDaftar(Path sumber)
            throws IOException, ClassNotFoundException {
        if (!Files.exists(sumber)) {
            return new ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(sumber))) {
            return (List<T>) ois.readObject();
        }
    }
}