package ultima6;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import ultima6.NpcLoader.Npc;
import ultima6.Shapes.ShapeClass;

final class GameData implements AutoCloseable {

    static final int REGIONS_PER_AXIS = 12, CHUNKS_PER_REGION = 16, TILES_PER_CHUNK = 16;
    static final int SIZE = REGIONS_PER_AXIS * CHUNKS_PER_REGION * TILES_PER_CHUNK;
    static final int WIDTH = Ultima6.MAP_VIEWPORT_DIM / 2, HEIGHT = WIDTH;
    final ShapeArchive art;
    java.util.function.IntConsumer sound = id -> {
    };
    final List<ShapeRecord> records;
    Region[][] regions = new Region[REGIONS_PER_AXIS][REGIONS_PER_AXIS];
    final List<Npc> npcs;
    final List<Npc> members;
    final Npc avatar;
    WorldMap worldMap;
    final Progression progression = new Progression(this);
    final CombatSystem combat = new CombatSystem(this);
    final EggHatcher eggs = new EggHatcher(this);
    final ObjectUse objectUse = new ObjectUse(this);
    final Travel travel = new Travel(this);
    final int startMinute;
    final Usecode usecode;
    final Inventory inventory;
    final NpcSimulation simulation;
    WorldCollision collision = new WorldCollision(this);
    final U7MapRenderer renderer = new U7MapRenderer(this);
    private final List<ObjectEntry> objects = new ArrayList<>();
    int step, facing = 16;
    boolean awaitingFirstMove, roofs;

    record Area(Region[][] regions, WorldCollision collision) {

    }

    final Map<WorldMap, Area> visited = new EnumMap<>(WorldMap.class);

    GameData(ShapeArchive art, List<Npc> npcs, WorldMap worldMap) {
        this(art, npcs, worldMap, false);
    }

    static GameData forRestore(ShapeArchive art, WorldMap map) {
        return new GameData(art, NpcLoader.create(map), map, true);
    }

    private GameData(ShapeArchive art, List<Npc> npcs, WorldMap worldMap, boolean restoring) {
        this.art = art;
        this.records = art.records;
        this.npcs = npcs;
        this.worldMap = worldMap;
        visited.put(worldMap, new Area(regions, collision));
        this.avatar = npcs.get(0);
        startMinute = worldMap == WorldMap.DUNGEONS_1 ? 17 * 60 : 9 * 60;
        members = new ArrayList<>(worldMap == WorldMap.BRITANNIA
                ? List.of(avatar, npcs.get(3), npcs.get(1), npcs.get(4)) : List.of(avatar));
        for (Npc npc : npcs) {
            if (restoring) {
                npc.contents.clear();
            } else {
                register(npc);
            }
        }
        inventory = new Inventory(this);
        usecode = new Usecode(this);
        simulation = new NpcSimulation(this);
    }

    @Override
    public void close() {
        simulation.close();
    }

    void register(ObjectEntry object) {
        if (object.objectId != 0) {
            throw new IllegalStateException("Already registered");
        }
        objects.add(object);
        object.objectId = objects.size();
        for (ObjectEntry child : object.contents) {
            register(child);
        }
    }

    ObjectEntry object(int id) {
        return id > 0 && id <= objects.size() ? objects.get(id - 1) : null;
    }

    void discardAfter(int count) {
        objects.subList(count, objects.size()).clear();
    }

    int objectCount() {
        return objects.size();
    }

    Chunk chunkAt(int x, int y) {
        return regions[y >>> 8][x >>> 8].chunks[(y >>> 4) & 15][(x >>> 4) & 15];
    }

    Shape tileAt(int x, int y) {
        return chunkAt(x, y).shapes[(y & 15) * 16 + (x & 15)];
    }

    void select(WorldMap map, Area area) {
        worldMap = map;
        regions = area.regions;
        collision = area.collision;
    }

    private void leaveResidents() {
        for (var n : npcs) {
            if (n.currentChunk != null && !members.contains(n)) {
                n.currentChunk.objects.remove(n);
                n.currentChunk = null;
            }
        }
    }

