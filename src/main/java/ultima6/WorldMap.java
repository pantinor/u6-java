package ultima6;

/**
 * Each map archive has a U7MAP followed by parallel IFIX and IREG region
 * tables.
 */
public enum WorldMap {
    BRITANNIA(0, "britannia.dat"),
    DUNGEONS_1(1, "dungeons1.dat"),
    DUNGEONS_2(2, "dungeons2.dat"),
    GARGOYLE(3, "gargoyle.dat");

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

    WorldMap(int id, String archive) {
        this.id = id;
        this.archive = archive;
    }
}
