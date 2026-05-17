package likha.storage;

import likha.model.LearningModule;
import likha.model.QuizQuestion;
import likha.model.SubjectArea;
import likha.util.Dates;
import likha.util.Ids;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class ModuleImportService {
    private final LikhaDatabase database;
    private final ContentFileService contentFiles;

    public ModuleImportService(LikhaDatabase database, ContentFileService contentFiles) {
        this.database = database;
        this.contentFiles = contentFiles;
    }

    public ImportResult importFile(Path sourceFile) {
        String fileName = sourceFile.getFileName().toString();
        if (!fileName.toLowerCase(Locale.ROOT).endsWith(".txt")) {
            throw new IllegalArgumentException("Only .txt import files are accepted.");
        }

        List<String> lines;
        try {
            lines = Files.readAllLines(sourceFile, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read import file.", exception);
        }

        ParsedImport parsed = parse(lines);
        SubjectArea subject = resolveSubject(parsed.subject);
        String moduleId = Ids.next("mod");
        String contentFile = contentFiles.createTextFile(
                parsed.content,
                moduleId,
                slug(parsed.title) + ".txt"
        );

        LearningModule module = new LearningModule(
                moduleId,
                subject.getId(),
                parsed.title,
                parsed.description,
                contentFile,
                Dates.todayStorage(),
                Dates.todayStorage()
        );
        database.modules().upsert(module);

        int count = 0;
        for (QuestionDraft draft : parsed.questions) {
            database.quizzes().upsert(new QuizQuestion(
                    Ids.next("q"),
                    moduleId,
                    draft.question,
                    draft.options,
                    draft.answerIndex
            ));
            count++;
        }

        return new ImportResult(module, count);
    }

    private ParsedImport parse(List<String> lines) {
        ParsedImport parsed = new ParsedImport();
        StringBuilder content = new StringBuilder();
        boolean inContent = false;
        boolean inQuiz = false;

        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isBlank() || line.startsWith("#")) {
                if (inContent) {
                    content.append(System.lineSeparator());
                }
                continue;
            }

            if (line.equalsIgnoreCase("CONTENT_START")) {
                inContent = true;
                inQuiz = false;
                continue;
            }
            if (line.equalsIgnoreCase("CONTENT_END")) {
                inContent = false;
                parsed.content = content.toString().trim();
                continue;
            }
            if (line.equalsIgnoreCase("QUIZ_START")) {
                inQuiz = true;
                inContent = false;
                continue;
            }
            if (line.equalsIgnoreCase("QUIZ_END")) {
                inQuiz = false;
                continue;
            }

            if (inContent) {
                content.append(rawLine).append(System.lineSeparator());
            } else if (inQuiz) {
                parsed.questions.add(parseQuestion(line));
            } else {
                readHeader(parsed, line);
            }
        }

        if (parsed.content.isBlank() && content.length() > 0) {
            parsed.content = content.toString().trim();
        }
        validate(parsed);
        return parsed;
    }

    private void readHeader(ParsedImport parsed, String line) {
        int splitAt = line.indexOf('=');
        if (splitAt < 0) {
            throw new IllegalArgumentException("Invalid header line: " + line);
        }
        String key = line.substring(0, splitAt).trim().toUpperCase(Locale.ROOT);
        String value = line.substring(splitAt + 1).trim();
        switch (key) {
            case "SUBJECT" -> parsed.subject = value;
            case "TITLE" -> parsed.title = value;
            case "DESCRIPTION" -> parsed.description = value;
            default -> throw new IllegalArgumentException("Unknown import field: " + key);
        }
    }

    private QuestionDraft parseQuestion(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 7) {
            throw new IllegalArgumentException("Quiz lines must use: number|question|A|B|C|D|answer");
        }

        String question = parts[1].trim();
        String[] options = {
                parts[2].trim(),
                parts[3].trim(),
                parts[4].trim(),
                parts[5].trim()
        };
        for (String option : options) {
            if (option.isBlank()) {
                throw new IllegalArgumentException("Quiz options cannot be blank.");
            }
        }

        return new QuestionDraft(question, options, parseAnswer(parts[6].trim()));
    }

    private int parseAnswer(String answer) {
        String normalized = answer.toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "A", "0", "1" -> 0;
            case "B", "2" -> 1;
            case "C", "3" -> 2;
            case "D", "4" -> 3;
            default -> throw new IllegalArgumentException("Answer must be A, B, C, or D.");
        };
    }

    private SubjectArea resolveSubject(String subjectValue) {
        Optional<SubjectArea> subject = database.subjects().findAll().stream()
                .filter(item -> item.getId().equalsIgnoreCase(subjectValue)
                        || item.getName().equalsIgnoreCase(subjectValue))
                .findFirst();
        return subject.orElseThrow(() -> new IllegalArgumentException(
                "Subject not found: " + subjectValue + ". Use an existing subject name or id."
        ));
    }

    private void validate(ParsedImport parsed) {
        if (parsed.subject.isBlank()) {
            throw new IllegalArgumentException("SUBJECT is required.");
        }
        if (parsed.title.isBlank()) {
            throw new IllegalArgumentException("TITLE is required.");
        }
        if (parsed.description.isBlank()) {
            throw new IllegalArgumentException("DESCRIPTION is required.");
        }
        if (parsed.content.isBlank()) {
            throw new IllegalArgumentException("CONTENT_START and CONTENT_END must contain lesson text.");
        }
        if (parsed.questions.size() != 10) {
            throw new IllegalArgumentException("The import file must contain exactly 10 quiz questions.");
        }
    }

    private String slug(String value) {
        String lower = value.toLowerCase(Locale.ROOT);
        return lower.replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }

    public record ImportResult(LearningModule module, int questionCount) {
    }

    private static class ParsedImport {
        private String subject = "";
        private String title = "";
        private String description = "";
        private String content = "";
        private final List<QuestionDraft> questions = new ArrayList<>();
    }

    private record QuestionDraft(String question, String[] options, int answerIndex) {
    }
}
