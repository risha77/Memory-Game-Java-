package memorygame;

/**
 * Tracks score, moves, and matches for a single game session.
 *
 * OOP Principle: Single Responsibility — only concerned with scoring logic.
 */
public class ScoreManager {

    private int moves;          // total flips (each pair of flips = 1 move)
    private int matchesFound;
    private final int totalPairs;
    private int score;

    // Scoring constants
    private static final int BASE_POINTS_PER_MATCH = 100;
    private static final int TIME_BONUS_DIVISOR    = 5;   // seconds → bonus points
    private static final int MOVE_PENALTY          = 5;   // points deducted per extra move

    public ScoreManager(int totalPairs) {
        this.totalPairs = totalPairs;
        reset();
    }

    /** Called every time the player flips a pair of tiles (win or lose). */
    public void recordMove() {
        moves++;
    }

    /** Called when a successful match is found. */
    public void recordMatch() {
        matchesFound++;
        score += BASE_POINTS_PER_MATCH;
    }

    /**
     * Called at game end to add a time bonus.
     * Remaining seconds reward quick players.
     */
    public void applyTimeBonus(int elapsedSeconds) {
        int bonus = Math.max(0, (300 - elapsedSeconds) / TIME_BONUS_DIVISOR);
        score += bonus;
        // Penalise extra (unnecessary) moves
        int extraMoves = Math.max(0, moves - totalPairs);
        score = Math.max(0, score - extraMoves * MOVE_PENALTY);
    }

    public void reset() {
        moves         = 0;
        matchesFound  = 0;
        score         = 0;
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    public boolean isGameWon()     { return matchesFound >= totalPairs; }
    public int getMoves()          { return moves; }
    public int getMatchesFound()   { return matchesFound; }
    public int getTotalPairs()     { return totalPairs; }
    public int getScore()          { return score; }

    /**
     * Returns a simple accuracy percentage:
     * perfect game (each move is a match) = 100 %.
     */
    public int getAccuracyPercent() {
        if (moves == 0) return 100;
        return Math.min(100, (int) ((matchesFound * 100.0) / moves));
    }

    /** Star rating 1-3 based on accuracy. */
    public int getStarRating() {
        int acc = getAccuracyPercent();
        if (acc >= 80) return 3;
        if (acc >= 50) return 2;
        return 1;
    }
}
