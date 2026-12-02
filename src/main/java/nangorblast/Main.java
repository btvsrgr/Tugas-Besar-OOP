package nangorblast;

import nangorblast.engine.CliRenderer;
import nangorblast.engine.Game;
import nangorblast.engine.KeyReader;
import nangorblast.engine.MainMenu;
import nangorblast.engine.Renderer;

// Titik masuk program, langsung menampilkan Menu Utama (F09.1.2)
// KeyReader yang sama dipakai MainMenu dan Game agar input keyboard tidak terbagi ke dua pembaca
public class Main {
    public static void main(String[] args) {
        Renderer renderer = new CliRenderer();
        KeyReader keyReader = new KeyReader();
        Game game = new Game(renderer, keyReader);
        new MainMenu(renderer, game, keyReader).show();
    }
}
