package memorygame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * The main-menu screen shown on launch and after a game ends.
 * Lets the player choose a difficulty level and start a new game.
 */
public class MenuPanel extends JPanel {

    private static final Color BG_TOP    = new Color(10, 15, 45);
    private static final Color BG_BOT    = new Color(25, 35, 85);
    private static final Color ACCENT    = new Color(99, 120, 220);
    private static final Color TEXT_MAIN = new Color(230, 235, 255);
    private static final Color TEXT_SUB  = new Color(140, 155, 210);

    private DifficultyLevel selectedDifficulty = DifficultyLevel.EASY;
    private final JLabel    difficultyLabel;

    public MenuPanel(ActionListener onStart) {
        setLayout(new GridBagLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(30, 40, 30, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);

        // ── Title ──────────────────────────────────────────────────────────────
        JLabel title = new JLabel("🧠 Memory Game", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI Emoji", Font.BOLD, 38));
        title.setForeground(TEXT_MAIN);
        gbc.gridy = 0;
        add(title, gbc);

        JLabel subtitle = new JLabel("Tile Flipping Puzzle", SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subtitle.setForeground(TEXT_SUB);
        gbc.gridy = 1;
        add(subtitle, gbc);

        // ── Separator ─────────────────────────────────────────────────────────
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), 80));
        gbc.gridy = 2; gbc.insets = new Insets(14, 0, 14, 0);
        add(sep, gbc);

        // ── How to play ───────────────────────────────────────────────────────
        String[] instructions = {
            "🃏  Click a tile to reveal its symbol",
            "🔍  Flip a second tile to find its pair",
            "✅  Match all pairs to win!",
            "⚡  Faster matches = more points"
        };
        gbc.insets = new Insets(3, 10, 3, 10);
        for (int i = 0; i < instructions.length; i++) {
            JLabel lbl = new JLabel(instructions[i]);
            lbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
            lbl.setForeground(TEXT_SUB);
            gbc.gridy = 3 + i;
            add(lbl, gbc);
        }

        // ── Difficulty selector ───────────────────────────────────────────────
        gbc.insets = new Insets(20, 0, 6, 0);
        JLabel diffTitle = new JLabel("Select Difficulty", SwingConstants.CENTER);
        diffTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        diffTitle.setForeground(TEXT_MAIN);
        gbc.gridy = 7;
        add(diffTitle, gbc);

        JPanel diffPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        diffPanel.setOpaque(false);
        ButtonGroup group = new ButtonGroup();

        for (DifficultyLevel level : DifficultyLevel.values()) {
            JToggleButton btn = createDiffButton(level);
            group.add(btn);
            diffPanel.add(btn);
            if (level == DifficultyLevel.EASY) btn.setSelected(true);
            btn.addActionListener(e -> selectedDifficulty = level);
        }
        gbc.insets = new Insets(0, 0, 20, 0);
        gbc.gridy = 8;
        add(diffPanel, gbc);

        // Grid info label
        difficultyLabel = new JLabel(getDifficultyInfo(), SwingConstants.CENTER);
        difficultyLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        difficultyLabel.setForeground(TEXT_SUB);
        gbc.gridy = 9; gbc.insets = new Insets(0, 0, 16, 0);
        add(difficultyLabel, gbc);

        // ── Start button ──────────────────────────────────────────────────────
        JButton startBtn = createStartButton("▶  Start Game", onStart);
        gbc.gridy = 10; gbc.insets = new Insets(6, 20, 6, 20);
        add(startBtn, gbc);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private JToggleButton createDiffButton(DifficultyLevel level) {
        JToggleButton btn = new JToggleButton(level.getDisplayName()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = isSelected() ? ACCENT : new Color(30, 41, 82);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(ACCENT);
                g2.setStroke(new BasicStroke(isSelected() ? 0f : 1.5f));
                if (!isSelected()) g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                g2.setColor(isSelected() ? Color.WHITE : TEXT_SUB);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
            @Override protected void paintBorder(Graphics g) {}
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setPreferredSize(new Dimension(90, 36));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            selectedDifficulty = level;
            difficultyLabel.setText(getDifficultyInfo());
        });
        return btn;
    }

    private JButton createStartButton(String text, ActionListener action) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color from = getModel().isRollover() ? new Color(120, 140, 255) : ACCENT;
                Color to   = getModel().isRollover() ? new Color(80, 100, 200)  : new Color(60, 80, 180);
                GradientPaint gp = new GradientPaint(0, 0, from, 0, getHeight(), to);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
            @Override protected void paintBorder(Graphics g) {}
        };
        btn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 16));
        btn.setPreferredSize(new Dimension(220, 50));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(action);
        return btn;
    }

    private String getDifficultyInfo() {
        DifficultyLevel d = selectedDifficulty;
        return String.format("%d × %d grid  •  %d pairs  •  %.1fs peek",
                d.getCols(), d.getRows(), d.getTotalPairs(),
                d.getFlipBackDelayMs() / 1000.0);
    }

    public DifficultyLevel getSelectedDifficulty() { return selectedDifficulty; }
}
