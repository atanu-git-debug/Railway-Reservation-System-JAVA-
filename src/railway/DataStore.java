package railway;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class DataStore {
    private static final Path DATA_FILE = Paths.get("data", "railway-data.ser");

    @SuppressWarnings("unchecked")
    public static Map<String, Object> load() {
        if (!Files.exists(DATA_FILE)) return null;
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(DATA_FILE))) {
            return (Map<String, Object>) in.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            System.out.println("Could not load saved data: " + e.getMessage());
            return null;
        }
    }

    public static void save(Map<String, Object> data) {
        try {
            Files.createDirectories(DATA_FILE.getParent());
            Path temp = DATA_FILE.resolveSibling("railway-data.tmp");
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp))) {
                out.writeObject(data);
            }
            try {
                Files.move(temp, DATA_FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, DATA_FILE, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            System.out.println("Warning: data could not be saved: " + e.getMessage());
        }
    }
}
