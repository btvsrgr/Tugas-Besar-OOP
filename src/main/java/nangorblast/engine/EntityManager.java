package nangorblast.engine;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

import nangorblast.core.Entity;
import nangorblast.core.Position;

// Wadah sekumpulan entitas sejenis (misalnya seluruh bomb)
// CopyOnWriteArrayList dipakai agar aman diakses beberapa thread game loop sekaligus
// Pencarian berdasarkan posisi hanya mengembalikan entitas yang masih aktif
public class EntityManager<T extends Entity> {
    private final List<T> entities = new CopyOnWriteArrayList<>();

    public void add(T e) {
        entities.add(e);
    }

    public void remove(T e) {
        entities.remove(e);
    }

    public Optional<T> getAt(Position p) {
        return entities.stream()
                .filter(e -> e.isActive() && e.getPosition().equals(p))
                .findFirst();
    }

    public List<T> getAllAt(Position p) {
        return entities.stream()
                .filter(e -> e.isActive() && e.getPosition().equals(p))
                .toList();
    }

    public List<T> getActive() {
        return entities.stream()
                .filter(Entity::isActive)
                .toList();
    }

    public void removeInactive() {
        entities.removeIf(e -> !e.isActive());
    }

    public void clear() {
        entities.clear();
    }

    public int size() {
        return entities.size();
    }
}
