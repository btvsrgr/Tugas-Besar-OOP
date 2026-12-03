package nangorblast.entity.boss.attack;

import java.util.ArrayList;
import java.util.List;

import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.entity.character.BossEnemy;
import nangorblast.map.GameMap;

// Pola serangan Boss (Strategy), setiap jenis serangan menentukan area dan syaratnya sendiri (F05.3.1)
public abstract class AttackPattern {
    protected String name;
    protected double duration;
    protected double phase2Duration;
    // True jika Boss menjadi rentan setelah serangan ini selesai
    protected boolean triggersVulnerability;

    protected AttackPattern(String name, double duration, double phase2Duration, boolean triggersVulnerability) {
        this.name = name;
        this.duration = duration;
        this.phase2Duration = phase2Duration;
        this.triggersVulnerability = triggersVulnerability;
    }

    // Syarat serangan dapat dipilih, bawaan selalu dapat dipakai
    public boolean canUse(BossEnemy boss, Game game) {
        return true;
    }

    // Tile yang terkena serangan, dihitung sekali saat Warning dimulai (F05.3.1 #5)
    public abstract List<Position> computeTargets(BossEnemy boss, Game game);

    // Efek tambahan ketika serangan mulai aktif, misalnya Boss bergerak
    public void onActivate(BossEnemy boss, Game game) {
    }

    public double getDuration(int phase) {
        return phase == 2 ? phase2Duration : duration;
    }

    public String getName() {
        return name;
    }

    public boolean triggersVulnerability() {
        return triggersVulnerability;
    }

    // Tile lurus dari from ke arah d sebanyak maksimal max tile
    // Berhenti sebelum batas map atau block karena serangan Boss tidak merusak block (F05.3.1 #8)
    protected static List<Position> line(Position from, Direction d, int max, Game game) {
        GameMap map = game.getCurrentMap();
        List<Position> tiles = new ArrayList<>();
        Position p = from;
        for (int i = 0; i < max; i++) {
            p = p.translate(d);
            if (!map.isInBounds(p) || !map.getTile(p).isWalkable() || game.getBlocks().getAt(p).isPresent()) {
                break;
            }
            tiles.add(p);
        }
        return tiles;
    }

    // True jika Boss dan player berada pada baris atau kolom yang sama
    protected static boolean isAligned(BossEnemy boss, Game game) {
        Position b = boss.getPosition();
        Position p = game.getPlayer().getPosition();
        return !b.equals(p) && (b.getX() == p.getX() || b.getY() == p.getY());
    }
}
