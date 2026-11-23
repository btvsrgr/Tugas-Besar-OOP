package nangorblast.entity.character;

import nangorblast.core.Damageable;
import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.core.Updatable;

// Entitas yang dikendalikan pemain (Deeper)
// Seluruh perubahan status di-synchronized karena Player diakses beberapa thread game loop
// move(), placeBomb(), selectBombType(), detonateRemoteBombs(), respawn(), dan onBombExploded()
// beserta atribut activeBombs dan selectedBombType menyusul setelah Game (F00/F09), Bomb (F02),
// dan GameMap (F07) tersedia
public class Player extends Character implements Damageable, Updatable {
    public static final int MAX_LIVES = 5;
    public static final int MAX_BOMBS = 3;
    public static final int MAX_RANGE = 5;

    private static final int INITIAL_LIVES = 3;
    private static final int INITIAL_BOMBS = 1;
    private static final int INITIAL_RANGE = 1;
    private static final double INVULNERABLE_DURATION = 1.5;

    private int lives;
    private int bombCapacity;
    private int blastRange;
    private final double baseSpeed;
    private boolean invulnerable;
    private double invulnerableTimer;
    private boolean remoteUnlocked;
    private final Position spawnPoint;

    public Player(Position spawnPoint, double baseSpeed) {
        super(spawnPoint, baseSpeed);
        this.spawnPoint = spawnPoint;
        this.baseSpeed = baseSpeed;
        reset();
    }

    // Selalu mengurangi tepat satu nyawa, berapa pun amount-nya (F01.2.2)
    // Kebal 1,5 detik langsung dimulai agar serangan lain di saat bersamaan tidak ikut mengurangi nyawa
    @Override
    public synchronized void takeDamage(int amount, Object source) {
        if (invulnerable || !isAlive()) {
            return;
        }
        lives--;
        if (isAlive()) {
            invulnerable = true;
            invulnerableTimer = INVULNERABLE_DURATION;
        }
    }

    @Override
    public synchronized boolean isAlive() {
        return lives > 0;
    }

    @Override
    public synchronized void update(double deltaTime) {
        if (invulnerable) {
            invulnerableTimer -= deltaTime;
            if (invulnerableTimer <= 0) {
                invulnerable = false;
                invulnerableTimer = 0;
            }
        }
    }

    // Efek Power-Up (F06), masing-masing dibatasi nilai maksimum
    public synchronized void increaseBombCapacity() {
        bombCapacity = Math.min(bombCapacity + 1, MAX_BOMBS);
    }

    public synchronized void increaseBlastRange() {
        blastRange = Math.min(blastRange + 1, MAX_RANGE);
    }

    // Naik 50% dari kecepatan awal, maksimum 100% di atas kecepatan awal
    public synchronized void increaseSpeed() {
        speed = Math.min(speed + baseSpeed * 0.5, baseSpeed * 2);
    }

    public synchronized void addLife() {
        lives = Math.min(lives + 1, MAX_LIVES);
    }

    public synchronized void unlockRemote() {
        remoteUnlocked = true;
    }

    // Mengembalikan seluruh status ke kondisi awal permainan (F00.4)
    public synchronized void reset() {
        lives = INITIAL_LIVES;
        bombCapacity = INITIAL_BOMBS;
        blastRange = INITIAL_RANGE;
        speed = baseSpeed;
        invulnerable = false;
        invulnerableTimer = 0;
        remoteUnlocked = false;
        position = spawnPoint;
        direction = Direction.DOWN;
        moveCooldown = 0;
        active = true;
    }

    public synchronized int getLives() {
        return lives;
    }

    public synchronized int getBombCapacity() {
        return bombCapacity;
    }

    public synchronized int getBlastRange() {
        return blastRange;
    }

    public synchronized boolean isInvulnerable() {
        return invulnerable;
    }

    public synchronized boolean isRemoteUnlocked() {
        return remoteUnlocked;
    }

    // Di-override hanya agar pembacaan speed ikut synchronized
    @Override
    public synchronized double getSpeed() {
        return speed;
    }

    @Override
    public char getSymbol() {
        return 'P';
    }
}
