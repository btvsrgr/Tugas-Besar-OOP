package nangorblast.engine;

/**
 * Abstraksi layar CLI yang digunakan oleh CliRenderer.
 */
public class Screen {

    public void clear() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    public void print(String text) {
        System.out.print(text);
        System.out.flush();
    }

    public void println(String text) {
        System.out.println(text);
    }
}