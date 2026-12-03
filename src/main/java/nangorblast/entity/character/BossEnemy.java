package nangorblast.entity.character;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.entity.boss.attack.AttackPattern;

// Induk Boss Enemy dengan siklus serangan IDLE -> WARNING -> ATTACKING -> COOLDOWN (F05.3.1)
// update() adalah template method: urutan siklus selalu sama, jenis serangan diisi subclass lewat initAttacks()
// Boss diam di titik spawn dan hanya berpindah melalui serangan tertentu (misalnya Swoop)
public abstract class BossEnemy extends Enemy {
    public static final double WARNING_DURATION = 1.0;
    public static final double COOLDOWN_DURATION = 5.0;
    public static final double VULNERABLE_DURATION = 4.0;
    // Toleransi pembulatan double agar pergantian tahap tidak telat satu tick
    private static final double EPSILON = 1e-9;

    protected int maxHealth;
    protected int currentPhase = 1;
    protected AttackPattern attackPattern;
    protected List<AttackPattern> attacks = new ArrayList<>();
    protected AttackPattern lastAttack;
    protected double attackCooldown;
    protected boolean vulnerable;
    protected BossState bossState = BossState.IDLE;
    // Tile serangan yang ditetapkan saat Warning dan dipakai sampai serangan selesai
    protected List<Position> warningTiles = List.of();
    // Tidak ada di class diagram: sisa waktu tahap WARNING dan ATTACKING
    protected double stateTimer;

    // Kecepatan 1 tidak dipakai untuk berjalan karena Boss tidak bergerak sendiri
    protected BossEnemy(Position position, int maxHealth, int scoreValue, Game game) {
        super(position, 1.0, maxHealth, scoreValue, game);
        this.maxHealth = maxHealth;
        initAttacks();
    }

    @Override
    public final synchronized void update(double dt) {
        if (!isAlive()) {
            return;
        }
        switch (bossState) {
            case IDLE -> {
                faceToward(game.getPlayer().getPosition());
                attackPattern = chooseAttack(game);
                if (attackPattern != null) {
                    startWarning(game);
                }
            }
            case WARNING -> {
                stateTimer -= dt;
                if (stateTimer <= EPSILON) {
                    executeAttack(game);
                }
            }
            case ATTACKING -> {
                // Player di area serangan aktif kehilangan 1 nyawa (F05.3.1 #6)
                if (warningTiles.contains(game.getPlayer().getPosition())) {
                    game.getPlayer().takeDamage(1, this);
                }
                stateTimer -= dt;
                if (stateTimer <= EPSILON) {
                    enterCooldown();
                }
            }
            case COOLDOWN -> {
                attackCooldown -= dt;
                // Rentan hanya pada 4 detik pertama cooldown (F05.3.1 aturan #4)
                if (attackCooldown <= COOLDOWN_DURATION - VULNERABLE_DURATION + EPSILON) {
                    vulnerable = false;
                }
                if (attackCooldown <= EPSILON) {
                    bossState = BossState.IDLE;
                }
            }
        }
        // Kontak dengan Boss mengurangi 1 nyawa player (F05.3.1 aturan #7)
        if (game.getPlayer().getPosition().equals(position)) {
            game.getPlayer().takeDamage(1, this);
        }
    }

    // Acak dari serangan yang dapat dipakai, tidak mengulang serangan terakhir jika ada pilihan lain
    protected AttackPattern chooseAttack(Game game) {
        List<AttackPattern> usable = new ArrayList<>();
        for (AttackPattern a : attacks) {
            if (a.canUse(this, game)) {
                usable.add(a);
            }
        }
        if (usable.size() > 1) {
            usable.remove(lastAttack);
        }
        return usable.isEmpty() ? null : usable.get(ThreadLocalRandom.current().nextInt(usable.size()));
    }

    // Arah dan area serangan ditetapkan di sini dan tidak berubah sampai serangan selesai (F05.3.1 #5)
    protected void startWarning(Game game) {
        warningTiles = List.copyOf(attackPattern.computeTargets(this, game));
        stateTimer = WARNING_DURATION;
        bossState = BossState.WARNING;
    }

    protected void executeAttack(Game game) {
        attackPattern.onActivate(this, game);
        stateTimer = attackPattern.getDuration(currentPhase);
        bossState = BossState.ATTACKING;
    }

    protected void enterCooldown() {
        lastAttack = attackPattern;
        vulnerable = attackPattern.triggersVulnerability();
        attackCooldown = COOLDOWN_DURATION;
        warningTiles = List.of();
        bossState = BossState.COOLDOWN;
    }

    // Fase 2 dimulai ketika health mencapai setengah health maksimum (F05.3.1 aturan #3)
    protected void checkPhaseTransition() {
        if (currentPhase == 1 && health <= maxHealth / 2) {
            currentPhase = 2;
        }
    }

    // Boss hanya menerima damage ketika rentan (F03.2 #5)
    @Override
    public synchronized void takeDamage(int amount, Object source) {
        if (!vulnerable || !isAlive()) {
            return;
        }
        super.takeDamage(amount, source);
        if (isAlive()) {
            checkPhaseTransition();
        } else {
            onDefeated(game);
        }
    }

    // Skor sudah diberikan Enemy.takeDamage(), di sini serangan yang sedang berjalan dihentikan
    public void onDefeated(Game game) {
        warningTiles = List.of();
        vulnerable = false;
        bossState = BossState.IDLE;
    }

    protected abstract void initAttacks();

    // Menghadap ke sumbu dengan selisih terbesar terhadap target
    private void faceToward(Position target) {
        int dx = target.getX() - position.getX();
        int dy = target.getY() - position.getY();
        if (dx == 0 && dy == 0) {
            return;
        }
        if (Math.abs(dx) >= Math.abs(dy)) {
            direction = dx > 0 ? Direction.RIGHT : Direction.LEFT;
        } else {
            direction = dy > 0 ? Direction.DOWN : Direction.UP;
        }
    }

    // Boss tidak menumpuk dengan enemy lain saat berpindah
    @Override
    public boolean canMoveTo(Position p, Game game) {
        return super.canMoveTo(p, game) && game.getEnemies().getAt(p).isEmpty();
    }

    // Tile peringatan hanya ditampilkan selama tahap WARNING (F05.3.1 #4)
    public synchronized List<Position> getWarningTiles() {
        return bossState == BossState.WARNING ? warningTiles : List.of();
    }

    // Area serangan yang sedang berjalan, dipakai DashAttack untuk menentukan tujuan terjangan
    public synchronized List<Position> getAttackTiles() {
        return warningTiles;
    }

    public synchronized int getCurrentPhase() {
        return currentPhase;
    }

    // Getter berikut tidak ada di class diagram, hanya dibaca GUI untuk memilih gambar Boss dan health bar
    public synchronized int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public synchronized BossState getBossState() {
        return bossState;
    }

    public synchronized boolean isVulnerable() {
        return vulnerable;
    }

    // Nama serangan yang sedang disiapkan atau dijalankan, null jika belum pernah memilih serangan
    public synchronized String getAttackName() {
        return attackPattern == null ? null : attackPattern.getName();
    }
}
