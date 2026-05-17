package likha.storage;

import likha.model.LearningModule;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class ModuleRepository {
    private final TextTable table;

    public ModuleRepository(Path dataDirectory) {
        this.table = new TextTable(dataDirectory.resolve("modules.txt"));
    }

    public List<LearningModule> findAll() {
        List<LearningModule> modules = new ArrayList<>();
        for (List<String> row : table.readRows()) {
            if (row.size() >= 7) {
                modules.add(new LearningModule(
                        row.get(0),
                        row.get(1),
                        row.get(2),
                        row.get(3),
                        row.get(4),
                        row.get(5),
                        row.get(6)
                ));
            }
        }
        modules.sort(Comparator.comparing(LearningModule::getTitle));
        return modules;
    }

    public List<LearningModule> findBySubject(String subjectId) {
        return findAll().stream()
                .filter(module -> module.getSubjectId().equals(subjectId))
                .toList();
    }

    public Optional<LearningModule> findById(String id) {
        return findAll().stream()
                .filter(module -> module.getId().equals(id))
                .findFirst();
    }

    public void upsert(LearningModule module) {
        List<LearningModule> modules = findAll();
        boolean replaced = false;
        for (int i = 0; i < modules.size(); i++) {
            if (modules.get(i).getId().equals(module.getId())) {
                modules.set(i, module);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            modules.add(module);
        }
        saveAll(modules);
    }

    public void delete(String moduleId) {
        List<LearningModule> modules = findAll().stream()
                .filter(module -> !module.getId().equals(moduleId))
                .toList();
        saveAll(modules);
    }

    private void saveAll(List<LearningModule> modules) {
        List<List<String>> rows = new ArrayList<>();
        for (LearningModule module : modules) {
            rows.add(List.of(
                    module.getId(),
                    module.getSubjectId(),
                    module.getTitle(),
                    module.getDescription(),
                    module.getContentFile(),
                    module.getCreatedAt(),
                    module.getUpdatedAt()
            ));
        }
        table.writeRows(rows);
    }
}
