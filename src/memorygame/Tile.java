package memorygame;

/**
 * Represents a single tile on the memory game board.
 * Encapsulates the tile's symbol, flip state, and match state.
 *
 * OOP Principle: Encapsulation — all state changes go through controlled methods.
 */
public class Tile {

    private final int id;          // unique tile ID
    private final String symbol;   // emoji/text shown when face-up
    private final int pairId;      // tiles with the same pairId are a matching pair

    private boolean faceUp;        // is the tile currently showing its symbol?
    private boolean matched;       // has this tile been permanently matched?

    public Tile(int id, String symbol, int pairId) {
        this.id      = id;
        this.symbol  = symbol;
        this.pairId  = pairId;
        this.faceUp  = false;
        this.matched = false;
    }

    // ── State transitions ──────────────────────────────────────────────────────

    /** Flip the tile face-up so the symbol is visible. */
    public void flip()     { faceUp = true; }

    /** Flip the tile back face-down (hide the symbol). */
    public void flipBack() { faceUp = false; }

    /** Mark this tile as permanently matched. */
    public void setMatched() {
        matched = true;
        faceUp  = true;   // matched tiles always stay face-up
    }

    /** Reset tile to its initial hidden state (used when restarting). */
    public void reset() {
        faceUp  = false;
        matched = false;
    }

    // ── Matching logic ─────────────────────────────────────────────────────────

    /**
     * Returns true if this tile and another tile form a matching pair.
     */
    public boolean matches(Tile other) {
        return other != null && this.pairId == other.pairId && this != other;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public int     getId()      { return id; }
    public String  getSymbol()  { return symbol; }
    public int     getPairId()  { return pairId; }
    public boolean isFaceUp()   { return faceUp; }
    public boolean isMatched()  { return matched; }
    public boolean isHidden()   { return !faceUp && !matched; }

    @Override
    public String toString() {
        return String.format("Tile[id=%d, symbol=%s, pairId=%d, faceUp=%b, matched=%b]",
                id, symbol, pairId, faceUp, matched);
    }
}
