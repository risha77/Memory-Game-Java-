package memorygame;

import javax.swing.*;

/**
 * MemoryGame — Entry Point
 *
 * A tile-flipping memory puzzle built in Java with Swing.
 * Demonstrates OOP principles: encapsulation, inheritance, composition,
 * single responsibility, and the observer pattern.
 *
 * Run on the Event Dispatch Thread (EDT) as required by Swing.
 */
public class MemoryGame {

    public static void main(String[] args) {
        // Attempt to use the system look-and-feel (falls back to Metal)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // All Swing operations must be on the EDT
        SwingUtilities.invokeLater(GameWindow::new);
    }
}
