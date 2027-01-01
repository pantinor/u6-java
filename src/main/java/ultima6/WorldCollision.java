package ultima6;

import java.util.HashMap;
import java.util.Map;
import java.util.BitSet;
import ultima6.GameData.ObjectEntry;
import ultima6.NpcLoader.Npc;
import static ultima6.NavigationMap.*;

final class WorldCollision {

    static final int GRAB_RANGE = 5;
    private final GameData game;
    private final Terrain[] chunks = new Terrain[SIDE * SIDE];
    private final BitSet dirty = new BitSet(chunks.length);
    private final Map<Integer, Terrain> templates = new HashMap<>();
    private Terrain[] published;

    WorldCollision(GameData game) {
        this.game = game;
        dirty.set(0, chunks.length);
    }

    void index(ObjectEntry item) {
        var info = game.records.get(item.shapeIndex);
        int left = Math.max(0, item.x - info.get3dXtiles(item.frameIndex) + 1);
        int top = Math.max(0, item.y - info.get3dYtiles(item.frameIndex) + 1);
        for (int cy = top / 16; cy <= item.y / 16; cy++) {
            dirty.set(cy * SIDE + left / 16, cy * SIDE + item.x / 16 + 1);
        }
        published = null;
    }

    void remove(ObjectEntry item) {
        index(item);
    }

    private Terrain terrain(int x, int y) {
        int id = chunk(x, y);
        if (dirty.get(id)) {
            chunks[id] = build(x & ~15, y & ~15);
            dirty.clear(id);
        }
        return chunks[id];
    }

    private Terrain build(int x, int y) {
        var home = game.chunkAt(x, y);
        Terrain base = templates.computeIfAbsent(home.id, key -> {
            Terrain result = new Terrain();
            for (int i = 0; i < 256; i++) {
                var r = game.records.get(home.shapes[i].shapeIndex);
                if (!r.isWater() && !r.isSolid()) {
                    result.floors[i] = 1;
                }
            }
            return result;
        });
        Terrain t = base;
        for (int oy = y; oy <= y + 16 && oy < GameData.SIZE; oy += 16) {
            for (int ox = x; ox <= x + 16 && ox < GameData.SIZE; ox += 16) {
                for (var o : game.chunkAt(ox, oy).objects) {
                    // Parked raft artwork extends over the shore. Keep the underlying water and land collision.
                    if (o.hidden || o instanceof Npc || o.z >= 28 || game.usecode.items.isGate(o)
                            || game.travel.buried(o) || o.shapeIndex == 1241) {
                        continue;
                    }
                    var info = game.records.get(o.shapeIndex);
                    int h = info.get3dHeight();
                    boolean surface = Shapes.isSurface(o.shapeIndex);
                    boolean ceiling = Shapes.isDungeonCeiling(o.shapeIndex) || ShapeInfo.isMountainTop(o.shapeIndex);
                    if (!surface && !ceiling && (!info.isSolid() || h == 0)) {
                        continue;
                    }
                    if (info.isDoor() && (o.frameIndex & 3) == 1) {
                        continue;
                    }
                    int left = Math.max(x, o.x - info.get3dXtiles(o.frameIndex) + 1);
                    int top = Math.max(y, o.y - info.get3dYtiles(o.frameIndex) + 1);
                    if (left >= x + 16 || top >= y + 16) {
                        continue;
                    }
                    if (t == base) {
                        t = new Terrain();
                        System.arraycopy(base.floors, 0, t.floors, 0, 256);
                    }
                    for (int ty = top; ty <= Math.min(o.y, y + 15); ty++) {
                        for (int tx = left; tx <= Math.min(o.x, x + 15); tx++) {
                            int i = cell(tx, ty);
                            if (ceiling && o.z > 0) {
                                t.ceilings[i] |= 1 << o.z;
                            }
                            if (info.isDoor() && (o.frameIndex & 3) == 0 && ItemInteraction.pairedDoor(o.shapeIndex) >= 0) {
                                var open = game.records.get(ItemInteraction.pairedDoor(o.shapeIndex));
                                var swing = new Swing(o.x, o.y, open.get3dXtiles(o.frameIndex ^ 1), open.get3dYtiles(o.frameIndex ^ 1));
                                t.door(i, o.z, h, swing);
                                continue;
                            }
                            if (info.isSolid()) {
                                t.solid[i] |= ((1 << h) - 1) << o.z;
                            }
                            if (surface && o.z + h < 28) {
                                t.floors[i] |= 1 << (o.z + h);
                            }
                        }
                    }
                }
            }
        }
        return t;
    }

