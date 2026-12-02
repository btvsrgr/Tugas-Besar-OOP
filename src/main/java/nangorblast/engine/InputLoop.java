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
        System.out.println("\n================ GAME PAUSED ================");
        System.out.println("  1. Resume Game");
        System.out.println("  2. Restart Game");
        System.out.println("  3. Return to Main Menu");
        System.out.println("=============================================");
        System.out.print("Pilih opsi (1-3): ");

        String choice = keyReader.readLine();
        switch (choice) {
            case "1" -> game.resume();
            case "2" -> game.restart();
            case "3" -> game.returnToMenu();
            default -> System.out.println("[ERROR] Pilihan tidak valid. Masukkan 1, 2, atau 3.");
        }
    }
}