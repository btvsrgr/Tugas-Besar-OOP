package nangorblast.entity.boss.attack;

import java.util.ArrayList;
import java.util.List;

import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.entity.character.BossEnemy;

// Serangan pada area tepat di depan Boss, misalnya Bite milik Draco
// Hanya dipakai ketika player berada di dalam area tersebut
// phase2Depth tidak ada di class diagram, dibutuhkan karena jangkauan Bite bertambah di fase 2
public class FrontAreaAttack extends AttackPattern {
    private final int width;
    private final int depth;
    private final int phase2Depth;

    public FrontAreaAttack(String name, double duration, double phase2Duration, boolean triggersVulnerability,
            int width, int depth, int phase2Depth) {
        super(name, duration, phase2Duration, triggersVulnerability);
        this.width = width;
        this.depth = depth;
        this.phase2Depth = phase2Depth;
    }

    @Override
    public boolean canUse(BossEnemy boss, Game game) {
        return computeTargets(boss, game).contains(game.getPlayer().getPosition());
    }

    // width dihitung melebar ke kiri dan kanan arah hadap Boss, depth ke depan
    @Override
    public List<Position> computeTargets(BossEnemy boss, Game game) {
        int d = boss.getCurrentPhase() == 2 ? phase2Depth : depth;
        Direction facing = boss.getDirection();
        Direction side = (facing == Direction.UP || facing == Direction.DOWN) ? Direction.RIGHT : Direction.DOWN;
        List<Position> tiles = new ArrayList<>();
        for (int offset = -(width / 2); offset <= width / 2; offset++) {
            Position start = boss.getPosition();
            for (int i = 0; i < Math.abs(offset); i++) {
                start = start.translate(offset > 0 ? side : side.opposite());
            }
            tiles.addAll(line(start, facing, d, game));
        }
        return tiles;
    }
}