    boolean travelTo(WorldMap map, int x, int y, int z) {
        if (travel.aboard()) {
            if (avatar.hp > 0) {
                return false;
            }
            travel.leave();
        }
        if (map == null || !NavigationMap.inside(x, y) || z < 0 || z >= 28) {
            return false;
        }
        WorldMap previous = worldMap;
        if (map == previous) {
            if (!land(x, y, z)) {
                return false;
            }
            eggs.arrived();
            return true;
        }
        int checkpoint = objectCount();
        boolean complete = false;
        leaveResidents();
        try {
            Area area = visited.get(map);
            if (area == null) {
                area = new Area(new Region[REGIONS_PER_AXIS][REGIONS_PER_AXIS], new WorldCollision(this));
                select(map, area);
                GameDataLoader.loadArea(this);
            } else {
                select(map, area);
            }
            NpcLoader.populateResidents(this);
            if (!land(x, y, z)) {
                return false;
            }
            usecode.leftMap();
            visited.put(map, area);
            complete = true;
            simulation.arrived();
            eggs.arrived();
            return true;
        } catch (IOException invalid) {
            System.getLogger(GameData.class.getName()).log(System.Logger.Level.WARNING,
                    "Could not load " + map.archive, invalid);
            return false;
        } finally {
            if (!complete) {
                leaveResidents();
                discardAfter(checkpoint);
                select(previous, visited.get(previous));
                try {
                    NpcLoader.populateResidents(this);
                } catch (IOException impossible) {
                    throw new java.io.UncheckedIOException(impossible);
                }
            }
        }
    }

    boolean teleport(int x, int y) {
        return travelTo(worldMap, x, y, 0);
    }

