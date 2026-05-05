package memorygame;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Core game logic: manages the tile grid, handles flip events, and determines
 * win conditions. Completely decoupled from the UI layer.
 *
 * OOP Principles:
 *   - Encapsulation: board state is private; UI interacts via public methods.
 *   - Observer pattern: GameBoardListener callback notifies the UI of events.
 */
public class GameBoard {

    // ── Symbol pool (emoji pairs for fun visuals) ─────────────────────────────
    private static final String[] SYMBOL_POOL = {
        "🐱", "🐶", "🐸", "🦊", "🐼", "🐨", "🦁", "🐯",
        "🐻", "🐮", "🐷", "🐙", "🦋", "🦄", "🐺", "🦖",
        "🌸", "🌊", "🔥", "⚡", "🍀", "🌈", "🍄", "🌙",
        "🎸", "🎯", "🎲", "🚀", "💎", "🏆", "🎭", "🧩"
    };

    // ── Listener interface (Observer pattern) ─────────────────────────────────
    public interface GameBoardListener {
        void onTileFlipped(Tile tile);
        void onMatchFound(Tile a, Tile b);
        void onMismatch(Tile a, Tile b);
        void onGameWon();
    }

    // ── Fields ────────────────────────────────────────────────────────────────
    private final DifficultyLevel difficulty;
    private final ScoreManager    scoreManager;
    private GameBoardListener     listener;

    private List<Tile> tiles;

    private Tile  firstFlipped;   // the first tile flipped in the current move
    private boolean locked;       // prevents flipping while evaluating a pair

    // ── Constructor ───────────────────────────────────────────────────────────

    public GameBoard(DifficultyLevel difficulty) {
        this.difficulty   = difficulty;
        this.scoreManager = new ScoreManager(difficulty.getTotalPairs());
        initBoard();
    }

    // ── Initialization ────────────────────────────────────────────────────────

    private void initBoard() {
        tiles        = new ArrayList<>();
        firstFlipped = null;
        locked       = false;

        int totalPairs = difficulty.getTotalPairs();

        // Build a shuffled list of symbols (one per pair)
        List<String> symbols = new ArrayList<>();
        for (int i = 0; i < totalPairs; i++) {
            symbols.add(SYMBOL_POOL[i % SYMBOL_POOL.length]);
        }

        // Create two tiles for each symbol (a matching pair)
        List<Tile> tempList = new ArrayList<>();
        int tileId = 0;
        for (int pairId = 0; pairId < totalPairs; pairId++) {
            String sym = symbols.get(pairId);
            tempList.add(new Tile(tileId++, sym, pairId));
            tempList.add(new Tile(tileId++, sym, pairId));
        }

        // Shuffle and store
        Collections.shuffle(tempList);
        tiles.addAll(tempList);
    }

    /** Full board reset — new symbols, shuffled grid, zeroed score. */
    public void reset() {
        scoreManager.reset();
        initBoard();
    }

    // ── Interaction ───────────────────────────────────────────────────────────

    /**
     * Called by the UI when the player clicks on a tile at the given index.
     * Returns false if the flip was ignored (tile already face-up / board locked).
     */
    public boolean flipTile(int index) {
        if (locked) return false;

        Tile tile = tiles.get(index);
        if (tile.isFaceUp() || tile.isMatched()) return false;

        tile.flip();
        if (listener != null) listener.onTileFlipped(tile);

        if (firstFlipped == null) {
            // First tile of this move
            firstFlipped = tile;
        } else {
            // Second tile — evaluate the pair
            scoreManager.recordMove();
            locked = true;   // lock until caller resolves the delay

            Tile second = tile;
            Tile first  = firstFlipped;
            firstFlipped = null;

            if (first.matches(second)) {
                first.setMatched();
                second.setMatched();
                scoreManager.recordMatch();
                if (listener != null) listener.onMatchFound(first, second);
                locked = false;
                if (scoreManager.isGameWon()) {
                    if (listener != null) listener.onGameWon();
                }
            } else {
                if (listener != null) listener.onMismatch(first, second);
                // Caller must invoke resolveFlipBack() after the delay
            }
        }
        return true;
    }

    /**
     * Flips the two mismatched tiles back face-down.
     * Must be called by the UI after the visual delay has elapsed.
     */
    public void resolveFlipBack(Tile a, Tile b) {
        a.flipBack();
        b.flipBack();
        locked = false;
    }

    // ── Accessors ─────────────────────────────────────────────────────────────

    public List<Tile>      getTiles()        { return Collections.unmodifiableList(tiles); }
    public Tile            getTile(int idx)  { return tiles.get(idx); }
    public DifficultyLevel getDifficulty()   { return difficulty; }
    public ScoreManager    getScoreManager() { return scoreManager; }
    public boolean         isLocked()        { return locked; }
    public int             getTileCount()    { return tiles.size(); }

    public void setListener(GameBoardListener listener) {
        this.listener = listener;
    }
}
