package relief;

import relief.app.DemoData;
import relief.app.ReliefSystem;
import relief.ui.MainWindow;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.nio.file.Paths;

public class App implements Runnable {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new App());
    }

    @Override
    public void run() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Using the default look and feel.");
        }

        try {
            ReliefSystem system = new ReliefSystem(Paths.get("relief.db"));
            DemoData.seedIfEmpty(system);
            MainWindow window = new MainWindow(system);
            window.start();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Could not start: " + e.getMessage());
        }
    }
}
