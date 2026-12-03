package nangorblast.entity.character;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

import nangorblast.core.Damageable;
import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.core.Updatable;
import nangorblast.engine.Game;
import nangorblast.entity.bomb.Bomb;
import nangorblast.entity.bomb.BombFactory;
import nangorblast.entity.bomb.BombType;
import nangorblast.entity.bomb.RemoteBomb;
import nangorblast.exception.BombPlacementException;
import nangorblast.map.GameMap;
import nangorblast.map.Tile;

// Entitas yang dikendalikan pemain (Deeper)
// Seluruh perubahan status di-synchronized karena Player diakses beberapa thread game loop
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
    private int activeBombs;
    private int blastRange;
    private final double baseSpeed;
    private boolean invulnerable;
    private double invulnerableTimer;
    private boolean remoteUnlocked;
    private BombType selectedBombType;
    private final Position spawnPoint;
    // Ditandai saat kehilangan nyawa, lalu dipindahkan ke titik spawn oleh respawn()
    private boolean respawnPending;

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
            respawnPending = true;
        }
    }

    // Masuk ke tile Power-Up mengambilnya (F06.3), masuk ke tile enemy menerima damage
    // Jeda langkah berikutnya disesuaikan dengan pengali kecepatan tile tujuan
    @Override
    public synchronized boolean move(Direction d, Game game) {
        if (!isAlive()) {
            return false;
        }
        if (!super.move(d, game)) {
            // Tetap menoleh ketika terhalang agar dapat menghadap bomb yang akan ditendang (B02)
            if (moveCooldown == 0) {
                direction = d;
            }
            return false;
        }
        Tile to = game.getCurrentMap().getTile(position);
        moveCooldown /= to.getSpeedModifier();
        to.onEnter(this, game);
        game.getPowerUps().getAt(position).ifPresent(powerUp -> {
            powerUp.collect(this);
            game.getPowerUps().remove(powerUp);
        });
        game.getEnemies().getAt(position).ifPresent(enemy -> takeDamage(1, enemy));
        return true;
    }

    // Memasang bomb jenis terpilih pada tile tempat player berdiri (F01.2.5, F02.3)
    public synchronized Bomb placeBomb(Game game) throws BombPlacementException {
        if (activeBombs >= bombCapacity) {
            throw new BombPlacementException("Kapasitas bomb penuh");
        }
        if (game.getBombs().getAt(position).isPresent()) {
            throw new BombPlacementException("Tile sudah ditempati bomb aktif");
        }
        Bomb bomb = BombFactory.create(selectedBombType, this, position);
        game.getBombs().add(bomb);
        activeBombs++;
        return bomb;
    }

    // Menendang bomb di petak depan ke arah hadap player (B02)
    // Bomb di bawah kaki tidak ikut tertendang karena yang diperiksa hanya petak depan
    public synchronized void kickBomb(Game game) {
        Direction d = direction;
        game.getBombs().getAt(position.translate(d)).ifPresent(bomb -> bomb.kick(d));
    }

    // Remote Bomb hanya dapat dipilih setelah Remote Detonator diperoleh, selain itu pilihan diabaikan
    public synchronized void selectBombType(BombType t) {
        if (t == BombType.REMOTE && !remoteUnlocked) {
            return;
        }
        selectedBombType = t;
    }

    // Memicu seluruh Remote Bomb aktif milik player (F02.3.3)
    public synchronized void detonateRemoteBombs(Game game) {
        for (Bomb bomb : game.getBombs().getActive()) {
            if (bomb instanceof RemoteBomb remote && bomb.getOwner() == this) {
                remote.detonate();
            }
        }
    }

    // Dipanggil ketika bomb milik player selesai meledak, kapasitas dikembalikan (F01.2.5)
    public synchronized void onBombExploded() {
        activeBombs = Math.max(activeBombs - 1, 0);
    }

    // Memindahkan player ke titik spawn setelah kehilangan nyawa (F01.2.4)
    // Dipanggil game loop setiap tick, tidak melakukan apa pun jika player tidak sedang menunggu respawn
    public synchronized void respawn(Game game) {
        if (!respawnPending || !isAlive()) {
            return;
        }
        respawnPending = false;
        position = findRespawnPosition(game);
        moveCooldown = 0;
    }

    // Pencarian BFS dari titik spawn ke tile kosong terdekat yang dapat dilalui
    private Position findRespawnPosition(Game game) {
        GameMap map = game.getCurrentMap();
        Set<Position> visited = new HashSet<>();
        Queue<Position> queue = new ArrayDeque<>();
        visited.add(spawnPoint);
        queue.add(spawnPoint);
        while (!queue.isEmpty()) {
            Position p = queue.poll();
            if (game.isTileFree(p)) {
                return p;
            }
            for (Direction d : Direction.values()) {
                Position next = p.translate(d);
                if (map.isInBounds(next) && map.getTile(next).isWalkable()
                        && game.getBlocks().getAt(next).isEmpty() && visited.add(next)) {
                    queue.add(next);
                }
            }
        }
        return spawnPoint;
    }

    @Override
    public synchronized boolean isAlive() {
        return lives > 0;
    }

    @Override
    public synchronized void update(double deltaTime) {
        moveCooldown = Math.max(moveCooldown - deltaTime, 0);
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
        activeBombs = 0;
        blastRange = INITIAL_RANGE;
        speed = baseSpeed;
        invulnerable = false;
        invulnerableTimer = 0;
        remoteUnlocked = false;
        selectedBombType = BombType.NORMAL;
        respawnPending = false;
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

    public synchronized int getActiveBombs() {
        return activeBombs;
    }

    public synchronized BombType getSelectedBombType() {
        return selectedBombType;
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
