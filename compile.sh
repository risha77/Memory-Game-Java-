#!/usr/bin/env bash
# ──────────────────────────────────────────────
#  Memory Game — Build & Run (Linux / macOS)
# ──────────────────────────────────────────────
set -e

echo "🔨 Compiling Memory Game..."
mkdir -p out
javac -d out src/memorygame/*.java
echo "✅ Compilation successful!"
echo ""
echo "🚀 Starting Memory Game..."
java -cp out memorygame.MemoryGame
