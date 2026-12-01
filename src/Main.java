import gui.MainFrame;

import javax.swing.SwingUtilities;

/** Entry point of the Java Paint application. */
public class Main {

    public static void main(String[] args) {
        // Swing components must be created on the Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
