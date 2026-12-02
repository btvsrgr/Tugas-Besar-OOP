package nangorblast.map;

/**
 * Enum tipe map yang dimainkan kelompok (Map Type A: Green Garden - F07.3.1).
 */
public enum MapType {
    GREEN_GARDEN("Green Garden", "config/green_garden.txt");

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