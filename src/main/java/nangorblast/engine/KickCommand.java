package nangorblast.engine;

/**
 * Command untuk menendang bomb di petak depan Player ke arah hadapnya (B02 - Bomb Kick).
 */
public class KickCommand implements Command {

    @Override
    public void execute(Game game) {
        game.getPlayer().kickBomb(game);
    }
}
