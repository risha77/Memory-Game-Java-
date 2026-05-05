package memorygame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.ArrayList;

/**
 * The main in-game panel.
 * Contains: HUD bar (score / moves / time), the tile grid, and a restart button.
 *
 * OOP Principle: Composition — uses GameBoard, GameTimer, TileButton, ScoreManager.
 */
public class GamePanel extends JPanel implements GameBoard.GameBoardListener {

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final Color BG_TOP   = new Color(10, 15, 45);
    private static final Color ACCENT   = new Color(99, 120, 220);
    private static final Color TEXT     = new Color(230, 235, 255);
    private static final Color TEXT_DIM = new Color(140, 155, 210);

    // ── Core model ────────────────────────────────────────────────────────────
    private final GameBoard  board;
    private final GameTimer  timer;
    private final DifficultyLevel difficulty;

    // ── UI ────────────────────────────────────────────────────────────────────
    private final List<TileButton> tileButtons = new ArrayList<>();
    private JLabel lblScore, lblMoves, lblTime, lblPairs;
    private JPanel gridPanel;

    private final Runnable onReturnToMenu;

    // ── Constructor ───────────────────────────────────────────────────────────

    public GamePanel(DifficultyLevel difficulty, Runnable onReturnToMenu) {
        this.difficulty      = difficulty;
        this.onReturnToMenu  = onReturnToMenu;
        this.board           = new GameBoard(difficulty);
        this.timer           = new GameTimer(this::onTimerTick);

        board.setListener(this);
        setLayout(new BorderLayout(0, 10));
        setOpaque(false);
        setBorder(new EmptyBorder(14, 14, 14, 14));

        add(buildHud(),  BorderLayout.NORTH);
        add(buildGrid(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        timer.start();
    }

    // ── UI builders ───────────────────────────────────────────────────────────

    private JPanel buildHud() {
        JPanel hud = new JPanel(new GridLayout(1, 4, 12, 0));
        hud.setOpaque(false);

        lblScore = hudCard("0",       "Score");
        lblMoves = hudCard("0",       "Moves");
        lblPairs = hudCard("0/" + difficulty.getTotalPairs(), "Pairs");
        lblTime  = hudCard("00:00",   "Time");

        hud.add(wrapCard(lblScore, "Score"));
        hud.add(wrapCard(lblMoves, "Moves"));
        hud.add(wrapCard(lblPairs, "Pairs"));
        hud.add(wrapCard(lblTime,  "Time"));
        return hud;
    }

    private JLabel hudCard(String value, String key) {
        JLabel lbl = new JLabel(value, SwingConstants.CENTER);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 22));
        lbl.setForeground(TEXT);
        return lbl;
    }

