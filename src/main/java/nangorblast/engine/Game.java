package nangorblast.engine;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import nangorblast.core.Position;
import nangorblast.entity.block.Block;
import nangorblast.entity.bomb.Bomb;
import nangorblast.entity.bomb.Explosion;
import nangorblast.entity.character.Enemy;
import nangorblast.entity.character.Player;
import nangorblast.entity.powerup.PowerUp;
import nangorblast.exception.InvalidMapException;
import nangorblast.map.GameMap;
import nangorblast.map.MapLoader;
import nangorblast.map.MapType;
import nangorblast.map.MapValidator;

// Pusat seluruh komponen permainan (F00 - Inisialisasi Permainan, F09 - Game Flow)
// renderer dan keyReader tidak ada di class diagram, dibutuhkan oleh RenderLoop dan InputLoop
// startSession() tidak ada di class diagram, dipanggil MainMenu untuk menjalankan satu sesi permainan
public class Game {
    // Spesifikasi tidak menentukan nilainya, dalam satuan tile per detik
    public static final double PLAYER_BASE_SPEED = 4.0;

    private final Renderer renderer;
    private final KeyReader keyReader;
    private GameMap currentMap;
    private Player player;
    private final EntityManager<Enemy> enemies = new EntityManager<>();
    private final EntityManager<Bomb> bombs = new EntityManager<>();
    private final EntityManager<Explosion> explosions = new EntityManager<>();
    private final EntityManager<Block> blocks = new EntityManager<>();
    private final EntityManager<PowerUp> powerUps = new EntityManager<>();
    private final ScoreManager scoreManager = new ScoreManager();
    private GameTimer timer;
    private volatile GameState gameState = GameState.MENU;
    private final BlockingQueue<Command> commandQueue = new LinkedBlockingQueue<>();
    private List<GameLoopTask> loops = List.of();
    private ExecutorService executor;

    // KeyReader harus sama dengan milik MainMenu agar input keyboard tidak terbagi ke dua pembaca
    public Game(Renderer renderer, KeyReader keyReader) {
        this.renderer = renderer;
        this.keyReader = keyReader;
    }

    // Menyiapkan permainan dari awal (F00.2)
    // Jika map tidak valid, exception dilempar dan permainan tidak dimulai (F00.3.7)
    public void initialize(MapType type) throws InvalidMapException {
        MapLoader loader = new MapLoader();
        GameMap map = loader.load(type.getConfigPath(), type);

        enemies.clear();
        bombs.clear();
        explosions.clear();
        blocks.clear();
        powerUps.clear();
        loader.spawnEntities(map, this);
        new MapValidator().validate(map, blocks.getActive());

        currentMap = map;
        player = new Player(map.getPlayerSpawn(), PLAYER_BASE_SPEED);
        scoreManager.reset();
        // GameTimer dibuat ulang karena loop yang sudah dihentikan tidak dapat dijalankan kembali
        timer = new GameTimer(this);
        commandQueue.clear();
        gameState = GameState.PLAYING;
    }

    // Menjalankan seluruh proses permainan secara paralel (F09.3)
    public synchronized void start() {
        loops = List.of(new InputLoop(this, keyReader, renderer), new PlayerActionLoop(this), new EnemyLoop(this),
                new BombMapLoop(this), new RenderLoop(this, renderer), timer);
        executor = Executors.newFixedThreadPool(loops.size());
        for (GameLoopTask loop : loops) {
            executor.submit(loop);
        }
    }

