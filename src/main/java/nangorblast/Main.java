package nangorblast;

import javax.swing.SwingUtilities;

import nangorblast.engine.Game;
import nangorblast.engine.KeyReader;
import nangorblast.engine.MainMenu;
import nangorblast.gui.GamePanel;
import nangorblast.gui.GameWindow;
import nangorblast.gui.GuiRenderer;

// Titik masuk program, langsung menampilkan Menu Utama (F09.1.2)
// Tampilan memakai jendela GUI Swing (B01) menggantikan tampilan CLI
// KeyReader yang sama diisi jendela GUI dan dibaca Game agar tombol permainan sampai ke InputLoop
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            KeyReader keyReader = new KeyReader();
            GamePanel panel = new GamePanel(keyReader);
            Game game = new Game(new GuiRenderer(panel), keyReader);
            panel.attach(game, new MainMenu(game));
            new GameWindow(panel).setVisible(true);
        });
    }
}