    boolean canReach(ObjectEntry target) {
        if (!inside(target.x, target.y) || target.currentChunk != game.chunkAt(target.x, target.y)) {
            return false;
        }
        var shape = game.records.get(target.shapeIndex);
        int x = Math.max(target.x - shape.get3dXtiles(target.frameIndex) + 1, Math.min(target.x, game.avatar.x));
        int y = Math.max(target.y - shape.get3dYtiles(target.frameIndex) + 1, Math.min(target.y, game.avatar.y));
        return clearReach(x, y, target.z, target, ItemInteraction.lever(target));
    }

    boolean canPlace(ObjectEntry item, int x, int y, int lift) {
        return clearReach(x, y, lift, item, false);
    }

    private boolean clearReach(int endX, int endY, int lift, ObjectEntry ignore, boolean mounted) {
        return clearLine(game.avatar, endX, endY, lift, ignore, mounted, GRAB_RANGE);
    }

    boolean clearShot(Npc actor, Npc target) {
        return clearLine(actor, target.x, target.y, target.z, target, false, 32);
    }

    private boolean clearLine(Npc actor, int endX, int endY, int lift, ObjectEntry ignore, boolean mounted, int range) {
        if (actor.currentChunk == null || !inside(endX, endY) || lift < 0 || Math.abs(actor.z - lift) > GRAB_RANGE) {
            return false;
        }
        var body = game.records.get(actor.shapeIndex);
        int x = Math.max(actor.x - body.get3dXtiles(actor.frameIndex) + 1, Math.min(actor.x, endX));
        int y = Math.max(actor.y - body.get3dYtiles(actor.frameIndex) + 1, Math.min(actor.y, endY));
        int z = actor.z + body.actorHeight() - 1;
        int dx = endX - x, dy = endY - y, dz = lift - z;
        int distance = Math.max(Math.abs(dx), Math.abs(dy));
        if (distance > range) {
            return false;
        }
        int steps = Math.max(distance, Math.abs(dz));
        int prevX = x, prevY = y;
        for (int i = 1; i <= steps; i++) {
            float fraction = (float) i / steps;
            int px = Math.round(x + dx * fraction), py = Math.round(y + dy * fraction);
            int pz = Math.round(z + dz * fraction);
            if ((!mounted || px != endX || py != endY) && blocksReach(px, py, pz, ignore)) {
                return false;
            }
            if (prevX != px && prevY != py && blocksReach(px, prevY, pz, ignore)
                    && blocksReach(prevX, py, pz, ignore)) {
                return false;
            }
            prevX = px;
            prevY = py;
        }
        return true;
    }

    boolean blocksReach(int x, int y, int z, ObjectEntry ignore) {
        for (int cy = y / 16; cy <= y / 16 + 1 && cy < SIDE; cy++) {
            for (int cx = x / 16; cx <= x / 16 + 1 && cx < SIDE; cx++) {
                for (var o : game.chunkAt(cx * 16, cy * 16).objects) {
                    if (o == ignore || o instanceof Npc || o.hidden || o.corpse || o.z > z || o.x < x || o.y < y) {
                        continue;
                    }
                    var r = game.records.get(o.shapeIndex);
                    if (!r.isSolid() || z >= o.z + r.get3dHeight() || o.x - x >= r.get3dXtiles(o.frameIndex)
                            || o.y - y >= r.get3dYtiles(o.frameIndex)) {
                        continue;
                    }
                    if (r.isDoor() && (o.frameIndex & 3) == 1 || game.usecode.items.isGate(o)
                            || game.travel.buried(o) || o.shapeIndex == 1241 || game.inventory.movable(o)) {
                        continue;
                    }
                    return true;
                }
            }
        }
        return false;
    }

    int lowestBlockedLift(int x, int y, int from) {
        if (!inside(x, y)) {
            return -1;
        }
        int mask = terrain(x, y).solid[cell(x, y)] & (-1 << from);
        return mask == 0 ? -1 : Integer.numberOfTrailingZeros(mask);
    }

    int dungeonLiftAt(int x, int y) {
        if (!inside(x, y)) {
            return 0;
        }
        int mask = terrain(x, y).ceilings[cell(x, y)];
        return mask == 0 ? 0 : Integer.numberOfTrailingZeros(mask);
    }

