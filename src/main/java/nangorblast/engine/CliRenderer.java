// Ditambah tampilan peringatan serangan Boss dengan simbol ! (F05.3.1 #4)
// HUD dan map dicetak sekaligus agar tampilan di jendela Lanterna tidak berkedip
package nangorblast.engine;

import nangorblast.core.Position;
import nangorblast.entity.block.Block;
import nangorblast.entity.bomb.Bomb;
import nangorblast.entity.bomb.Explosion;
import nangorblast.entity.character.BossEnemy;
import nangorblast.entity.character.Enemy;
import nangorblast.entity.character.Player;
import nangorblast.entity.powerup.PowerUp;
import nangorblast.map.GameMap;
import nangorblast.map.Tile;

/**
 * Implementasi CLI Renderer untuk menampilkan map 14x10 Green Garden, entitas, HUD, dan hasil akhir (F09.3 #5).
 */
public class CliRenderer implements Renderer {
    private final Screen screen;

    public CliRenderer() {
        this.screen = new Screen();
    }

    public CliRenderer(Screen screen) {
        this.screen = screen;
    }

    @Override
    public synchronized void render(Game game) {
        if (game == null || game.getCurrentMap() == null) {
            return;
        }
        screen.clear();

        char[][] frame = buildFrame(game);
        StringBuilder sb = new StringBuilder(drawHud(game));
        for (int y = 0; y < GameMap.HEIGHT; y++) {
            sb.append("  ");
            for (int x = 0; x < GameMap.WIDTH; x++) {
                sb.append(frame[y][x]).append(' ');
            }
            sb.append('\n');
        }
        sb.append("--------------------------------------------------------\n");
        sb.append(" [W/A/S/D] Move | [B] Bomb | [1/2/3/E] Type | [Q] Detonate | [P] Pause\n");
        screen.print(sb.toString());
    }

    private char[][] buildFrame(Game game) {
        GameMap map = game.getCurrentMap();
        char[][] frame = new char[GameMap.HEIGHT][GameMap.WIDTH];

        // Layer 0: Base Tile
        for (int y = 0; y < GameMap.HEIGHT; y++) {
            for (int x = 0; x < GameMap.WIDTH; x++) {
                Tile t = map.getTile(new Position(x, y));
                frame[y][x] = (t != null) ? t.getSymbol() : '.';
            }
        }

        // Peringatan serangan Boss (!), digambar sebelum block agar tidak menutupi tembok (F05.3.1 #4)
        for (Enemy enemy : game.getEnemies().getActive()) {
            if (enemy instanceof BossEnemy boss) {
                for (Position p : boss.getWarningTiles()) {
                    place(frame, p, '!');
                }
            }
        }

        // Layer 1: Active Blocks (#, D, R)
        for (Block block : game.getBlocks().getActive()) {
            place(frame, block.getPosition(), block.getSymbol());
        }

        // Layer 2: Active PowerUps (+, f, s, r, h)
        for (PowerUp powerUp : game.getPowerUps().getActive()) {
            place(frame, powerUp.getPosition(), powerUp.getSymbol());
        }

        // Layer 3: Active Bombs
        for (Bomb bomb : game.getBombs().getActive()) {
            place(frame, bomb.getPosition(), bomb.getSymbol());
        }

        // Layer 4: Active Enemies & Boss Draco
        for (Enemy enemy : game.getEnemies().getActive()) {
            char sym = (enemy instanceof BossEnemy) ? 'B' : enemy.getSymbol();
            place(frame, enemy.getPosition(), sym);
        }

        // Layer 5: Player
        Player player = game.getPlayer();
        if (player != null && player.isAlive()) {
            place(frame, player.getPosition(), player.getSymbol());
        }

        // Layer 6: Active Explosions (*)
        for (Explosion explosion : game.getExplosions().getActive()) {
            for (int y = 0; y < GameMap.HEIGHT; y++) {
                for (int x = 0; x < GameMap.WIDTH; x++) {
                    Position pos = new Position(x, y);
                    if (explosion.covers(pos)) {
                        frame[y][x] = explosion.getSymbol();
                    }
                }
            }
        }

        return frame;
    }

    private String drawHud(Game game) {
        int remaining = game.getTimer().getRemaining();
        String timeStr = String.format("%02d:%02d", Math.max(0, remaining) / 60, Math.max(0, remaining) % 60);
        Player player = game.getPlayer();

        StringBuilder hud = new StringBuilder();
        hud.append("========================================================\n");
        hud.append(String.format(" NANGOR BLAST | Map: %-16s | Time: %s\n",
                game.getCurrentMap().getType().getDisplayName(), timeStr));
        if (player != null) {
            hud.append(String.format(" Lives: %d | Score: %-6d | Bomb: %-7s (%d/%d) | Range: %d\n",
                    player.getLives(),
                    game.getScoreManager().getScore(),
                    player.getSelectedBombType(),
                    player.getActiveBombs(),
                    player.getBombCapacity(),
                    player.getBlastRange()));
        }
        hud.append("========================================================\n");
        return hud.toString();
    }

    @Override
    public synchronized void showMessage(String msg) {
        screen.println(msg);
    }

    @Override
    public synchronized void showFinalScore(int score, GameState s) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n=============================================\n");
        if (s == GameState.WIN) {
            sb.append("           SELAMAT! KAMU MENANG!             \n");
        } else {
            sb.append("               GAME OVER (LOSE)              \n");
        }
        sb.append("=============================================\n");
        sb.append(String.format("  SKOR AKHIR : %d\n", score));
        sb.append("=============================================\n");
        screen.print(sb.toString());
    }

    private void place(char[][] frame, Position pos, char symbol) {
        if (pos != null
                && pos.getY() >= 0 && pos.getY() < GameMap.HEIGHT
                && pos.getX() >= 0 && pos.getX() < GameMap.WIDTH) {
            frame[pos.getY()][pos.getX()] = symbol;
        }
    }
}