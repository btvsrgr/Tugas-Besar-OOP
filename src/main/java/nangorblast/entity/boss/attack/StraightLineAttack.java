package nangorblast.entity.boss.attack;

import java.util.List;

import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.entity.character.BossEnemy;

// Serangan garis lurus ke arah player pada baris atau kolom yang sama, misalnya Fire Breath milik Draco
public class StraightLineAttack extends AttackPattern {
    private final int range;
    private final int phase2Range;

    public StraightLineAttack(String name, double duration, double phase2Duration, boolean triggersVulnerability,
            int range, int phase2Range) {
        super(name, duration, phase2Duration, triggersVulnerability);
        this.range = range;
        this.phase2Range = phase2Range;
    }

    @Override
    public boolean canUse(BossEnemy boss, Game game) {
        return isAligned(boss, game);
    }

    @Override
    public List<Position> computeTargets(BossEnemy boss, Game game) {
        int r = boss.getCurrentPhase() == 2 ? phase2Range : range;
        return line(boss.getPosition(), boss.getDirection(), r, game);
    }
}
