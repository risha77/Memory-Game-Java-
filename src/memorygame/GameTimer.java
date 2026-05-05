package memorygame;

import javax.swing.Timer;
import java.util.function.Consumer;

/**
 * Wraps a Swing Timer to drive the game clock.
 * Fires a tick every second and notifies the UI via a callback.
 *
 * OOP Principle: Encapsulation — timer internals hidden behind start/stop/reset.
 */
public class GameTimer {

    private final Timer     swingTimer;
    private int             elapsedSeconds;
    private boolean         running;

    /**
     * @param onTick  called every second with the new elapsed time (seconds).
     */
    public GameTimer(Consumer<Integer> onTick) {
        swingTimer = new Timer(1000, e -> {
            elapsedSeconds++;
            onTick.accept(elapsedSeconds);
        });
    }

    public void start() {
        if (!running) {
            running = true;
            swingTimer.start();
        }
    }

    public void stop() {
        running = false;
        swingTimer.stop();
    }

    public void reset() {
        stop();
        elapsedSeconds = 0;
    }

    public int  getElapsedSeconds() { return elapsedSeconds; }
    public boolean isRunning()      { return running; }

    /** Formats elapsed time as MM:SS */
    public String getFormattedTime() {
        int minutes = elapsedSeconds / 60;
        int seconds = elapsedSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}
