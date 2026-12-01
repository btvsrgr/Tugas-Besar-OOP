package nangorblast.entity.powerup;

import nangorblast.core.Position;
import java.util.Optional;
import java.util.Random;

public class PowerUpFactory {

    private static final Random random = new Random();
    public static final double DROP_CHANCE = 0.3;

    public static PowerUp create(PowerUpType t, Position p) {
        switch (t) {
            case BOMB_UP: return new BombUpPowerUp(p);
            case FIRE_UP: return new FireUpPowerUp(p);
            case SPEED_UP: return new SpeedUpPowerUp(p);
            case REMOTE_DETONATOR: return new RemoteDetonatorPowerUp(p);
            case HEART: return new HeartPowerUp(p);
            default: throw new IllegalArgumentException("Unknown type: " + t);
        }
    }

    public static Optional<PowerUp> rollDrop(Position p) {
        // 70% nggak drop apa-apa
        if (random.nextDouble() >= DROP_CHANCE) {
            return Optional.empty();
        }
        // 30% drop, random pilih 1 dari 5 jenis
        PowerUpType[] values = PowerUpType.values();
        PowerUpType picked = values[random.nextInt(values.length)];
        return Optional.of(create(picked, p));
    }
}
