package nangorblast.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import nangorblast.engine.Game;
import nangorblast.engine.GameState;
import nangorblast.engine.KeyReader;
import nangorblast.engine.MainMenu;
import nangorblast.engine.MenuOption;
import nangorblast.exception.InvalidInputException;
import nangorblast.map.GameMap;

// Tampilan GUI (View) dan penerima input menu (Controller) dalam satu jendela (B01)
// Model tetap Game beserta entitasnya; selama bermain tombol diteruskan ke KeyReader lalu InputLoop
// Semua gambar dibuat pada ukuran asli 448x352 lalu diperbesar 2x tanpa penghalusan agar piksel tetap tajam
public class GamePanel extends JPanel {
    private static final int WIDTH = GameMap.WIDTH * WorldPainter.TILE;
    private static final int HEIGHT = Hud.HEIGHT + GameMap.HEIGHT * WorldPainter.TILE;
    private static final int SCALE = 2;
    private static final int SW = WIDTH * SCALE;
    private static final int SH = HEIGHT * SCALE;
    private static final long TOAST_NANOS = 3_000_000_000L;
    // Semua tombol berukuran dan berjarak sama, disusun satu kolom di tengah layar
    private static final int BUTTON_W = 320;
    private static final int BUTTON_H = 52;
    private static final int BUTTON_GAP = 14;
    private static final int PAD = 28;

    private enum View { MENU, HOW_TO_PLAY, GAME }

    private record Button(String label, String key, Rectangle bounds, Runnable action) {
    }

    private final KeyReader keyReader;
    private final Sprites sprites = new Sprites();
    private final WorldPainter world = new WorldPainter(sprites);
    private final Hud hud = new Hud(sprites);
    private final BufferedImage frame = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
    // Diisi thread RenderLoop saat frame permainan pertama tiba, dibaca thread GUI
    private final AtomicBoolean waitingForGame = new AtomicBoolean();

    private Game game;
    private MainMenu mainMenu;
    private View view = View.MENU;
    private List<Button> menuButtons;
    private List<Button> backButton;
    private List<Button> pauseButtons;
    private List<Button> resultButtons;
    private Rectangle menuPlate;
    private Rectangle pausePanel;
    private Rectangle resultPanel;
    private int selected;
    private double time;
    private long lastTick = System.nanoTime();
    private String toast;
    private long toastUntil;
    private GameState result;
    private int finalScore;

    public GamePanel(KeyReader keyReader) {
        this.keyReader = keyReader;
        setPreferredSize(new Dimension(SW, SH));
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                onKey(e);
            }

