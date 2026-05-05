package memorygame;

import javax.swing.*;
import java.awt.*;

/**
 * The top-level application window (JFrame).
 * Manages screen transitions between the Menu and Game panels using CardLayout.
 *
 * OOP Principle: Separation of Concerns — window only handles navigation;
 *                game logic lives in GameBoard, UI in GamePanel/MenuPanel.
 */
public class GameWindow extends JFrame {

    private static final String SCREEN_MENU = "MENU";
    private static final String SCREEN_GAME = "GAME";

    private final CardLayout  cardLayout = new CardLayout();
    private final JPanel      root       = new JPanel(cardLayout) {
        @Override protected void paintComponent(Graphics g) {
            // Gradient background shared by all screens
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            GradientPaint gp = new GradientPaint(
                0, 0, new Color(10, 15, 45),
                0, getHeight(), new Color(20, 30, 70));
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    };

    private MenuPanel menuPanel;

    public GameWindow() {
        super("Memory Game — Tile Flipping Puzzle");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        root.setOpaque(false);
        setContentPane(root);

        showMenu();

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    private void showMenu() {
        root.removeAll();
        menuPanel = new MenuPanel(e -> startGame(menuPanel.getSelectedDifficulty()));
        root.add(menuPanel, SCREEN_MENU);
        cardLayout.show(root, SCREEN_MENU);
        setPreferredSize(new Dimension(460, 560));
        pack();
        setLocationRelativeTo(null);
    }

    private void startGame(DifficultyLevel difficulty) {
        root.removeAll();
        GamePanel gamePanel = new GamePanel(difficulty, this::showMenu);
        root.add(gamePanel, SCREEN_GAME);
        cardLayout.show(root, SCREEN_GAME);

        // Resize window to fit the grid
        int cols = difficulty.getCols();
        int rows = difficulty.getRows();
        int w = cols * 98 + 60;   // tile + gap + padding
        int h = rows * 98 + 160;  // tile + gap + HUD + footer
        setPreferredSize(new Dimension(Math.max(w, 460), Math.max(h, 420)));
        pack();
        setLocationRelativeTo(null);
    }
}
