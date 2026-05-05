package memorygame;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * A custom JButton that visually represents a single Tile.
 * Handles face-up/face-down rendering, hover glow, and match highlight.
 *
 * OOP Principle: Inheritance — extends JComponent to customise painting.
 */
public class TileButton extends JPanel {

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final Color COLOR_BACK_NORMAL  = new Color(30,  41,  82);   // dark navy
    private static final Color COLOR_BACK_HOVER   = new Color(46,  60, 110);
    private static final Color COLOR_FACE_BG      = new Color(255, 255, 255);
    private static final Color COLOR_MATCHED_BG   = new Color(52, 199, 89);    // iOS green
    private static final Color COLOR_BORDER       = new Color(99, 120, 220);
    private static final Color COLOR_MATCHED_BORDER = new Color(30, 160, 60);
    private static final Font  SYMBOL_FONT        = new Font("Segoe UI Emoji", Font.PLAIN, 32);
    private static final Font  QUESTION_FONT      = new Font("SansSerif", Font.BOLD, 28);

    private final Tile  tile;
    private boolean     hovered;

    // Flip animation state (0.0 = face-down, 1.0 = face-up)
    private float flipProgress = 0f;
    private Timer flipTimer;

    public TileButton(Tile tile) {
        this.tile = tile;
        setPreferredSize(new Dimension(90, 90));
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                if (!tile.isFaceUp()) { hovered = true; repaint(); }
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                hovered = false; repaint();
            }
        });
    }

    /** Called after the tile model changes state — triggers repaint (optionally animated). */
    public void refresh() {
        hovered = false;
        repaint();
    }

    // ── Painting ──────────────────────────────────────────────────────────────

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,  RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int arc = 16;

        // Shadow
        g2.setColor(new Color(0, 0, 0, 40));
        g2.fill(new RoundRectangle2D.Float(3, 4, w - 6, h - 4, arc, arc));

        // Card background
        Color bg;
        Color border;
        if (tile.isMatched()) {
            bg     = COLOR_MATCHED_BG;
            border = COLOR_MATCHED_BORDER;
        } else if (tile.isFaceUp()) {
            bg     = COLOR_FACE_BG;
            border = COLOR_BORDER;
        } else {
            bg     = hovered ? COLOR_BACK_HOVER : COLOR_BACK_NORMAL;
            border = COLOR_BORDER;
        }

        g2.setColor(bg);
        g2.fill(new RoundRectangle2D.Float(2, 2, w - 6, h - 6, arc, arc));

        // Border
        g2.setColor(border);
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new RoundRectangle2D.Float(2, 2, w - 6, h - 6, arc, arc));

        // Content
        if (tile.isFaceUp() || tile.isMatched()) {
            // Emoji symbol
            g2.setFont(SYMBOL_FONT);
            FontMetrics fm = g2.getFontMetrics();
            String sym = tile.getSymbol();
            int sx = (w - 6 - fm.stringWidth(sym)) / 2 + 2;
            int sy = (h - 6 - fm.getHeight()) / 2 + fm.getAscent() + 2;
            g2.setColor(tile.isMatched() ? Color.WHITE : new Color(30, 30, 60));
            g2.drawString(sym, sx, sy);
        } else {
            // Back face: decorative "?" 
            g2.setFont(QUESTION_FONT);
            FontMetrics fm = g2.getFontMetrics();
            String q = "?";
            int sx = (w - 6 - fm.stringWidth(q)) / 2 + 2;
            int sy = (h - 6 - fm.getHeight()) / 2 + fm.getAscent() + 2;
            g2.setColor(new Color(99, 120, 220, 180));
            g2.drawString(q, sx, sy);

            // Small decorative dots pattern on back
            g2.setColor(new Color(99, 120, 220, 60));
            for (int r = 20; r < h - 10; r += 14) {
                for (int c = 14; c < w - 8; c += 14) {
                    g2.fillOval(c, r, 3, 3);
                }
            }
        }

        g2.dispose();
    }

    public Tile getTile() { return tile; }
}
