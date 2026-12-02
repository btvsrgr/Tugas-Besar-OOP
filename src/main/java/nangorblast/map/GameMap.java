package nangorblast.map;

import nangorblast.core.Position;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Merepresentasikan arena permainan berbentuk grid 14x10 tile untuk Green Garden (F07.1).
 */
public class GameMap {
    public static final int WIDTH = 14;
    public static final int HEIGHT = 10;

    private final MapType type;
    private final Tile[][] tiles;
    private Position playerSpawn;
    private final List<Position> enemySpawns;
    private Position bossSpawn;
    private Position exitPosition;
    private final List<EnvironmentMechanic> mechanics;

    public GameMap() {
        this(MapType.GREEN_GARDEN);
    }

    public GameMap(MapType type) {
        this.type = type;
        this.tiles = new Tile[HEIGHT][WIDTH];
        this.enemySpawns = new ArrayList<>();
        this.mechanics = new ArrayList<>();

        // Inisialisasi default seluruh grid sebagai FloorTile
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                tiles[y][x] = new FloorTile(new Position(x, y));
            }
        }
        this.mechanics.add(new GreenGardenMechanic(this));
    }

    public Tile getTile(Position p) {
        return isInBounds(p) ? tiles[p.getY()][p.getX()] : null;
    }

    public void setTile(Position p, Tile t) {
        if (isInBounds(p) && t != null) {
            tiles[p.getY()][p.getX()] = t;
        }
    }

    public boolean isInBounds(Position p) {
        return p != null
                && p.getX() >= 0 && p.getX() < WIDTH
                && p.getY() >= 0 && p.getY() < HEIGHT;
    }

    public boolean isWalkable(Position p) {
        if (!isInBounds(p)) {
            return false;
        }
        Tile t = getTile(p);
        return t != null && t.isWalkable();
    }

    /**
     * Method berbasis Generics untuk mengambil seluruh tile dengan subclass spesifik.
     */
    public <T extends Tile> List<T> getTilesOfType(Class<T> c) {
        List<T> result = new ArrayList<>();
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                if (c.isInstance(tiles[y][x])) {
                    result.add(c.cast(tiles[y][x]));
                }
            }
        }
        return result;
    }

    public List<EnvironmentMechanic> getMechanics() {
        return mechanics;
    }

    public void reset() {
        for (EnvironmentMechanic mechanic : mechanics) {
            mechanic.reset();
        }
    }

    // --- Getter & Setter Metadata Map ---

    public MapType getType() {
        return type;
    }

    public Position getPlayerSpawn() {
        return playerSpawn;
    }

    public void setPlayerSpawn(Position playerSpawn) {
        this.playerSpawn = playerSpawn;
    }

    public List<Position> getEnemySpawns() {
        return Collections.unmodifiableList(enemySpawns);
    }

    public void addEnemySpawn(Position pos) {
        this.enemySpawns.add(pos);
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