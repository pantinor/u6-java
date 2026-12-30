package ultima6;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import ultima6.GameData.ObjectEntry;

/** Evaluate entry edges after a successful player step, never on a render. */
final class EggHatcher {
    private static final int NIGHT = 0x80, ONCE = 0x100, HATCHED = 0x200, RESET = 0x8000;
    private final GameData game;
    private final Set<ObjectEntry> spent = Collections.newSetFromMap(new IdentityHashMap<>());
    private final WorldInteraction events;
    private String notice;

    EggHatcher(GameData game) {
        this.game = game;
        events = new WorldInteraction(game);
    }

    String notice() {
        String result = notice;
        notice = null;
        return result;
    }

    boolean moved(int oldX, int oldY, int oldZ) {
        return evaluate(oldX, oldY, oldZ, false);
    }

    void arrived() {
        // Activate area scripts on load without bouncing through a return portal.
        evaluate(-100, -100, 0, true);
    }

    private boolean evaluate(int oldX, int oldY, int oldZ, boolean arrival) {
        var a = game.avatar;
        var matches = new ArrayList<ObjectEntry>();
        for (int cy = Math.max(0, a.y - 32) / 16; cy <= Math.min(GameData.SIZE - 1, a.y + 32) / 16; cy++) {
            for (int cx = Math.max(0, a.x - 32) / 16; cx <= Math.min(GameData.SIZE - 1, a.x + 32) / 16; cx++) {
                for (var o : game.chunkAt(cx * 16, cy * 16).objects) {
                    if (o.egg == null || spent.contains(o)) continue;
                    if (arrival && (o.egg.type() != 5 || o.egg.criteria() != 0)) continue;
                    if (triggered(o, oldX, oldY, oldZ)) matches.add(o);
                }
            }
        }
        for (var o : matches) {
            var egg = o.egg;
            int bits = egg.typeWord;
            if ((bits & HATCHED) != 0 && (bits & RESET) == 0) continue;
            int hour = game.simulation.gameMinutes() / 60 % 24;
            if ((bits & NIGHT) != 0 && hour >= 5 && hour < 21) continue;
            if (egg.probability <= ThreadLocalRandom.current().nextInt(100)) continue;
            boolean moved = egg.type() == 7 || egg.type() == 11;
            if (moved) {
                if (!teleport(o)) continue;
            } else if (egg.type() == 5) {
                String message = events.trigger(o);
                if (message == null) continue;
                if (!message.isEmpty()) notice = message;
            } else continue;
            if ((bits & ONCE) != 0 || !moved && (bits & RESET) == 0) spent.add(o);
            if (moved) return true;
        }
        return false;
    }

    private boolean triggered(ObjectEntry o, int oldX, int oldY, int oldZ) {
        var a = game.avatar;
        var e = o.egg;
        int radius = e.typeWord >>> 10 & 31;
        int before = Math.max(Math.abs(oldX - o.x), Math.abs(oldY - o.y));
        int now = Math.max(Math.abs(a.x - o.x), Math.abs(a.y - o.y));
        int height = e.type() == 7 || e.type() == 11 ? 1 : 2;
        return switch (e.criteria()) {
            case 0 -> now <= 31 && before > 31;
            case 1, 2 -> now <= radius && Math.abs(a.z - o.z) < height
                    && (before > radius || Math.abs(oldZ - o.z) >= height);
            case 3 -> before <= radius && now > radius;
            case 4, 5 -> onPad(o, a.x, a.y, a.z) && !onPad(o, oldX, oldY, oldZ);
            default -> false;
        };
    }

    private boolean onPad(ObjectEntry o, int x, int y, int z) {
        var r = game.records.get(o.shapeIndex);
        return o.z == z && x <= o.x && y <= o.y && x > o.x - r.get3dXtiles(o.frameIndex)
                && y > o.y - r.get3dYtiles(o.frameIndex);
    }

    boolean teleport(ObjectEntry o) {
        var e = o.egg;
        int link = e.data1 & 255;
        WorldMap destination = game.worldMap;
        if (e.type() == 11) {
            destination = WorldMap.fromId(link);
            if (destination == null) return false;
        } else if (link != 255) {
            ObjectEntry nearest = null;
            int best = 257;
            for (int cy = Math.max(0, o.y - 256) / 16; cy <= Math.min(GameData.SIZE - 1, o.y + 256) / 16; cy++) {
                for (int cx = Math.max(0, o.x - 256) / 16; cx <= Math.min(GameData.SIZE - 1, o.x + 256) / 16; cx++) {
                    for (var marker : game.chunkAt(cx * 16, cy * 16).objects) {
                        if (marker == o || marker.shapeIndex != 275 || marker.frameIndex != 6 || marker.quality != link) continue;
                        int distance = Math.max(Math.abs(o.x - marker.x), Math.abs(o.y - marker.y));
                        if (distance < best) {
                            best = distance;
                            nearest = marker;
                        }
                    }
                }
            }
            return nearest != null && game.travel.to(destination, nearest.x, nearest.y, nearest.z);
        }
        int region = e.data1 >>> 8;
        return game.travel.to(destination, region % 12 * 256 + (e.data2 & 255),
                region / 12 * 256 + (e.data2 >>> 8), e.data3 & 255);
    }
}
