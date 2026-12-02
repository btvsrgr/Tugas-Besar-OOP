package nangorblast.engine;

import nangorblast.entity.character.BossEnemy;
import nangorblast.entity.character.Enemy;

/**
 * Mengelola seluruh perhitungan skor permainan secara thread-safe (F08).
 * - Normal Enemy: +100
 * - Boss Enemy (Draco): +500
 * - Bonus WIN saja: +100 per sisa nyawa, +10 per sisa detik timer
 */
public class ScoreManager {
    public static final int NORMAL_ENEMY = 100;
    public static final int BOSS = 500;
    public static final int TWIN_BOSS = 250;
    public static final int LIFE_BONUS = 100;
    public static final int TIME_BONUS = 10;

    private int score;
    private boolean winBonusApplied;

    public ScoreManager() {
        reset();
    }

    public synchronized void addScore(int points) {
        if (points > 0) {
            this.score += points;
        }
    }

    public synchronized void onEnemyDefeated(Enemy e) {
        if (e == null) {
            return;
        }
        if (e.getScoreValue() > 0) {
            addScore(e.getScoreValue());
        } else if (e instanceof BossEnemy) {
            addScore(BOSS);
        } else {
            addScore(NORMAL_ENEMY);
        }
    }

    /**
     * Menerapkan bonus sisa nyawa dan sisa waktu.
     * Sesuai F08.1 #5: HANYA diberikan ketika Player mencapai kondisi WIN.
     */
    public synchronized void applyWinBonus(int lives, int timeLeft) {
        if (winBonusApplied) {
            return;
        }
        int bonus = (Math.max(0, lives) * LIFE_BONUS) + (Math.max(0, timeLeft) * TIME_BONUS);
        this.score += bonus;
        this.winBonusApplied = true;
    }

    public synchronized int getScore() {
        return score;
    }

    public synchronized void reset() {
        this.score = 0;
        this.winBonusApplied = false;
    }
}