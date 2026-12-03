package nangorblast.gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;

// Gaya tampilan tombol, panel, dan tulisan yang mengikuti palet sprite (outline cokelat tua, bingkai emas, hijau jaket)
// Digambar pada ukuran layar (2x), semua ukuran kelipatan 2 agar tetap tampak seperti piksel
final class PixelStyle {
    static final Color OUTLINE = new Color(34, 26, 20);
    static final Color GOLD = new Color(206, 164, 92);
    static final Color GOLD_DIM = new Color(120, 92, 52);
    static final Color CREAM = new Color(245, 231, 205);
    static final Color TITLE = new Color(248, 196, 92);
    static final Color DANGER = new Color(255, 112, 80);
    private static final Color PANEL = new Color(46, 36, 26, 238);
    private static final Color PLATE = new Color(34, 26, 20, 150);
    private static final Color BODY = new Color(71, 90, 43);
    private static final Color BODY_SELECTED = new Color(102, 122, 58);
    private static final Color LIGHT = new Color(108, 127, 60);
    private static final Color LIGHT_SELECTED = new Color(140, 160, 80);
    private static final Color SHADE = new Color(52, 66, 30);

    static final Font TITLE_FONT = new Font(Font.DIALOG, Font.BOLD, 60);
    static final Font HEADING_FONT = new Font(Font.DIALOG, Font.BOLD, 28);
    static final Font BUTTON_FONT = new Font(Font.DIALOG, Font.BOLD, 20);
    // Tulisan minimal 16-18 piksel agar tetap terbaca di layar PC
    static final Font TEXT_FONT = new Font(Font.DIALOG, Font.BOLD, 18);
    static final Font SMALL_FONT = new Font(Font.DIALOG, Font.BOLD, 16);

    private PixelStyle() {
    }

    // Kotak dengan sudut terpotong 2 piksel agar tampak membulat seperti pixel art
    private static void block(Graphics2D g, int x, int y, int w, int h) {
        g.fillRect(x + 2, y, w - 4, h);
        g.fillRect(x, y + 2, w, h - 4);
    }

    static void panel(Graphics2D g, Rectangle r) {
        g.setColor(OUTLINE);
        block(g, r.x, r.y, r.width, r.height);
        g.setColor(GOLD);
        block(g, r.x + 2, r.y + 2, r.width - 4, r.height - 4);
        g.setColor(OUTLINE);
        g.fillRect(r.x + 4, r.y + 4, r.width - 8, r.height - 8);
        g.setColor(PANEL);
        g.fillRect(r.x + 6, r.y + 6, r.width - 12, r.height - 12);
    }

    // Panel gelap transparan sebagai alas kelompok tombol di atas latar yang ramai
    static void plate(Graphics2D g, Rectangle r) {
        g.setColor(PLATE);
        block(g, r.x, r.y, r.width, r.height);
        g.setColor(GOLD_DIM);
        g.fillRect(r.x + 4, r.y, r.width - 8, 2);
        g.fillRect(r.x + 4, r.y + r.height - 2, r.width - 8, 2);
    }

    // Tombol dengan tanda tombol pintasan (mis. "1" atau "ESC") di kiri; panah pilihan digambar di luar tombol
    static void button(Graphics2D g, Rectangle r, String label, String key, boolean selected) {
        g.setColor(OUTLINE);
        block(g, r.x, r.y, r.width, r.height);
        g.setColor(selected ? GOLD : GOLD_DIM);
        block(g, r.x + 2, r.y + 2, r.width - 4, r.height - 4);
        g.setColor(selected ? BODY_SELECTED : BODY);
        g.fillRect(r.x + 4, r.y + 4, r.width - 8, r.height - 8);
        g.setColor(selected ? LIGHT_SELECTED : LIGHT);
        g.fillRect(r.x + 4, r.y + 4, r.width - 8, 4);
        g.setColor(SHADE);
        g.fillRect(r.x + 4, r.y + r.height - 10, r.width - 8, 6);

        g.setFont(SMALL_FONT);
        FontMetrics km = g.getFontMetrics();
        int kw = Math.max(28, km.stringWidth(key) + 14);
        int kh = 28;
        int kx = r.x + 12;
        int ky = r.y + (r.height - kh) / 2 - 2;
        g.setColor(OUTLINE);
        block(g, kx, ky, kw, kh);
        g.setColor(selected ? GOLD : GOLD_DIM);
        g.fillRect(kx + 2, ky + kh - 4, kw - 4, 2);
        g.setColor(CREAM);
        g.drawString(key, kx + (kw - km.stringWidth(key)) / 2, ky + (kh - km.getHeight()) / 2 + km.getAscent());

        g.setFont(BUTTON_FONT);
        FontMetrics fm = g.getFontMetrics();
        int left = kx + kw;
        int tx = left + (r.x + r.width - left - fm.stringWidth(label)) / 2;
        int ty = r.y + (r.height - fm.getHeight()) / 2 + fm.getAscent() - 2;
        text(g, label, tx, ty, CREAM, 2);

        if (selected) {
            int ax = r.x - 20;
            int ay = r.y + r.height / 2 - 2;
            for (int i = 0; i < 5; i++) {
                g.setColor(OUTLINE);
                g.fillRect(ax + i * 2 - 2, ay - 10 + i * 2, 4, 24 - i * 4);
            }
            g.setColor(GOLD);
            for (int i = 0; i < 4; i++) {
                g.fillRect(ax + i * 2, ay - 6 + i * 2, 2, 16 - i * 4);
            }
        }
    }

    // Tulisan dengan outline gelap agar terbaca di atas latar apa pun
    static void text(Graphics2D g, String s, int x, int y, Color color, int outline) {
        g.setColor(OUTLINE);
        for (int dx = -outline; dx <= outline; dx += outline) {
            for (int dy = -outline; dy <= outline; dy += outline) {
                g.drawString(s, x + dx, y + dy);
            }
        }
        g.setColor(color);
        g.drawString(s, x, y);
    }

    static void centered(Graphics2D g, String s, int centerX, int y, Font font, Color color, int outline) {
        g.setFont(font);
        text(g, s, centerX - g.getFontMetrics().stringWidth(s) / 2, y, color, outline);
    }
}
