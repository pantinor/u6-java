package ultima6;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.EnumMap;
import java.util.Map;
import ultima6.GameData.Region;
import static ultima6.GameData.REGIONS_PER_AXIS;

/** Map-local objects stay in their original chunks. Actors and inventory retain session identity. */
final class WorldTransition {
    private record Area(Region[][] regions, WorldCollision collision) {}
    private final GameData game;
    private final Map<WorldMap, Area> visited = new EnumMap<>(WorldMap.class);
    private Map<String, ByteBuffer> save;

    WorldTransition(GameData game) { this.game = game; }

    void initialize(Map<String, ByteBuffer> save) {
        this.save = Map.copyOf(save);
        visited.put(game.worldMap, new Area(game.regions, game.collision));
    }

    private void select(WorldMap map, Area area) {
        game.worldMap = map;
        game.regions = area.regions;
        game.collision = area.collision;
    }

    private void leaveResidents() {
        for (var n : game.npcs) {
            if (n.currentChunk != null && !game.members.contains(n)) {
                n.currentChunk.objects.remove(n);
                n.currentChunk = null;
            }
        }
    }

    boolean to(WorldMap map, int x, int y, int z) {
        if (map == null || !NavigationMap.inside(x, y) || z < 0 || z >= 28) return false;
        WorldMap previous = game.worldMap;
        if (map == previous) return game.land(x, y, z);
        int checkpoint = game.objectCount();
        boolean complete = false;
        leaveResidents();
        try {
            Area area = visited.get(map);
            if (area == null) {
                area = new Area(new Region[REGIONS_PER_AXIS][REGIONS_PER_AXIS], new WorldCollision(game));
                select(map, area);
                GameDataLoader.loadArea(game, save);
            } else {
                select(map, area);
            }
            NpcLoader.populateResidents(game);
            if (!game.land(x, y, z)) return false;
            visited.put(map, area);
            complete = true;
            game.simulation.arrived();
            return true;
        } catch (IOException invalid) {
            throw new java.io.UncheckedIOException("Cannot load " + map.archive, invalid);
        } finally {
            if (!complete) {
                leaveResidents();
                game.discardAfter(checkpoint);
                select(previous, visited.get(previous));
                try {
                    NpcLoader.populateResidents(game);
                } catch (IOException impossible) {
                    throw new java.io.UncheckedIOException(impossible);
                }
            }
        }
    }
}
