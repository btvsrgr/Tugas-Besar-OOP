package nangorblast.engine;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Timer hitung mundur permainan dimulai dari 300 detik (F00.2 #6 & F09.3).
 */
public class GameTimer extends GameLoopTask {
    public static final int INITIAL_SECONDS = 300;

    private final AtomicInteger remaining;

    public GameTimer(Game game) {
        super(game, 1000);
        this.remaining = new AtomicInteger(INITIAL_SECONDS);
    }

    @Override
    protected void tick(double dt) {
        if (game.getState() != GameState.PLAYING) {
            return;
        }

        int current = remaining.decrementAndGet();
        if (current <= 0) {
            remaining.set(0);
            game.checkGameOver();
        }
    }

    public int getRemaining() {
        return remaining.get();
    }

    public void reset() {
        remaining.set(INITIAL_SECONDS);
    }
}