package likha.storage;

import likha.model.ProgressRecord;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProgressRepository {
    private final TextTable table;

    public ProgressRepository(Path dataDirectory) {
        this.table = new TextTable(dataDirectory.resolve("progress.txt"));
    }

    public List<ProgressRecord> findAll() {
        List<ProgressRecord> progress = new ArrayList<>();
        for (List<String> row : table.readRows()) {
            if (row.size() >= 7) {
                progress.add(new ProgressRecord(
                        row.get(0),
                        row.get(1),
                        row.get(2),
                        parseInt(row.get(3)),
                        parseInt(row.get(4)),
                        Boolean.parseBoolean(row.get(5)),
                        row.get(6)
                ));
            }
        }
        return progress;
    }

    public Optional<ProgressRecord> findForModule(String studentName, String moduleId) {
        return findAll().stream()
                .filter(record -> record.getStudentName().equalsIgnoreCase(studentName))
                .filter(record -> record.getModuleId().equals(moduleId))
                .findFirst();
    }

    public void upsert(ProgressRecord record) {
        List<ProgressRecord> records = findAll();
        boolean replaced = false;
        for (int i = 0; i < records.size(); i++) {
            ProgressRecord current = records.get(i);
            boolean sameStudent = current.getStudentName().equalsIgnoreCase(record.getStudentName());
            boolean sameModule = current.getModuleId().equals(record.getModuleId());
            if (sameStudent && sameModule) {
                records.set(i, record);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            records.add(record);
        }
        saveAll(records);
    }

    public void deleteByModule(String moduleId) {
        List<ProgressRecord> records = findAll().stream()
                .filter(record -> !record.getModuleId().equals(moduleId))
                .toList();
        saveAll(records);
    }

    private void saveAll(List<ProgressRecord> records) {
        List<List<String>> rows = new ArrayList<>();
        for (ProgressRecord record : records) {
            rows.add(List.of(
                    record.getId(),
                    record.getStudentName(),
                    record.getModuleId(),
                    Integer.toString(record.getQuizScore()),
                    Integer.toString(record.getQuizTotal()),
                    Boolean.toString(record.isCompleted()),
                    record.getUpdatedAt()
            ));
        }
        table.writeRows(rows);
    }

    private int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            return 0;
        }
    }
}
