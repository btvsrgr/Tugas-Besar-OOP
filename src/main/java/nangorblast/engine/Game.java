package nangorblast.engine;

import nangorblast.core.Position;
import nangorblast.entity.block.Block;
import nangorblast.entity.bomb.Bomb;
import nangorblast.entity.bomb.Explosion;
import nangorblast.entity.character.Enemy;
import nangorblast.entity.character.Player;
import nangorblast.entity.powerup.PowerUp;
import nangorblast.exception.InvalidMapException;
import nangorblast.map.GameMap;
import nangorblast.map.MapLoader;
import nangorblast.map.MapType;
import nangorblast.map.MapValidator;

// Pusat seluruh komponen permainan (F00 - Inisialisasi Permainan)
// scoreManager dan timer (F08/F09) menyusul setelah ScoreManager dan GameTimer tersedia
// start(), pause(), resume(), returnToMenu(), submitCommand(), processCommands(), handleExplosion(),
// checkGameOver(), beserta atribut commandQueue, loops, dan executor menyusul pada F09
public class Game {
    // Spesifikasi tidak menentukan nilainya, dalam satuan tile per detik
    public static final double PLAYER_BASE_SPEED = 4.0;

    private GameMap currentMap;
    private Player player;
    private final EntityManager<Enemy> enemies = new EntityManager<>();
    private final EntityManager<Bomb> bombs = new EntityManager<>();
    private final EntityManager<Explosion> explosions = new EntityManager<>();
    private final EntityManager<Block> blocks = new EntityManager<>();
    private final EntityManager<PowerUp> powerUps = new EntityManager<>();
    private GameState gameState = GameState.MENU;

    // Menyiapkan permainan dari awal (F00.2)
    // Jika map tidak valid, exception dilempar dan permainan tidak dimulai (F00.3.7)
    public void initialize(MapType type) throws InvalidMapException {
        MapLoader loader = new MapLoader();
        GameMap map = loader.load(type.getConfigPath(), type);

        enemies.clear();
        bombs.clear();
        explosions.clear();
        blocks.clear();
        powerUps.clear();
        loader.spawnEntities(map, this);
        new MapValidator().validate(map, blocks.getActive());

        currentMap = map;
        player = new Player(map.getPlayerSpawn(), PLAYER_BASE_SPEED);
        // Spawn Normal Enemy dan Boss menyusul setelah Enemy (F05) tersedia
        // Skor 0 dan timer 300 detik menyusul setelah ScoreManager dan GameTimer (F08/F09) tersedia
        gameState = GameState.PLAYING;
    }

    // Mengembalikan seluruh entitas, mekanisme map, skor, dan timer ke kondisi awal (F00.4)
    // dengan memuat ulang map yang sedang dimainkan
    public void restart() throws InvalidMapException {
        initialize(currentMap.getMapType());
    }

    // True jika tile dapat dilalui dan tidak ditempati block, bomb, atau enemy aktif
    // Player tidak dihitung agar dapat dipakai untuk pemasangan bomb dan respawn
    public boolean isTileFree(Position p) {
        return currentMap.isInsideBounds(p)
                && currentMap.getTile(p).isWalkable()
                && blocks.getAt(p).isEmpty()
                && bombs.getAt(p).isEmpty()
                && enemies.getAt(p).isEmpty();
    }

    public GameState getState() {
        return gameState;
    }

    public GameMap getCurrentMap() {
        return currentMap;
    }

    public Player getPlayer() {
        return player;
    }

    public EntityManager<Enemy> getEnemies() {
        return enemies;
    }

    public EntityManager<Bomb> getBombs() {
        return bombs;
    }

    public EntityManager<Explosion> getExplosions() {
        return explosions;
    }

    public EntityManager<Block> getBlocks() {
        return blocks;
    }

    public EntityManager<PowerUp> getPowerUps() {
        return powerUps;
    }
}
