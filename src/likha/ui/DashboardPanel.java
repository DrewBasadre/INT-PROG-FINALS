package likha.ui;

import likha.model.LearningModule;
import likha.model.ProgressRecord;
import likha.model.SubjectArea;
import likha.storage.LikhaDatabase;
import likha.util.Dates;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class DashboardPanel extends JPanel {
    private final MainFrame frame;
    private final LikhaDatabase database;

    public DashboardPanel(MainFrame frame) {
        this.frame = frame;
        this.database = frame.database();
        setLayout(new BorderLayout(18, 18));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(20, 24, 24, 24));
        add(header(), BorderLayout.NORTH);
        add(content(), BorderLayout.CENTER);
    }

    private JPanel header() {
        JButton logout = Ui.quietButton("Logout");
        logout.addActionListener(event -> frame.logout());
        return Ui.pageHeader(
                "Learning Hub",
                "Project LIKHA | " + frame.currentGradeAndSection(),
                null,
                logout
        );
    }

    private JPanel content() {
        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.BOTH;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 0.68;
        gbc.weighty = 0.16;
        content.add(welcomeCard(), gbc);

        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.32;
        content.add(dateCard(), gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.weightx = 0.34;
        gbc.weighty = 0.84;
        content.add(moduleLibraryCard(), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 0.34;
        content.add(centerStack(), gbc);

        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.weightx = 0.32;
        content.add(successMapCard(), gbc);
        return content;
    }

    private RoundedPanel welcomeCard() {
        RoundedPanel card = Ui.card();
        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));

        JLabel welcome = Ui.label("Good day, " + frame.currentStudentName(), Font.BOLD, 32);
        welcome.setForeground(Theme.PRIMARY);
        JLabel guide = Ui.label("Choose a subject, read a module, or continue with a quiz.", Font.PLAIN, 15);
        guide.setForeground(Theme.MUTED);

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        JButton browse = Ui.primaryButton("Browse Modules");
        JButton quiz = Ui.secondaryButton("Find Quizzes");
        browse.addActionListener(event -> frame.showModules(null));
        quiz.addActionListener(event -> frame.showModules(null));
        actions.add(browse);
        actions.add(quiz);

        stack.add(welcome);
        stack.add(Box.createVerticalStrut(8));
        stack.add(guide);
        stack.add(Box.createVerticalStrut(14));
        stack.add(actions);
        card.add(stack, BorderLayout.CENTER);
        return card;
    }

    private RoundedPanel dateCard() {
        RoundedPanel card = new RoundedPanel(18, Theme.PRIMARY_LIGHT, Theme.PRIMARY_LIGHT);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(24, 18, 18, 18));

        JLabel label = Ui.centeredLabel("Today", Font.BOLD, 15);
        label.setForeground(Theme.PRIMARY);
        JLabel date = Ui.centeredLabel(Dates.displayToday(), Font.BOLD, 20);
        JLabel weekday = Ui.centeredLabel(Dates.weekdayToday(), Font.BOLD, 18);
        label.setAlignmentX(CENTER_ALIGNMENT);
        date.setAlignmentX(CENTER_ALIGNMENT);
        weekday.setAlignmentX(CENTER_ALIGNMENT);
        card.add(Box.createVerticalGlue());
        card.add(label);
        card.add(Box.createVerticalStrut(10));
        card.add(date);
        card.add(Box.createVerticalStrut(12));
        card.add(weekday);
        card.add(Box.createVerticalGlue());
        return card;
    }

    private RoundedPanel moduleLibraryCard() {
        RoundedPanel card = Ui.card();
        JButton viewAll = Ui.secondaryButton("Open Library");
        viewAll.addActionListener(event -> frame.showModules(null));
        card.add(Ui.cardHeader("Subjects", viewAll), BorderLayout.NORTH);

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        for (SubjectArea subject : database.subjects().findAll()) {
            JButton row = subjectButton(subject);
            list.add(row);
            list.add(Box.createVerticalStrut(10));
        }

        if (database.subjects().findAll().isEmpty()) {
            list.add(emptyLabel("No subjects yet. Add modules from View All."));
        }

        card.add(list, BorderLayout.CENTER);
        return card;
    }

    private JButton subjectButton(SubjectArea subject) {
        int moduleCount = database.modules().findBySubject(subject.getId()).size();
        JButton row = Ui.quietButton("<html><b>" + subject.getName() + "</b><br><span style='font-size:10px'>"
                + moduleCount + " module" + (moduleCount == 1 ? "" : "s") + " available - open</span></html>");
        row.setHorizontalAlignment(JButton.LEFT);
        row.setFont(Theme.SUBTITLE);
        row.setBackground(Theme.CARD_ALT);
        row.setToolTipText("Open " + subject.getName() + " modules");
        row.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(4, 0, 0, 0, parseColor(subject.getColorHex(), Theme.PRIMARY)),
                javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 12)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
        row.addActionListener(event -> frame.showModules(subject.getId()));
        return row;
    }

    private JPanel centerStack() {
        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.add(quizCard());
        stack.add(Box.createVerticalStrut(14));
        stack.add(gradesCard());
        return stack;
    }

    private RoundedPanel quizCard() {
        RoundedPanel card = Ui.card();
        JButton viewAll = Ui.secondaryButton("All Modules");
        viewAll.addActionListener(event -> frame.showModules(null));
        card.add(Ui.cardHeader("Quizzes to Try", viewAll), BorderLayout.NORTH);

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        List<LearningModule> modulesWithQuizzes = new ArrayList<>();
        for (LearningModule module : database.modules().findAll()) {
            if (!database.quizzes().findByModule(module.getId()).isEmpty()) {
                modulesWithQuizzes.add(module);
            }
        }

        for (LearningModule module : modulesWithQuizzes.stream().limit(3).toList()) {
            JButton row = Ui.quietButton(module.getTitle() + "     Start");
            row.setHorizontalAlignment(JButton.LEFT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            row.setToolTipText("Start quiz for " + module.getTitle());
            row.addActionListener(event -> frame.showQuiz(module.getId()));
            list.add(row);
            list.add(Box.createVerticalStrut(8));
        }

        if (modulesWithQuizzes.isEmpty()) {
            list.add(emptyLabel("No quizzes available yet."));
        }

        card.add(list, BorderLayout.CENTER);
        return card;
    }

    private RoundedPanel gradesCard() {
        RoundedPanel card = Ui.card();
        JButton viewAll = Ui.secondaryButton("Review");
        viewAll.addActionListener(event -> frame.showModules(null));
        card.add(Ui.cardHeader("Recent Scores", viewAll), BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(new Object[]{"Module", "Score"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        List<ProgressRecord> records = progressForCurrentStudent();
        for (ProgressRecord record : records.stream().limit(5).toList()) {
            String moduleTitle = database.modules().findById(record.getModuleId())
                    .map(LearningModule::getTitle)
                    .orElse("Deleted Module");
            model.addRow(new Object[]{moduleTitle, record.getQuizScore() + "/" + record.getQuizTotal()});
        }
        if (records.isEmpty()) {
            model.addRow(new Object[]{"No submitted quizzes", "--"});
        }

        JTable table = new JTable(model);
        Ui.styleTable(table);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 0, 0));
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private RoundedPanel successMapCard() {
        RoundedPanel card = Ui.card();
        JButton viewAll = Ui.secondaryButton("Details");
        viewAll.addActionListener(event -> frame.showModules(null));
        card.add(Ui.cardHeader("Learning Progress", viewAll), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        Map<String, Integer> subjectPercentages = subjectPercentages();
        int overall = overallPercentage();

        for (SubjectArea subject : database.subjects().findAll()) {
            int percent = subjectPercentages.getOrDefault(subject.getId(), 0);
            body.add(progressRow(subject.getName(), percent, parseColor(subject.getColorHex(), Theme.BLUE)));
            body.add(Box.createVerticalStrut(12));
        }

        ProgressRing ring = new ProgressRing(overall);
        ring.setAlignmentX(CENTER_ALIGNMENT);
        body.add(Box.createVerticalStrut(10));
        body.add(ring);

        JPanel badges = new JPanel();
        badges.setOpaque(false);
        badges.add(statusBadge("In Progress", Theme.YELLOW));
        badges.add(statusBadge("Completed", Theme.PRIMARY_LIGHT));
        body.add(badges);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel progressRow(String title, int percent, Color color) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        JLabel label = Ui.label(shorten(title), Font.BOLD, 12);
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(percent);
        bar.setForeground(color);
        bar.setBackground(Theme.PRIMARY_LIGHT);
        bar.setStringPainted(false);
        JLabel value = Ui.label(percent + "%", Font.BOLD, 12);
        row.add(label, BorderLayout.WEST);
        row.add(bar, BorderLayout.CENTER);
        row.add(value, BorderLayout.EAST);
        return row;
    }

    private JLabel statusBadge(String label, Color color) {
        JLabel badge = Ui.centeredLabel(label, Font.BOLD, 12);
        badge.setOpaque(true);
        badge.setBackground(color);
        badge.setForeground(Theme.TEXT);
        badge.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 16, 6, 16));
        return badge;
    }

    private JLabel emptyLabel(String text) {
        JLabel label = Ui.label(text, Font.PLAIN, 14);
        label.setForeground(Theme.MUTED);
        label.setBorder(new EmptyBorder(20, 6, 6, 6));
        return label;
    }

    private Map<String, Integer> subjectPercentages() {
        Map<String, Integer> totals = new HashMap<>();
        Map<String, Integer> scores = new HashMap<>();
        for (ProgressRecord record : progressForCurrentStudent()) {
            Optional<LearningModule> module = database.modules().findById(record.getModuleId());
            if (module.isEmpty()) {
                continue;
            }
            String subjectId = module.get().getSubjectId();
            totals.merge(subjectId, record.getQuizTotal(), Integer::sum);
            scores.merge(subjectId, record.getQuizScore(), Integer::sum);
        }

        Map<String, Integer> percentages = new HashMap<>();
        for (String subjectId : totals.keySet()) {
            int total = totals.get(subjectId);
            int score = scores.getOrDefault(subjectId, 0);
            percentages.put(subjectId, total == 0 ? 0 : Math.round(score * 100f / total));
        }
        return percentages;
    }

    private int overallPercentage() {
        int score = 0;
        int total = 0;
        for (ProgressRecord record : progressForCurrentStudent()) {
            score += record.getQuizScore();
            total += record.getQuizTotal();
        }
        return total == 0 ? 0 : Math.round(score * 100f / total);
    }

    private List<ProgressRecord> progressForCurrentStudent() {
        return database.progress().findAll().stream()
                .filter(record -> record.getStudentName().equalsIgnoreCase(frame.currentProgressOwner()))
                .toList();
    }

    private Color parseColor(String hex, Color fallback) {
        try {
            return Color.decode(hex);
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    private String shorten(String value) {
        if (value.length() <= 8) {
            return value;
        }
        return value.substring(0, 8).toUpperCase();
    }
}