    // Satu sesi permainan dari Menu Utama: inisialisasi, jalankan, lalu tunggu hingga selesai (F09.1.2, F09.4)
    // Setelah WIN atau LOSE, skor akhir tetap tampil sampai pemain menekan ENTER
    public void startSession(MapType type) {
        try {
            initialize(type);
        } catch (InvalidMapException e) {
            renderer.showMessage("[ERROR] " + e.getMessage());
            return;
        }
        start();
        waitUntilFinished();
        stopLoops();
        try {
            executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        // Ditunggu setelah InputLoop berhenti agar tombol ENTER tidak terbaca oleh InputLoop
        if (gameState != GameState.MENU) {
            renderer.showFinalScore(scoreManager.getScore(), gameState);
            renderer.showMessage("Tekan ENTER untuk kembali ke Menu Utama...");
            keyReader.readLine();
        }
        gameState = GameState.MENU;
    }

    private synchronized void waitUntilFinished() {
        while (gameState == GameState.PLAYING || gameState == GameState.PAUSED) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    // InputLoop tidak dijeda karena dipakai untuk menampilkan menu pause (F09.5)
    public synchronized void pause() {
        if (gameState != GameState.PLAYING) {
            return;
        }
        gameState = GameState.PAUSED;
        for (GameLoopTask loop : loops) {
            if (!(loop instanceof InputLoop)) {
                loop.pause();
            }
        }
    }

    // Melanjutkan permainan dengan kondisi terakhir sebelum dijeda (F09.5)
    public synchronized void resume() {
        if (gameState != GameState.PAUSED) {
            return;
        }
        gameState = GameState.PLAYING;
        for (GameLoopTask loop : loops) {
            loop.resume();
        }
    }

    // Mengembalikan seluruh entitas, mekanisme map, skor, dan timer ke kondisi awal (F00.4)
    // dengan memuat ulang map yang sedang dimainkan, lalu menjalankan ulang seluruh proses
    public synchronized void restart() {
        stopLoops();
        try {
            initialize(currentMap.getType());
        } catch (InvalidMapException e) {
            renderer.showMessage("[ERROR] " + e.getMessage());
            returnToMenu();
            return;
        }
        start();
    }

    public synchronized void returnToMenu() {
        gameState = GameState.MENU;
        notifyAll();
    }

    private synchronized void stopLoops() {
        for (GameLoopTask loop : loops) {
            loop.stop();
        }
        if (executor != null) {
            executor.shutdown();
        }
    }

    // Perintah dari InputLoop diantrekan lalu dijalankan oleh PlayerActionLoop (F09.3)
    public void submitCommand(Command c) {
        commandQueue.offer(c);
    }

    public void processCommands() {
        Command command;
        while ((command = commandQueue.poll()) != null) {
            command.execute(this);
        }
    }

    // Dipanggil BombMapLoop selama Explosion aktif (F03.2)
    // Player dan enemy di area ledakan terkena damage sekali per Explosion, Power-Up tidak terpengaruh
    // Bomb aktif di area ledakan ikut terpicu dan meledak pada tick berikutnya, sehingga rantai ledakan
    // berjalan bertahap dan berhenti sendiri karena setiap bomb hanya meledak sekali
    public void handleExplosion(Explosion e) {
        if (e.covers(player.getPosition()) && !e.hasHit(player)) {
            e.markHit(player);
            player.takeDamage(1, e);
        }
        for (Enemy enemy : enemies.getActive()) {
            if (e.covers(enemy.getPosition()) && !e.hasHit(enemy)) {
                e.markHit(enemy);
                // Normal Enemy (1 health) selalu kalah, Boss menentukan sendiri apakah sedang rentan
                enemy.takeDamage(e.getBossDamage(), e);
            }
        }
        for (Bomb bomb : bombs.getActive()) {
            if (e.covers(bomb.getPosition())) {
                bomb.trigger();
            }
        }
    }

    // Diperiksa setelah setiap siklus proses permainan (F09.4)
    // Kondisi Player dibaca sebelum mengunci Game agar tidak saling menunggu dengan Player yang sedang bergerak
    public GameState checkGameOver() {
        boolean lose = !player.isAlive() || timer.getRemaining() <= 0;
        boolean win = enemies.getActive().isEmpty() && player.getPosition().equals(currentMap.getExitPosition());
        int lives = player.getLives();
        synchronized (this) {
            if (gameState == GameState.PLAYING && (lose || win)) {
                if (lose) {
                    gameState = GameState.LOSE;
                } else {
                    // Bonus nyawa dan sisa waktu hanya diberikan saat WIN (F08.1)
                    scoreManager.applyWinBonus(lives, timer.getRemaining());
                    gameState = GameState.WIN;
                }
                notifyAll();
            }
            return gameState;
        }
    }

    // True jika tile dapat dilalui dan tidak ditempati block, bomb, atau enemy aktif
    // Player tidak dihitung agar dapat dipakai untuk pemasangan bomb dan respawn
    public boolean isTileFree(Position p) {
        return currentMap.isInBounds(p)
                && currentMap.getTile(p).isWalkable()
                && blocks.getAt(p).isEmpty()
                && bombs.getAt(p).isEmpty()
                && enemies.getAt(p).isEmpty();
    }

    public GameState getState() {
        return gameState;
    }

    public GameMap getCurrentMap() {
        return currentMap;
    }

    public Player getPlayer() {
        return player;
    }

    public EntityManager<Enemy> getEnemies() {
        return enemies;
    }

    public EntityManager<Bomb> getBombs() {
        return bombs;
    }

    public EntityManager<Explosion> getExplosions() {
        return explosions;
    }

    public EntityManager<Block> getBlocks() {
        return blocks;
    }

    public EntityManager<PowerUp> getPowerUps() {
        return powerUps;
    }

    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    public GameTimer getTimer() {
        return timer;
    }
}
