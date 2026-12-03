package nangorblast.entity.boss.attack;

import java.util.ArrayList;
import java.util.List;

import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.entity.character.BossEnemy;

// Boss menerjang lurus menuju posisi player saat serangan dimulai, misalnya Swoop milik Draco
// Hanya dipakai ketika Boss dan player berada pada baris atau kolom yang sama
public class DashAttack extends AttackPattern {
    // True jika terjangan berhenti di posisi player, false jika terus sampai terhalang
    private final boolean stopOnReach;

    public DashAttack(String name, double duration, double phase2Duration, boolean triggersVulnerability,
            boolean stopOnReach) {
        super(name, duration, phase2Duration, triggersVulnerability);
        this.stopOnReach = stopOnReach;
    }

    @Override
    public boolean canUse(BossEnemy boss, Game game) {
        return isAligned(boss, game);
    }

    // Jalur terjangan berhenti ketika mencapai target atau terhalang (batas map, block, bomb, atau enemy lain)
    @Override
    public List<Position> computeTargets(BossEnemy boss, Game game) {
        Position target = game.getPlayer().getPosition();
        List<Position> tiles = new ArrayList<>();
        Position p = boss.getPosition();
        while (!(stopOnReach && p.equals(target))) {
            Position next = p.translate(boss.getDirection());
            if (!boss.canMoveTo(next, game)) {
                break;
            }
            tiles.add(next);
            p = next;
        }
        return tiles;
    }

    // Boss menyusuri jalur yang ditentukan saat Warning dan berhenti sebelum penghalang yang muncul
    // selama Warning, misalnya bomb yang baru dipasang (F05.3.2 Swoop: berhenti ketika terhalang)
    // Dikunci pada daftar bomb agar bomb yang sedang ditendang tidak masuk ke petak yang sama bersamaan
    @Override
    public void onActivate(BossEnemy boss, Game game) {
        synchronized (game.getBombs()) {
            for (Position next : boss.getAttackTiles()) {
                if (!boss.canMoveTo(next, game)) {
                    break;
                }
                boss.setPosition(next);
            }
        }
    }
}
