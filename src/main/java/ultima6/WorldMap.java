package ultima6;

/** Archive names are independent of the map IDs and IREG paths in Exult saves. */
public enum WorldMap {
    BRITANNIA(0, "britannia.dat", ""),
    DUNGEONS_1(1, "dungeons1.dat", "map01/"),
    DUNGEONS_2(2, "dungeons2.dat", "map02/"),
    GARGOYLE(3, "gargoyle.dat", "map03/");

    final int id;
    final String archive;
    final String savePrefix;

    WorldMap(int id, String archive, String savePrefix) {
        this.id = id;
        this.archive = archive;
        this.savePrefix = savePrefix;
    }
}
