package nangorblast.gui;

import javax.swing.JFrame;
import javax.swing.WindowConstants;

// Jendela utama permainan berukuran tetap; menutup jendela menghentikan program
public class GameWindow extends JFrame {
    public GameWindow(GamePanel panel) {
        super("Nangor Blast");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);
        add(panel);
        pack();
        setLocationRelativeTo(null);
        panel.requestFocusInWindow();
    }
}
