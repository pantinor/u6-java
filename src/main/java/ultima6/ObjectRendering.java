package ultima6;

import com.badlogic.gdx.math.Rectangle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import static ultima6.GameData.*;

final class ObjectRendering {

    private final GameData game;
    private final U7MapRenderer camera;

    private record Phase(int tick, int frame) {

    }
    private final java.util.Map<ObjectEntry, Phase> phases = new java.util.IdentityHashMap<>();
    private final java.util.Random waterRandom = new java.util.Random(7);
    private double elapsed;
    private int tick;

    int waterTick() {
        return (int) (elapsed * 10);
    }

    boolean advance(float delta) {
        elapsed += delta;
        int next = (int) (elapsed * 5);
        if (next == tick) {
            return false;
        }
        tick = next;
        return true;
    }

    Frame frameFor(ObjectEntry item) {
        int id = item.shapeIndex, frame = item.frameIndex;
        var info = game.records.get(id);
        var animation = ShapeInfo.getAnimation(id);
        // Exult's 100 ms clock keeps adjacent surf sprites synchronized.
        int clock = info.isWater() ? waterTick() : tick;
        if (clock == 0 || item instanceof NpcLoader.Npc || info.isDoor()
                || animation == null && !info.isAnimated()) {
            return game.art.frame(id, frame);
        }
        int available = Math.min(32, game.art.frameCount(id));
        int count = animation == null || animation.frameCount() < 1 ? available : animation.frameCount();
        int base = (frame & 31) / Math.max(1, count) * count;
        count = Math.min(count, available - base);
        if (count < 2) {
            return game.art.frame(id, frame);
        }
        int t = clock / (animation == null ? 1 : animation.frameDelay());
        int start = (frame & 31) - base;
        int phase = (start + t) % count;
        if (animation != null) {
            switch (animation.mode()) {
                case NON_LOOPING ->
                    phase = Math.min(count - 1, start + t);
                case HOURLY ->
                    phase = game.simulation.gameMinutes() / 60 % count;
                case RANDOM ->
                    phase = Math.floorMod(Integer.rotateLeft(item.objectId ^ t * 65537, 7), count);
                case LOOP -> {
                    int cycle = Math.min(count, animation.recycleFrames());
                    if (animation.advancePercent() < 100) {
                        Phase previous = phases.get(item);
                        if (previous != null && previous.tick == t) {
                            return game.art.frame(id, (frame & 32) | (base + previous.frame));
                        }
                        int last = previous == null ? start : previous.frame;
                        if (info.isWater()) {
                            int steps = previous == null ? 1 : Math.min(10, t - previous.tick);
                            phase = last;
                            for (int i = 0; i < steps; i++) {
                                if (phase != 0 || waterRandom.nextInt(100) < animation.advancePercent()) {
                                    phase = (phase + 1) % count;
                                }
                            }
                        } else {
                            int roll = Math.floorMod((item.objectId * 31 + t) * 1103515245, 100);
                            phase = last == 0 && roll >= animation.advancePercent() ? 0 : (last + 1) % count;
                        }
                        phases.put(item, new Phase(t, phase));
                    } else if (cycle > 0 && start + t >= count) {
                        phase = count - cycle + (start + t - count) % cycle;
                    }
                }
                default -> {
                }
            }
        }
        return game.art.frame(id, (frame & 32) | (base + phase));
    }

    ObjectRendering(GameData game, U7MapRenderer camera) {
        this.game = game;
        this.camera = camera;
    }

    int left(int x, int z, Frame frame) {
        return WIDTH / 2 + (x - camera.centerX()) * 8 + 4 - frame.left - z * 4 + camera.shift;
    }

    int top(int y, int z, Frame frame) {
        return HEIGHT / 2 + (y - camera.centerY()) * 8 + 4 - frame.above - z * 4 + camera.shift;
    }

    void orderObjects(List<ObjectEntry> objects) {
        List<OrderingInfo> infos = new ArrayList<>();
        for (ObjectEntry object : objects) {
            Frame frame = frameFor(object);
            int x = left(object.x, object.z, frame), y = top(object.y, object.z, frame);
            if (x < WIDTH && x + frame.width > 0 && y < HEIGHT && y + frame.height > 0) {
                infos.add(new OrderingInfo(object, frame, x, y));
            }
        }
        infos.sort(Comparator.comparingInt((OrderingInfo info) -> info.tx / 16 + info.ty / 16)
                .thenComparingInt(info -> info.tx / 16)
                .thenComparingInt(info -> info.ty).thenComparingInt(info -> info.tx)
                .thenComparingInt(info -> info.object.z));
        objects.clear();
        List<OrderingInfo> nonflat = new ArrayList<>();
        for (OrderingInfo info : infos) {
            if (info.object.z == 0 && info.zsize == 0) {
                objects.add(info.object);
            } else {
                nonflat.add(info);
            }
        }
        for (int i = 0; i < nonflat.size(); i++) {
            OrderingInfo a = nonflat.get(i);
            for (int j = i + 1; j < nonflat.size(); j++) {
                OrderingInfo b = nonflat.get(j);
                int order = compare(a, b);
                if (order < 0) {
                    b.dependencies.add(a);
                } else if (order > 0) {
                    a.dependencies.add(b);
                }
            }
        }
        for (OrderingInfo info : nonflat) {
            appendDependencies(info, objects);
        }
    }

