package nangorblast.gui;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import nangorblast.core.Direction;
import nangorblast.core.Entity;
import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.entity.block.Block;
import nangorblast.entity.block.DestructibleBlock;
import nangorblast.entity.block.ReinforcedBlock;
import nangorblast.entity.bomb.Bomb;
import nangorblast.entity.bomb.Explosion;
import nangorblast.entity.character.BossEnemy;
import nangorblast.entity.character.BossState;
import nangorblast.entity.character.ChaseBehavior;
import nangorblast.entity.character.Character;
import nangorblast.entity.character.Enemy;
import nangorblast.entity.character.NormalEnemy;
import nangorblast.entity.character.Player;
import nangorblast.entity.powerup.PowerUp;
import nangorblast.map.GameMap;

// Menggambar map dan seluruh entitas pada ukuran asli (1 petak = 32 piksel), mulai baris piksel TOP
// Posisi entitas di model selalu per petak dan langsung berpindah saat melangkah; gambar digeser halus menyusulnya
// dengan kecepatan entitas itu sendiri, minimal 3 petak per detik agar enemy yang lambat tidak tertinggal terlalu jauh
// Hanya dipanggil thread GUI
final class WorldPainter {
    static final int TILE = 32;
    static final int TOP = 32;
    private static final int FPS = 12;
    // Draco 96x96 digambar dengan titik acuan tengah bayangan, melewati petak tetangga
    private static final int BOSS_DX = -32;
    private static final int BOSS_DY = -60;
    private static final double BOSS_SLIDE_SPEED = 16;
    // Perpindahan lebih jauh dari ini (respawn) langsung dipindah tanpa digeser
    private static final double MAX_SLIDE = 1.5;
    private static final double CATCH_UP_SPEED = 3;
    // Animasi jalan tetap diputar selama satu langkah ditambah sedikit jeda agar tidak berkedip antarlangkah
    private static final double WALK_MARGIN = 0.05;

    private final Sprites sprites;
    private final Map<Entity, Visual> visuals = new HashMap<>();
    private final Map<Explosion, Double> explosionStart = new HashMap<>();

    // Posisi tampilan (dalam petak), petak model terakhir, sisa waktu animasi jalan, dan arah hadap terakhir
    private static final class Visual {
        double x;
        double y;
        int tx;
        int ty;
        double walk;
        boolean left;
        boolean up;
    }

    private record Item(double y, int layer, Runnable draw) {
    }

    WorldPainter(Sprites sprites) {
        this.sprites = sprites;
    }

    void reset() {
        visuals.clear();
        explosionStart.clear();
    }

    // Menggeser posisi tampilan menuju posisi model, dipanggil setiap frame selama PLAYING
    void update(Game game, double dt, double time) {
        Set<Entity> present = new HashSet<>();
        Player player = game.getPlayer();
        if (player != null && player.isAlive()) {
            follow(player, player.getSpeed(), MAX_SLIDE, dt);
            present.add(player);
        }
        for (Enemy enemy : game.getEnemies().getActive()) {
            boolean boss = enemy instanceof BossEnemy;
            follow(enemy, boss ? BOSS_SLIDE_SPEED : enemy.getSpeed(), boss ? Double.MAX_VALUE : MAX_SLIDE, dt);
            present.add(enemy);
        }
        // Bomb yang ditendang ikut digeser halus (B02)
        for (Bomb bomb : game.getBombs().getActive()) {
            follow(bomb, Bomb.KICK_SPEED, MAX_SLIDE, dt);
            present.add(bomb);
        }
        visuals.keySet().retainAll(present);

        List<Explosion> active = game.getExplosions().getActive();
        explosionStart.keySet().retainAll(active);
        for (Explosion e : active) {
            explosionStart.putIfAbsent(e, time);
        }
    }

    private void follow(Entity e, double speed, double maxSlide, double dt) {
        Position p = e.getPosition();
        Visual v = visuals.computeIfAbsent(e, k -> {
            Visual n = new Visual();
            n.x = p.getX();
            n.y = p.getY();
            n.tx = p.getX();
            n.ty = p.getY();
            return n;
        });
        double dx = p.getX() - v.x;
        double dy = p.getY() - v.y;
        double dist = Math.hypot(dx, dy);
        if (p.getX() != v.tx || p.getY() != v.ty) {
            v.tx = p.getX();
            v.ty = p.getY();
            v.walk = dist <= maxSlide ? 1.0 / speed + WALK_MARGIN : 0;
        } else {
            v.walk -= dt;
        }
        double step = Math.max(speed, CATCH_UP_SPEED) * dt;
        if (dist > maxSlide || step >= dist) {
            v.x = p.getX();
            v.y = p.getY();
        } else {
            v.x += dx / dist * step;
            v.y += dy / dist * step;
        }
        if (!(e instanceof Character c)) {
            return;
        }
        Direction d = c.getDirection();
        if (d == Direction.LEFT || d == Direction.RIGHT) {
            v.left = d == Direction.LEFT;
        }
        v.up = d == Direction.UP;
    }

