package nangorblast.engine;

/**
 * Loop pencetakan map dan HUD secara berkala ke CLI (F09.3 #5).
 */
public class RenderLoop extends GameLoopTask {
    private final Renderer renderer;

    public RenderLoop(Game game, Renderer renderer) {
        super(game, 120);
        this.renderer = renderer;
    }

    @Override
    protected void tick(double dt) {
        if (game.getState() == GameState.PLAYING) {
            renderer.render(game);
        }
    }
}