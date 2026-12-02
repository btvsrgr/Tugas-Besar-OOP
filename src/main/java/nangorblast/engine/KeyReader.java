package nangorblast.engine;

import java.util.Scanner;

/**
 * Pembaca input keyboard dari konsol untuk InputLoop dan MainMenu.
 */
public class KeyReader {
    private final Scanner scanner;

    public KeyReader() {
        this.scanner = new Scanner(System.in);
    }

    public KeyReader(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine() {
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "";
    }

    public char readKey() {
        String line = readLine().toLowerCase();
        return line.isEmpty() ? '\0' : line.charAt(0);
    }
}