package nangorblast.engine;

/**
 * Interface tampilan game sesuai Diagram Class (F09.3 #5).
 */
public interface Renderer {
    void render(Game game);
    void showMessage(String msg);
    void showFinalScore(int score, GameState s);
}