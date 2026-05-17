package likha.model;

public class ProgressRecord {
    private final String id;
    private String studentName;
    private String moduleId;
    private int quizScore;
    private int quizTotal;
    private boolean completed;
    private String updatedAt;

    public ProgressRecord(
            String id,
            String studentName,
            String moduleId,
            int quizScore,
            int quizTotal,
            boolean completed,
            String updatedAt
    ) {
        this.id = id;
        this.studentName = studentName;
        this.moduleId = moduleId;
        this.quizScore = quizScore;
        this.quizTotal = quizTotal;
        this.completed = completed;
        this.updatedAt = updatedAt;
    }

    public String getId() {
        return id;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getModuleId() {
        return moduleId;
    }

    public void setModuleId(String moduleId) {
        this.moduleId = moduleId;
    }

    public int getQuizScore() {
        return quizScore;
    }

    public void setQuizScore(int quizScore) {
        this.quizScore = quizScore;
    }

    public int getQuizTotal() {
        return quizTotal;
    }

    public void setQuizTotal(int quizTotal) {
        this.quizTotal = quizTotal;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}
