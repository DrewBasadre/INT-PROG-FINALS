package likha.model;

public class User {
    private final String id;
    private String name;
    private String gradeLevel;
    private String section;
    private String username;
    private String password;
    private final String createdAt;

    public User(
            String id,
            String name,
            String gradeLevel,
            String section,
            String username,
            String password,
            String createdAt
    ) {
        this.id = id;
        this.name = name;
        this.gradeLevel = gradeLevel;
        this.section = section;
        this.username = username;
        this.password = password;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGradeLevel() {
        return gradeLevel;
    }

    public void setGradeLevel(String gradeLevel) {
        this.gradeLevel = gradeLevel;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String gradeAndSection() {
        return gradeLevel + " | " + section;
    }
}