    private static void appendDependencies(OrderingInfo info, List<ObjectEntry> objects) {
        if (info.visited) {
            return;
        }
        info.visited = true;
        for (OrderingInfo prerequisite : info.dependencies) {
            appendDependencies(prerequisite, objects);
        }
        objects.add(info.object);
    }

    private final class OrderingInfo {

        final ObjectEntry object;
        final List<OrderingInfo> dependencies = new ArrayList<>();
        boolean visited;
        final ShapeRecord record;
        final Rectangle area;
        final int tx, ty, xmin, ymin, zmin, zmax, zsize;

        OrderingInfo(ObjectEntry object, Frame frame, int left, int top) {
            this.object = object;
            record = game.records.get(object.shapeIndex);
            tx = object.x;
            ty = object.y;
            xmin = tx - record.get3dXtiles(object.frameIndex) + 1;
            ymin = ty - record.get3dYtiles(object.frameIndex) + 1;
            zsize = object instanceof NpcLoader.Npc ? record.actorHeight() : record.get3dHeight();
            zmin = object.z - (zsize == 0 ? 1 : 0);
            zmax = object.z + zsize - 1;
            area = new Rectangle(left, top, frame.width, frame.height);
        }
    }

    private static int compareRange(int minA, int maxA, int minB, int maxB) {
        if (maxA < minB) {
            return -1;
        }
        if (maxB < minA) {
            return 1;
        }
        int startOrder = Integer.compare(minA, minB);
        return startOrder != 0 ? startOrder : Integer.compare(maxB, maxA);
    }

    private static boolean overlaps(int minA, int maxA, int minB, int maxB) {
        return minA <= maxB && minB <= maxA;
    }

    private static boolean coversSleeper(ObjectEntry bed, ObjectEntry actor) {
        return (bed.shapeIndex == 696 || bed.shapeIndex == 1011)
                && bed.frameIndex >= 4 && bed.frameIndex <= 16 && bed.frameIndex % 2 == 0
                && actor instanceof NpcLoader.Npc && (actor.frameIndex & 15) == 13;
    }

    private static int compare(OrderingInfo a, OrderingInfo b) {
        if (!a.area.overlaps(b.area)) {
            return 0;
        }
        if (a.tx == b.tx && a.ty == b.ty && a.zmin == b.zmin) {
            if (coversSleeper(a.object, b.object)) {
                return 1;
            }
            if (coversSleeper(b.object, a.object)) {
                return -1;
            }
        }
        int x = compareRange(a.xmin, a.tx, b.xmin, b.tx);
        int y = compareRange(a.ymin, a.ty, b.ymin, b.ty);
        int z = compareRange(a.zmin, a.zmax, b.zmin, b.zmax);
        boolean xover = overlaps(a.xmin, a.tx, b.xmin, b.tx);
        boolean yover = overlaps(a.ymin, a.ty, b.ymin, b.ty);
        boolean zover = overlaps(a.zmin, a.zmax, b.zmin, b.zmax);
        if (x == 0 && y == 0 && z == 0) {
            if (a.area.width < b.area.width && a.area.height < b.area.height) {
                return -1;
            }
            return a.area.width > b.area.width && a.area.height > b.area.height ? 1 : 0;
        }
        if (xover && yover && zover) {
            if (a.zsize == 0 || b.zsize == 0) {
                return Integer.compare(a.zsize, b.zsize);
            }
            if (a.object.z == b.object.z) {
                if (a.zsize - b.zsize > 1 && a.tx >= b.tx && a.ty >= b.ty) {
                    return 1;
                }
                if (b.zsize - a.zsize > 1 && b.tx >= a.tx && b.ty >= a.ty) {
                    return -1;
                }
            }
        }
        if (x >= 0 && y >= 0 && z >= 0) {
            return 1;
        }
        if (x <= 0 && y <= 0 && z <= 0) {
            return -1;
        }
        if (yover) {
            if (xover) {
                return z;
            }
            if (zover || z == 0 || x == z) {
                return x;
            }
            if (a.zmax / 5 < b.zmin / 5 && Shapes.isOccluder(b.record.num)) {
                return -1;
            }
            return b.zmax / 5 < a.zmin / 5 && Shapes.isOccluder(a.record.num) ? 1 : 0;
        }
        if (xover) {
            return zover || z == 0 || y == z ? y : 0;
        }
        if (x == -1 && y == -1) {
            return zover || z <= 0 ? -1 : 0;
        }
        if (x == 1 && y == 1) {
            if (zover || z >= 0) {
                return 1;
            }
            return a.zmax / 5 < b.zmin / 5 ? -1 : 0;
        }
        return 0;
    }
}
