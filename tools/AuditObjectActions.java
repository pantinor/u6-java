package ultima6;

import java.io.IOException;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/** Inspect fresh map registries without moving, taking or using any items. */
public final class AuditObjectActions {
    private static final class Counts {
        final int[] placed = new int[WorldMap.values().length];
        final TreeSet<ItemInteraction.Action> actions = new TreeSet<>();
        final Map<Integer, Integer> frames = new TreeMap<>();
        int contained, actionable;
        String example = "-";
    }

    public static void main(String[] args) throws IOException {
        Map<Integer, Counts> shapes = new TreeMap<>();
        for (String arg : args) shapes.put(Integer.parseInt(arg), new Counts());
        ShapeArchive art = new ShapeArchive();
        for (WorldMap map : WorldMap.values()) {
            try (GameData game = GameDataLoader.load(art, map)) {
                ItemInteraction use = new ItemInteraction(game);
                for (int id = 1; id <= game.objectCount(); id++) {
                    var item = game.object(id);
                    Counts c = shapes.get(item.shapeIndex);
                    if (c == null || item.hidden || item instanceof NpcLoader.Npc) continue;
                    if (item.currentChunk != null) {
                        c.placed[map.id]++;
                        if (use.actionable(item)) c.actionable++;
                        if (c.example.equals("-")) c.example = map.label + " " + item.x + "," + item.y;
                    } else if (item.owner != null && Inventory.root(item).currentChunk != null) {
                        c.contained++;
                    } else continue;
                    c.frames.merge(item.frameIndex, 1, Integer::sum);
                    c.actions.add(use.action(game.inventory, item, false, true));
                }
            }
        }
        System.out.println("| Shape | Britannia | D1 | D2 | Gargoyle | Contained | Actionable | First placement | Explicit inventory dispatch | Frames |");
        System.out.println("| --- | ---: | ---: | ---: | ---: | ---: | ---: | --- | --- | --- |");
        shapes.forEach((id, c) -> System.out.printf("| %d | %d | %d | %d | %d | %d | %d | %s | %s | %s |%n",
                id, c.placed[0], c.placed[1], c.placed[2], c.placed[3], c.contained, c.actionable,
                c.example, c.actions, c.frames));
    }
}
