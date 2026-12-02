package nangorblast.entity.bomb;

// Kontrak yang harus dipenuhi pemilik bomb (Player).
// Dibuat sebagai interface agar bomb tidak bergantung langsung pada kelas Player.
public interface BombOwner {
    // Jangkauan ledakan milik pemilik saat ini
    int getBlastRange();

    // True jika Remote Detonator sudah diperoleh
    boolean isRemoteUnlocked();

    // True jika kapasitas bomb masih tersedia
    boolean hasBombCapacity();

    // Dipanggil ketika bomb berhasil dipasang (activeBombs bertambah)
    void onBombPlaced();

    // Dipanggil ketika bomb selesai meledak (kapasitas dikembalikan)
    void onBombFinished();
}
