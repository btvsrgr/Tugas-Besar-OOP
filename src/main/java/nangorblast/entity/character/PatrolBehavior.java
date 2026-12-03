package nangorblast.entity.character;

import java.util.List;

import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.engine.Game;

// Bolak-balik mengikuti jalur patrol yang telah ditentukan (F05.2 #1)
// Berbalik arah di ujung jalur atau ketika langkah berikutnya terhalang (block, bomb, atau enemy lain)
public class PatrolBehavior implements MovementBehavior {
    private final List<Position> path;
    // Indeks posisi pada path yang sedang dituju
    private int index;
    private boolean forward = true;

    // path berisi tile yang bersebelahan secara berurutan
    public PatrolBehavior(List<Position> path) {
        this.path = List.copyOf(path);
    }

    // Mengembalikan null jika enemy tidak berada di jalur, ChaseBehavior yang menuntunnya kembali
    @Override
    public Direction nextDirection(NormalEnemy self, Game game) {
        int current = path.indexOf(self.getPosition());
        if (current < 0 || path.size() < 2) {
            return null;
        }
        if (current == path.size() - 1) {
            forward = false;
        } else if (current == 0) {
            forward = true;
        }
        int next = forward ? current + 1 : current - 1;
        if (!self.canMoveTo(path.get(next), game)) {
            forward = !forward;
            next = forward ? current + 1 : current - 1;
            if (next < 0 || next >= path.size() || !self.canMoveTo(path.get(next), game)) {
                return null;
            }
        }
        index = next;
        for (Direction d : Direction.values()) {
            if (path.get(current).translate(d).equals(path.get(index))) {
                return d;
            }
        }
        return null;
    }

    public List<Position> getPath() {
        return path;
    }
}
