package likha.storage;

import likha.model.QuizQuestion;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class QuizRepository {
    private final TextTable table;

    public QuizRepository(Path dataDirectory) {
        this.table = new TextTable(dataDirectory.resolve("quizzes.txt"));
    }

    public List<QuizQuestion> findAll() {
        List<QuizQuestion> questions = new ArrayList<>();
        for (List<String> row : table.readRows()) {
            if (row.size() >= 8) {
                int answerIndex = parseAnswerIndex(row.get(7));
                questions.add(new QuizQuestion(
                        row.get(0),
                        row.get(1),
                        row.get(2),
                        new String[]{row.get(3), row.get(4), row.get(5), row.get(6)},
                        answerIndex
                ));
            }
        }
        return questions;
    }

    public List<QuizQuestion> findByModule(String moduleId) {
        return findAll().stream()
                .filter(question -> question.getModuleId().equals(moduleId))
                .toList();
    }

    public Optional<QuizQuestion> findById(String id) {
        return findAll().stream()
                .filter(question -> question.getId().equals(id))
                .findFirst();
    }

    public void upsert(QuizQuestion question) {
        List<QuizQuestion> questions = findAll();
        boolean replaced = false;
        for (int i = 0; i < questions.size(); i++) {
            if (questions.get(i).getId().equals(question.getId())) {
                questions.set(i, question);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            questions.add(question);
        }
        saveAll(questions);
    }

    public void delete(String questionId) {
        List<QuizQuestion> questions = findAll().stream()
                .filter(question -> !question.getId().equals(questionId))
                .toList();
        saveAll(questions);
    }

    public void deleteByModule(String moduleId) {
        List<QuizQuestion> questions = findAll().stream()
                .filter(question -> !question.getModuleId().equals(moduleId))
                .toList();
        saveAll(questions);
    }

    private void saveAll(List<QuizQuestion> questions) {
        List<List<String>> rows = new ArrayList<>();
        for (QuizQuestion question : questions) {
            String[] options = question.getOptions();
            rows.add(List.of(
                    question.getId(),
                    question.getModuleId(),
                    question.getQuestion(),
                    options[0],
                    options[1],
                    options[2],
                    options[3],
                    Integer.toString(question.getAnswerIndex())
            ));
        }
        table.writeRows(rows);
    }

    private int parseAnswerIndex(String value) {
        try {
            int parsed = Integer.parseInt(value);
            if (parsed >= 0 && parsed <= 3) {
                return parsed;
            }
        } catch (NumberFormatException ignored) {
        }
        return 0;
    }
}
