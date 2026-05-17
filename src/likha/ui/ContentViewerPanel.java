package likha.ui;

import likha.model.LearningModule;
import likha.model.SubjectArea;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

public class ContentViewerPanel extends JPanel {
    private final MainFrame frame;
    private final String moduleId;
    private int readingFontSize = 17;

    public ContentViewerPanel(MainFrame frame, String moduleId) {
        this.frame = frame;
        this.moduleId = moduleId;
        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(20, 24, 24, 24));
        add(header(), BorderLayout.NORTH);
        add(body(), BorderLayout.CENTER);
    }

    private JPanel header() {
        JButton back = Ui.quietButton("< Modules");
        back.addActionListener(event -> frame.showModules(null));
        return Ui.pageHeader("Reading Mode", "Module content is stored offline as a text file.", back, null);
    }

    private JPanel body() {
        LearningModule module = frame.database().modules().findById(moduleId).orElse(null);
        if (module == null) {
            RoundedPanel missing = Ui.card();
            missing.add(Ui.centeredLabel("Module was not found.", Font.BOLD, 22), BorderLayout.CENTER);
            return missing;
        }

        RoundedPanel card = Ui.card();
        card.add(moduleHeader(module), BorderLayout.NORTH);

        JTextArea content = Ui.textArea(frame.contentFiles().readContent(module.getContentFile()), false);
        content.setFont(Theme.BODY.deriveFont((float) readingFontSize));
        content.setCaretPosition(0);
        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        card.add(scrollPane, BorderLayout.CENTER);
        card.add(actions(module, content), BorderLayout.SOUTH);
        return card;
    }

    private JPanel moduleHeader(LearningModule module) {
        JPanel header = new JPanel(new BorderLayout(12, 8));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 14, 0));

        JLabel subject = Ui.label(subjectName(module.getSubjectId()) + " module", Font.BOLD, 13);
        subject.setForeground(Theme.PRIMARY);
        JLabel title = Ui.label(module.getTitle(), Font.BOLD, 28);
        JLabel description = Ui.label(module.getDescription(), Font.PLAIN, 15);
        description.setForeground(Theme.MUTED);

        JPanel stack = new JPanel(new BorderLayout(0, 6));
        stack.setOpaque(false);
        stack.add(subject, BorderLayout.NORTH);
        stack.add(title, BorderLayout.CENTER);
        stack.add(description, BorderLayout.SOUTH);

        header.add(stack, BorderLayout.CENTER);
        return header;
    }

    private JPanel actions(LearningModule module, JTextArea content) {
        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        actions.setBorder(new EmptyBorder(14, 0, 0, 0));

        JPanel readingTools = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        readingTools.setOpaque(false);
        JButton smaller = Ui.quietButton("A-");
        JButton larger = Ui.quietButton("A+");
        smaller.setToolTipText("Decrease reading text size");
        larger.setToolTipText("Increase reading text size");
        smaller.addActionListener(event -> adjustReadingFont(content, -1));
        larger.addActionListener(event -> adjustReadingFont(content, 1));
        readingTools.add(Ui.label("Reading size", Font.BOLD, 14));
        readingTools.add(smaller);
        readingTools.add(larger);

        JPanel moduleTools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        moduleTools.setOpaque(false);
        JButton edit = Ui.secondaryButton("Edit Module");
        JButton questions = Ui.secondaryButton("Quiz Questions");
        JButton quiz = Ui.primaryButton("Start Quiz");
        edit.addActionListener(event -> {
            ModuleFormDialog dialog = new ModuleFormDialog(frame, module);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                frame.showContent(module.getId());
            }
        });
        questions.addActionListener(event -> {
            QuizManagerDialog dialog = new QuizManagerDialog(frame, module);
            dialog.setVisible(true);
        });
        quiz.addActionListener(event -> frame.showQuiz(module.getId()));
        moduleTools.add(edit);
        moduleTools.add(questions);
        moduleTools.add(quiz);

        actions.add(readingTools, BorderLayout.WEST);
        actions.add(moduleTools, BorderLayout.EAST);
        return actions;
    }

    private void adjustReadingFont(JTextArea content, int delta) {
        readingFontSize = Math.max(14, Math.min(24, readingFontSize + delta));
        content.setFont(Theme.BODY.deriveFont((float) readingFontSize));
    }

    private String subjectName(String subjectId) {
        return frame.database().subjects().findById(subjectId)
                .map(SubjectArea::getName)
                .orElse("Unknown Subject");
    }
}
