package nangorblast.map;

/**
 * Enum yang merepresentasikan 5 tipe map pada Nangor Blast.
 */
public enum MapType {
    GREEN_GARDEN("Green Garden", "config/green_garden.txt"),
    BLUE_RESORT("Blue Resort", "config/blue_resort.txt"),
    RED_MOUNTAIN("Red Mountain", "config/red_mountain.txt"),
    WHITE_GLACIER("White Glacier", "config/white_glacier.txt"),
    BLACK_FORTRESS("Black Fortress", "config/black_fortress.txt");

    private final String displayName;
    private final String configPath;

    MapType(String displayName, String configPath) {
        this.displayName = displayName;
        this.configPath = configPath;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getConfigPath() {
        return configPath;
    }
}