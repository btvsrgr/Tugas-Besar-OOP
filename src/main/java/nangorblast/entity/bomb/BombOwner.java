package nangorblast.entity.bomb;

// Kontrak yang harus dipenuhi pemilik bomb (Player).
// Dibuat sebagai interface agar bomb tidak bergantung langsung pada kelas Player.
public interface BombOwner {
    // Jangkauan ledakan milik pemilik saat ini
    int getBlastRange();

    // Dipanggil ketika bomb milik pemilik selesai meledak (kapasitas bomb dikembalikan)
    void onBombExploded();
}
