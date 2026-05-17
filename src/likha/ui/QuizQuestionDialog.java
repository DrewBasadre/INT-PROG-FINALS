package likha.ui;

import likha.model.LearningModule;
import likha.model.QuizQuestion;
import likha.util.Ids;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class QuizQuestionDialog extends JDialog {
    private final LearningModule module;
    private final QuizQuestion existing;
    private final JTextArea questionArea = Ui.textArea("", true);
    private final JTextField[] optionFields = {
            new JTextField(28),
            new JTextField(28),
            new JTextField(28),
            new JTextField(28)
    };
    private final JComboBox<String> answerBox = new JComboBox<>(new String[]{"A", "B", "C", "D"});
    private QuizQuestion question;

    public QuizQuestionDialog(Frame owner, LearningModule module, QuizQuestion existing) {
        super(owner, existing == null ? "Add Question" : "Edit Question", true);
        this.module = module;
        this.existing = existing;
        setSize(620, 560);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(16, 16));
        getContentPane().setBackground(Theme.BACKGROUND);
        add(header(), BorderLayout.NORTH);
        add(form(), BorderLayout.CENTER);
        add(actions(), BorderLayout.SOUTH);
        loadValues();
    }

    public QuizQuestion getQuestion() {
        return question;
    }

    private JPanel header() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(18, 22, 0, 22));
        JLabel title = Ui.label(existing == null ? "Create Quiz Question" : "Update Quiz Question", Font.BOLD, 24);
        title.setForeground(Theme.PRIMARY);
        JLabel subtitle = Ui.label(module.getTitle(), Font.PLAIN, 13);
        subtitle.setForeground(Theme.MUTED);
        JPanel stack = new JPanel(new BorderLayout());
        stack.setOpaque(false);
        stack.add(title, BorderLayout.NORTH);
        stack.add(subtitle, BorderLayout.SOUTH);
        header.add(stack, BorderLayout.CENTER);
        return header;
    }

    private JPanel form() {
        RoundedPanel card = Ui.card();
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(18, 22, 18, 22));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.NORTH;
        card.add(Ui.label("Question", Font.BOLD, 14), gbc);

        gbc.gridx = 1;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        questionArea.setRows(5);
        JScrollPane questionScroll = new JScrollPane(questionArea);
        questionScroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        card.add(questionScroll, gbc);

        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < optionFields.length; i++) {
            gbc.gridx = 0;
            gbc.gridy++;
            card.add(Ui.label("Option " + (char) ('A' + i), Font.BOLD, 14), gbc);

            gbc.gridx = 1;
            Ui.styleField(optionFields[i]);
            card.add(optionFields[i], gbc);
        }

        gbc.gridx = 0;
        gbc.gridy++;
        card.add(Ui.label("Correct Answer", Font.BOLD, 14), gbc);

        gbc.gridx = 1;
        answerBox.setFont(Theme.BODY);
        card.add(answerBox, gbc);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(0, 22, 0, 22));
        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel actions() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 16));
        actions.setOpaque(false);
        actions.setBorder(new EmptyBorder(0, 22, 4, 22));
        JButton cancel = Ui.quietButton("Cancel");
        JButton save = Ui.primaryButton("Save Question");
        cancel.addActionListener(event -> dispose());
        save.addActionListener(event -> save());
        actions.add(cancel);
        actions.add(save);
        return actions;
    }

    private void loadValues() {
        if (existing == null) {
            return;
        }
        questionArea.setText(existing.getQuestion());
        String[] options = existing.getOptions();
        for (int i = 0; i < optionFields.length; i++) {
            optionFields[i].setText(options[i]);
        }
        answerBox.setSelectedIndex(existing.getAnswerIndex());
    }

    private void save() {
        String questionText = questionArea.getText().trim();
        if (questionText.isBlank()) {
            Ui.showError(this, "Question text is required.");
            return;
        }

        String[] options = new String[4];
        for (int i = 0; i < optionFields.length; i++) {
            options[i] = optionFields[i].getText().trim();
            if (options[i].isBlank()) {
                Ui.showError(this, "All four options are required.");
                return;
            }
        }

        String id = existing == null ? Ids.next("q") : existing.getId();
        question = new QuizQuestion(
                id,
                module.getId(),
                questionText,
                options,
                answerBox.getSelectedIndex()
        );
        dispose();
    }
}
