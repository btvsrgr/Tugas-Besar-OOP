// Menu pause ditampilkan lewat Renderer karena tampilan kini memakai jendela Lanterna
// renderer tidak ada di class diagram
package nangorblast.engine;

import nangorblast.core.Direction;
import nangorblast.entity.bomb.BombType;
import nangorblast.exception.InvalidInputException;

/**
 * Loop pembacaan input keyboard pemain dan konversi menjadi Command (F09.3 #1).
 */
public class InputLoop extends GameLoopTask {
    private final KeyReader keyReader;
    private final Renderer renderer;

    public InputLoop(Game game, KeyReader keyReader, Renderer renderer) {
        super(game, 10);
        this.keyReader = keyReader;
        this.renderer = renderer;
    }

    @Override
    protected void tick(double dt) {
        if (game.getState() == GameState.PAUSED) {
            handlePauseMenu();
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
            case 'b' -> new PlaceBombCommand();
            case '1' -> new SelectBombCommand(BombType.NORMAL);
            case '2', 'e' -> new SelectBombCommand(BombType.PUMPED);
            case '3' -> new SelectBombCommand(BombType.REMOTE);
            case 'q' -> new DetonateCommand();
            case 'p' -> new PauseCommand();
            default -> throw new InvalidInputException("Input tidak dikenali: " + key);
        };
    }

    private void handlePauseMenu() {
        renderer.showMessage("\n================ GAME PAUSED ================");
        renderer.showMessage("  1. Resume Game");
        renderer.showMessage("  2. Restart Game");
        renderer.showMessage("  3. Return to Main Menu");
        renderer.showMessage("=============================================");
        renderer.showMessage("Pilih opsi (1-3): ");

        String choice = keyReader.readLine();
        switch (choice) {
            case "1" -> game.resume();
            case "2" -> game.restart();
            case "3" -> game.returnToMenu();
            default -> renderer.showMessage("[ERROR] Pilihan tidak valid. Masukkan 1, 2, atau 3.");
        }
    }
}