package likha.storage;

import likha.model.SubjectArea;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class SubjectRepository {
    private final TextTable table;

    public SubjectRepository(Path dataDirectory) {
        this.table = new TextTable(dataDirectory.resolve("subjects.txt"));
    }

    public List<SubjectArea> findAll() {
        List<SubjectArea> subjects = new ArrayList<>();
        for (List<String> row : table.readRows()) {
            if (row.size() >= 3) {
                subjects.add(new SubjectArea(row.get(0), row.get(1), row.get(2)));
            }
        }
        subjects.sort(Comparator.comparing(SubjectArea::getName));
        return subjects;
    }

    public Optional<SubjectArea> findById(String id) {
        return findAll().stream()
                .filter(subject -> subject.getId().equals(id))
                .findFirst();
    }

    public void upsert(SubjectArea subject) {
        List<SubjectArea> subjects = findAll();
        boolean replaced = false;
        for (int i = 0; i < subjects.size(); i++) {
            if (subjects.get(i).getId().equals(subject.getId())) {
                subjects.set(i, subject);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            subjects.add(subject);
        }
        saveAll(subjects);
    }

    private void saveAll(List<SubjectArea> subjects) {
        List<List<String>> rows = new ArrayList<>();
        for (SubjectArea subject : subjects) {
            rows.add(List.of(subject.getId(), subject.getName(), subject.getColorHex()));
        }
        table.writeRows(rows);
    }
}
