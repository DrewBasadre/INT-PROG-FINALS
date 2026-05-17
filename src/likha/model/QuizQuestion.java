package likha.model;

import java.util.Arrays;

public class QuizQuestion {
    private final String id;
    private String moduleId;
    private String question;
    private String[] options;
    private int answerIndex;

    public QuizQuestion(String id, String moduleId, String question, String[] options, int answerIndex) {
        this.id = id;
        this.moduleId = moduleId;
        this.question = question;
        this.options = Arrays.copyOf(options, 4);
        this.answerIndex = answerIndex;
    }

    public String getId() {
        return id;
    }

    public String getModuleId() {
        return moduleId;
    }

    public void setModuleId(String moduleId) {
        this.moduleId = moduleId;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String[] getOptions() {
        return Arrays.copyOf(options, options.length);
    }

    public void setOptions(String[] options) {
        this.options = Arrays.copyOf(options, 4);
    }

    public int getAnswerIndex() {
        return answerIndex;
    }

    public void setAnswerIndex(int answerIndex) {
        this.answerIndex = answerIndex;
    }
}