            @Override
            public void keyReleased(KeyEvent e) {
                keyReader.release(e.getKeyCode());
            }
        });
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int i = buttonAt(e.getX(), e.getY());
                if (i >= 0) {
                    selected = i;
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                int i = buttonAt(e.getX(), e.getY());
                if (i >= 0) {
                    buttons().get(i).action().run();
                }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        // Tombol yang masih tertahan saat jendela kehilangan fokus tidak boleh terus terbaca
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                keyReader.clear();
            }
        });
        new Timer(15, e -> tick()).start();
    }

    public void attach(Game game, MainMenu mainMenu) {
        this.game = game;
        this.mainMenu = mainMenu;
        // Menu utama: judul, lalu kolom tombol di atas alas transparan
        menuButtons = column(292,
                new Button("Start Game", "1", null, () -> choose(MenuOption.START_GAME)),
                new Button("How to Play", "2", null, () -> choose(MenuOption.HOW_TO_PLAY)),
                new Button("Exit", "3", null, () -> choose(MenuOption.EXIT)));
        menuPlate = around(menuButtons, PAD - 4);
        // Tombol kembali di bawah daftar ikon How to Play, di atas petunjuk
        backButton = column(SH - 130, new Button("Kembali", "ESC", null, () -> show(View.MENU)));

        // Ukuran panel jeda dan hasil mengikuti isinya: judul, tombol, lalu petunjuk
        int pauseH = 84 + stackHeight(3) + 56;
        pausePanel = new Rectangle((SW - 400) / 2, (SH - pauseH) / 2, 400, pauseH);
        pauseButtons = column(pausePanel.y + 84,
                new Button("Resume Game", "1", null, game::resume),
                new Button("Restart Game", "2", null, () -> {
                    world.reset();
                    game.restart();
                }),
                new Button("Main Menu", "3", null, () -> {
                    game.returnToMenu();
                    show(View.MENU);
                }));
        int resultH = 170 + stackHeight(1) + 56;
        resultPanel = new Rectangle((SW - 480) / 2, (SH - resultH) / 2, 480, resultH);
        resultButtons = column(resultPanel.y + 170, new Button("Menu Utama", "ENTER", null, () -> {
            result = null;
            show(View.MENU);
        }));
    }

    // Menyusun tombol satu kolom di tengah horizontal mulai baris top
    private static List<Button> column(int top, Button... buttons) {
        int x = (SW - BUTTON_W) / 2;
        List<Button> result = new ArrayList<>();
        for (int i = 0; i < buttons.length; i++) {
            Rectangle r = new Rectangle(x, top + i * (BUTTON_H + BUTTON_GAP), BUTTON_W, BUTTON_H);
            result.add(new Button(buttons[i].label(), buttons[i].key(), r, buttons[i].action()));
        }
        return List.copyOf(result);
    }

    private static int stackHeight(int count) {
        return count * BUTTON_H + (count - 1) * BUTTON_GAP;
    }

    private static Rectangle around(List<Button> buttons, int pad) {
        Rectangle r = new Rectangle(buttons.get(0).bounds());
        for (Button b : buttons) {
            r.add(b.bounds());
        }
        r.grow(pad + 12, pad);
        return r;
    }

    // Dipanggil GuiRenderer dari thread RenderLoop setiap frame permainan
    void onGameFrame() {
        if (waitingForGame.compareAndSet(true, false)) {
            SwingUtilities.invokeLater(() -> {
                keyReader.clear();
                world.reset();
                show(View.GAME);
            });
        }
    }

    void showToast(String message) {
        toast = message;
        toastUntil = System.nanoTime() + TOAST_NANOS;
    }

    void showResult(int score, GameState state) {
        finalScore = score;
        result = state;
        selected = 0;
    }

    private void choose(MenuOption option) {
        switch (option) {
            case START_GAME -> {
                waitingForGame.set(true);
                mainMenu.startGame();
            }
            case HOW_TO_PLAY -> show(View.HOW_TO_PLAY);
            case EXIT -> mainMenu.exit();
        }
    }

    // Pesan milik layar sebelumnya tidak ikut terbawa ke layar berikutnya
    private void show(View next) {
        view = next;
        selected = 0;
        toast = null;
    }

    // Waktu animasi hanya berjalan selama PLAYING sehingga semua gerakan ikut berhenti saat dijeda
    private void tick() {
        long now = System.nanoTime();
        double dt = Math.min((now - lastTick) / 1e9, 0.1);
        lastTick = now;
        if (view == View.GAME && result == null && game.getState() == GameState.PLAYING) {
            time += dt;
            world.update(game, dt, time);
        }
        if (toast != null && now > toastUntil) {
            toast = null;
        }
        repaint();
    }

    private List<Button> buttons() {
        return switch (view) {
            case MENU -> menuButtons;
            case HOW_TO_PLAY -> backButton;
            case GAME -> result != null ? resultButtons
                    : game.getState() == GameState.PAUSED ? pauseButtons : List.of();
        };
    }

    private int buttonAt(int x, int y) {
        List<Button> list = buttons();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).bounds().contains(x, y)) {
                return i;
            }
        }
        return -1;
    }

    private void onKey(KeyEvent e) {
        int code = e.getKeyCode();
        boolean playing = view == View.GAME && result == null && game.getState() == GameState.PLAYING;
        if (playing) {
            keyReader.press(code);
            return;
        }
        List<Button> list = buttons();
        if (list.isEmpty()) {
            return;
        }
        switch (code) {
            case KeyEvent.VK_UP, KeyEvent.VK_W -> selected = Math.floorMod(selected - 1, list.size());
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> selected = Math.floorMod(selected + 1, list.size());
            case KeyEvent.VK_ENTER, KeyEvent.VK_SPACE -> list.get(selected).action().run();
            case KeyEvent.VK_ESCAPE, KeyEvent.VK_BACK_SPACE -> back();
            default -> typed(e.getKeyChar(), list);
        }
    }

    // ESC/Backspace kembali dari petunjuk permainan, dan melanjutkan permainan dari menu pause
    private void back() {
        if (view == View.HOW_TO_PLAY) {
            show(View.MENU);
        } else if (view == View.GAME && result == null) {
            game.resume();
        }
    }

    private void typed(char c, List<Button> list) {
        if (view == View.MENU && Character.isLetterOrDigit(c)) {
            // Pilihan Menu Utama dengan angka; input yang tidak sesuai ditolak dengan pesan kesalahan (F09.1.2 #6)
            try {
                choose(mainMenu.readChoice(String.valueOf(c)));
            } catch (InvalidInputException ex) {
                showToast("[ERROR] " + ex.getMessage());
            }
        } else if (list == pauseButtons && c >= '1' && c <= '3') {
            list.get(c - '1').action().run();
        } else if (list == pauseButtons && Character.toLowerCase(c) == 'p') {
            game.resume();
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D f = frame.createGraphics();
        f.setColor(Color.BLACK);
        f.fillRect(0, 0, WIDTH, HEIGHT);
        if (view == View.GAME) {
            world.paint(f, game, time);
            hud.paintPixels(f, game);
        } else {
            f.drawImage(sprites.get("ui-lobby-background"), 0, 0, null);
        }
        f.dispose();

        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g.drawImage(frame, 0, 0, SW, SH, null);
        switch (view) {
            case MENU -> paintMenu(g);
            case HOW_TO_PLAY -> paintHowToPlay(g);
            case GAME -> paintGameOverlay(g);
        }
        if (toast != null) {
            g.setFont(PixelStyle.TEXT_FONT);
            int w = g.getFontMetrics().stringWidth(toast) + 40;
            Rectangle r = new Rectangle((SW - w) / 2, Hud.HEIGHT * SCALE + 12, w, 44);
            PixelStyle.panel(g, r);
            Color c = toast.startsWith("[ERROR]") ? PixelStyle.DANGER : PixelStyle.CREAM;
            PixelStyle.centered(g, toast, SW / 2, r.y + 28, PixelStyle.TEXT_FONT, c, 2);
        }
    }

    private void paintButtons(Graphics2D g, List<Button> list) {
        for (int i = 0; i < list.size(); i++) {
            Button b = list.get(i);
            PixelStyle.button(g, b.bounds(), b.label(), b.key(), i == selected);
        }
    }

    private void paintMenu(Graphics2D g) {
        PixelStyle.centered(g, "NANGOR BLAST", SW / 2, 204, PixelStyle.TITLE_FONT, PixelStyle.TITLE, 4);
        PixelStyle.plate(g, menuPlate);
        paintButtons(g, menuButtons);
        hint(g, "Tekan angka 1-3, atau W/S lalu ENTER, atau klik tombol", SH - 24);
    }

    private static void hint(Graphics2D g, String text, int y) {
        PixelStyle.centered(g, text, SW / 2, y, PixelStyle.SMALL_FONT, PixelStyle.CREAM, 2);
    }

    private void paintHowToPlay(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 110));
        g.fillRect(0, 0, SW, SH);
        PixelStyle.panel(g, new Rectangle(48, 28, SW - 96, SH - 56));
        int cx = SW / 2;
        PixelStyle.centered(g, "HOW TO PLAY", cx, 76, PixelStyle.HEADING_FONT, PixelStyle.TITLE, 2);
        g.setFont(PixelStyle.TEXT_FONT);
        int x = 88;
        PixelStyle.text(g, "Tujuan", x, 116, PixelStyle.GOLD, 2);
        PixelStyle.text(g, "Kalahkan seluruh Normal Enemy dan Boss Draco, lalu capai pintu keluar", x, 140,
                PixelStyle.CREAM, 2);
        PixelStyle.text(g, "sebelum waktu 300 detik habis!", x, 162, PixelStyle.CREAM, 2);

        PixelStyle.text(g, "Kontrol", x, 202, PixelStyle.GOLD, 2);
        String[][] keys = {
            { "W A S D", "Bergerak" }, { "E", "Pasang bomb terpilih" },
            { "1 / 2 / 3", "Pilih jenis bomb" }, { "Q", "Ledakkan Remote Bomb" },
            { "P", "Jeda permainan" }, { "R", "Tendang bomb di depan" },
        };
        for (int i = 0; i < keys.length; i++) {
            int kx = x + (i % 2) * 390;
            int ky = 230 + (i / 2) * 26;
            PixelStyle.text(g, keys[i][0], kx, ky, PixelStyle.TITLE, 2);
            PixelStyle.text(g, keys[i][1], kx + 110, ky, PixelStyle.CREAM, 2);
        }

        PixelStyle.text(g, "Block", x, 326, PixelStyle.GOLD, 2);
        legend(g, x, 336, 200, new String[] { "block-indestructible-1", "block-destructible", "block-reinforced" },
                new String[] { "Tidak bisa hancur", "Bisa dihancurkan", "Hanya Pumped Bomb" });
        g.setFont(PixelStyle.TEXT_FONT);
        PixelStyle.text(g, "Power-Up", x, 452, PixelStyle.GOLD, 2);
        legend(g, x, 462, 150, new String[] { "powerup-bomb-up", "powerup-fire-up", "powerup-speed-up",
            "powerup-remote", "powerup-heart" },
                new String[] { "Bomb +1", "Jangkauan +1", "Kecepatan", "Remote", "Nyawa +1" });
        paintButtons(g, backButton);
        hint(g, "ESC, Backspace, atau ENTER untuk kembali ke Menu Utama", SH - 48);
    }

    // Ikon sprite diperbesar 2x dengan keterangan di bawahnya
    private void legend(Graphics2D g, int x, int y, int spacing, String[] names, String[] labels) {
        for (int i = 0; i < names.length; i++) {
            int cx = x + i * spacing + 75;
            g.drawImage(sprites.get(names[i]), cx - 32, y, 64, 64, null);
            PixelStyle.centered(g, labels[i], cx, y + 86, PixelStyle.SMALL_FONT, PixelStyle.CREAM, 2);
        }
    }

    private void paintGameOverlay(Graphics2D g) {
        hud.paintText(g, game);
        hud.paintBossBar(g, game, SW, SH);
        if (result != null) {
            dim(g);
            Rectangle r = resultPanel;
            PixelStyle.panel(g, r);
            boolean win = result == GameState.WIN;
            PixelStyle.centered(g, win ? "SELAMAT! KAMU MENANG!" : "GAME OVER", SW / 2, r.y + 58,
                    PixelStyle.HEADING_FONT, win ? PixelStyle.TITLE : PixelStyle.DANGER, 2);
            PixelStyle.centered(g, "SKOR AKHIR", SW / 2, r.y + 104, PixelStyle.TEXT_FONT, PixelStyle.GOLD, 2);
            PixelStyle.centered(g, String.valueOf(finalScore), SW / 2, r.y + 146, PixelStyle.HEADING_FONT,
                    PixelStyle.CREAM, 2);
            paintButtons(g, resultButtons);
            hint(g, "Tekan ENTER atau klik tombol", r.y + r.height - 22);
        } else if (game.getState() == GameState.PAUSED) {
            dim(g);
            Rectangle r = pausePanel;
            PixelStyle.panel(g, r);
            PixelStyle.centered(g, "GAME PAUSED", SW / 2, r.y + 58, PixelStyle.HEADING_FONT, PixelStyle.TITLE, 2);
            paintButtons(g, pauseButtons);
            hint(g, "W/S pilih  -  ENTER pakai  -  P/ESC lanjut", r.y + r.height - 22);
        }
    }

    private static void dim(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 140));
        g.fillRect(0, 0, SW, SH);
    }
}
