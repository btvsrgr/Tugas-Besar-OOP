// Dikembalikan setelah terhapus, disesuaikan dengan nama baru di GameMap (getEnemySpawns, isInBounds)
package nangorblast.map;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.entity.block.Block;
import nangorblast.entity.block.IndestructibleBlock;
import nangorblast.exception.InvalidMapException;

// Memeriksa aturan validasi map (F00.3)
// Menerima daftar block karena posisi block tidak tersimpan di GameMap
// Ukuran map sudah diperiksa MapLoader saat membaca file
public class MapValidator {
    public static final int NORMAL_ENEMY_COUNT = 5;

    public void validate(GameMap map, List<Block> blocks) throws InvalidMapException {
        checkSpawnCounts(map);
        checkSpawnTiles(map, blocks);
        checkReachability(map, blocks);
    }

    // Tepat satu spawn Player, lima spawn Normal Enemy, satu spawn Boss, dan satu pintu keluar
    private void checkSpawnCounts(GameMap map) throws InvalidMapException {
        if (map.getPlayerSpawn() == null) {
            throw new InvalidMapException("Map tidak memiliki titik spawn Player");
        }
        if (map.getEnemySpawns().size() != NORMAL_ENEMY_COUNT) {
            throw new InvalidMapException("Map harus memiliki " + NORMAL_ENEMY_COUNT
                    + " titik spawn Normal Enemy, ditemukan " + map.getEnemySpawns().size());
        }
        if (map.getBossSpawn() == null) {
            throw new InvalidMapException("Map tidak memiliki titik spawn Boss");
        }
        if (map.getExitPosition() == null) {
            throw new InvalidMapException("Map tidak memiliki pintu keluar");
        }
    }

    // Seluruh titik spawn berada pada tile yang dapat dilalui, tidak tertimpa block, dan tidak saling menempati
    private void checkSpawnTiles(GameMap map, List<Block> blocks) throws InvalidMapException {
        Set<Position> blockPositions = new HashSet<>();
        for (Block block : blocks) {
            blockPositions.add(block.getPosition());
        }
        Set<Position> used = new HashSet<>();
        for (Position spawn : allSpawns(map)) {
            if (!map.getTile(spawn).isWalkable() || blockPositions.contains(spawn)) {
                throw new InvalidMapException("Titik spawn pada " + describe(spawn) + " tidak dapat dilalui");
            }
            if (!used.add(spawn)) {
                throw new InvalidMapException("Titik spawn pada " + describe(spawn) + " ditempati lebih dari satu spawn");
            }
        }
    }

    // Pencarian BFS dari spawn Player ke spawn Boss dan pintu keluar
    // Hanya Indestructible Block dan batas map yang dianggap penghalang permanen,
    // block lain dapat dihancurkan
    private void checkReachability(GameMap map, List<Block> blocks) throws InvalidMapException {
        Set<Position> walls = new HashSet<>();
        for (Block block : blocks) {
            if (block instanceof IndestructibleBlock) {
                walls.add(block.getPosition());
            }
        }
        Set<Position> visited = new HashSet<>();
        Queue<Position> queue = new ArrayDeque<>();
        queue.add(map.getPlayerSpawn());
        visited.add(map.getPlayerSpawn());
        while (!queue.isEmpty()) {
            Position current = queue.poll();
            for (Direction d : Direction.values()) {
                Position next = current.translate(d);
                if (map.isInBounds(next) && !walls.contains(next) && visited.add(next)) {
                    queue.add(next);
                }
            }
        }
        if (!visited.contains(map.getBossSpawn())) {
            throw new InvalidMapException("Player tidak memiliki jalur menuju area Boss");
        }
        if (!visited.contains(map.getExitPosition())) {
            throw new InvalidMapException("Player tidak memiliki jalur menuju pintu keluar");
        }
    }

    private List<Position> allSpawns(GameMap map) {
        List<Position> spawns = new ArrayList<>(map.getEnemySpawns());
        spawns.add(map.getPlayerSpawn());
        spawns.add(map.getBossSpawn());
        return spawns;
    }

    private String describe(Position p) {
        return "kolom " + (p.getX() + 1) + " baris " + (p.getY() + 1);
    }
}
