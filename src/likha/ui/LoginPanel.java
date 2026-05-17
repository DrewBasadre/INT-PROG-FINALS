package likha.ui;

import likha.model.User;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingUtilities;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Optional;

public class LoginPanel extends JPanel {
    private final MainFrame frame;
    private final JTextField usernameField = new JTextField(24);
    private final JPasswordField passwordField = new JPasswordField(24);

    public LoginPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new GridBagLayout());
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(28, 28, 28, 28));
        add(loginCard());
        SwingUtilities.invokeLater(usernameField::requestFocusInWindow);
    }

    private RoundedPanel loginCard() {
        RoundedPanel card = Ui.card();
        card.setPreferredSize(new Dimension(520, 500));
        card.setLayout(new BorderLayout(0, 24));
        card.setBorder(new EmptyBorder(38, 52, 38, 52));
        card.add(formPanel(), BorderLayout.CENTER);
        return card;
    }

    private JPanel formPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 22));
        panel.setOpaque(false);

        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));

        JLabel project = Ui.centeredLabel("PROJECT LIKHA", Font.BOLD, 17);
        project.setForeground(Theme.PRIMARY);
        JLabel appName = Ui.centeredLabel("Welcome back", Font.BOLD, 32);
        appName.setForeground(Theme.TEXT);
        JLabel subtitle = Ui.centeredLabel("Sign in to open your learning dashboard.", Font.PLAIN, 15);
        subtitle.setForeground(Theme.MUTED);
        project.setAlignmentX(CENTER_ALIGNMENT);
        appName.setAlignmentX(CENTER_ALIGNMENT);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);
        titleStack.add(project);
        titleStack.add(Box.createVerticalStrut(12));
        titleStack.add(appName);
        titleStack.add(Box.createVerticalStrut(8));
        titleStack.add(subtitle);

        panel.add(titleStack, BorderLayout.NORTH);
        panel.add(form(), BorderLayout.CENTER);
        panel.add(actions(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel form() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        form.add(Ui.label("Username", Font.BOLD, 14), gbc);

        gbc.gridy = 1;
        Ui.styleField(usernameField);
        usernameField.setPreferredSize(new Dimension(360, 44));
        form.add(usernameField, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(16, 0, 6, 0);
        form.add(Ui.label("Password", Font.BOLD, 14), gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(6, 0, 6, 0);
        Ui.styleField(passwordField);
        passwordField.setPreferredSize(new Dimension(360, 44));
        passwordField.addActionListener(event -> attemptLogin());
        form.add(passwordField, gbc);
        return form;
    }

    private JPanel actions() {
        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));

        JButton login = Ui.primaryButton("Login");
        JButton register = Ui.secondaryButton("Register New Student");
        login.setAlignmentX(LEFT_ALIGNMENT);
        register.setAlignmentX(LEFT_ALIGNMENT);
        login.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        register.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        login.setPreferredSize(new Dimension(360, 42));
        register.setPreferredSize(new Dimension(360, 42));
        login.addActionListener(event -> attemptLogin());
        register.addActionListener(event -> frame.showRegister());

        actions.add(login);
        actions.add(Box.createVerticalStrut(10));
        actions.add(register);
        return actions;
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isBlank() || password.isBlank()) {
            Ui.showError(this, "Enter both username and password.");
            return;
        }

        Optional<User> user = frame.database().users().authenticate(username, password);
        if (user.isEmpty()) {
            Ui.showError(this, "Invalid username or password.");
            return;
        }

        frame.login(user.get());
    }
}
