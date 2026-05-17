package likha.ui;

import likha.model.LearningModule;
import likha.model.ProgressRecord;
import likha.model.QuizQuestion;
import likha.model.SubjectArea;
import likha.util.Dates;
import likha.util.Ids;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

public class QuizPanel extends JPanel {
    private final MainFrame frame;
    private final String moduleId;
    private final List<ButtonGroup> groups = new ArrayList<>();
    private final List<JRadioButton[]> answerButtons = new ArrayList<>();
    private LearningModule module;
    private List<QuizQuestion> questions;
    private JLabel scoreLabel;
    private JButton submitButton;

    public QuizPanel(MainFrame frame, String moduleId) {
        this.frame = frame;
        this.moduleId = moduleId;
        this.module = frame.database().modules().findById(moduleId).orElse(null);
        this.questions = module == null ? List.of() : frame.database().quizzes().findByModule(moduleId);
        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(20, 24, 24, 24));
        add(header(), BorderLayout.NORTH);
        add(body(), BorderLayout.CENTER);
    }

    private JPanel header() {
        JButton back = Ui.quietButton("< Modules");
        back.addActionListener(event -> frame.showModules(null));
        String subtitle = module == null ? "Answer each item before submitting." : module.getTitle();
        return Ui.pageHeader("Quiz Time", subtitle, back, null);
    }

    private JPanel body() {
        if (module == null) {
            RoundedPanel missing = Ui.card();
            missing.add(Ui.centeredLabel("Module was not found.", Font.BOLD, 22), BorderLayout.CENTER);
            return missing;
        }

        JPanel body = new JPanel(new BorderLayout(16, 16));
        body.setOpaque(false);
        body.add(titleCard(), BorderLayout.NORTH);

        if (questions.isEmpty()) {
            body.add(emptyQuizCard(), BorderLayout.CENTER);
        } else {
            body.add(questionScroll(), BorderLayout.CENTER);
        }
        body.add(sideCard(), BorderLayout.EAST);
        return body;
    }

    private RoundedPanel titleCard() {
        RoundedPanel card = Ui.card();
        card.setBorder(new EmptyBorder(18, 22, 18, 22));
        JLabel title = Ui.centeredLabel(subjectName(module.getSubjectId()) + " Quiz", Font.BOLD, 24);
        title.setForeground(Theme.PRIMARY);
        JLabel subtitle = Ui.centeredLabel("Read carefully, choose one answer, then submit when ready.", Font.PLAIN, 15);
        subtitle.setForeground(Theme.MUTED);
        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        title.setAlignmentX(CENTER_ALIGNMENT);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);
        stack.add(title);
        stack.add(Box.createVerticalStrut(8));
        stack.add(subtitle);
        card.add(stack, BorderLayout.CENTER);
        return card;
    }

    private JScrollPane questionScroll() {
        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        for (int i = 0; i < questions.size(); i++) {
            list.add(questionCard(i, questions.get(i)));
            list.add(Box.createVerticalStrut(14));
        }

        JScrollPane scrollPane = new JScrollPane(list);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        return scrollPane;
    }

    private RoundedPanel questionCard(int index, QuizQuestion question) {
        RoundedPanel card = Ui.card();
        card.setBorder(new EmptyBorder(0, 0, 0, 0));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(true);
        header.setBackground(Theme.ACTION_LIGHT);
        header.setBorder(new EmptyBorder(10, 22, 10, 22));
        header.add(Ui.label("Item " + (index + 1), Font.BOLD, 16), BorderLayout.WEST);
        JLabel point = Ui.label("1 point", Font.PLAIN, 14);
        point.setForeground(Theme.MUTED);
        header.add(point, BorderLayout.EAST);

        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(18, 22, 18, 22));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.insets = new Insets(0, 0, 8, 0);

        JLabel questionLabel = Ui.label("<html><body style='width:620px'>" + escapeHtml(question.getQuestion()) + "</body></html>", Font.BOLD, 16);
        content.add(questionLabel, gbc);

        ButtonGroup group = new ButtonGroup();
        JRadioButton[] buttons = new JRadioButton[4];
        String[] options = question.getOptions();
        for (int i = 0; i < options.length; i++) {
            gbc.gridy++;
            JRadioButton option = new JRadioButton(options[i]);
            option.setOpaque(true);
            option.setBorder(new EmptyBorder(6, 8, 6, 8));
            option.setBackground(Theme.CARD);
            option.setFont(Theme.BODY);
            option.setForeground(Theme.TEXT);
            group.add(option);
            buttons[i] = option;
            content.add(option, gbc);
        }
        for (JRadioButton button : buttons) {
            button.addActionListener(event -> {
                updateAnswerStyles(buttons);
                updateSubmitState();
            });
        }
        groups.add(group);
        answerButtons.add(buttons);

        card.add(header, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private RoundedPanel emptyQuizCard() {
        RoundedPanel card = Ui.card();
        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        JLabel message = Ui.centeredLabel("No questions have been added to this module yet.", Font.BOLD, 20);
        message.setAlignmentX(CENTER_ALIGNMENT);
        JButton manage = Ui.primaryButton("Manage Questions");
        manage.setAlignmentX(CENTER_ALIGNMENT);
        manage.addActionListener(event -> {
            QuizManagerDialog dialog = new QuizManagerDialog(frame, module);
            dialog.setVisible(true);
            frame.showQuiz(moduleId);
        });
        stack.add(Box.createVerticalGlue());
        stack.add(message);
        stack.add(Box.createVerticalStrut(18));
        stack.add(manage);
        stack.add(Box.createVerticalGlue());
        card.add(stack, BorderLayout.CENTER);
        return card;
    }

    private RoundedPanel sideCard() {
        RoundedPanel card = Ui.card();
        card.setPreferredSize(new Dimension(240, 0));
        card.setBorder(new EmptyBorder(28, 22, 22, 22));

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));

        JLabel date = Ui.centeredLabel(Dates.displayToday(), Font.BOLD, 20);
        date.setForeground(Theme.PRIMARY);
        JLabel quiz = Ui.centeredLabel("Your Score", Font.BOLD, 22);
        quiz.setForeground(Theme.PRIMARY);
        JLabel count = Ui.centeredLabel(questions.size() + " questions", Font.PLAIN, 15);
        count.setForeground(Theme.MUTED);
        scoreLabel = Ui.centeredLabel("Not submitted", Font.BOLD, 24);
        scoreLabel.setForeground(Theme.PRIMARY);
        submitButton = Ui.primaryButton("Submit Answers");
        submitButton.setEnabled(false);
        submitButton.addActionListener(event -> submitQuiz());
        JButton content = Ui.secondaryButton("Read Module");
        content.addActionListener(event -> frame.showContent(moduleId));
        JButton dashboard = Ui.quietButton("Learning Hub");
        dashboard.addActionListener(event -> frame.showDashboard());

        date.setAlignmentX(CENTER_ALIGNMENT);
        quiz.setAlignmentX(CENTER_ALIGNMENT);
        count.setAlignmentX(CENTER_ALIGNMENT);
        scoreLabel.setAlignmentX(CENTER_ALIGNMENT);
        submitButton.setAlignmentX(CENTER_ALIGNMENT);
        content.setAlignmentX(CENTER_ALIGNMENT);
        dashboard.setAlignmentX(CENTER_ALIGNMENT);

        stack.add(Box.createVerticalGlue());
        stack.add(date);
        stack.add(Box.createVerticalStrut(26));
        stack.add(quiz);
        stack.add(Box.createVerticalStrut(8));
        stack.add(count);
        stack.add(Box.createVerticalStrut(22));
        stack.add(scoreLabel);
        stack.add(Box.createVerticalStrut(34));
        stack.add(submitButton);
        stack.add(Box.createVerticalStrut(10));
        stack.add(content);
        stack.add(Box.createVerticalStrut(10));
        stack.add(dashboard);
        stack.add(Box.createVerticalGlue());
        card.add(stack, BorderLayout.CENTER);
        return card;
    }

    private void updateAnswerStyles(JRadioButton[] buttons) {
        for (JRadioButton button : buttons) {
            if (button.isSelected()) {
                button.setFont(Theme.BODY_BOLD);
                button.setForeground(Theme.PRIMARY_DARK);
                button.setBackground(Theme.PRIMARY_LIGHT);
            } else {
                button.setFont(Theme.BODY);
                button.setForeground(Theme.TEXT);
                button.setBackground(Theme.CARD);
            }
        }
    }

    private void updateSubmitState() {
        if (submitButton == null) {
            return;
        }
        boolean allAnswered = !questions.isEmpty();
        for (int i = 0; i < questions.size(); i++) {
            if (selectedAnswer(i) < 0) {
                allAnswered = false;
                break;
            }
        }
        submitButton.setEnabled(allAnswered);
        submitButton.setToolTipText(allAnswered ? "Submit your quiz answers" : "Answer every item before submitting");
    }

    private void submitQuiz() {
        if (questions.isEmpty()) {
            Ui.showError(this, "This quiz has no questions yet.");
            return;
        }

        int score = 0;
        for (int i = 0; i < questions.size(); i++) {
            int selected = selectedAnswer(i);
            if (selected < 0) {
                Ui.showError(this, "Please answer Question " + (i + 1) + " before submitting.");
                return;
            }
            if (selected == questions.get(i).getAnswerIndex()) {
                score++;
            }
        }

        scoreLabel.setText(score + " / " + questions.size());
        ProgressRecord record = new ProgressRecord(
                Ids.next("p"),
                frame.currentProgressOwner(),
                moduleId,
                score,
                questions.size(),
                true,
                Dates.todayStorage()
        );
        frame.database().progress().upsert(record);
        Ui.showInfo(this, "Quiz submitted. Score: " + score + " out of " + questions.size() + ".");
    }

    private int selectedAnswer(int questionIndex) {
        JRadioButton[] buttons = answerButtons.get(questionIndex);
        for (int i = 0; i < buttons.length; i++) {
            if (buttons[i].isSelected()) {
                return i;
            }
        }
        return -1;
    }

    private String subjectName(String subjectId) {
        return frame.database().subjects().findById(subjectId)
                .map(SubjectArea::getName)
                .orElse("UNKNOWN");
    }

    private String escapeHtml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
