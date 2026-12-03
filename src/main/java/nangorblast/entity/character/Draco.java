package nangorblast.entity.character;

import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.engine.ScoreManager;
import nangorblast.entity.boss.attack.DashAttack;
import nangorblast.entity.boss.attack.FrontAreaAttack;
import nangorblast.entity.boss.attack.StraightLineAttack;
import nangorblast.entity.boss.attack.SurroundAttack;
import nangorblast.map.GameMap;

// Boss Green Garden, naga bersayap dengan 8 health (F05.3.2)
// Rentan setelah menyelesaikan Fire Breath dan Swoop
public class Draco extends BossEnemy {
    public static final int MAX_HEALTH = 8;

    public Draco(Position position, Game game) {
        super(position, MAX_HEALTH, ScoreManager.BOSS, game);
    }

    @Override
    protected void initAttacks() {
        // Garis lurus ke arah player, 1 detik menjadi 0,5 detik di fase 2, menyembur sampai terhalang block
        attacks.add(new StraightLineAttack("Fire Breath", 1.0, 0.5, true, GameMap.WIDTH, GameMap.WIDTH));
        // Tile tepat di depan Draco selama 0,75 detik, jangkauan 1 menjadi 2 tile di fase 2
        attacks.add(new FrontAreaAttack("Bite", 0.75, 0.75, false, 1, 1, 2));
        // Menerjang menuju posisi player, 1 detik menjadi 0,5 detik di fase 2
        attacks.add(new DashAttack("Swoop", 1.0, 0.5, true, true));
        // 8 tile di sekeliling Draco selama 1 detik, menjadi 24 tile (radius 2) di fase 2
        attacks.add(new SurroundAttack("Wing Gust", 1.0, 1.0, false, 1, 2));
    }

    @Override
    public char getSymbol() {
        return 'B';
    }
}
