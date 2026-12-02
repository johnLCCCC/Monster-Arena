import javax.swing.SwingUtilities;
import ui.MainFrame;

public class Main {
    public static void main(String[] args) {
        // Swing programs should start on the "event thread"; this line does that.
        SwingUtilities.invokeLater(() -> new MainFrame());
    }
}