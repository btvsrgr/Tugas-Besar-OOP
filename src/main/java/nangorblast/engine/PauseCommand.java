package nangorblast.engine;

/**
 * Command untuk menjeda permainan dari state PLAYING ke PAUSED (F09.5).
 */
public class PauseCommand implements Command {

    @Override
    public void execute(Game game) {
        if (game != null && game.getState() == GameState.PLAYING) {
            game.pause();
        }
    }
}