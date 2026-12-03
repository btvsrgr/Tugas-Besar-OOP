package nangorblast.entity.bomb;

import java.util.Collections;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import nangorblast.core.Damageable;
import nangorblast.core.Direction;
import nangorblast.core.Entity;
import nangorblast.core.Position;
import nangorblast.core.Updatable;
import nangorblast.engine.Game;
import nangorblast.entity.block.Block;
import nangorblast.entity.character.Player;
import nangorblast.map.GameMap;

// Efek ledakan yang dihasilkan bomb. Berlangsung 0,5 detik dan menyebar ke tengah, atas, bawah, kiri, kanan.
// Explosion hanya menghitung area dan mencatat siapa yang sudah terkena;
// pemberian damage dan pemicuan bomb lain dilakukan oleh Game.handleExplosion().
public class Explosion extends Entity implements Updatable {
    public static final double DURATION = 0.5;
    public static final char SYMBOL = '*';

    // Toleransi pembulatan double agar ledakan tidak telat berakhir satu tick
    private static final double EPSILON = 1e-9;

    private final int blastRange;
    private final Player owner;
    private final BombType sourceType;
    private final int bossDamage;
    private final boolean destroysReinforced;
    private double duration;
    // Set thread-safe karena Explosion dibaca oleh beberapa loop (render, bomb, enemy)
    private final Set<Position> affectedTiles = ConcurrentHashMap.newKeySet();
    private final Set<Damageable> hitTargets = ConcurrentHashMap.newKeySet();

    public Explosion(Position center, int blastRange, Player owner, BombType sourceType,
            int bossDamage, boolean destroysReinforced) {
        super(center);
        if (blastRange < 1) {
            throw new IllegalArgumentException("blastRange minimal 1, diterima: " + blastRange);
        }
        this.blastRange = blastRange;
        this.owner = Objects.requireNonNull(owner, "owner");
        this.sourceType = Objects.requireNonNull(sourceType, "sourceType");
        this.bossDamage = bossDamage;
        this.destroysReinforced = destroysReinforced;
        this.duration = DURATION;
        this.affectedTiles.add(center); // pusat ledakan selalu terkena
    }

    // Menghitung tile yang terkena dan menghancurkan block yang terjangkau.
    // Dipanggil sekali, tepat setelah Explosion dibuat.
    public void computeSpread(Game game) {
        Objects.requireNonNull(game, "game");
        GameMap map = game.getCurrentMap();

        for (Direction direction : Direction.values()) {
            Position p = position;
            for (int step = 1; step <= blastRange; step++) {
                p = p.translate(direction);
                // Di luar map atau tile yang menghentikan ledakan (mis. Gate CLOSED): tile tidak ikut terkena
                if (!map.isInBounds(p) || map.getTile(p).blocksExplosion()) {
                    break;
                }
                Optional<Block> found = game.getBlocks().getAt(p).filter(Entity::isActive);
                if (found.isPresent()) {
                    Block block = found.get();
                    // Dibaca sebelum terkena, karena block yang hancur bisa berubah keadaannya
                    boolean stops = block.blocksExplosion();
                    block.onExplosionHit(this, game);
                    if (stops) {
                        break; // tile block tidak menjadi bagian dari area ledakan
                    }
                }
                affectedTiles.add(p);
            }
        }
    }

    public boolean covers(Position p) {
        return affectedTiles.contains(p);
    }

    // True jika target sudah pernah terkena ledakan ini (damage hanya sekali per ledakan)
    public boolean hasHit(Damageable target) {
        return hitTargets.contains(target);
    }

    public void markHit(Damageable target) {
        hitTargets.add(Objects.requireNonNull(target, "target"));
    }

    @Override
    public void update(double deltaTime) {
        if (!isActive()) {
            return;
        }
        duration -= deltaTime;
        if (duration <= EPSILON) {
            duration = 0;
            deactivate();
        }
    }

    public Set<Position> getAffectedTiles() {
        return Collections.unmodifiableSet(affectedTiles);
    }

    public int getBlastRange() {
        return blastRange;
    }

    public Player getOwner() {
        return owner;
    }

    public BombType getSource() {
        return sourceType;
    }

    // Damage ke boss yang sedang rentan (1 untuk Normal/Remote, 2 untuk Pumped)
    public int getBossDamage() {
        return bossDamage;
    }

    // True jika ledakan ini mampu menghancurkan Reinforced Block (hanya dari Pumped Bomb)
    public boolean canDestroyReinforced() {
        return destroysReinforced;
    }

    // Sisa durasi ledakan dalam detik
    public double getDuration() {
        return duration;
    }

    @Override
    public char getSymbol() {
        return SYMBOL;
    }
}
