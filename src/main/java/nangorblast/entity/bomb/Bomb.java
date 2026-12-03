// BombOwner diganti jadi Player sesuai class diagram
// Ditambah EPSILON dan canDestroyReinforced() tidak lagi abstrak, mengikuti perapian Batavia
// Ditambah explode(game) sesuai class diagram untuk menghasilkan Explosion (F03)
package nangorblast.entity.bomb;

import java.util.Objects;

import nangorblast.core.Entity;
import nangorblast.core.Position;
import nangorblast.core.Updatable;
import nangorblast.engine.Game;
import nangorblast.entity.character.Player;

// Induk semua jenis bomb. Subclass menentukan fuse, simbol, dan efeknya pada boss/block.
public abstract class Bomb extends Entity implements Updatable {
    // Penanda bomb tanpa fuse (diledakkan manual)
    public static final double NO_FUSE = Double.POSITIVE_INFINITY;

    // Toleransi pembulatan double agar bomb tidak telat meledak satu tick
    private static final double EPSILON = 1e-9;

    private final BombType type;
    private final Player owner;
    private final int blastRange;
    private double fuseTime;
    private boolean triggered;

    protected Bomb(Position position, BombType type, Player owner, int blastRange, double fuseTime) {
        super(position);
        if (blastRange < 1) {
            throw new IllegalArgumentException("blastRange minimal 1, diterima: " + blastRange);
        }
        if (fuseTime <= 0) {
            throw new IllegalArgumentException("fuseTime harus positif, diterima: " + fuseTime);
        }
        this.type = Objects.requireNonNull(type, "type");
        this.owner = Objects.requireNonNull(owner, "owner");
        this.blastRange = blastRange;
        this.fuseTime = fuseTime;
        this.triggered = false;
    }

    public BombType getType() {
        return type;
    }

    public Player getOwner() {
        return owner;
    }

    public int getBlastRange() {
        return blastRange;
    }

    // Sisa waktu sebelum meledak (NO_FUSE untuk bomb tanpa fuse)
    public double getFuseTime() {
        return fuseTime;
    }

    public boolean hasFuse() {
        return !Double.isInfinite(fuseTime);
    }

    // True jika bomb sudah terpicu dan siap menghasilkan Explosion
    public boolean isTriggered() {
        return triggered;
    }

    // Memicu bomb. Aman dipanggil berkali-kali. Dipakai oleh DETONATE dan rantai ledakan.
    public void trigger() {
        if (isActive()) {
            triggered = true;
        }
    }

    @Override
    public void update(double deltaTime) {
        if (!isActive() || triggered || !hasFuse()) {
            return;
        }
        fuseTime -= deltaTime;
        if (fuseTime <= EPSILON) {
            fuseTime = 0;
            triggered = true;
        }
    }

    // Bomb hilang dari map dan menghasilkan satu Explosion (F02.3 #8), kapasitas bomb pemilik dikembalikan
    // Jangkauan dihitung sebelum Explosion ditambahkan ke Game agar langsung lengkap saat digambar
    public Explosion explode(Game game) {
        deactivate();
        Explosion explosion = new Explosion(position, blastRange, owner, type, getBossDamage());
        explosion.computeSpread(game);
        game.getExplosions().add(explosion);
        owner.onBombExploded();
        return explosion;
    }

    // Damage yang diberikan ke boss yang sedang rentan
    public abstract int getBossDamage();

    // Apakah ledakan bomb ini dapat menghancurkan Reinforced Block. Hanya PumpedBomb yang menimpanya.
    public boolean canDestroyReinforced() {
        return false;
    }
}
