package nangorblast.engine;

/**
 * Command untuk memicu seluruh Remote Bomb aktif milik Player (F02.3.3).
 */
public class DetonateCommand implements Command {

    @Override
    public void execute(Game game) {
        game.getPlayer().detonateRemoteBombs(game);
    }
}
