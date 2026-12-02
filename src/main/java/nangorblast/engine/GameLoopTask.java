package nangorblast.engine;

/**
 * Abstract class dasar untuk seluruh proses paralel pada Game Process (F09.3).
 */
public abstract class GameLoopTask implements Runnable {
    protected Game game;
    protected volatile boolean running;
    protected volatile boolean paused;
    protected long tickMillis;

    private final Object pauseMonitor = new Object();

    protected GameLoopTask(Game game, long tickMillis) {
        this.game = game;
        this.tickMillis = tickMillis;
        this.running = true;
        this.paused = false;
    }

    @Override
    public void run() {
        long lastTime = System.nanoTime();

        while (running) {
            synchronized (pauseMonitor) {
                while (running && paused) {
                    try {
                        pauseMonitor.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }

            if (!running) {
                break;
            }

            long now = System.nanoTime();
            double deltaTime = Math.min((now - lastTime) / 1_000_000_000.0, 0.25);
            lastTime = now;

            tick(deltaTime);

            if (tickMillis > 0) {
                try {
                    Thread.sleep(tickMillis);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    public void pause() {
        synchronized (pauseMonitor) {
            this.paused = true;
        }
    }

    public void resume() {
        synchronized (pauseMonitor) {
            this.paused = false;
            pauseMonitor.notifyAll();
        }
    }

    public void stop() {
        synchronized (pauseMonitor) {
            this.running = false;
            pauseMonitor.notifyAll();
        }
    }

    protected abstract void tick(double deltaTime);
}