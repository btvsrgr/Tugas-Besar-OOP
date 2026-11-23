package nangorblast.core;

// Objek yang kondisinya berubah seiring waktu
public interface Updatable {
    // deltaTime waktu yang berlalu sejak pembaruan terakhir, dalam detik
    void update(double deltaTime);
}
