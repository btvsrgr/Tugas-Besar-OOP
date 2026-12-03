package nangorblast.entity.boss.attack;

import java.util.ArrayList;
import java.util.List;

import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.entity.character.BossEnemy;

// Serangan ke seluruh tile di sekeliling Boss termasuk diagonal, misalnya Wing Gust milik Draco
// Radius 1 mengenai 8 tile, radius 2 mengenai 24 tile
public class SurroundAttack extends AttackPattern {
    private final int radius;
    private final int phase2Radius;

    public SurroundAttack(String name, double duration, double phase2Duration, boolean triggersVulnerability,
            int radius, int phase2Radius) {
        super(name, duration, phase2Duration, triggersVulnerability);
        this.radius = radius;
        this.phase2Radius = phase2Radius;
    }

    // Dipakai ketika player terlihat oleh Boss: berada di area serangan atau sejajar (F05.3.1 #2)
    // Tanpa syarat ini Wing Gust selalu terpilih ketika player jauh; jika hanya area, Wing Gust jarang muncul
    // karena player jarang berdiri tepat di sebelah Boss
    @Override
    public boolean canUse(BossEnemy boss, Game game) {
        return isAligned(boss, game) || computeTargets(boss, game).contains(game.getPlayer().getPosition());
    }

    @Override
    public List<Position> computeTargets(BossEnemy boss, Game game) {
        int r = boss.getCurrentPhase() == 2 ? phase2Radius : radius;
        Position c = boss.getPosition();
        List<Position> tiles = new ArrayList<>();
        for (int dy = -r; dy <= r; dy++) {
            for (int dx = -r; dx <= r; dx++) {
                Position p = new Position(c.getX() + dx, c.getY() + dy);
                if ((dx != 0 || dy != 0) && game.getCurrentMap().isInBounds(p)) {
                    tiles.add(p);
                }
            }
        }
        return tiles;
    }
}
