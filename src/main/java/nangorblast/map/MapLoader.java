package nangorblast.map;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.entity.block.DestructibleBlock;
import nangorblast.entity.block.IndestructibleBlock;
import nangorblast.entity.block.ReinforcedBlock;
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

    // Membuat block sesuai layout hasil load() terakhir
    // Normal Enemy dan Boss menyusul setelah Enemy (F05) tersedia
    public void spawnEntities(GameMap map, Game game) {
        for (int y = 0; y < GameMap.HEIGHT; y++) {
            for (int x = 0; x < GameMap.WIDTH; x++) {
                Position p = new Position(x, y);
                switch (layout.get(y).charAt(x)) {
                    case '#' -> game.getBlocks().add(new IndestructibleBlock(p));
                    case 'D' -> game.getBlocks().add(new DestructibleBlock(p));
                    case 'R' -> game.getBlocks().add(new ReinforcedBlock(p));
                    default -> { }
                }
            }
        }
    }

    // Block dan titik spawn berdiri di atas lantai biasa
    private Tile createTile(char symbol, Position p) throws InvalidMapException {
        return switch (symbol) {
            case '.', '#', 'D', 'R', 'P', 'E', 'B' -> new FloorTile(p);
            case 'X' -> new ExitTile(p);
            case 'W' -> new WaterTile(p);
            case 'S' -> new SwitchTile(p);
            case 'G' -> new GateTile(p);
            case 'H' -> new LavaTile(p);
            case 'I' -> new IceTile(p);
            case 'L' -> new LaserTrapTile(p);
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
            case 'E' -> map.addNormalEnemySpawn(p);
            default -> { }
        }
    }
}
