package memorygame;

/**
 * Enum representing the three difficulty levels of the Memory Game.
 * Each level defines the grid dimensions and flip-back delay for tiles.
 */
public enum DifficultyLevel {

    EASY("Easy", 4, 4, 1200),
    MEDIUM("Medium", 6, 4, 900),
    HARD("Hard", 6, 6, 600);

    private final String displayName;
    private final int cols;
    private final int rows;
    private final int flipBackDelayMs; // how long tiles stay visible before flipping back

    DifficultyLevel(String displayName, int cols, int rows, int flipBackDelayMs) {
        this.displayName = displayName;
        this.cols = cols;
        this.rows = rows;
        this.flipBackDelayMs = flipBackDelayMs;
    }

    public String getDisplayName()   { return displayName; }
    public int getCols()             { return cols; }
    public int getRows()             { return rows; }
    public int getFlipBackDelayMs()  { return flipBackDelayMs; }
    public int getTotalTiles()       { return cols * rows; }
    public int getTotalPairs()       { return getTotalTiles() / 2; }

    @Override
    public String toString() { return displayName; }
}
