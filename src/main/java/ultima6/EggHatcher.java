package ultima6;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import ultima6.GameData.ObjectEntry;
import static ultima6.Usecode.*;

/** Evaluate entry edges after a successful player step, never on a render. */
final class EggHatcher {
    private static final int NIGHT = 0x80, ONCE = 0x100, HATCHED = 0x200, RESET = 0x8000;
    private final GameData game;
    private final Set<ObjectEntry> spent = Collections.newSetFromMap(new IdentityHashMap<>());
    private String notice;

    EggHatcher(GameData game) {
        this.game = game;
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
                String message = trigger(o);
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
            return nearest != null && game.travelTo(destination, nearest.x, nearest.y, nearest.z);
        }
        int region = e.data1 >>> 8;
        return game.travelTo(destination, region % 12 * 256 + (e.data2 & 255),
                region / 12 * 256 + (e.data2 >>> 8), e.data3 & 255);
    }

    private static final int[] BARRIER_FLAGS = {SWITCH_CONTROL, SWITCH_BASEMENT, SWITCH_TOMBKINGS};
    private static final String[] DUNGEONS = {
        "the Dungeon of Deceit", "the Dungeon of Despise", "the Dungeon of Destard", "Hythloth",
        "the Dungeon of Shame", "the Spider Cave", "the Swamp Cave", "the Cyclops Cave",
        "the Dungeon of Wrong", "the Dungeon of Covetous", "Buccaneer's Cave", "Heroes Hole"
    };

    private List<ObjectEntry> nearby(ObjectEntry source, int shape, int radius) {
        var items = new ArrayList<ObjectEntry>();
        for (int cy = Math.max(0, source.y - radius) / 16; cy <= Math.min(GameData.SIZE - 1, source.y + radius) / 16; cy++) {
            for (int cx = Math.max(0, source.x - radius) / 16; cx <= Math.min(GameData.SIZE - 1, source.x + radius) / 16; cx++) {
                for (var item : game.chunkAt(cx * 16, cy * 16).objects) {
                    if (item.hidden || item.shapeIndex != shape) continue;
                    int distance = Math.max(Math.abs(item.x - source.x), Math.abs(item.y - source.y));
                    if (distance <= radius) items.add(item);
                }
            }
        }
        return items;
    }

    private ObjectEntry nearest(ObjectEntry source, int shape, int radius) {
        return nearby(source, shape, radius).stream().min(java.util.Comparator.comparingInt(
                item -> Math.max(Math.abs(item.x - source.x), Math.abs(item.y - source.y)))).orElse(null);
    }

    // Return null for an unhandled event, so the trigger remains available.
    private String trigger(ObjectEntry source) {
        int function = source.egg.data2;
        switch (function) {
            case 3008:
                if (source.quality == 12) {
                    game.usecode.setFlag(FOUND_CONTROL);
                    game.usecode.setFlag(FOUND_PASSION);
                    game.usecode.setFlag(FOUND_DILIGENCE);
                    game.usecode.setFlag(FOUND_SLAB);
                    return "I don't think we're in Britannia anymore.";
                }
                if (!game.members.contains(game.npcs.get(3)) || source.quality >= DUNGEONS.length) return null;
                return "Shamino says, \"This is " + DUNGEONS[source.quality] + ".\"";
            case 3021:
                if (game.usecode.flag(BOOKS_ARE_RANDOMIZED)) return null;
                // The Lycaeum occupies nine chunks across. Select two distinct copies.
                var books = nearby(source, 642, 72);
                if (books.size() < 2) return null;
                Collections.shuffle(books);
                books.get(0).quality = 6;
                books.get(1).quality = 29;
                game.usecode.setFlag(BOOKS_ARE_RANDOMIZED);
                return "";
            case 3031: case 3033:
                var lever = nearest(source, 787, 20);
                if (lever == null || lever.frameIndex != 2) return null;
                game.usecode.setFlag(function == 3031 ? SWITCH_WRONG : SWITCH_WRONG_2);
                return "You hear a click.";
            case 3030: case 3034:
                if (!game.usecode.flag(function == 3030 ? SWITCH_WRONG : SWITCH_WRONG_2)) return null;
                var wall = nearest(source, 828, 25);
                if (wall == null) return null;
                new ItemInteraction(game).change(wall, 845, wall.frameIndex);
                return "A hidden passage opens.";
            case 3037: case 3045:
                int flag = function == 3037 ? SWITCH_CONTROL : SWITCH_TOMBKINGS;
                if (game.usecode.flag(flag) || nearby(game.avatar, 788, 30).stream()
                        .noneMatch(control -> control.frameIndex == 0)) return null;
                game.usecode.setFlag(flag);
                return "The mechanism clicks.";
            case 3038:
                boolean removed = false;
                for (var barrier : nearby(source, 1146, 30)) {
                    // Control, basement and Tomb of Kings use qualities 0, 1 and 2.
                    if (barrier.quality >= BARRIER_FLAGS.length || !game.usecode.flag(BARRIER_FLAGS[barrier.quality])) continue;
                    game.collision.remove(barrier);
                    barrier.hidden = true;
                    removed = true;
                }
                return removed ? "The barrier vanishes." : null;
            case 3039:
                game.usecode.setFlag(TOLD_ABOUT_CUBE);
                return "";
            default:
                return null;
        }
    }
}
