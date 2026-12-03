// Diubah membaca tombol dari jendela Lanterna: saat bermain tombol langsung terbaca tanpa ENTER (F01.2.1 #1)
package nangorblast.engine;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;

/**
 * Pembaca input keyboard dari konsol untuk InputLoop dan MainMenu.
 */
public class KeyReader {
    private final Screen screen;

    public KeyReader(Screen screen) {
        this.screen = screen;
    }

    // Untuk pilihan menu: menunggu hingga ENTER, huruf yang diketik ditampilkan di layar
    public String readLine() {
        StringBuilder line = new StringBuilder();
        while (true) {
            KeyStroke key = screen.readInput();
            if (key.getKeyType() == KeyType.Enter) {
                screen.println("");
                return line.toString().trim();
            }
            if (key.getKeyType() == KeyType.Character) {
                line.append(key.getCharacter());
                screen.print(String.valueOf(key.getCharacter()));
            }
        }
    }

    // Untuk bermain: tidak menunggu, '\0' jika tidak ada tombol yang ditekan
    public char readKey() {
        KeyStroke key = screen.pollInput();
        if (key == null || key.getKeyType() != KeyType.Character) {
            return '\0';
        }
        return Character.toLowerCase(key.getCharacter());
    }
}
