package nangorblast.engine;

import nangorblast.exception.InvalidInputException;
import nangorblast.map.MapType;

/**
 * Mengelola tampilan dan navigasi Menu Utama (F09.1).
 */
public class MainMenu {
    private final Renderer renderer;
    private final Game game;
    private final KeyReader keyReader;

    public MainMenu(Renderer renderer, Game game) {
        this(renderer, game, new KeyReader());
    }

    public MainMenu(Renderer renderer, Game game, KeyReader keyReader) {
        this.renderer = renderer;
        this.game = game;
        this.keyReader = keyReader;
    }

    public void show() {
        while (true) {
            renderer.showMessage("\n==========================================");
            renderer.showMessage("              NANGOR BLAST                ");
            renderer.showMessage("            Map: Green Garden             ");
            renderer.showMessage("==========================================");
            renderer.showMessage("  1. Start Game");
            renderer.showMessage("  2. How to Play");
            renderer.showMessage("  3. Exit");
            renderer.showMessage("==========================================");
            System.out.print("Pilih menu (1-3): ");

            try {
                MenuOption option = readChoice();
                switch (option) {
                    case START_GAME -> game.startSession(MapType.GREEN_GARDEN);
                    case HOW_TO_PLAY -> showHowToPlay();
                    case EXIT -> {
                        exit();
                        return;
                    }
                }
            } catch (InvalidInputException e) {
                renderer.showMessage("[ERROR] " + e.getMessage());
            }
        }
    }

    public MenuOption readChoice() throws InvalidInputException {
        String input = keyReader.readLine();
        return switch (input) {
            case "1" -> MenuOption.START_GAME;
            case "2" -> MenuOption.HOW_TO_PLAY;
            case "3" -> MenuOption.EXIT;
            default -> throw new InvalidInputException(
                    "Pilihan '" + input + "' tidak valid. Masukkan angka 1, 2, atau 3.");
        };
    }

    public void showHowToPlay() {
        renderer.showMessage("\n================ HOW TO PLAY ================");
        renderer.showMessage("Tujuan:");
        renderer.showMessage("  Kalahkan seluruh Normal Enemy (E) dan Boss Draco (B),");
        renderer.showMessage("  lalu capai pintu keluar (X) sebelum waktu 300 detik habis!");
        renderer.showMessage("\nKontrol:");
        renderer.showMessage("  W / A / S / D : Bergerak (Atas / Kiri / Bawah / Kanan)");
        renderer.showMessage("  B             : Pasang Bomb yang sedang dipilih");
        renderer.showMessage("  1 / 2 / 3     : Pilih Normal / Pumped / Remote Bomb (E: Pumped)");
        renderer.showMessage("  Q             : Detonasi semua Remote Bomb aktif");
        renderer.showMessage("  P             : Pause permainan");
        renderer.showMessage("\nLegenda Green Garden:");
        renderer.showMessage("  # : Indestructible Block | D : Destructible Block");
        renderer.showMessage("  R : Reinforced Block (hanya hancur oleh Pumped Bomb)");
        renderer.showMessage("  + : Bomb Up | f : Fire Up | s : Speed Up | r : Remote | h : Heart");
        renderer.showMessage("=============================================");
        System.out.print("Tekan ENTER untuk kembali ke Menu Utama...");
        keyReader.readLine();
    }

    public void exit() {
        renderer.showMessage("Terima kasih telah bermain Nangor Blast!");
    }
}