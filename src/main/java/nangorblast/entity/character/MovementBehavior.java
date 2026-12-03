package nangorblast.entity.character;

import nangorblast.core.Direction;
import nangorblast.engine.Game;

// Strategi pergerakan Normal Enemy (F05.2)
public interface MovementBehavior {
    // Arah langkah berikutnya, atau null jika enemy diam di tempat
    Direction nextDirection(NormalEnemy self, Game game);
}
