package skillstack.service;

import skillstack.model.User;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Handles saving and restoring User profile snapshots via Java Object Serialization.
 * Saves .ser files to the "snapshots/" folder (SERIALIZATION requirement).
 */
public class SerializationService {

    private static final String SNAPSHOT_DIR = "snapshots";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    /**
     * Serializes the User object to snapshots/<userId>_<timestamp>.ser.
     * Returns the path of the saved file, or throws IOException on error.
     */
    public String saveSnapshot(User user) throws IOException {
        File dir = new File(SNAPSHOT_DIR);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Could not create snapshots/ directory.");
        }

        String timestamp = LocalDateTime.now().format(FMT);
        String filePath = SNAPSHOT_DIR + File.separator + "user_" + user.getId() + "_" + timestamp + ".ser";

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(user);
        } catch (IOException e) {
            throw new IOException("Failed to save snapshot: " + e.getMessage(), e);
        }

        return new File(filePath).getAbsolutePath();
    }

    /**
     * Deserializes a User snapshot from the given .ser file path.
     * Returns the restored User object, or throws IOException / ClassNotFoundException on error.
     */
    public User loadSnapshot(String filePath) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath))) {
            Object obj = ois.readObject();
            if (!(obj instanceof User)) {
                throw new ClassNotFoundException("Snapshot does not contain a User object.");
            }
            return (User) obj;
        } catch (IOException e) {
            throw new IOException("Failed to load snapshot: " + e.getMessage(), e);
        }
    }

    /**
     * Returns the most recent .ser file for a given userId in the snapshots directory,
     * or null if none exists.
     */
    public File findLatestSnapshot(int userId) {
        File dir = new File(SNAPSHOT_DIR);
        if (!dir.exists()) return null;

        String prefix = "user_" + userId + "_";
        File[] files = dir.listFiles((d, name) -> name.startsWith(prefix) && name.endsWith(".ser"));
        if (files == null || files.length == 0) return null;

        File latest = files[0];
        for (File f : files) {
            if (f.lastModified() > latest.lastModified()) latest = f;
        }
        return latest;
    }
}
