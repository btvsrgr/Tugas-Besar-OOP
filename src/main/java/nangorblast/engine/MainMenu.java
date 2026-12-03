// Diubah untuk GUI: Menu Utama dan petunjuk permainan digambar jendela GUI,
// kelas ini menerjemahkan pilihan pemain dan menjalankannya
package nangorblast.engine;

import nangorblast.exception.InvalidInputException;
import nangorblast.map.MapType;

/**
 * Mengelola pilihan dan navigasi Menu Utama (F09.1).
 */
public class MainMenu {
    private final Game game;

    public MainMenu(Game game) {
        this.game = game;
    }

    // Pilihan dengan tombol angka keyboard (F09.1.2 #2), input lain menghasilkan pesan kesalahan (F09.1.2 #6)
    public MenuOption readChoice(String input) throws InvalidInputException {
        return switch (input) {
            case "1" -> MenuOption.START_GAME;
            case "2" -> MenuOption.HOW_TO_PLAY;
            case "3" -> MenuOption.EXIT;
            default -> throw new InvalidInputException(
                    "Pilihan '" + input + "' tidak valid. Masukkan angka 1, 2, atau 3.");
        };
    }

    // Dijalankan di thread terpisah karena startSession() menunggu sampai sesi permainan selesai
    public void startGame() {
        new Thread(() -> game.startSession(MapType.GREEN_GARDEN), "game-session").start();
    }

    public void exit() {
        System.exit(0);
    }
}
