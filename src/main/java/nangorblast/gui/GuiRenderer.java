package nangorblast.gui;

import javax.swing.SwingUtilities;

import nangorblast.engine.Game;
import nangorblast.engine.GameState;
import nangorblast.engine.Renderer;

// Implementasi Renderer untuk GUI (B01), menggantikan CliRenderer
// Dipanggil dari thread game loop, sehingga perubahan tampilan diteruskan ke thread GUI
public class GuiRenderer implements Renderer {
    private final GamePanel panel;

    public GuiRenderer(GamePanel panel) {
        this.panel = panel;
    }

    // Jendela digambar ulang terus oleh GamePanel; di sini hanya menandai bahwa permainan sudah berjalan
    @Override
    public void render(Game game) {
        panel.onGameFrame();
    }

    @Override
    public void showMessage(String msg) {
        SwingUtilities.invokeLater(() -> panel.showToast(msg.strip()));
    }

    @Override
    public void showFinalScore(int score, GameState s) {
        SwingUtilities.invokeLater(() -> panel.showResult(score, s));
    }
}
