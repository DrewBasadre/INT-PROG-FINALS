package likha.storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

public class ContentFileService {
    private final LikhaDatabase database;

    public ContentFileService(LikhaDatabase database) {
        this.database = database;
    }

    public String uploadTextFile(Path sourceFile, String moduleId) {
        String fileName = sourceFile.getFileName().toString();
        if (!fileName.toLowerCase(Locale.ROOT).endsWith(".txt")) {
            throw new IllegalArgumentException("Only .txt files can be uploaded as module content.");
        }

        String storedName = moduleId + "-" + sanitize(fileName);
        Path destination = database.getContentDirectory().resolve(storedName);
        try {
            Files.copy(sourceFile, destination, StandardCopyOption.REPLACE_EXISTING);
            return storedName;
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to upload content file.", exception);
        }
    }

    public String createTextFile(String content, String moduleId, String preferredFileName) {
        String safeName = sanitize(preferredFileName);
        if (!safeName.toLowerCase(Locale.ROOT).endsWith(".txt")) {
            safeName = safeName + ".txt";
        }

        String storedName = moduleId + "-" + safeName;
        Path destination = database.getContentDirectory().resolve(storedName);
        try {
            Files.writeString(destination, content, StandardCharsets.UTF_8);
            return storedName;
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to create module content file.", exception);
        }
    }

    public String readContent(String contentFile) {
        if (contentFile == null || contentFile.isBlank()) {
            return "No content file has been uploaded for this module yet.";
        }

        Path file = database.getContentDirectory().resolve(contentFile);
        if (!Files.exists(file)) {
            return "The content file was not found: " + file;
        }

        try {
            return Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read module content.", exception);
        }
    }

    private String sanitize(String fileName) {
        return fileName.replaceAll("[^A-Za-z0-9._-]", "_");
    }
}
