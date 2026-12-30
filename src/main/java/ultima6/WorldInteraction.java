package ultima6;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ultima6.GameData.ObjectEntry;

/** Java handlers for proximity functions used by the mod's IREG records. */
final class WorldInteraction {
    private final GameData game;
    private static final String[] DUNGEONS = {
        "the Dungeon of Deceit", "the Dungeon of Despise", "the Dungeon of Destard", "Hythloth",
        "the Dungeon of Shame", "the Spider Cave", "the Swamp Cave", "the Cyclops Cave",
        "the Dungeon of Wrong", "the Dungeon of Covetous", "Buccaneer's Cave", "Heroes Hole"
    };

    WorldInteraction(GameData game) { this.game = game; }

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
    String trigger(ObjectEntry source) {
        int function = source.egg.data2;
        switch (function) {
            case 3008:
                if (source.quality == 12) {
                    for (int flag = 1414; flag <= 1417; flag++) game.usecode.setFlag(flag);
                    return "I don't think we're in Britannia anymore.";
                }
                if (!game.members.contains(game.npcs.get(3)) || source.quality >= DUNGEONS.length) return null;
                return "Shamino says, \"This is " + DUNGEONS[source.quality] + ".\"";
            case 3021:
                if (game.usecode.flag(1190)) return null;
                // The Lycaeum occupies nine chunks across. Select two distinct copies.
                var books = nearby(source, 642, 72);
                if (books.size() < 2) return null;
                Collections.shuffle(books);
                books.get(0).quality = 6;
                books.get(1).quality = 29;
                game.usecode.setFlag(1190);
                return "";
            case 3031: case 3033:
                var lever = nearest(source, 787, 20);
                if (lever == null || lever.frameIndex != 2) return null;
                game.usecode.setFlag(function == 3031 ? 1350 : 1351);
                return "You hear a click.";
            case 3030: case 3034:
                if (!game.usecode.flag(function == 3030 ? 1350 : 1351)) return null;
                var wall = nearest(source, 828, 25);
                if (wall == null) return null;
                new ItemInteraction(game).change(wall, 845, wall.frameIndex);
                return "A hidden passage opens.";
            case 3037: case 3045:
                int flag = function == 3037 ? 1352 : 1354;
                if (game.usecode.flag(flag) || nearby(game.avatar, 788, 30).stream()
                        .noneMatch(control -> control.frameIndex == 0)) return null;
                game.usecode.setFlag(flag);
                return "The mechanism clicks.";
            case 3038:
                boolean removed = false;
                for (var barrier : nearby(source, 1146, 30)) {
                    // Control, basement and Tomb of Kings use qualities 0, 1 and 2.
                    if (barrier.quality > 2 || !game.usecode.flag(1352 + barrier.quality)) continue;
                    game.collision.remove(barrier);
                    barrier.hidden = true;
                    removed = true;
                }
                return removed ? "The barrier vanishes." : null;
            case 3039:
                game.usecode.setFlag(1036);
                return "";
            default:
                return null;
        }
    }
}
