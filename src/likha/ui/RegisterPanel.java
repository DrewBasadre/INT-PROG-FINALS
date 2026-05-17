package likha.ui;

import likha.model.User;
import likha.util.Dates;
import likha.util.Ids;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class RegisterPanel extends JPanel {
    private final MainFrame frame;
    private final JTextField nameField = new JTextField(26);
    private final JComboBox<String> gradeBox = new JComboBox<>(new String[]{
            "Kindergarten",
            "Grade 1",
            "Grade 2",
            "Grade 3",
            "Grade 4",
            "Grade 5",
            "Grade 6",
            "Grade 7",
            "Grade 8",
            "Grade 9",
            "Grade 10",
            "Grade 11",
            "Grade 12"
    });
    private final JTextField sectionField = new JTextField(26);
    private final JTextField usernameField = new JTextField(26);
    private final JPasswordField passwordField = new JPasswordField(26);
    private final JPasswordField confirmPasswordField = new JPasswordField(26);

    public RegisterPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new GridBagLayout());
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(28, 28, 28, 28));
        add(registerCard());
    }

    private RoundedPanel registerCard() {
        RoundedPanel card = Ui.card();
        card.setPreferredSize(new Dimension(820, 590));
        card.setLayout(new BorderLayout(22, 22));
        card.setBorder(new EmptyBorder(30, 42, 30, 42));

        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));

        JLabel title = Ui.centeredLabel("Create Student Account", Font.BOLD, 32);
        title.setForeground(Theme.PRIMARY);
        JLabel subtitle = Ui.centeredLabel("Your class details help personalize the learning dashboard.", Font.PLAIN, 15);
        subtitle.setForeground(Theme.MUTED);
        title.setAlignmentX(CENTER_ALIGNMENT);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);
        titleStack.add(title);
        titleStack.add(Box.createVerticalStrut(8));
        titleStack.add(subtitle);

        card.add(titleStack, BorderLayout.NORTH);
        card.add(form(), BorderLayout.CENTER);
        card.add(actions(), BorderLayout.SOUTH);
        return card;
    }

    private JPanel form() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 8, 7, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Full Name", nameField);
        Ui.styleCombo(gradeBox);
        addRow(form, gbc, 1, "Grade Level", gradeBox);
        addRow(form, gbc, 2, "Section", sectionField);
        addRow(form, gbc, 3, "Username", usernameField);
        addRow(form, gbc, 4, "Password", passwordField);
        addRow(form, gbc, 5, "Confirm Password", confirmPasswordField);
        confirmPasswordField.addActionListener(event -> register());
        return form;
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row, String label, java.awt.Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        form.add(Ui.label(label, Font.BOLD, 14), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        field.setFont(Theme.BODY);
        if (field instanceof JTextField textField) {
            Ui.styleField(textField);
        }
        form.add(field, gbc);
    }

    private JPanel actions() {
        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));

        JButton save = Ui.primaryButton("Create Account");
        JButton back = Ui.secondaryButton("Back to Login");
        save.setAlignmentX(CENTER_ALIGNMENT);
        back.setAlignmentX(CENTER_ALIGNMENT);
        save.setMaximumSize(new Dimension(260, 42));
        back.setMaximumSize(new Dimension(260, 42));
        save.addActionListener(event -> register());
        back.addActionListener(event -> frame.showLogin());

        actions.add(save);
        actions.add(Box.createVerticalStrut(10));
        actions.add(back);
        return actions;
    }

    private void register() {
        String name = nameField.getText().trim();
        String gradeLevel = String.valueOf(gradeBox.getSelectedItem());
        String section = sectionField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (name.isBlank() || section.isBlank() || username.isBlank() || password.isBlank()) {
            Ui.showError(this, "Name, grade level, section, username, and password are required.");
            return;
        }
        if (password.length() < 4) {
            Ui.showError(this, "Password must be at least 4 characters.");
            return;
        }
        if (!password.equals(confirmPassword)) {
            Ui.showError(this, "Password confirmation does not match.");
            return;
        }
        if (frame.database().users().usernameExists(username)) {
            Ui.showError(this, "That username is already registered.");
            return;
        }

        User user = new User(
                Ids.next("user"),
                name,
                gradeLevel,
                section,
                username,
                password,
                Dates.todayStorage()
        );
        frame.database().users().add(user);
        Ui.showInfo(this, "Registration successful.");
        frame.login(user);
    }
}
