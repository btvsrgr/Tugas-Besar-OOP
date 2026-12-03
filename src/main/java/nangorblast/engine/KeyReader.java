// Diubah untuk GUI: tombol diterima dari jendela Swing (bukan Lanterna) dan langsung terbaca tanpa ENTER (F01.2.1 #1)
// Tombol gerak yang ditahan terus terbaca agar player berjalan selama tombol ditekan
package nangorblast.engine;

import java.awt.event.KeyEvent;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Pembaca input keyboard permainan untuk InputLoop. Diisi oleh jendela GUI.
 */
public class KeyReader {
    private static final String MOVE_KEYS = "wasd";

    // Diisi thread GUI dan dibaca thread InputLoop
    private final Queue<Character> pressed = new ConcurrentLinkedQueue<>();
    private final Set<Character> held = ConcurrentHashMap.newKeySet();
    private volatile char lastMove = '\0';

    // Tombol yang ditahan (pengulangan otomatis dari sistem operasi) hanya dicatat sekali
    public void press(int keyCode) {
        char c = toChar(keyCode);
        if (c != '\0' && held.add(c)) {
            pressed.offer(c);
            if (MOVE_KEYS.indexOf(c) >= 0) {
                lastMove = c;
            }
        }
    }

    public void release(int keyCode) {
        held.remove(toChar(keyCode));
    }

    public void clear() {
        pressed.clear();
        held.clear();
        lastMove = '\0';
    }

    // Untuk bermain: tidak menunggu, '\0' jika tidak ada tombol yang ditekan
    // Tombol gerak yang terakhir ditekan didahulukan jika beberapa tombol gerak ditahan bersamaan
    public char readKey() {
        Character c = pressed.poll();
        if (c != null) {
            return c;
        }
        char move = lastMove;
        if (move != '\0' && held.contains(move)) {
            return move;
        }
        for (char m : MOVE_KEYS.toCharArray()) {
            if (held.contains(m)) {
                return m;
            }
        }
        return '\0';
    }

    // Kode tombol huruf dan angka sama dengan karakter hurufnya (huruf besar), selain itu diabaikan
    private static char toChar(int keyCode) {
        boolean letter = keyCode >= KeyEvent.VK_A && keyCode <= KeyEvent.VK_Z;
        boolean digit = keyCode >= KeyEvent.VK_0 && keyCode <= KeyEvent.VK_9;
        return letter || digit ? Character.toLowerCase((char) keyCode) : '\0';
    }
}
