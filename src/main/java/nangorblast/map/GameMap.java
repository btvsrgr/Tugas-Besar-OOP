// WalkableTile, EnvironmentMechanism, dan kelas mekanisme per map diganti namanya sesuai class diagram
package nangorblast.map;

import nangorblast.core.Position;
import nangorblast.engine.EntityManager;
import nangorblast.entity.block.Block;
import nangorblast.entity.bomb.Bomb;
import nangorblast.entity.character.Enemy;
import nangorblast.entity.character.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Merepresentasikan arena permainan berbentuk grid 14x10 tile.
 * Menggunakan Generics pada getTilesOfType(Class<T>) dan Strategy Pattern via EnvironmentMechanic.
 */
public class GameMap {
    public static final int WIDTH = 14;
    public static final int HEIGHT = 10;

    private final MapType mapType;
    private final Tile[][] grid; // grid[y][x]
    private final EnvironmentMechanic mechanism;

    private Position playerSpawn;
    private final List<Position> normalEnemySpawns;
    private Position bossSpawn;
    private Position exitPosition;

    public GameMap(MapType mapType) {
        this.mapType = mapType;
        this.grid = new Tile[HEIGHT][WIDTH];
        this.mechanism = createMechanism(mapType);
        this.normalEnemySpawns = new ArrayList<>();

        // Inisialisasi default semua tile sebagai FloorTile
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                grid[y][x] = new FloorTile(new Position(x, y));
            }
        }
    }

    /** Factory helper untuk memilih mekanisme lingkungan sesuai MapType. */
    private EnvironmentMechanic createMechanism(MapType type) {
        return switch (type) {
            case GREEN_GARDEN -> new GreenGardenMechanism();
            case BLUE_RESORT -> new GateToggleMechanic();
            case RED_MOUNTAIN -> new LavaCycleMechanic();
            case WHITE_GLACIER -> new IceSlideMechanic();
            case BLACK_FORTRESS -> new SecurityMechanic();
        };
    }

    public boolean isInsideBounds(Position pos) {
        return pos != null
                && pos.getX() >= 0 && pos.getX() < WIDTH
                && pos.getY() >= 0 && pos.getY() < HEIGHT;
    }

    public Tile getTile(int x, int y) {
        if (x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT) {
            return null;
        }
        return grid[y][x];
    }

    public Tile getTile(Position pos) {
        return isInsideBounds(pos) ? grid[pos.getY()][pos.getX()] : null;
    }

    public void setTile(Position pos, Tile tile) {
        if (isInsideBounds(pos)) {
            grid[pos.getY()][pos.getX()] = tile;
        }
    }

    /**
     * Method berbasis Generics untuk mengambil semua tile dengan tipe spesifik
     * (contoh: GateTile.class, LavaTile.class, LaserTrapTile.class).
     */
    public <T extends Tile> List<T> getTilesOfType(Class<T> tileClass) {
        List<T> result = new ArrayList<>();
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                if (tileClass.isInstance(grid[y][x])) {
                    result.add(tileClass.cast(grid[y][x]));
                }
            }
        }
        return result;
    }

    /**
     * Mengecek apakah tile sedang ditempati oleh Player, Enemy aktif, atau Bomb aktif.
     * Digunakan oleh GateTile untuk menunda penutupan.
     */
    public boolean isTileOccupiedByDynamicEntity(Position pos, EntityManager entityManager) {
        if (entityManager == null) {
            return false;
        }
        Player player = entityManager.getPlayer();
        if (player != null && player.isAlive() && pos.equals(player.getPosition())) {
            return true;
        }
        for (Enemy enemy : entityManager.getEnemies()) {
            if (enemy.isActive() && pos.equals(enemy.getPosition())) {
                return true;
            }
        }
        for (Bomb bomb : entityManager.getBombs()) {
            if (bomb.isActive() && pos.equals(bomb.getPosition())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Mengecek apakah Player dapat melangkah ke posisi target.
     * Tidak bisa menembus batas map, Gate tertutup, Block aktif, Bomb aktif, atau Enemy aktif.
     */
    public boolean canPlayerMoveTo(Position target, EntityManager entityManager) {
        if (!isInsideBounds(target)) {
            return false;
        }
        Tile tile = getTile(target);
        if (tile == null || !tile.isWalkable()) {
            return false;
        }
        if (entityManager != null) {
            for (Block block : entityManager.getBlocks()) {
                if (block.isActive() && target.equals(block.getPosition())) {
                    return false;
                }
            }
            for (Bomb bomb : entityManager.getBombs()) {
                if (bomb.isActive() && target.equals(bomb.getPosition())) {
                    return false;
                }
            }
            for (Enemy enemy : entityManager.getEnemies()) {
                if (enemy.isActive() && target.equals(enemy.getPosition())) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean isExplosionBlockedByTile(Position pos) {
        if (!isInsideBounds(pos)) {
            return true;
        }
        Tile tile = getTile(pos);
        return tile == null || tile.blocksExplosion();
    }

    public void update(double deltaTime, EntityManager entityManager) {
        mechanism.update(deltaTime, this, entityManager);
    }

    public void reset() {
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                grid[y][x].reset();
            }
        }
        mechanism.reset(this);
    }

    // --- Getter & Setter Metadata Map ---

    public MapType getMapType() {
        return mapType;
    }

    public EnvironmentMechanic getMechanism() {
        return mechanism;
    }

    public Position getPlayerSpawn() {
        return playerSpawn;
    }

    public void setPlayerSpawn(Position playerSpawn) {
        this.playerSpawn = playerSpawn;
    }

    public List<Position> getNormalEnemySpawns() {
        return Collections.unmodifiableList(normalEnemySpawns);
    }

    public void addNormalEnemySpawn(Position pos) {
        this.normalEnemySpawns.add(pos);
    }

    public Position getBossSpawn() {
        return bossSpawn;
    }

    public void setBossSpawn(Position bossSpawn) {
        this.bossSpawn = bossSpawn;
    }

    public Position getExitPosition() {
        return exitPosition;
    }

    public void setExitPosition(Position exitPosition) {
        this.exitPosition = exitPosition;
    }
}