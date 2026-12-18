package relief;

import relief.app.DemoData;
import relief.app.ReliefSystem;
import relief.ui.MainWindow;

import javax.swing.*;
import java.nio.file.Paths;

public final class App {

    private App() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            try {
                ReliefSystem system = new ReliefSystem(Paths.get("relief.db"));
                DemoData.seedIfEmpty(system);
                new MainWindow(system).start();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Could not start: " + e.getMessage());
            }
        });
    }
}
