import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Saves and loads reports using Java serialization. */
public class FileHandler {
    private final File file;

    public FileHandler(String path) {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("Data file path cannot be empty.");
        }
        this.file = new File(path);
    }

    public void save(List<Item> items) throws IOException {
        if (items == null) {
            throw new IllegalArgumentException("Cannot save a null item list.");
        }
        validateItems(items);
        File folder = file.getParentFile();
        if (folder != null) {
            if (folder.exists() && !folder.isDirectory()) {
                throw new IOException("Data path parent is not a directory: " + folder);
            }
            if (!folder.exists() && !folder.mkdirs() && !folder.isDirectory()) {
                throw new IOException("Cannot create folder " + folder);
            }
        }

        // Write beside the target and replace only after a complete successful serialization.
        Path target = file.toPath().toAbsolutePath();
        Path parent = target.getParent();
        Path temporary = null;
        try {
            String prefix = file.getName();
            while (prefix.length() < 3) {
                prefix += "_";
            }
            temporary = Files.createTempFile(parent, prefix, ".tmp");
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(temporary.toFile()))) {
                out.writeObject(new ArrayList<>(items));
                out.flush();
            }
            try {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            if (temporary != null) {
                Files.deleteIfExists(temporary);
            }
        }
    }

    public List<Item> load() throws IOException, ClassNotFoundException {
        Path source = file.toPath();
        if (Files.notExists(source)) {
            return new ArrayList<>(); // first run: nothing saved yet
        }
        if (!Files.exists(source) || !file.isFile() || !file.canRead()) {
            throw new IOException("Data file is not a readable regular file: " + file);
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object stored = in.readObject();
            if (!(stored instanceof List<?>)) {
                throw new InvalidObjectException("Saved data is not a list of item records.");
            }
            List<Item> items = new ArrayList<>();
            for (Object value : (List<?>) stored) {
                if (!(value instanceof Item)) {
                    throw new InvalidObjectException("Saved data contains a null or non-item record.");
                }
                Item item = (Item) value;
                if (item.getClass() != LostItem.class && item.getClass() != FoundItem.class) {
                    throw new InvalidObjectException("Saved data contains an unsupported item type.");
                }
                try {
                    item.validateForPersistence();
                } catch (IllegalArgumentException | IllegalStateException e) {
                    InvalidObjectException invalid = new InvalidObjectException("Saved item is invalid: " + e.getMessage());
                    invalid.initCause(e);
                    throw invalid;
                }
                items.add(item);
            }
            validateItems(items);
            return items;
        } catch (ClassCastException | NullPointerException e) {
            InvalidObjectException invalid = new InvalidObjectException("Saved data contains malformed item records.");
            invalid.initCause(e);
            throw invalid;
        }
    }

    private static void validateItems(List<Item> items) throws InvalidObjectException {
        Set<Integer> ids = new HashSet<>();
        for (Item item : items) {
            if (item == null) {
                throw new InvalidObjectException("Item list cannot contain null records.");
            }
            if (item.getClass() != LostItem.class && item.getClass() != FoundItem.class) {
                throw new InvalidObjectException("Unsupported item type: " + item.getClass().getName());
            }
            try {
                item.validateForPersistence();
            } catch (IllegalArgumentException | IllegalStateException e) {
                InvalidObjectException invalid = new InvalidObjectException("Item record is invalid: " + e.getMessage());
                invalid.initCause(e);
                throw invalid;
            }
            if (!ids.add(item.getId())) {
                throw new InvalidObjectException("Duplicate item ID " + item.getId() + " in saved data.");
            }
        }
    }
}
