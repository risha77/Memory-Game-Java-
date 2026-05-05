@echo off
REM ──────────────────────────────────────────────
REM  Memory Game — Build ^& Run (Windows)
REM ──────────────────────────────────────────────

echo Compiling Memory Game...
if not exist out mkdir out

javac -d out src\memorygame\*.java
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Compilation failed. Make sure the JDK is installed and javac is in your PATH.
    pause
    exit /b 1
)

echo Compilation successful!
echo.
echo Starting Memory Game...
java -cp out memorygame.MemoryGame
pause
