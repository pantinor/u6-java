package ultima6;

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

    private ObjectEntry nearest(ObjectEntry source, int shape, int radius) {
        ObjectEntry nearest = null;
        int best = radius + 1;
        for (int cy = Math.max(0, source.y - radius) / 16; cy <= Math.min(GameData.SIZE - 1, source.y + radius) / 16; cy++) {
            for (int cx = Math.max(0, source.x - radius) / 16; cx <= Math.min(GameData.SIZE - 1, source.x + radius) / 16; cx++) {
                for (var item : game.chunkAt(cx * 16, cy * 16).objects) {
                    if (item.hidden || item.shapeIndex != shape) continue;
                    int distance = Math.max(Math.abs(item.x - source.x), Math.abs(item.y - source.y));
                    if (distance < best) {
                        nearest = item;
                        best = distance;
                    }
                }
            }
        }
        return nearest;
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
            case 3037:
                var control = nearest(source, 1143, 30);
                if (control == null || control.frameIndex != 0) return null;
                game.usecode.setFlag(1352);
                return "The mechanism clicks.";
            case 3038:
                if (!game.usecode.flag(1352)) return null;
                var barrier = nearest(source, 1146, 30);
                if (barrier == null || barrier.quality != 0) return null;
                game.collision.remove(barrier);
                barrier.hidden = true;
                return "The barrier vanishes.";
            case 3039:
                game.usecode.setFlag(1036);
                return "";
            default:
                return null;
        }
    }
}
