package likha.ui;

import likha.model.User;
import likha.storage.ContentFileService;
import likha.storage.LikhaDatabase;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;

public class MainFrame extends JFrame {
    private final LikhaDatabase database;
    private final ContentFileService contentFiles;
    private final JPanel root = new JPanel(new BorderLayout());
    private User currentUser;

    public MainFrame(LikhaDatabase database) {
        super("LIKHA Offline LMS");
        this.database = database;
        this.contentFiles = new ContentFileService(database);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 780);
        setMinimumSize(new java.awt.Dimension(1040, 680));
        setLocationRelativeTo(null);
        setContentPane(root);
        showLogin();
    }

    public LikhaDatabase database() {
        return database;
    }

    public ContentFileService contentFiles() {
        return contentFiles;
    }

    public User currentUser() {
        return currentUser;
    }

    public String currentStudentName() {
        return currentUser == null ? "Student" : currentUser.getName();
    }

    public String currentProgressOwner() {
        return currentUser == null ? "student" : currentUser.getUsername();
    }

    public String currentGradeAndSection() {
        return currentUser == null ? "YEAR LEVEL" : currentUser.gradeAndSection();
    }

    public void login(User user) {
        this.currentUser = user;
        showDashboard();
    }

    public void logout() {
        this.currentUser = null;
        showLogin();
    }

    public void showLogin() {
        setView(new LoginPanel(this));
    }

    public void showRegister() {
        setView(new RegisterPanel(this));
    }

    public void showDashboard() {
        if (currentUser == null) {
            showLogin();
            return;
        }
        setView(new DashboardPanel(this));
    }

    public void showModules(String subjectId) {
        if (currentUser == null) {
            showLogin();
            return;
        }
        setView(new ModuleLibraryPanel(this, subjectId));
    }

    public void showContent(String moduleId) {
        if (currentUser == null) {
            showLogin();
            return;
        }
        setView(new ContentViewerPanel(this, moduleId));
    }

    public void showQuiz(String moduleId) {
        if (currentUser == null) {
            showLogin();
            return;
        }
        setView(new QuizPanel(this, moduleId));
    }

    private void setView(JPanel panel) {
        root.removeAll();
        root.add(panel, BorderLayout.CENTER);
        root.revalidate();
        root.repaint();
    }
}