    void prepareNavigation() {
        for (int i = dirty.nextSetBit(0); i >= 0; i = dirty.nextSetBit(i + 1)) {
            terrain(i % SIDE * 16, i / SIDE * 16);
        }
    }

    NavigationMap snapshot(Npc actor) {
        if (published == null) {
            prepareNavigation();
            published = chunks.clone();
        }
        return navigation(actor, actor != game.avatar, published);
    }

    private NavigationMap navigation(Npc actor, boolean doors, Terrain[] geometry) {
        var map = new NavigationMap(geometry, doors, actor.z);
        for (Npc n : game.npcs) {
            if (n != actor && n.currentChunk != null && n.map == game.worldMap.id && !n.hidden
                    && (actor != game.avatar || !game.members.contains(n))) {
                map.occupy(n.x, n.y, n.z);
            }
        }
        for (Npc n : game.combat.creatures) {
            if (n != actor && n.map == game.worldMap.id && n.currentChunk != null) {
                map.occupy(n.x, n.y, n.z);
            }
        }
        return map;
    }

    private NavigationMap local(Npc actor, boolean doors, int x, int y, int nx, int ny) {
        var map = new NavigationMap(chunks, doors, actor.z);
        for (int cy = Math.min(y, ny) / 16; cy <= Math.max(y, ny) / 16; cy++) {
            for (int cx = Math.min(x, nx) / 16; cx <= Math.max(x, nx) / 16; cx++) {
                for (var item : game.chunkAt(cx * 16, cy * 16).objects) {
                    if (item instanceof Npc n && n != actor && !n.hidden && n.map == game.worldMap.id
                            && (actor != game.avatar || !game.members.contains(n))) {
                        map.occupy(n.x, n.y, n.z);
                    }
                }
            }
        }
        return map;
    }

    int lift(int x, int y) {
        return lift(x, y, 0);
    }

    int lift(int x, int y, int from) {
        if (!inside(x, y)) {
            return -1;
        }
        terrain(x, y);
        var map = new NavigationMap(chunks, false, from);
        int z = map.standing(x, y, from, false);
        return z >= 0 ? z : Math.max(0, map.floor(x, y, from));
    }

    int landing(Npc actor, int x, int y, int from) {
        if (!inside(x, y)) {
            return -1;
        }
        terrain(x, y);
        return local(actor, false, x, y, x, y).standing(x, y, from, false);
    }

    boolean passable(int x, int y) {
        return passable(game.avatar, x, y);
    }

    boolean passable(Npc actor, int x, int y) {
        return landing(actor, x, y, actor.z) >= 0;
    }

    int step(Npc actor, int x, int y, int from, Direction d, boolean doors) {
        int nx = x + d.dx, ny = y + d.dy;
        if (!inside(nx, ny)) {
            return -1;
        }
        terrain(nx, ny);
        terrain(nx, y);
        terrain(x, ny);
        return local(actor, doors, x, y, nx, ny).walkingLift(x, y, from, d);
    }

    boolean planStep(Npc actor, int x, int y, Direction d) {
        terrain(x, y);
        int z = Math.max(0, new NavigationMap(chunks, false, actor.z).floor(x, y, actor.z));
        return step(actor, x, y, z, d, actor != game.avatar) >= 0;
    }

    boolean openForStep(Npc actor, Direction d) {
        int z = step(actor, actor.x, actor.y, actor.z, d, true);
        if (z < 0) {
            return false;
        }
        int x = actor.x + d.dx, y = actor.y + d.dy;
        for (int cy = y / 16; cy <= Math.min(SIDE - 1, (y + 7) / 16); cy++) {
            for (int cx = x / 16; cx <= Math.min(SIDE - 1, (x + 7) / 16); cx++) {
                for (var door : game.chunkAt(cx * 16, cy * 16).objects) {
                    if (door.z != z || door.hidden || door.x < x || door.y < y) {
                        continue;
                    }
                    var info = game.records.get(door.shapeIndex);
                    if (info.isDoor() && door.x - x < info.get3dXtiles(door.frameIndex)
                            && door.y - y < info.get3dYtiles(door.frameIndex)) {
                        return new ItemInteraction(game).openForNpc(door);
                    }
                }
            }
        }
        return false;
    }

    boolean canStep(int x, int y, Direction d) {
        return canStep(game.avatar, x, y, d);
    }

    boolean canStep(Npc actor, int x, int y, Direction d) {
        return step(actor, x, y, actor.x == x && actor.y == y ? actor.z : lift(x, y, actor.z), d, false) >= 0;
    }
}
