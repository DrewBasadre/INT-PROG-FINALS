package likha.ui;

import likha.model.LearningModule;
import likha.model.QuizQuestion;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class QuizManagerDialog extends JDialog {
    private final MainFrame frame;
    private final LearningModule module;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final List<String> questionIds = new ArrayList<>();

    public QuizManagerDialog(MainFrame frame, LearningModule module) {
        super((Frame) frame, "Manage Quiz Questions", true);
        this.frame = frame;
        this.module = module;
        this.tableModel = new DefaultTableModel(new Object[]{"Item", "Question", "Correct Answer"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.table = new JTable(tableModel);
        setSize(760, 540);
        setLocationRelativeTo(frame);
        setLayout(new BorderLayout(16, 16));
        getContentPane().setBackground(Theme.BACKGROUND);
        add(header(), BorderLayout.NORTH);
        add(tablePane(), BorderLayout.CENTER);
        add(actions(), BorderLayout.SOUTH);
        refresh();
    }

    private JPanel header() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(18, 22, 0, 22));
        JLabel title = Ui.label("Quiz Question Bank", Font.BOLD, 24);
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

    private JScrollPane tablePane() {
        Ui.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new EmptyBorder(0, 22, 0, 22));
        return scrollPane;
    }

    private JPanel actions() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(0, 22, 18, 22));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        JButton add = Ui.primaryButton("Add");
        JButton edit = Ui.secondaryButton("Edit");
        JButton delete = Ui.quietButton("Delete");
        add.addActionListener(event -> addQuestion());
        edit.addActionListener(event -> selectedQuestion().ifPresentOrElse(this::editQuestion, this::selectWarning));
        delete.addActionListener(event -> selectedQuestion().ifPresentOrElse(this::deleteQuestion, this::selectWarning));
        left.add(add);
        left.add(edit);
        left.add(delete);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        JButton close = Ui.secondaryButton("Close");
        close.addActionListener(event -> dispose());
        right.add(close);

        wrapper.add(left, BorderLayout.WEST);
        wrapper.add(right, BorderLayout.EAST);
        return wrapper;
    }

    private void refresh() {
        tableModel.setRowCount(0);
        questionIds.clear();
        List<QuizQuestion> questions = frame.database().quizzes().findByModule(module.getId());
        for (int i = 0; i < questions.size(); i++) {
            QuizQuestion question = questions.get(i);
            questionIds.add(question.getId());
            String[] options = question.getOptions();
            tableModel.addRow(new Object[]{
                    i + 1,
                    question.getQuestion(),
                    (char) ('A' + question.getAnswerIndex()) + ". " + options[question.getAnswerIndex()]
            });
        }
    }

    private Optional<QuizQuestion> selectedQuestion() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return Optional.empty();
        }
        int modelRow = table.convertRowIndexToModel(row);
        if (modelRow < 0 || modelRow >= questionIds.size()) {
            return Optional.empty();
        }
        return frame.database().quizzes().findById(questionIds.get(modelRow));
    }

    private void addQuestion() {
        QuizQuestionDialog dialog = new QuizQuestionDialog(frame, module, null);
        dialog.setVisible(true);
        if (dialog.getQuestion() != null) {
            frame.database().quizzes().upsert(dialog.getQuestion());
            refresh();
        }
    }

    private void editQuestion(QuizQuestion question) {
        QuizQuestionDialog dialog = new QuizQuestionDialog(frame, module, question);
        dialog.setVisible(true);
        if (dialog.getQuestion() != null) {
            frame.database().quizzes().upsert(dialog.getQuestion());
            refresh();
        }
    }

    private void deleteQuestion(QuizQuestion question) {
        if (!Ui.confirm(this, "Delete this quiz question?")) {
            return;
        }
        frame.database().quizzes().delete(question.getId());
        refresh();
    }

    private void selectWarning() {
        Ui.showError(this, "Select a question first.");
    }
}
