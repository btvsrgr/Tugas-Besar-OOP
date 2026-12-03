// Diubah memakai Lanterna agar tombol keyboard terbaca langsung tanpa ENTER (F01.2.1 #1)
package nangorblast.engine;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.WindowConstants;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;
import com.googlecode.lanterna.terminal.swing.SwingTerminalFrame;

/**
 * Abstraksi layar CLI yang digunakan oleh CliRenderer.
 * Tampil di jendela terminal Lanterna karena mode terminal teks Lanterna tidak berjalan di Windows.
 * Teks ditulis berurutan seperti konsol biasa, baris paling bawah yang muat di jendela yang ditampilkan.
 */
public class Screen {
    private final TerminalScreen screen;
    private final List<String> lines = new ArrayList<>(List.of(""));

    public Screen() {
        try {
            DefaultTerminalFactory factory = new DefaultTerminalFactory();
            factory.setPreferTerminalEmulator(true);
            factory.setTerminalEmulatorTitle("Nangor Blast");
            factory.setInitialTerminalSize(new TerminalSize(80, 30));
            Terminal terminal = factory.createTerminal();
            // Menutup jendela menghentikan program
            if (terminal instanceof SwingTerminalFrame frame) {
                frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            }
            screen = new TerminalScreen(terminal);
            screen.startScreen();
            screen.setCursorPosition(null);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // Layar baru diperbarui pada print berikutnya agar tidak berkedip
    public synchronized void clear() {
        lines.clear();
        lines.add("");
    }

    public synchronized void print(String text) {
        String[] parts = text.split("\n", -1);
        lines.set(lines.size() - 1, lines.get(lines.size() - 1) + parts[0]);
        for (int i = 1; i < parts.length; i++) {
            lines.add(parts[i]);
        }
        draw();
    }

    public void println(String text) {
        print(text + "\n");
    }

    // Tombol berikutnya tanpa menunggu, null jika tidak ada tombol yang ditekan
    public KeyStroke pollInput() {
        try {
            return screen.pollInput();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // Menunggu sampai ada tombol yang ditekan
    public KeyStroke readInput() {
        try {
            return screen.readInput();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public synchronized void close() {
        try {
            screen.stopScreen();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void draw() {
        screen.doResizeIfNecessary();
        int rows = screen.getTerminalSize().getRows();
        while (lines.size() > rows) {
            lines.remove(0);
        }
        screen.clear();
        for (int y = 0; y < lines.size(); y++) {
            screen.newTextGraphics().putString(0, y, lines.get(y));
        }
        try {
            screen.refresh();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
