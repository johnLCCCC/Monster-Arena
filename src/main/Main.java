import javax.swing.*;
import ui.MainFrame;

public class Main {
    public static void main(String[] args) {
        // Use Java's own look so button and bar colors show the same on every computer
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // If this fails, Swing just uses its default look. Nothing to fix.
        }

        // Swing programs should start on the "event thread"; this line does that.
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new MainFrame();
            }
        });
    }
}