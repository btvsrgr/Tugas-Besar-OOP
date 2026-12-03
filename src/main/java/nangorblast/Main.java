package nangorblast;

import nangorblast.engine.CliRenderer;
import nangorblast.engine.Game;
import nangorblast.engine.KeyReader;
import nangorblast.engine.MainMenu;
import nangorblast.engine.Renderer;
import nangorblast.engine.Screen;

// Titik masuk program, langsung menampilkan Menu Utama (F09.1.2)
// KeyReader yang sama dipakai MainMenu dan Game agar input keyboard tidak terbagi ke dua pembaca
// Tampilan dan pembacaan keyboard memakai satu jendela Lanterna yang sama
public class Main {
    public static void main(String[] args) {
        Screen screen = new Screen();
        Renderer renderer = new CliRenderer(screen);
        KeyReader keyReader = new KeyReader(screen);
        Game game = new Game(renderer, keyReader);
        new MainMenu(renderer, game, keyReader).show();
        screen.close();
    }
}
