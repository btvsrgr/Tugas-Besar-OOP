package nangorblast.entity.bomb;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import nangorblast.core.Damageable;
import nangorblast.core.Direction;
import nangorblast.core.Entity;
import nangorblast.core.Position;
import nangorblast.core.Updatable;
import nangorblast.engine.Game;
import nangorblast.entity.block.Block;
import nangorblast.entity.character.Player;
import nangorblast.map.GameMap;

// Ledakan hasil bomb yang menyebar ke tengah, atas, bawah, kiri, dan kanan selama 0,5 detik (F03)
public class Explosion extends Entity implements Updatable {
    public static final double DURATION = 0.5;
    // Toleransi pembulatan double agar Explosion tidak telat hilang satu tick (sama seperti Bomb)
    private static final double EPSILON = 1e-9;

    private final int blastRange;
    private double duration = DURATION;
    private final Player owner;
    private final BombType sourceType;
    private final int bossDamage;
    private final Set<Position> affectedTiles = new HashSet<>();
    // Target yang sudah terkena agar satu Explosion hanya memberi damage sekali per target
    private final Set<Damageable> hitTargets = new HashSet<>();

    public Explosion(Position position, int blastRange, Player owner, BombType sourceType, int bossDamage) {
        super(position);
        this.blastRange = blastRange;
        this.owner = owner;
        this.sourceType = sourceType;
        this.bossDamage = bossDamage;
    }

    // Menentukan area ledakan dan mengenai block di ujung penyebaran (F03.2)
    // Block dan tile penghalang menghentikan penyebaran dan tidak menjadi bagian dari area
    public void computeSpread(Game game) {
        GameMap map = game.getCurrentMap();
        affectedTiles.add(position);
        for (Direction d : Direction.values()) {
            Position p = position;
            for (int i = 0; i < blastRange; i++) {
                p = p.translate(d);
                if (!map.isInBounds(p) || map.getTile(p).blocksExplosion()) {
                    break;
                }
                Optional<Block> block = game.getBlocks().getAt(p);
                if (block.isPresent() && block.get().blocksExplosion()) {
                    block.get().onExplosionHit(this, game);
                    break;
                }
                affectedTiles.add(p);
            }
        }
    }

    public boolean covers(Position p) {
        return affectedTiles.contains(p);
    }

    public boolean hasHit(Damageable t) {
        return hitTargets.contains(t);
    }

    public void markHit(Damageable t) {
        hitTargets.add(t);
    }

    @Override
    public void update(double dt) {
        duration -= dt;
        if (duration <= EPSILON) {
            deactivate();
        }
    }

    public Player getOwner() {
        return owner;
    }

    // Dipakai ReinforcedBlock untuk memeriksa apakah ledakan berasal dari Pumped Bomb
    public BombType getSource() {
        return sourceType;
    }

    public int getBossDamage() {
        return bossDamage;
    }

    @Override
    public char getSymbol() {
        return '*';
    }
}
