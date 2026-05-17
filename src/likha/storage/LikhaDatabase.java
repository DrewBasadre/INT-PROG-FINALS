package likha.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class LikhaDatabase {
    private final Path dataDirectory;
    private final SubjectRepository subjects;
    private final ModuleRepository modules;
    private final QuizRepository quizzes;
    private final ProgressRepository progress;
    private final UserRepository users;

    public LikhaDatabase(Path dataDirectory) {
        this.dataDirectory = dataDirectory;
        this.subjects = new SubjectRepository(dataDirectory);
        this.modules = new ModuleRepository(dataDirectory);
        this.quizzes = new QuizRepository(dataDirectory);
        this.progress = new ProgressRepository(dataDirectory);
        this.users = new UserRepository(dataDirectory);
        ensureDirectories();
    }

    public Path getDataDirectory() {
        return dataDirectory;
    }

    public Path getContentDirectory() {
        return dataDirectory.resolve("content");
    }

    public SubjectRepository subjects() {
        return subjects;
    }

    public ModuleRepository modules() {
        return modules;
    }

    public QuizRepository quizzes() {
        return quizzes;
    }

    public ProgressRepository progress() {
        return progress;
    }

    public UserRepository users() {
        return users;
    }

    private void ensureDirectories() {
        try {
            Files.createDirectories(getContentDirectory());
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to create LIKHA data folders.", exception);
        }
    }
}
