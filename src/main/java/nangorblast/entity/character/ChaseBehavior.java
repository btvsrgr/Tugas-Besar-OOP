package nangorblast.entity.character;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.engine.Game;

// Patrol selama player di luar jarak deteksi, mengejar player saat berada dalam 3 tile (F05.2 #2-5)
public class ChaseBehavior implements MovementBehavior {
    private static final int DETECTION_RANGE = 3;

    private EnemyState state = EnemyState.PATROL;
    private final PatrolBehavior patrol;

    public ChaseBehavior(PatrolBehavior patrol) {
        this.patrol = patrol;
    }

    // Jarak deteksi dihitung dalam jumlah langkah lurus tanpa diagonal
    // Jika keluar dari jalur patrol, enemy berjalan kembali ke tile jalur terdekat
    @Override
    public Direction nextDirection(NormalEnemy self, Game game) {
        Position player = game.getPlayer().getPosition();
        state = self.getPosition().distanceTo(player) <= DETECTION_RANGE ? EnemyState.CHASE : EnemyState.PATROL;
        if (state == EnemyState.CHASE) {
            Direction d = pathToward(self, game, Set.of(player));
            if (d != null) {
                return d;
            }
        }
        if (patrol.getPath().contains(self.getPosition())) {
            return patrol.nextDirection(self, game);
        }
        return pathToward(self, game, new HashSet<>(patrol.getPath()));
    }

    // Langkah pertama dari jalur terpendek (BFS) menuju salah satu target, null jika tidak ada jalur
    // Parameter self dan game ditambahkan dari class diagram karena dibutuhkan untuk menelusuri map
    private Direction pathToward(NormalEnemy self, Game game, Set<Position> targets) {
        Map<Position, Direction> firstStep = new HashMap<>();
        Queue<Position> queue = new ArrayDeque<>();
        Position start = self.getPosition();
        firstStep.put(start, null);
        queue.add(start);
        while (!queue.isEmpty()) {
            Position p = queue.poll();
            if (targets.contains(p) && !p.equals(start)) {
                return firstStep.get(p);
            }
            for (Direction d : Direction.values()) {
                Position next = p.translate(d);
                if (!firstStep.containsKey(next) && (targets.contains(next) || self.canMoveTo(next, game))) {
                    firstStep.put(next, p.equals(start) ? d : firstStep.get(p));
                    queue.add(next);
                }
            }
        }
        return null;
    }

    public EnemyState getState() {
        return state;
    }
}
