// Menu pause dipindah ke jendela GUI, InputLoop hanya membaca tombol permainan
// Tombol pasang bomb dipindah dari B ke E (spesifikasi hanya memberi contoh tombol); Pumped Bomb dipilih dengan 2
package nangorblast.engine;

import nangorblast.core.Direction;
import nangorblast.entity.bomb.BombType;
import nangorblast.exception.InvalidInputException;

/**
 * Loop pembacaan input keyboard pemain dan konversi menjadi Command (F09.3 #1).
 */
public class InputLoop extends GameLoopTask {
    private final KeyReader keyReader;

    public InputLoop(Game game, KeyReader keyReader) {
        super(game, 10);
        this.keyReader = keyReader;
    }

    @Override
    protected void tick(double dt) {
        // Saat PAUSED, pilihan menu pause dibaca jendela GUI (F09.5)
        if (game.getState() == GameState.PAUSED) {
            return;
        }

        if (game.getState() != GameState.PLAYING) {
            stop();
            return;
        }

        char key = keyReader.readKey();
        if (key == '\0') {
            return;
        }

        try {
            Command command = toCommand(key);
            if (command instanceof PauseCommand) {
                command.execute(game);
            } else {
                game.submitCommand(command);
            }
        } catch (InvalidInputException e) {
            // Abaikan input yang tidak dikenali saat bermain
        }
    }

    private Command toCommand(char key) throws InvalidInputException {
        return switch (key) {
            case 'w' -> new MoveCommand(Direction.UP);
            case 'a' -> new MoveCommand(Direction.LEFT);
            case 's' -> new MoveCommand(Direction.DOWN);
            case 'd' -> new MoveCommand(Direction.RIGHT);
            case 'e' -> new PlaceBombCommand();
            case '1' -> new SelectBombCommand(BombType.NORMAL);
            case '2' -> new SelectBombCommand(BombType.PUMPED);
            case '3' -> new SelectBombCommand(BombType.REMOTE);
            case 'q' -> new DetonateCommand();
            case 'r' -> new KickCommand();
            case 'p' -> new PauseCommand();
            default -> throw new InvalidInputException("Input tidak dikenali: " + key);
        };
    }
}