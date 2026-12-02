package nangorblast.engine;

/**
 * Mengelola seluruh perhitungan skor permainan secara thread-safe.
 * - Normal Enemy: +100
 * - Boss Enemy (Draco): +500
 * - Bonus WIN: +100 per sisa nyawa, +10 per sisa detik timer
 */
public class ScoreManager {
    public static final int NORMAL_ENEMY_SCORE = 100;
    public static final int BOSS_DRACO_SCORE = 500;
    public static final int REMAINING_LIFE_BONUS = 100;
    public static final int REMAINING_TIME_BONUS_PER_SECOND = 10;

    private int enemyScore;
    private int lifeBonusScore;
    private int timeBonusScore;
    private boolean winBonusApplied;

    public ScoreManager() {
        reset();
    }

    public synchronized void addNormalEnemyDefeated() {
        enemyScore += NORMAL_ENEMY_SCORE;
    }

    public synchronized void addBossDefeated() {
        enemyScore += BOSS_DRACO_SCORE;
    }

    public synchronized void addScore(int points) {
        if (points > 0) {
            enemyScore += points;
        }
    }

    public synchronized void applyWinBonus(int remainingLives, int remainingSeconds) {
        if (winBonusApplied) {
            return;
        }
        this.lifeBonusScore = Math.max(0, remainingLives) * REMAINING_LIFE_BONUS;
        this.timeBonusScore = Math.max(0, remainingSeconds) * REMAINING_TIME_BONUS_PER_SECOND;
        this.winBonusApplied = true;
    }

    public synchronized int getTotalScore() {
        return enemyScore + lifeBonusScore + timeBonusScore;
    }

    public synchronized int getEnemyScore() {
        return enemyScore;
    }

    public synchronized int getLifeBonusScore() {
        return lifeBonusScore;
    }

    public synchronized int getTimeBonusScore() {
        return timeBonusScore;
    }

    public synchronized void reset() {
        this.enemyScore = 0;
        this.lifeBonusScore = 0;
        this.timeBonusScore = 0;
        this.winBonusApplied = false;
    }
}