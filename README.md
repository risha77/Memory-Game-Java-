# 🧠 Memory Game — Tile Flipping Puzzle

A fully offline, interactive memory card game built in Java with Swing.

---

## 📁 Project Structure

```
MemoryGame/
├── src/memorygame/
│   ├── MemoryGame.java       ← Entry point (main method)
│   ├── DifficultyLevel.java  ← Enum: EASY / MEDIUM / HARD
│   ├── Tile.java             ← OOP model for a single tile
│   ├── GameBoard.java        ← Core game logic + Observer pattern
│   ├── ScoreManager.java     ← Score, moves, accuracy tracking
│   ├── GameTimer.java        ← Swing-based game clock
│   ├── TileButton.java       ← Custom-painted Swing tile widget
│   ├── MenuPanel.java        ← Main menu screen
│   ├── GamePanel.java        ← In-game screen (grid + HUD)
│   └── GameWindow.java       ← JFrame + CardLayout navigation
├── out/                      ← Compiled .class files go here
├── compile.sh                ← Linux/macOS build script
├── compile.bat               ← Windows build script
└── README.md
```

---

## 🚀 How to Run

### Requirements
- **Java 11+** (JDK for compiling, JRE for running)
- No external libraries needed — pure Java SE + Swing

### Linux / macOS
```bash
chmod +x compile.sh
./compile.sh
```

### Windows
```bat
compile.bat
```

### Manual (any platform)
```bash
# 1. Compile
javac -d out src/memorygame/*.java

# 2. Run
java -cp out memorygame.MemoryGame
```

---

## 🎮 How to Play

1. Click any face-down tile to reveal its symbol (emoji).
2. Click a second tile to find its matching pair.
3. If they match — they stay face-up! If not — they flip back after a short peek.
4. Match all pairs as fast as possible with as few moves as possible.
5. Your final score is based on matches, time, and accuracy.

---

## 🏆 Difficulty Levels

| Level  | Grid    | Pairs | Peek Time |
|--------|---------|-------|-----------|
| Easy   | 4 × 4  | 8     | 1.2 s     |
| Medium | 6 × 4  | 12    | 0.9 s     |
| Hard   | 6 × 6  | 18    | 0.6 s     |

---

## 🧩 OOP Concepts Demonstrated

| Concept               | Where Applied                                                       |
|-----------------------|---------------------------------------------------------------------|
| **Encapsulation**     | `Tile` hides state; only exposes flip/match via methods             |
| **Inheritance**       | `TileButton extends JPanel` for custom tile rendering               |
| **Composition**       | `GamePanel` composes `GameBoard`, `GameTimer`, `TileButton` list    |
| **Enum**              | `DifficultyLevel` encapsulates grid config and timing               |
| **Observer Pattern**  | `GameBoard.GameBoardListener` decouples logic from UI               |
| **Single Responsibility** | `ScoreManager` only handles scoring; `GameTimer` only the clock |
| **Separation of Concerns** | Model (`GameBoard`) fully decoupled from View (`GamePanel`)   |

---

## 🎯 Scoring System

- **+100 pts** per matched pair
- **Time bonus**: `(300 - elapsedSeconds) / 5` points for fast completion
- **Move penalty**: `-5 pts` per unnecessary move beyond the minimum
- **Star rating**: ⭐ (< 50% accuracy) / ⭐⭐ (50–79%) / ⭐⭐⭐ (80%+)
