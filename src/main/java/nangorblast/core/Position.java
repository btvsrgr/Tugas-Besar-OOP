package nangorblast.core;

// Posisi pada grid map. x = kolom, y = baris, dimulai dari 0 di pojok kiri atas
// Objek ini tidak dapat diubah; translate() menghasilkan Position baru
public final class Position {
    private final int x;
    private final int y;

    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Position translate(Direction d) {
        return new Position(x + d.getDx(), y + d.getDy());
    }

    // Jarak dalam jumlah langkah lurus (tanpa diagonal)
    public int distanceTo(Position o) {
        return Math.abs(x - o.x) + Math.abs(y - o.y);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Position other)) {
            return false;
        }
        return x == other.x && y == other.y;
    }

    @Override
    public int hashCode() {
        return 31 * x + y;
    }
}