    private JPanel wrapCard(JLabel valueLbl, String label) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 2)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(30, 41, 82));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(6, 10, 6, 10));

        JLabel keyLbl = new JLabel(label, SwingConstants.CENTER);
        keyLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        keyLbl.setForeground(TEXT_DIM);

        card.add(valueLbl);
        card.add(keyLbl);
        return card;
    }

    private JPanel buildGrid() {
        int cols = difficulty.getCols();
        int rows = difficulty.getRows();

        gridPanel = new JPanel(new GridLayout(rows, cols, 8, 8)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(20, 28, 65));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
            }
        };
        gridPanel.setOpaque(false);
        gridPanel.setBorder(new EmptyBorder(12, 12, 12, 12));

        List<Tile> tiles = board.getTiles();
        for (int i = 0; i < tiles.size(); i++) {
            final int idx = i;
            TileButton btn = new TileButton(tiles.get(i));
            btn.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                    if (!board.isLocked()) board.flipTile(idx);
                }
            });
            tileButtons.add(btn);
            gridPanel.add(btn);
        }

        return gridPanel;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        footer.setOpaque(false);

        footer.add(createFooterBtn("🔄  Restart",     e -> restartGame()));
        footer.add(createFooterBtn("🏠  Menu",         e -> onReturnToMenu.run()));
        return footer;
    }

    private JButton createFooterBtn(String text, ActionListener action) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getModel().isRollover() ? new Color(46, 60, 110) : new Color(30, 41, 82);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(ACCENT);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                g2.setColor(TEXT);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
            @Override protected void paintBorder(Graphics g) {}
        };
        btn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        btn.setPreferredSize(new Dimension(130, 38));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(action);
        return btn;
    }

    // ── GameBoardListener callbacks ───────────────────────────────────────────

    @Override
    public void onTileFlipped(Tile tile) {
        refreshTile(tile);
    }

    @Override
    public void onMatchFound(Tile a, Tile b) {
        refreshTile(a);
        refreshTile(b);
        updateHud();
        // Short green flash effect
        Timer flash = new Timer(80, null);
        int[] count = {0};
        flash.addActionListener(e -> {
            if (++count[0] > 4) { flash.stop(); return; }
            tileButtonFor(a).setBackground(count[0] % 2 == 0 ? null : new Color(52, 199, 89, 60));
            tileButtonFor(b).setBackground(count[0] % 2 == 0 ? null : new Color(52, 199, 89, 60));
        });
        flash.start();
    }

    @Override
    public void onMismatch(Tile a, Tile b) {
        refreshTile(a);
        refreshTile(b);
        updateHud();

        // After the peek delay, flip them back
        Timer delay = new Timer(difficulty.getFlipBackDelayMs(), e -> {
            board.resolveFlipBack(a, b);
            refreshTile(a);
            refreshTile(b);
        });
        delay.setRepeats(false);
        delay.start();
    }

    @Override
    public void onGameWon() {
        timer.stop();
        ScoreManager sm = board.getScoreManager();
        sm.applyTimeBonus(timer.getElapsedSeconds());
        updateHud();

        // Slight delay before showing win dialog
        Timer delay = new Timer(400, e -> showWinDialog());
        delay.setRepeats(false);
        delay.start();
    }

    // ── Win dialog ────────────────────────────────────────────────────────────

    private void showWinDialog() {
        ScoreManager sm    = board.getScoreManager();
        String stars       = "⭐".repeat(sm.getStarRating());
        String paddedStars = " ".repeat((3 - sm.getStarRating()) * 2) + stars;

        String msg = String.format(
            "<html><div style='text-align:center; font-family:Segoe UI Emoji'>"
            + "<div style='font-size:20pt; color:#63a8f5'>🎉 You Won! 🎉</div>"
            + "<br><div style='font-size:22pt'>%s</div>"
            + "<br><table style='font-size:12pt; color:#555; margin:auto'>"
            + "<tr><td>Score:</td><td><b>%d pts</b></td></tr>"
            + "<tr><td>Moves:</td><td><b>%d</b></td></tr>"
            + "<tr><td>Time:</td><td><b>%s</b></td></tr>"
            + "<tr><td>Accuracy:</td><td><b>%d%%</b></td></tr>"
            + "</table></div></html>",
            paddedStars, sm.getScore(), sm.getMoves(),
            timer.getFormattedTime(), sm.getAccuracyPercent());

        Object[] options = {"▶  Play Again", "🏠  Main Menu"};
        int choice = JOptionPane.showOptionDialog(
                SwingUtilities.getWindowAncestor(this),
                msg, "Game Complete",
                JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, options, options[0]);

        if (choice == 0) restartGame();
        else             onReturnToMenu.run();
    }

    // ── Helper methods ────────────────────────────────────────────────────────

    private void restartGame() {
        timer.reset();
        board.reset();
        tileButtons.clear();
        gridPanel.removeAll();

        List<Tile> tiles = board.getTiles();
        for (int i = 0; i < tiles.size(); i++) {
            final int idx = i;
            TileButton btn = new TileButton(tiles.get(i));
            btn.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                    if (!board.isLocked()) board.flipTile(idx);
                }
            });
            tileButtons.add(btn);
            gridPanel.add(btn);
        }
        gridPanel.revalidate();
        gridPanel.repaint();
        updateHud();
        timer.start();
    }

    private void refreshTile(Tile tile) {
        TileButton btn = tileButtonFor(tile);
        if (btn != null) btn.refresh();
    }

    private TileButton tileButtonFor(Tile tile) {
        for (TileButton btn : tileButtons) {
            if (btn.getTile() == tile) return btn;
        }
        return null;
    }

    private void onTimerTick(int seconds) {
        lblTime.setText(timer.getFormattedTime());
    }

    private void updateHud() {
        ScoreManager sm = board.getScoreManager();
        lblScore.setText(String.valueOf(sm.getScore()));
        lblMoves.setText(String.valueOf(sm.getMoves()));
        lblPairs.setText(sm.getMatchesFound() + "/" + difficulty.getTotalPairs());
    }
}
