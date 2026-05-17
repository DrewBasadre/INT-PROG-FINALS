package likha.storage;

import likha.model.User;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class UserRepository {
    private final TextTable table;

    public UserRepository(Path dataDirectory) {
        this.table = new TextTable(dataDirectory.resolve("users.txt"));
    }

    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        for (List<String> row : table.readRows()) {
            if (row.size() >= 7) {
                users.add(new User(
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
        users.sort(Comparator.comparing(User::getName));
        return users;
    }

    public Optional<User> findByUsername(String username) {
        return findAll().stream()
                .filter(user -> user.getUsername().equalsIgnoreCase(username))
                .findFirst();
    }

    public Optional<User> authenticate(String username, String password) {
        return findByUsername(username)
                .filter(user -> user.getPassword().equals(password));
    }

    public boolean usernameExists(String username) {
        return findByUsername(username).isPresent();
    }

    public void add(User user) {
        List<User> users = findAll();
        users.add(user);
        saveAll(users);
    }

    private void saveAll(List<User> users) {
        List<List<String>> rows = new ArrayList<>();
        for (User user : users) {
            rows.add(List.of(
                    user.getId(),
                    user.getName(),
                    user.getGradeLevel(),
                    user.getSection(),
                    user.getUsername(),
                    user.getPassword(),
                    user.getCreatedAt()
            ));
        }
        table.writeRows(rows);
    }
}
