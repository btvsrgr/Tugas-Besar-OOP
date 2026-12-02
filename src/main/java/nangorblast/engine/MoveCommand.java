package nangorblast.engine;

import nangorblast.core.Direction;

/**
 * Command untuk menggerakkan Player satu tile ke arah tertentu (F01.2.1).
 */
public class MoveCommand implements Command {
    private final Direction direction;

    public MoveCommand(Direction direction) {
        this.direction = direction;
    }

    @Override
    public void execute(Game game) {
        game.getPlayer().move(direction, game);
    }
}
