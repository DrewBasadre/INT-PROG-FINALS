package likha.ui;

import likha.model.LearningModule;
import likha.model.SubjectArea;
import likha.util.Dates;
import likha.util.Ids;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.nio.file.Path;

public class ModuleFormDialog extends JDialog {
    private final MainFrame frame;
    private final LearningModule existing;
    private final JComboBox<SubjectComboItem> subjectBox = new JComboBox<>();
    private final JTextField titleField = new JTextField(28);
    private final JTextArea descriptionArea = Ui.textArea("", true);
    private final JLabel fileLabel = Ui.label("No new file selected", Font.PLAIN, 13);
    private File selectedFile;
    private boolean saved;

    public ModuleFormDialog(MainFrame frame, LearningModule existing) {
        super((Frame) frame, existing == null ? "Add Module" : "Edit Module", true);
        this.frame = frame;
        this.existing = existing;
        setSize(680, 560);
        setLocationRelativeTo(frame);
        setLayout(new BorderLayout(16, 16));
        getContentPane().setBackground(Theme.BACKGROUND);
        add(header(), BorderLayout.NORTH);
        add(form(), BorderLayout.CENTER);
        add(actions(), BorderLayout.SOUTH);
        loadValues();
    }

    public boolean isSaved() {
        return saved;
    }

    private JPanel header() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(18, 22, 0, 22));
        JLabel title = Ui.label(existing == null ? "Create Learning Module" : "Update Learning Module", Font.BOLD, 24);
        title.setForeground(Theme.PRIMARY);
        JLabel subtitle = Ui.label("Add a clear title, short description, and optional .txt lesson content.", Font.PLAIN, 13);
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
        card.add(Ui.label("Subject", Font.BOLD, 14), gbc);

        gbc.gridx = 1;
        loadSubjects();
        subjectBox.setFont(Theme.BODY);
        card.add(subjectBox, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        card.add(Ui.label("Module Title", Font.BOLD, 14), gbc);

        gbc.gridx = 1;
        Ui.styleField(titleField);
        card.add(titleField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.anchor = GridBagConstraints.NORTH;
        card.add(Ui.label("Description", Font.BOLD, 14), gbc);

        gbc.gridx = 1;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        descriptionArea.setRows(6);
        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
        descriptionScroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        card.add(descriptionScroll, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;
        card.add(Ui.label("Content .txt", Font.BOLD, 14), gbc);

        gbc.gridx = 1;
        JPanel fileRow = new JPanel(new BorderLayout(8, 0));
        fileRow.setOpaque(false);
        JButton choose = Ui.secondaryButton("Choose .txt");
        choose.addActionListener(event -> chooseFile());
        fileRow.add(fileLabel, BorderLayout.CENTER);
        fileRow.add(choose, BorderLayout.EAST);
        card.add(fileRow, gbc);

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
        JButton save = Ui.primaryButton("Save Module");
        cancel.addActionListener(event -> dispose());
        save.addActionListener(event -> save());
        actions.add(cancel);
        actions.add(save);
        return actions;
    }

    private void loadSubjects() {
        subjectBox.removeAllItems();
        for (SubjectArea subject : frame.database().subjects().findAll()) {
            subjectBox.addItem(new SubjectComboItem(subject, subject.getName()));
        }
    }

    private void loadValues() {
        if (existing == null) {
            return;
        }
        for (int i = 0; i < subjectBox.getItemCount(); i++) {
            SubjectComboItem item = subjectBox.getItemAt(i);
            if (existing.getSubjectId().equals(item.getSubjectId())) {
                subjectBox.setSelectedIndex(i);
                break;
            }
        }
        titleField.setText(existing.getTitle());
        descriptionArea.setText(existing.getDescription());
        fileLabel.setText(existing.getContentFile().isBlank() ? "No content file uploaded" : existing.getContentFile());
    }

    private void chooseFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose a .txt module content file");
        chooser.setFileFilter(new FileNameExtensionFilter("Text files (*.txt)", "txt"));
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile();
            fileLabel.setText(selectedFile.getName());
        }
    }

    private void save() {
        SubjectComboItem subject = (SubjectComboItem) subjectBox.getSelectedItem();
        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();

        if (subject == null || subject.getSubjectId() == null) {
            Ui.showError(this, "Select a subject.");
            return;
        }
        if (title.isBlank()) {
            Ui.showError(this, "Module title is required.");
            return;
        }
        if (selectedFile != null && !selectedFile.getName().toLowerCase().endsWith(".txt")) {
            Ui.showError(this, "Only .txt files are accepted for module content.");
            return;
        }

        String id = existing == null ? Ids.next("mod") : existing.getId();
        String createdAt = existing == null ? Dates.todayStorage() : existing.getCreatedAt();
        String contentFile = existing == null ? "" : existing.getContentFile();
        if (selectedFile != null) {
            Path uploadPath = selectedFile.toPath();
            contentFile = frame.contentFiles().uploadTextFile(uploadPath, id);
        }

        LearningModule module = new LearningModule(
                id,
                subject.getSubjectId(),
                title,
                description,
                contentFile,
                createdAt,
                Dates.todayStorage()
        );
        frame.database().modules().upsert(module);
        saved = true;
        dispose();
    }
}
