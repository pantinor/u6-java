package ultima6;

import java.util.HashMap;
import java.util.Map;
import static ultima6.GameData.SIZE;

/**
 * Collision columns are immutable once published to pathfinding workers.
 */
final class NavigationMap {

    static final int SIDE = SIZE / 16;
    static final int HEIGHT = 4;

    static int chunk(int x, int y) {
        return (y >>> 4) * SIDE + (x >>> 4);
    }

    static int cell(int x, int y) {
        return (y & 15) * 16 + (x & 15);
    }

    static boolean inside(int x, int y) {
        return x >= 0 && y >= 0 && x < SIZE && y < SIZE;
    }

    record Swing(int x, int y, int width, int depth) {

        boolean covers(int fromX, int fromY) {
            return fromX <= x && fromX > x - width && fromY <= y && fromY > y - depth;
        }
    }

    static final class Terrain {

        // Each bit represents one lift. Solid volume and support are independent.
        final int[] solid = new int[256], floors = new int[256], ceilings = new int[256];
        final Map<Integer, Swing> doors = new HashMap<>();
        private int[] closed;

        void door(int cell, int lift, int height, Swing swing) {
            if (closed == null) {
                closed = new int[256];
            }
            int volume = ((1 << height) - 1) << lift;
            closed[cell] |= volume;
            if (doors.putIfAbsent(cell + 256 * lift, swing) != null) {
                solid[cell] |= volume;
            }
        }

        boolean blockedByDoor(int cell, int lift, boolean mayOpen) {
            if (closed == null || (closed[cell] & (15 << lift)) == 0) {
                return false;
            }
            return !mayOpen || !doors.containsKey(cell + 256 * lift);
        }
    }

    private final Terrain[] chunks;
    private final Map<Integer, Integer> occupied = new HashMap<>();
    private final boolean allowDoors;
    private final int preferredZ;

    NavigationMap(Terrain[] chunks, boolean allowDoors, int preferredZ) {
        this.chunks = chunks;
        this.allowDoors = allowDoors;
        this.preferredZ = preferredZ;
    }

    void occupy(int x, int y, int z) {
        occupied.merge(y * SIZE + x, 15 << z, (a, b) -> a | b);
    }

    int floor(int x, int y, int from) {
        if (!inside(x, y)) {
            return -1;
        }
        var t = chunks[chunk(x, y)];
        int i = cell(x, y);
        int floors = t.floors[i];
        if (floors == 0) {
            return -1;
        }
        int lower = floors & (int) ((2L << from) - 1);
        int low = 31 - Integer.numberOfLeadingZeros(lower);
        int high = Integer.numberOfTrailingZeros(floors & ~lower);
        if (low < 0 || high < 32 && high - from < from - low) {
            return high;
        }
        return low;
    }

    int standing(int x, int y, int from, boolean doors) {
        if (!inside(x, y)) {
            return -1;
        }
        Terrain t = chunks[chunk(x, y)];
        int i = cell(x, y);
        int levels = t.floors[i];
        if (levels == 0) {
            return -1;
        }
        int blocked = t.solid[i] | occupied.getOrDefault(y * SIZE + x, 0);
        int best = -1;
        while (levels != 0) {
            int z = Integer.numberOfTrailingZeros(levels);
            levels &= levels - 1;
            if (Math.abs(z - from) >= HEIGHT || (blocked & (15 << z)) != 0) {
                continue;
            }
            if (t.blockedByDoor(i, z, doors)) {
                continue;
            }
            if (best < 0 || Math.abs(from - z) < Math.abs(from - best)) {
                best = z;
            }
        }
        return best;
    }

    int walkingLift(int x, int y, Direction d) {
        return walkingLift(x, y, Math.max(0, floor(x, y, preferredZ)), d);
    }

    int walkingLift(int x, int y, int from, Direction d) {
        int nx = x + d.dx, ny = y + d.dy;
        boolean diagonal = d.dx != 0 && d.dy != 0;
        int z = standing(nx, ny, from, allowDoors && !diagonal);
        if (z < 0 || Math.abs(z - from) > 1) {
            return -1;
        }
        if (diagonal) {
            int a = standing(nx, y, from, false), b = standing(x, ny, from, false);
            if (a < 0 || b < 0 || Math.abs(a - from) > 1 || Math.abs(b - from) > 1) {
                return -1;
            }
        } else if (allowDoors) {
            var swing = chunks[chunk(nx, ny)].doors.get(cell(nx, ny) + 256 * z);
            if (swing != null && swing.covers(x, y)) {
                return -1;
            }
        }
        return z;
    }
}