    void paint(Graphics2D g, Game game, double time) {
        GameMap map = game.getCurrentMap();
        if (map == null) {
            return;
        }
        int f = (int) (time * FPS);

        for (int y = 0; y < GameMap.HEIGHT; y++) {
            for (int x = 0; x < GameMap.WIDTH; x++) {
                draw(g, sprites.get("tile-floor-" + (variant(x, y, 1) + 1)), x, y);
            }
        }

        // Bayangan jatuh block ke petak bawah dan kanan (cahaya dari kiri atas)
        List<Block> blocks = game.getBlocks().getActive();
        Set<Position> solid = new HashSet<>();
        for (Block b : blocks) {
            solid.add(b.getPosition());
        }
        for (Position p : solid) {
            Position south = p.translate(Direction.DOWN);
            Position east = p.translate(Direction.RIGHT);
            if (map.isInBounds(south) && !solid.contains(south)) {
                draw(g, sprites.get("shadow-block-south"), south.getX(), south.getY());
            }
            if (map.isInBounds(east) && !solid.contains(east)) {
                draw(g, sprites.get("shadow-block-east"), east.getX(), east.getY());
            }
        }

        // Penanda serangan Boss dikedipkan, digambar di bawah semua entitas (F05.3.1 #4)
        List<BossEnemy> bosses = new ArrayList<>();
        for (Enemy enemy : game.getEnemies().getActive()) {
            if (enemy instanceof BossEnemy boss) {
                bosses.add(boss);
            }
        }
        if ((int) (time * 4) % 2 == 0) {
            for (BossEnemy boss : bosses) {
                for (Position p : boss.getWarningTiles()) {
                    draw(g, sprites.get("boss-warning"), p.getX(), p.getY());
                }
            }
        }

        // Objek yang berdiri digambar dari baris atas ke bawah agar yang di depan menutupi yang di belakang
        List<Item> items = new ArrayList<>();
        for (Block b : blocks) {
            Position p = b.getPosition();
            String name = b instanceof DestructibleBlock ? "block-destructible"
                    : b instanceof ReinforcedBlock ? "block-reinforced"
                    : "block-indestructible-" + (variant(p.getX(), p.getY(), 2) + 1);
            items.add(new Item(p.getY(), 0, () -> draw(g, sprites.get(name), p.getX(), p.getY())));
        }
        Position exit = map.getExitPosition();
        if (exit != null) {
            boolean open = game.getEnemies().getActive().isEmpty();
            BufferedImage door = open ? sprites.frame("tile-exit-open-anim", f, false) : sprites.get("tile-exit-closed");
            items.add(new Item(exit.getY(), 1, () -> standingAt(g, door, exit.getX(), exit.getY())));
        }
        for (PowerUp pu : game.getPowerUps().getActive()) {
            Position p = pu.getPosition();
            BufferedImage img = sprites.frame(powerUpSprite(pu), f, false);
            items.add(new Item(p.getY(), 1, () -> standingAt(g, img, p.getX(), p.getY())));
        }
        for (Bomb bomb : game.getBombs().getActive()) {
            Visual v = visuals.get(bomb);
            if (v == null) {
                continue;
            }
            String name = "bomb-" + bomb.getType().name().toLowerCase() + "-anim";
            BufferedImage img = sprites.frame(name, f, false);
            items.add(new Item(v.y, 1, () -> standingAt(g, img, v.x, v.y)));
        }
        for (Enemy enemy : game.getEnemies().getActive()) {
            Visual v = visuals.get(enemy);
            if (v == null) {
                continue;
            }
            if (enemy instanceof BossEnemy boss) {
                items.add(new Item(v.y, 2, () -> paintBoss(g, boss, v, f)));
            } else if (enemy instanceof NormalEnemy normal) {
                String kind = normal.getBehavior() instanceof ChaseBehavior ? "enemy-chase" : "enemy-patrol";
                BufferedImage img = sprites.frame(kind + (v.walk > 0 ? "-walk" : "-idle-anim"), f, v.left);
                items.add(new Item(v.y, 2, () -> standingAt(g, img, v.x, v.y)));
            }
        }
        Player player = game.getPlayer();
        Visual pv = player == null ? null : visuals.get(player);
        if (pv != null && player.isAlive()) {
            String name = pv.up ? (pv.walk > 0 ? "player-walk-up" : "player-idle-up-anim")
                    : (pv.walk > 0 ? "player-walk-right" : "player-idle-anim");
            BufferedImage img = sprites.frame(name, f, !pv.up && pv.left);
            boolean shield = player.isInvulnerable();
            items.add(new Item(pv.y, 2, () -> {
                standingAt(g, img, pv.x, pv.y);
                if (shield) {
                    drawAt(g, sprites.frame("player-invulnerable-anim", f, false), pv.x, pv.y);
                }
            }));
        }
        items.sort(Comparator.comparingDouble(Item::y).thenComparingInt(Item::layer));
        for (Item item : items) {
            item.draw().run();
        }

        for (Explosion e : game.getExplosions().getActive()) {
            Double start = explosionStart.get(e);
            int k = start == null ? 0 : Math.min((int) ((time - start) * FPS), sprites.count("explosion-center-anim") - 1);
            paintExplosion(g, e, k);
        }

        // Efek serangan Boss di petak yang sedang terkena serangan
        for (BossEnemy boss : bosses) {
            String id = attackId(boss.getAttackName());
            if (boss.getBossState() == BossState.ATTACKING && id != null) {
                for (Position p : boss.getAttackTiles()) {
                    draw(g, sprites.frame("attack-" + id + "-anim", f, false), p.getX(), p.getY());
                }
            }
        }
    }

