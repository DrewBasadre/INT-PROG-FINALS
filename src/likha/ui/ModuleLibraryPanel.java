package likha.ui;

import likha.model.LearningModule;
import likha.model.SubjectArea;
import likha.storage.LikhaDatabase;
import likha.storage.ModuleImportService;
import likha.util.Dates;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class ModuleLibraryPanel extends JPanel {
    private final MainFrame frame;
    private final LikhaDatabase database;
    private final String initialSubjectId;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final List<String> visibleModuleIds = new ArrayList<>();
    private final JComboBox<SubjectComboItem> subjectFilter = new JComboBox<>();
    private final JTextField searchField = new JTextField(18);
    private final JLabel selectionHint = Ui.label("Select a module to read, edit, or start its quiz.", Font.PLAIN, 14);

    public ModuleLibraryPanel(MainFrame frame, String initialSubjectId) {
        this.frame = frame;
        this.database = frame.database();
        this.initialSubjectId = initialSubjectId;
        this.tableModel = createTableModel();
        this.table = new JTable(tableModel);
        configureTable();

        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(20, 24, 24, 24));
        add(header(), BorderLayout.NORTH);
        add(body(), BorderLayout.CENTER);
        refreshTable();
    }

    private JPanel header() {
        JButton back = Ui.quietButton("< Dashboard");
        back.addActionListener(event -> frame.showDashboard());
        return Ui.pageHeader(
                "Module Library",
                "Read lessons, import content, and start quizzes from one place.",
                back,
                null
        );
    }

    private JPanel body() {
        RoundedPanel card = Ui.card();
        card.add(toolbar(), BorderLayout.NORTH);
        card.add(tablePane(), BorderLayout.CENTER);
        card.add(actionBar(), BorderLayout.SOUTH);
        return card;
    }

    private JPanel toolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(12, 12));
        toolbar.setOpaque(false);

        JLabel heading = Ui.label("Learning Materials", Font.BOLD, 24);
        toolbar.add(heading, BorderLayout.WEST);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filters.setOpaque(false);
        loadSubjects();
        Ui.styleCombo(subjectFilter);
        subjectFilter.addActionListener(event -> refreshTable());
        Ui.styleField(searchField);
        searchField.putClientProperty("JTextField.placeholderText", "Search modules");
        searchField.addActionListener(event -> refreshTable());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                refreshTable();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                refreshTable();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                refreshTable();
            }
        });
        JButton search = Ui.secondaryButton("Search");
        search.addActionListener(event -> refreshTable());
        filters.add(Ui.label("Subject", Font.BOLD, 14));
        filters.add(subjectFilter);
        filters.add(searchField);
        filters.add(search);
        toolbar.add(filters, BorderLayout.EAST);
        toolbar.setBorder(new EmptyBorder(0, 0, 14, 0));
        return toolbar;
    }

    private JScrollPane tablePane() {
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        return scrollPane;
    }

    private void configureTable() {
        Ui.styleTable(table);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                updateSelectionHint();
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2) {
                    selectedModule().ifPresent(module -> frame.showContent(module.getId()));
                }
            }
        });
    }

    private JPanel actionBar() {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(14, 0, 0, 0));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        JButton add = Ui.primaryButton("Add");
        JButton edit = Ui.secondaryButton("Edit");
        JButton delete = Ui.quietButton("Delete");
        JButton upload = Ui.secondaryButton("Upload Content");
        JButton importModule = Ui.secondaryButton("Import Module+Quiz");

        add.addActionListener(event -> openModuleForm(null));
        edit.addActionListener(event -> selectedModule().ifPresentOrElse(this::openModuleForm, this::selectWarning));
        delete.addActionListener(event -> selectedModule().ifPresentOrElse(this::deleteModule, this::selectWarning));
        upload.addActionListener(event -> selectedModule().ifPresentOrElse(this::uploadContent, this::selectWarning));
        importModule.addActionListener(event -> importModuleAndQuiz());

        left.add(add);
        left.add(edit);
        left.add(delete);
        left.add(upload);
        left.add(importModule);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        JButton content = Ui.secondaryButton("Read Module");
        JButton quiz = Ui.primaryButton("Take Quiz");
        JButton questions = Ui.secondaryButton("Quiz Questions");
        content.addActionListener(event -> selectedModule().ifPresentOrElse(module -> frame.showContent(module.getId()), this::selectWarning));
        quiz.addActionListener(event -> selectedModule().ifPresentOrElse(module -> frame.showQuiz(module.getId()), this::selectWarning));
        questions.addActionListener(event -> selectedModule().ifPresentOrElse(this::manageQuestions, this::selectWarning));
        right.add(content);
        right.add(questions);
        right.add(quiz);

        selectionHint.setForeground(Theme.MUTED);
        selectionHint.setBorder(new EmptyBorder(0, 8, 6, 8));
        wrapper.add(selectionHint);
        wrapper.add(Box.createVerticalStrut(8));
        wrapper.add(left);
        wrapper.add(Box.createVerticalStrut(8));
        wrapper.add(right);
        return wrapper;
    }

    private DefaultTableModel createTableModel() {
        return new DefaultTableModel(new Object[]{"Subject", "Module", "What You Will Learn", "Content", "Updated"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void loadSubjects() {
        subjectFilter.removeAllItems();
        subjectFilter.addItem(new SubjectComboItem(null, "All Subjects"));
        for (SubjectArea subject : database.subjects().findAll()) {
            SubjectComboItem item = new SubjectComboItem(subject, subject.getName());
            subjectFilter.addItem(item);
            if (subject.getId().equals(initialSubjectId)) {
                subjectFilter.setSelectedItem(item);
            }
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        visibleModuleIds.clear();

        SubjectComboItem selectedSubject = (SubjectComboItem) subjectFilter.getSelectedItem();
        String subjectId = selectedSubject == null ? null : selectedSubject.getSubjectId();
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);

        for (LearningModule module : database.modules().findAll()) {
            if (subjectId != null && !module.getSubjectId().equals(subjectId)) {
                continue;
            }
            if (!query.isBlank() && !module.getTitle().toLowerCase(Locale.ROOT).contains(query)
                    && !module.getDescription().toLowerCase(Locale.ROOT).contains(query)) {
                continue;
            }
            visibleModuleIds.add(module.getId());
            tableModel.addRow(new Object[]{
                    subjectName(module.getSubjectId()),
                    module.getTitle(),
                    module.getDescription(),
                    module.getContentFile().isBlank() ? "--" : module.getContentFile(),
                    module.getUpdatedAt()
            });
        }
        updateSelectionHint();
    }

    private Optional<LearningModule> selectedModule() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= visibleModuleIds.size()) {
            return Optional.empty();
        }
        int modelRow = table.convertRowIndexToModel(row);
        if (modelRow < 0 || modelRow >= visibleModuleIds.size()) {
            return Optional.empty();
        }
        return database.modules().findById(visibleModuleIds.get(modelRow));
    }

    private void openModuleForm(LearningModule module) {
        ModuleFormDialog dialog = new ModuleFormDialog(frame, module);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            refreshTable();
        }
    }

    private void deleteModule(LearningModule module) {
        boolean confirmed = Ui.confirm(
                this,
                "Delete " + module.getTitle() + "? Related quiz questions and progress will also be removed."
        );
        if (!confirmed) {
            return;
        }
        database.modules().delete(module.getId());
        database.quizzes().deleteByModule(module.getId());
        database.progress().deleteByModule(module.getId());
        refreshTable();
    }

    private void uploadContent(LearningModule module) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Upload module content text file");
        chooser.setFileFilter(new FileNameExtensionFilter("Text files (*.txt)", "txt"));
        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path selectedFile = chooser.getSelectedFile().toPath();
        try {
            String storedFile = frame.contentFiles().uploadTextFile(selectedFile, module.getId());
            module.setContentFile(storedFile);
            module.setUpdatedAt(Dates.todayStorage());
            database.modules().upsert(module);
            refreshTable();
            Ui.showInfo(this, "Content file uploaded successfully.");
        } catch (RuntimeException exception) {
            Ui.showError(this, exception.getMessage());
        }
    }

    private void importModuleAndQuiz() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Import module and 10-item quiz text file");
        chooser.setFileFilter(new FileNameExtensionFilter("Text import files (*.txt)", "txt"));
        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try {
            ModuleImportService importService = new ModuleImportService(database, frame.contentFiles());
            ModuleImportService.ImportResult imported = importService.importFile(chooser.getSelectedFile().toPath());
            refreshTable();
            Ui.showInfo(
                    this,
                    "Imported " + imported.module().getTitle() + " with "
                            + imported.questionCount() + " quiz questions."
            );
        } catch (RuntimeException exception) {
            Ui.showError(this, exception.getMessage());
        }
    }

    private void manageQuestions(LearningModule module) {
        QuizManagerDialog dialog = new QuizManagerDialog(frame, module);
        dialog.setVisible(true);
    }

    private void selectWarning() {
        Ui.showError(this, "Select a module first.");
    }

    private void updateSelectionHint() {
        selectedModule().ifPresentOrElse(module -> {
            int questionCount = database.quizzes().findByModule(module.getId()).size();
            String contentStatus = module.getContentFile().isBlank() ? "no lesson file yet" : "lesson ready";
            selectionHint.setText(module.getTitle() + " selected - " + contentStatus + ", " + questionCount + " quiz items.");
        }, () -> selectionHint.setText("Select a module to read, edit, or start its quiz. Double-click a row to read."));
    }

    private String subjectName(String subjectId) {
        return database.subjects().findById(subjectId)
                .map(SubjectArea::getName)
                .orElse("Unknown");
    }
}
