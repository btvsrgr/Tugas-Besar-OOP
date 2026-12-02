package nangorblast.entity.bomb;

// Jenis bomb yang dapat dipilih dan dipasang player
public enum BombType {
    NORMAL("Normal Bomb"),
    PUMPED("Pumped Bomb"),
    REMOTE("Remote Bomb");

    private final String label;

    BombType(String label) {
        this.label = label;
    }

    // Nama yang ditampilkan ke pemain
    public String getLabel() {
        return label;
    }
}
