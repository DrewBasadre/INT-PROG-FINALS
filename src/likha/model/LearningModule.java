package likha.model;

public class LearningModule {
    private final String id;
    private String subjectId;
    private String title;
    private String description;
    private String contentFile;
    private final String createdAt;
    private String updatedAt;

    public LearningModule(
            String id,
            String subjectId,
            String title,
            String description,
            String contentFile,
            String createdAt,
            String updatedAt
    ) {
        this.id = id;
        this.subjectId = subjectId;
        this.title = title;
        this.description = description;
        this.contentFile = contentFile;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getId() {
        return id;
    }

    public String getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(String subjectId) {
        this.subjectId = subjectId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getContentFile() {
        return contentFile;
    }

    public void setContentFile(String contentFile) {
        this.contentFile = contentFile;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}
