package likha.ui;

import likha.model.SubjectArea;

public class SubjectComboItem {
    private final SubjectArea subject;
    private final String label;

    public SubjectComboItem(SubjectArea subject, String label) {
        this.subject = subject;
        this.label = label;
    }

    public SubjectArea getSubject() {
        return subject;
    }

    public String getSubjectId() {
        return subject == null ? null : subject.getId();
    }

    @Override
    public String toString() {
        return label;
    }
}
