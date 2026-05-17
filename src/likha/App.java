package likha;

import likha.storage.LikhaDatabase;
import likha.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.nio.file.Path;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Keep the default Swing look and feel if the system one is unavailable.
            }

            Path dataDirectory = Path.of(System.getProperty("likha.dataDir", "data"));
            LikhaDatabase database = new LikhaDatabase(dataDirectory);
            MainFrame frame = new MainFrame(database);
            frame.setVisible(true);
        });
    }
}
