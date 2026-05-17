package likha.storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class TextTable {
    private final Path path;

    public TextTable(Path path) {
        this.path = path;
    }

    public List<List<String>> readRows() {
        ensureFile();
        try {
            List<List<String>> rows = new ArrayList<>();
            for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }

                String[] fields = line.split("\\|", -1);
                List<String> row = new ArrayList<>();
                for (String field : fields) {
                    row.add(PipeCodec.decode(field));
                }
                rows.add(row);
            }
            return rows;
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read " + path, exception);
        }
    }

    public void writeRows(List<List<String>> rows) {
        ensureParent();
        List<String> lines = new ArrayList<>();
        for (List<String> row : rows) {
            List<String> encoded = new ArrayList<>();
            for (String field : row) {
                encoded.add(PipeCodec.encode(field));
            }
            lines.add(String.join("|", encoded));
        }

        Path tempFile = path.resolveSibling(path.getFileName() + ".tmp");
        try {
            Files.write(tempFile, lines, StandardCharsets.UTF_8);
            Files.move(tempFile, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException atomicMoveFailure) {
            try {
                Files.move(tempFile, path, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException exception) {
                throw new IllegalStateException("Unable to write " + path, exception);
            }
        }
    }

    private void ensureFile() {
        ensureParent();
        if (Files.exists(path)) {
            return;
        }
        try {
            Files.createFile(path);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to create " + path, exception);
        }
    }

    private void ensureParent() {
        try {
            Files.createDirectories(path.getParent());
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to create directory for " + path, exception);
        }
    }
}