    boolean land(int x, int y, int lift) {
        if (x < 0 || y < 0 || x >= SIZE || y >= SIZE) {
            return false;
        }
        record Landing(int x, int y, int z) {

        }
        List<Landing> landing = new ArrayList<>();
        var travelers = members.stream().filter(n -> n.body == null).toList();
        for (int radius = 0; radius <= 8 && landing.size() < travelers.size(); radius++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dx = -radius; dx <= radius; dx++) {
                    if (Math.max(Math.abs(dx), Math.abs(dy)) != radius) {
                        continue;
                    }
                    int tx = x + dx, ty = y + dy;
                    int z = collision.landing(avatar, tx, ty, lift);
                    if (z >= 0) {
                        landing.add(new Landing(tx, ty, z));
                    }
                }
            }
        }
        if (landing.size() < travelers.size()) {
            return false;
        }
        combat.relocated();
        simulation.beforeRelocation();
        for (int i = 0; i < travelers.size(); i++) {
            var tile = landing.get(i);
            travelers.get(i).map = worldMap.id;
            place(travelers.get(i), tile.x(), tile.y(), tile.z());
        }
        return true;
    }

    void place(ObjectEntry object, int x, int y, int z) {
        if (object(object.objectId) != object) {
            throw new IllegalArgumentException("Object belongs to another session");
        }
        if (x < 0 || y < 0 || x >= SIZE || y >= SIZE) {
            throw new IllegalArgumentException("Tile outside map");
        }
        Chunk next = chunkAt(x, y);
        if (object.owner != null) {
            throw new IllegalStateException("Cannot place a contained item");
        }
        if (object.currentChunk != next) {
            if (object.currentChunk != null) {
                object.currentChunk.objects.remove(object);
            }
            object.currentChunk = next;
            next.objects.add(object);
        }
        object.x = x;
        object.y = y;
        object.z = z;
    }

    static final class Region {

        final int id;
        final Chunk[][] chunks = new Chunk[CHUNKS_PER_REGION][CHUNKS_PER_REGION];

        Region(int id) {
            this.id = id;
        }
    }

    static final class Chunk {

        final int sx, sy, cx, cy, id;
        final Shape[] shapes;
        final List<ObjectEntry> objects = new ArrayList<>();

        Chunk(int region, int index, int id, Shape[] terrain) {
            sx = region % REGIONS_PER_AXIS;
            sy = region / REGIONS_PER_AXIS;
            cx = index % CHUNKS_PER_REGION;
            cy = index / CHUNKS_PER_REGION;
            this.id = id;
            shapes = terrain;
        }
    }

    static final class Shape {

        final int shapeIndex, frameIndex;

        Shape(int shapeIndex, int frameIndex) {
            this.shapeIndex = shapeIndex;
            this.frameIndex = frameIndex;
        }
    }

    static final class Palette {

        final int[] colors = new int[256];

        Palette(ByteBuffer data) {
            if (data.remaining() != 768) {
                throw new IllegalArgumentException("Invalid palette");
            }
            for (int i = 0; i < colors.length; i++) {
                int r = data.get() & 63, g = data.get() & 63, b = data.get() & 63;
                colors[i] = r << 26 | g << 18 | b << 10 | 255;
            }
        }
    }

    static final class Xform {

        final byte[] outputIndices = new byte[256];

        Xform(ByteBuffer data) {
            if (data.remaining() != 256) {
                throw new IllegalArgumentException("Invalid transform");
            }
            data.get(outputIndices);
        }
    }

    static final class Special {

        final int type;
        final byte[] data;

        Special(int type, byte[] data) {
            this.type = type;
            this.data = data;
        }
    }

    static class ObjectEntry {

        int objectId, x, y, z, shapeIndex, frameIndex;
        int quality, quantity = 1, inventorySlot = -1, flags, usecode = -1;
        boolean fixed, temporary, hidden, corpse;
        int bodyNpc = -1;
        String deceased;
        int bargeWidth, bargeHeight;
        Chunk currentChunk;
        ObjectEntry owner;
        final List<ObjectEntry> contents = new ArrayList<>();
        final List<Special> specials = new ArrayList<>();
        EggData egg;
        Spellbook spellbook;

        ObjectEntry(int shape, int frame) {
            shapeIndex = shape;
            frameIndex = frame;
        }

        void contain(ObjectEntry item, int slot) {
            if (item.owner != null || item.currentChunk != null) {
                throw new IllegalStateException("Already placed");
            }
            for (ObjectEntry parent = this; parent != null; parent = parent.owner) {
                if (parent == item) {
                    throw new IllegalArgumentException("Containment cycle");
                }
            }
            item.owner = this;
            item.inventorySlot = slot;
            contents.add(item);
        }

        ObjectEntry equipped(Equipment.Slot slot) {
            for (ObjectEntry item : contents) {
                if (item.inventorySlot == slot.id) {
                    return item;
                }
            }
            return null;
        }

        int stoneDestination;

        void markStone(int x, int y, int lift) {
            stoneDestination = 1 << 28 | lift << 24 | y << 12 | x;
        }

        // IREG stores the destination relative to a 256-tile superchunk.
        void readStone(int xy, int region, int lift) {
            quality = 0;
            if (region < 144 && lift < 16 && (xy != 0 || region != 0)) {
                markStone((region % 12) * 256 + (xy & 255), (region / 12) * 256 + (xy >>> 8), lift);
            }
        }
    }

    public static final class EggData {

        public final int typeWord, probability, data1, data2;
        int data3;

        public EggData(int typeWord, int probability, int data1, int data2) {
            this.typeWord = typeWord;
            this.probability = probability;
            this.data1 = data1;
            this.data2 = data2;
        }

        public int type() {
            return typeWord & 15;
        }

        public int criteria() {
            return (typeWord >> 4) & 7;
        }
    }

    static final class ShapeRecord {

        int readyType = -1, armor = -1, damage = -1;
        int armorImmunity, armorFlags, damageType;
        int attackAnimation = 2;
        int attackSound = -1, hitSound = -1, rangedAnimation;
        int weaponUse, weaponRange, weaponBonus;
        int ammo = -1, projectile = -1, missileSpeed = 3, rotation;
        boolean returns, deleteDepleted, noBlocking, explodes;
        Equipment.Ammunition ammunition;
        int weaponPowers, weaponUsecode, missileFlags, missileSpeedCode;
        boolean lucky, autoHit, noDamage;
        boolean readySpell;
        int weight, volume;

        final int num;
        final int[] tfa = new int[3], dims = new int[3];
        final int xDimension, yDimension;
        MonsterData monster;

        ShapeRecord(int num, byte[] attributes, byte[] dimensions, byte[] weights) {
            this.num = num;
            for (int i = 0; i < 3; i++) {
                int p = num * 3 + i;
                tfa[i] = p < attributes.length ? attributes[p] & 255 : 0;
            }
            dims[0] = 1 + (tfa[2] & 7);
            dims[1] = 1 + ((tfa[2] >> 3) & 7);
            dims[2] = tfa[0] >> 5;
            int p = (num - 150) * 2;
            xDimension = p >= 0 && p < dimensions.length ? dimensions[p] & 255 : 0;
            yDimension = p >= 0 && p + 1 < dimensions.length ? dimensions[p + 1] & 255 : 0;
            if (num * 2 + 1 < weights.length) {
                weight = weights[num * 2] & 255;
                volume = weights[num * 2 + 1] & 255;
            }
        }

        boolean isAnimated() {
            return (tfa[0] & (1 << 2)) != 0;
        }

        boolean isSolid() {
            return (tfa[0] & (1 << 3)) != 0;
        }

        boolean isWater() {
            return (tfa[0] & (1 << 4)) != 0;
        }

        boolean isField() {
            return (tfa[1] & (1 << 4)) != 0;
        }

        boolean isDoor() {
            return (tfa[1] & (1 << 5)) != 0;
        }

        boolean isNotSelectable() {
            return (tfa[1] & (1 << 7)) != 0;
        }

        boolean isLightSource() {
            return (tfa[2] & (1 << 6)) != 0;
        }

        boolean isTranslucent() {
            return (tfa[2] & (1 << 7)) != 0;
        }

        public ShapeClass getShapeClass() {
            return ShapeClass.fromId(tfa[1] & 15);
        }

        public boolean isBuilding() {
            return getShapeClass() == ShapeClass.BUILDING;
        }

        public boolean isNpc() {
            ShapeClass c = getShapeClass();
            return c == ShapeClass.HUMAN || c == ShapeClass.MONSTER;
        }

        public int get3dXtiles(int framenum) {
            return dims[(framenum >> 5) & 1];
        }

        public int get3dYtiles(int framenum) {
            return dims[1 ^ ((framenum >> 5) & 1)];
        }

        public int get3dHeight() {
            return dims[2];
        }

        // Some mod actors have flat TFA data. Treat them as standing humans.
        int actorHeight() {
            return get3dHeight() == 0 ? NavigationMap.HEIGHT : get3dHeight();
        }
    }

    static final class Frame {

        static final Frame EMPTY = new Frame(0, 0, 0, 0, false);
        final int width, height, left, above;
        final boolean tile;
        final int[] pixels;
        final byte[] indices;

        Frame(int width, int height, int left, int above, boolean tile) {
            this.width = width;
            this.height = height;
            this.left = left;
            this.above = above;
            this.tile = tile;
            pixels = new int[Math.multiplyExact(width, height)];
            indices = new byte[pixels.length];
        }

        void draw(int[] screen, int stride, int x, int y) {
            draw(screen, stride, x, y, null);
        }

        void draw(int[] screen, int stride, int x, int y, int[] palette) {
            int rows = Math.min(height, screen.length / stride - y);
            int cols = Math.min(width, stride - x);
            for (int j = Math.max(0, -y); j < rows; j++) {
                for (int i = Math.max(0, -x); i < cols; i++) {
                    int color = pixels[j * width + i];
                    if (color != 0) {
                        screen[(y + j) * stride + x + i] = palette == null ? color : palette[indices[j * width + i] & 255];
                    }
                }
            }
        }
    }
}
