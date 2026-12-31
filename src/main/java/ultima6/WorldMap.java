package ultima6;

/**
 * Each map archive has a U7MAP followed by parallel IFIX and IREG region
 * tables.
 */
public enum WorldMap {
    BRITANNIA(0, "britannia.dat", "Britannia"),
    DUNGEONS_1(1, "dungeons1.dat", "Dungeons I"),
    DUNGEONS_2(2, "dungeons2.dat", "Dungeons II"),
    GARGOYLE(3, "gargoyle.dat", "Gargoyle World");

    static final int REGIONS = GameData.REGIONS_PER_AXIS * GameData.REGIONS_PER_AXIS;
    static final int IFIX_START = 1, IREG_START = IFIX_START + REGIONS;
    static final int ENTRY_COUNT = IREG_START + REGIONS;

    static WorldMap fromId(int id) {
        for (var map : values()) {
            if (map.id == id) {
                return map;
            }
        }
        return null;
    }

    final int id;
    final String archive;
    final String label;

    WorldMap(int id, String archive, String label) {
        this.id = id;
        this.archive = archive;
        this.label = label;
    }
}
