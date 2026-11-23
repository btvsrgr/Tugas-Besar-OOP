package nangorblast.core;

// Objek yang dapat menerima damage
public interface Damageable {
    void takeDamage(int amount, Object source);

    boolean isAlive();
}