    // Pose Draco: pose serangan saat Warning dan Attacking, lemah saat rentan, cahaya api di fase 2
    private void paintBoss(Graphics2D g, BossEnemy boss, Visual v, int f) {
        BossState state = boss.getBossState();
        String id = attackId(boss.getAttackName());
        String pose = null;
        if (id != null && (state == BossState.WARNING || state == BossState.ATTACKING)) {
            // Wing Gust adalah satu-satunya pose serangan yang beranimasi
            pose = "boss-draco-" + id + (id.equals("wing-gust") ? "-anim" : "");
        }
        if (pose == null) {
            pose = boss.isVulnerable() ? "boss-draco-vulnerable-anim"
                    : boss.getCurrentPhase() >= 2 ? "boss-draco-phase2-anim" : "boss-draco-idle-anim";
        }
        int px = (int) Math.round(v.x * TILE) + BOSS_DX;
        int py = TOP + (int) Math.round(v.y * TILE) + BOSS_DY;
        g.drawImage(sprites.get("shadow-draco"), px, py, null);
        g.drawImage(sprites.frame(pose, f, v.left), px, py, null);
    }

    // Potongan ledakan dipilih dari tetangga yang ikut terkena: pusat, badan, atau ujung
    private void paintExplosion(Graphics2D g, Explosion e, int k) {
        Position c = e.getPosition();
        for (int y = 0; y < GameMap.HEIGHT; y++) {
            for (int x = 0; x < GameMap.WIDTH; x++) {
                Position p = new Position(x, y);
                if (!e.covers(p)) {
                    continue;
                }
                boolean l = e.covers(new Position(x - 1, y));
                boolean r = e.covers(new Position(x + 1, y));
                boolean u = e.covers(new Position(x, y - 1));
                boolean d = e.covers(new Position(x, y + 1));
                String piece;
                if (p.equals(c)) {
                    piece = "center";
                } else if (l || r) {
                    piece = l && r ? "mid-horizontal" : l ? "end-right" : "end-left";
                } else {
                    piece = u && d ? "mid-vertical" : u ? "end-down" : "end-up";
                }
                draw(g, sprites.frame("explosion-" + piece + "-anim", k, false), x, y);
            }
        }
    }

    // Nama berkas gambar untuk serangan Draco, null jika serangan tidak dikenal
    private static String attackId(String attackName) {
        if (attackName == null) {
            return null;
        }
        return switch (attackName) {
            case "Fire Breath" -> "fire-breath";
            case "Bite" -> "bite";
            case "Swoop" -> "swoop";
            case "Wing Gust" -> "wing-gust";
            default -> null;
        };
    }

    private static String powerUpSprite(PowerUp pu) {
        return switch (pu.getType()) {
            case BOMB_UP -> "powerup-bomb-up-anim";
            case FIRE_UP -> "powerup-fire-up-anim";
            case SPEED_UP -> "powerup-speed-up-anim";
            case REMOTE_DETONATOR -> "powerup-remote-anim";
            case HEART -> "powerup-heart-anim";
        };
    }

    // Objek berdiri: bayangan tanah lalu gambarnya
    private void standingAt(Graphics2D g, BufferedImage img, double x, double y) {
        drawAt(g, sprites.get("shadow-ground"), x, y);
        drawAt(g, img, x, y);
    }

    private static void draw(Graphics2D g, BufferedImage img, int x, int y) {
        g.drawImage(img, x * TILE, TOP + y * TILE, null);
    }

    private static void drawAt(Graphics2D g, BufferedImage img, double x, double y) {
        g.drawImage(img, (int) Math.round(x * TILE), TOP + (int) Math.round(y * TILE), null);
    }

    // Varian lantai/batu dipilih dari posisi petak agar tidak berkedip dan sama setiap kali map dimuat
    // Rumus sama dengan pratinjau aset (assets/art-direction-brief.md)
    static int variant(int x, int y, int salt) {
        long h = (x * 73856093L) ^ (y * 19349663L) ^ salt;
        h = ((h ^ (h >> 13)) * 1274126177L) & 0xFFFFFFFFL;
        return (int) ((h >> 16) % 4);
    }
}
