package nangorblast.gui;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;

import java.awt.Rectangle;

import nangorblast.engine.Game;
import nangorblast.entity.bomb.BombType;
import nangorblast.entity.character.BossEnemy;
import nangorblast.entity.character.Enemy;
import nangorblast.entity.character.Player;

// Papan info di atas map: nyawa, waktu, skor, bomb terpilih, kapasitas bomb, dan jangkauan ledakan (F09.3 #5)
// Gambar ikon digambar pada ukuran asli (1x), tulisan digambar pada ukuran layar (2x) agar tajam
final class Hud {
    static final int HEIGHT = 32;
    private static final int HEART_X = 6;
    private static final int TIME_X = 70;
    private static final int SCORE_X = 150;
    private static final int SLOT_X = 236;
    private static final int INFO_X = 346;
    private static final Color BAR = new Color(34, 26, 20);
    private static final Color HEART = new Color(222, 44, 44);
    private static final Color HEART_LIGHT = new Color(255, 150, 140);
    private static final Color HEALTH_EMPTY = new Color(70, 34, 28);
    private static final int BOSS_BAR_W = 348;
    private static final String[] HEART_SHAPE = {
        ".##.##.",
        "#######",
        "#######",
        ".#####.",
        "..###..",
        "...#...",
    };

    private final Sprites sprites;

    Hud(Sprites sprites) {
        this.sprites = sprites;
    }

    void paintPixels(Graphics2D g, Game game) {
        g.setColor(BAR);
        g.fillRect(0, 0, 448, HEIGHT);
        g.setColor(PixelStyle.GOLD);
        g.fillRect(0, HEIGHT - 1, 448, 1);
        Player player = game.getPlayer();
        if (player == null) {
            return;
        }
        for (int i = 0; i < player.getLives(); i++) {
            heart(g, HEART_X + i * 9, 17);
        }
        BombType[] types = BombType.values();
        for (int i = 0; i < types.length; i++) {
            int x = SLOT_X + i * 34;
            boolean selected = player.getSelectedBombType() == types[i];
            boolean locked = types[i] == BombType.REMOTE && !player.isRemoteUnlocked();
            g.setColor(selected ? PixelStyle.GOLD : PixelStyle.GOLD_DIM);
            g.drawRect(x, 1, 31, 28);
            Composite old = g.getComposite();
            if (locked) {
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
            }
            g.drawImage(sprites.get("bomb-" + types[i].name().toLowerCase()), x, -2, null);
            g.setComposite(old);
            if (locked) {
                lock(g, x + 21, 17);
            }
        }
    }

    // Koordinat tulisan dikali 2 karena digambar setelah gambar map diperbesar
    void paintText(Graphics2D g, Game game) {
        Player player = game.getPlayer();
        if (player == null || game.getTimer() == null) {
            return;
        }
        int remaining = Math.max(0, game.getTimer().getRemaining());
        g.setFont(PixelStyle.SMALL_FONT);
        PixelStyle.text(g, "NYAWA", HEART_X * 2, 24, PixelStyle.GOLD, 2);
        PixelStyle.text(g, "WAKTU", TIME_X * 2, 24, PixelStyle.GOLD, 2);
        PixelStyle.text(g, "SKOR", SCORE_X * 2, 24, PixelStyle.GOLD, 2);
        g.setFont(PixelStyle.HEADING_FONT);
        Color timeColor = remaining <= 30 ? PixelStyle.DANGER : PixelStyle.CREAM;
        PixelStyle.text(g, String.format("%d:%02d", remaining / 60, remaining % 60), TIME_X * 2, 54, timeColor, 2);
        PixelStyle.text(g, String.valueOf(game.getScoreManager().getScore()), SCORE_X * 2, 54, PixelStyle.CREAM, 2);
        g.setFont(PixelStyle.SMALL_FONT);
        for (int i = 0; i < 3; i++) {
            PixelStyle.text(g, String.valueOf(i + 1), (SLOT_X + i * 34) * 2 + 6, 18, PixelStyle.CREAM, 2);
        }
        PixelStyle.text(g, "Bomb  " + player.getActiveBombs() + "/" + player.getBombCapacity(), INFO_X * 2 + 4, 26,
                PixelStyle.CREAM, 2);
        PixelStyle.text(g, "Jangkauan  " + player.getBlastRange(), INFO_X * 2 + 4, 50, PixelStyle.CREAM, 2);
    }

    // Gembok kecil penanda Remote Bomb belum terbuka (tanda bentuk, bukan hanya warna pudar)
    private static void lock(Graphics2D g, int x, int y) {
        g.setColor(PixelStyle.OUTLINE);
        g.fillRect(x - 1, y + 2, 9, 9);
        g.fillRect(x, y - 1, 7, 4);
        g.setColor(PixelStyle.GOLD);
        g.fillRect(x + 1, y, 5, 1);
        g.fillRect(x + 1, y, 1, 3);
        g.fillRect(x + 5, y, 1, 3);
        g.fillRect(x, y + 3, 7, 7);
        g.setColor(PixelStyle.OUTLINE);
        g.fillRect(x + 3, y + 5, 1, 3);
    }

    // Health bar Boss di tengah bawah layar (di atas deretan tembok terbawah), satu kotak untuk setiap health
    // Hilang ketika Boss sudah dikalahkan
    void paintBossBar(Graphics2D g, Game game, int screenW, int screenH) {
        for (Enemy enemy : game.getEnemies().getActive()) {
            if (enemy instanceof BossEnemy boss) {
                bossBar(g, boss, screenW, screenH);
            }
        }
    }

    private static void bossBar(Graphics2D g, BossEnemy boss, int screenW, int screenH) {
        String name = boss.getClass().getSimpleName().toUpperCase();
        g.setFont(PixelStyle.TEXT_FONT);
        int nameW = g.getFontMetrics().stringWidth(name);
        int w = 16 + nameW + 14 + BOSS_BAR_W + 16;
        Rectangle plate = new Rectangle((screenW - w) / 2, screenH - 54, w, 44);
        PixelStyle.plate(g, plate);
        PixelStyle.text(g, name, plate.x + 16, plate.y + 29, PixelStyle.TITLE, 2);

        int max = boss.getMaxHealth();
        int health = boss.getHealth();
        int gap = 4;
        int segW = (BOSS_BAR_W - gap * (max - 1)) / max;
        int x = plate.x + 16 + nameW + 14;
        int y = plate.y + 12;
        for (int i = 0; i < max; i++) {
            int sx = x + i * (segW + gap);
            g.setColor(PixelStyle.OUTLINE);
            g.fillRect(sx - 2, y - 2, segW + 4, 24);
            g.setColor(i < health ? HEART : HEALTH_EMPTY);
            g.fillRect(sx, y, segW, 20);
            if (i < health) {
                g.setColor(HEART_LIGHT);
                g.fillRect(sx, y, segW, 4);
            }
        }
    }

    private static void heart(Graphics2D g, int x, int y) {
        for (int row = 0; row < HEART_SHAPE.length; row++) {
            for (int col = 0; col < HEART_SHAPE[row].length(); col++) {
                if (HEART_SHAPE[row].charAt(col) == '#') {
                    g.setColor(row == 1 && col == 1 ? HEART_LIGHT : HEART);
                    g.fillRect(x + col, y + row, 1, 1);
                }
            }
        }
    }
}
