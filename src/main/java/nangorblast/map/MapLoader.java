// Dikembalikan setelah terhapus, disederhanakan untuk Green Garden (simbol . # D R P E B X)
package nangorblast.map;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.entity.block.DestructibleBlock;
import nangorblast.entity.block.IndestructibleBlock;
import nangorblast.entity.block.ReinforcedBlock;
import nangorblast.entity.character.ChaseBehavior;
import nangorblast.entity.character.Draco;
import nangorblast.entity.character.MovementBehavior;
import nangorblast.entity.character.NormalEnemy;
import nangorblast.entity.character.PatrolBehavior;
import nangorblast.entity.powerup.PowerUpFactory;
import nangorblast.entity.powerup.PowerUpType;
import nangorblast.exception.InvalidMapException;

// Membaca file layout map (folder config/) menjadi GameMap sesuai legenda F07.2
// Susunan simbol dari load() terakhir disimpan karena posisi block tidak tersimpan di GameMap,
// sehingga spawnEntities() harus dipanggil setelah load()
public class MapLoader {
    private List<String> layout;

    // Ukuran map divalidasi di sini (F00.3.1) karena GameMap selalu berukuran tetap 14x10
    public GameMap load(String path, MapType type) throws InvalidMapException {
        List<String> lines;
        try {
            lines = Files.readAllLines(Path.of(path));
        } catch (IOException e) {
            throw new InvalidMapException("File map tidak dapat dibaca: " + path);
        }
        if (lines.size() != GameMap.HEIGHT) {
            throw new InvalidMapException("Map harus memiliki " + GameMap.HEIGHT + " baris, ditemukan " + lines.size());
        }
        for (int y = 0; y < lines.size(); y++) {
            if (lines.get(y).length() != GameMap.WIDTH) {
                throw new InvalidMapException("Baris " + (y + 1) + " harus memiliki " + GameMap.WIDTH + " kolom");
            }
        }

        GameMap map = new GameMap(type);
        for (int y = 0; y < GameMap.HEIGHT; y++) {
            for (int x = 0; x < GameMap.WIDTH; x++) {
                char symbol = lines.get(y).charAt(x);
                Position p = new Position(x, y);
                map.setTile(p, createTile(symbol, p));
                recordSpawn(map, symbol, p);
            }
        }
        layout = lines;
        return map;
    }

    // Membuat block, Normal Enemy, dan Boss sesuai layout hasil load() terakhir
    public void spawnEntities(GameMap map, Game game) {
        List<DestructibleBlock> destructibles = new ArrayList<>();
        for (int y = 0; y < GameMap.HEIGHT; y++) {
            for (int x = 0; x < GameMap.WIDTH; x++) {
                Position p = new Position(x, y);
                switch (layout.get(y).charAt(x)) {
                    case '#' -> game.getBlocks().add(new IndestructibleBlock(p));
                    case 'D' -> {
                        DestructibleBlock block = new DestructibleBlock(p);
                        destructibles.add(block);
                        game.getBlocks().add(block);
                    }
                    case 'R' -> game.getBlocks().add(new ReinforcedBlock(p));
                    default -> { }
                }
            }
        }
        // Satu Destructible Block acak menyimpan Remote Detonator agar dijamin dapat diperoleh (F06.3 #9)
        if (!destructibles.isEmpty()) {
            DestructibleBlock chosen = destructibles.get(ThreadLocalRandom.current().nextInt(destructibles.size()));
            chosen.setHiddenPowerUp(PowerUpFactory.create(PowerUpType.REMOTE_DETONATOR, chosen.getPosition()));
        }
        // Tepat satu Normal Enemy per titik spawn (F00.3 #3), spawn ke-2 dan ke-4 menjadi Chase Enemy
        // sehingga terdapat 3 Patrol Enemy dan 2 Chase Enemy (F05.2)
        // Dibuat setelah seluruh block agar jalur patrol tidak menembus block
        List<Position> spawns = map.getEnemySpawns();
        for (int i = 0; i < spawns.size(); i++) {
            PatrolBehavior patrol = new PatrolBehavior(patrolPath(spawns.get(i), map, game));
            MovementBehavior behavior = (i % 2 == 1) ? new ChaseBehavior(patrol) : patrol;
            game.getEnemies().add(new NormalEnemy(spawns.get(i), behavior, game));
        }
        // Boss Green Garden (F05.3.2)
        game.getEnemies().add(new Draco(map.getBossSpawn(), game));
    }

    // Jalur patrol adalah lorong lurus terpanjang (mendatar atau tegak) yang melewati titik spawn
    private List<Position> patrolPath(Position spawn, GameMap map, Game game) {
        List<Position> horizontal = corridor(spawn, Direction.LEFT, Direction.RIGHT, map, game);
        List<Position> vertical = corridor(spawn, Direction.UP, Direction.DOWN, map, game);
        return vertical.size() > horizontal.size() ? vertical : horizontal;
    }

    // Tile berurutan dari ujung arah back ke ujung arah forth yang dapat dilalui dan tidak ditempati block
    private List<Position> corridor(Position spawn, Direction back, Direction forth, GameMap map, Game game) {
        Position start = spawn;
        while (isOpen(start.translate(back), map, game)) {
            start = start.translate(back);
        }
        List<Position> path = new ArrayList<>();
        for (Position p = start; isOpen(p, map, game); p = p.translate(forth)) {
            path.add(p);
        }
        return path;
    }

    private boolean isOpen(Position p, GameMap map, Game game) {
        return map.isInBounds(p) && map.getTile(p).isWalkable() && game.getBlocks().getAt(p).isEmpty();
    }

    // Block dan titik spawn berdiri di atas lantai biasa
    private Tile createTile(char symbol, Position p) throws InvalidMapException {
        return switch (symbol) {
            case '.', '#', 'D', 'R', 'P', 'E', 'B' -> new FloorTile(p);
            case 'X' -> new ExitTile(p);
            default -> throw new InvalidMapException("Simbol tidak dikenal '" + symbol + "' pada kolom "
                    + (p.getX() + 1) + " baris " + (p.getY() + 1));
        };
    }

    // Simbol P, B, dan X hanya boleh muncul sekali (F00.3.2)
    private void recordSpawn(GameMap map, char symbol, Position p) throws InvalidMapException {
        switch (symbol) {
            case 'P' -> {
                if (map.getPlayerSpawn() != null) {
                    throw new InvalidMapException("Titik spawn Player lebih dari satu");
                }
                map.setPlayerSpawn(p);
            }
            case 'B' -> {
                if (map.getBossSpawn() != null) {
                    throw new InvalidMapException("Titik spawn Boss lebih dari satu");
                }
                map.setBossSpawn(p);
            }
            case 'X' -> {
                if (map.getExitPosition() != null) {
                    throw new InvalidMapException("Pintu keluar lebih dari satu");
                }
                map.setExitPosition(p);
            }
            case 'E' -> map.addEnemySpawn(p);
            default -> { }
        }
    }
}
