package ultima6;

import java.io.*;
import java.util.*;
import ultima6.GameData.*;
import ultima6.NpcLoader.Npc;
import ultima6.GoToDialog.GoToDestination;

/**
 * Version 2 appends travel state to the version 1 world stream. Allocate the
 * entire registry before resolving references. Store ordered contents and chunk
 * membership separately so stacking, containers, inactive maps and unplaced
 * objects all survive without replaying startup scripts.
 */
final class WorldSave {

    final GameData game;
    final DataInputStream in;
    final DataOutputStream out;
    final boolean reading;

    private WorldSave(GameData game, DataInputStream in, DataOutputStream out) {
        this.game = game;
        this.in = in;
        this.out = out;
        reading = in != null;
    }

    static void write(GameData game, DataOutputStream out) throws IOException {
        out.writeInt(game.worldMap.id);
        var save = new WorldSave(game, null, out);
        save.world();
        game.travel.saveState(save);
    }

    static GameData read(ShapeArchive art, DataInputStream in, int version) throws IOException {
        WorldMap map = WorldMap.fromId(in.readInt());
        check(map != null);
        GameData game = GameData.forRestore(art, map);
        try {
            var save = new WorldSave(game, in, null);
            save.world();
            if (version >= 2) {
                game.travel.saveState(save);
            }
            return game;
        } catch (IOException | RuntimeException failure) {
            game.close();
            throw failure;
        }
    }

    static void check(boolean valid) throws IOException {
        if (!valid) {
            throw new IOException("Invalid saved world");
        }
    }

    // Each field appears once in the format. Writing returns the original value.
    int number(int n) throws IOException {
        if (reading) {
            return in.readInt();
        }
        out.writeInt(n);
        return n;
    }

    int count(int n, int max) throws IOException {
        int size = number(n);
        check(size >= 0 && size <= max);
        return size;
    }

    double time(double t) throws IOException {
        if (reading) {
            t = in.readDouble();
            check(Double.isFinite(t));
        } else {
            out.writeDouble(t);
        }
        return t;
    }

    boolean bool(boolean value) throws IOException {
        if (reading) {
            return in.readBoolean();
        }
        out.writeBoolean(value);
        return value;
    }

    String string(String s) throws IOException {
        if (!bool(s != null)) {
            return null;
        }
        if (reading) {
            return in.readUTF();
        }
        out.writeUTF(s);
        return s;
    }

    private void bits(BitSet flags) throws IOException {
        if (reading) {
            byte[] bytes = new byte[count(0, 65536)];
            in.readFully(bytes);
            flags.clear();
            flags.or(BitSet.valueOf(bytes));
        } else {
            byte[] bytes = flags.toByteArray();
            count(bytes.length, 65536);
            out.write(bytes);
        }
    }

    ObjectEntry ref(ObjectEntry o) throws IOException {
        int id = number(o == null ? 0 : o.objectId);
        if (reading) {
            o = game.object(id);
        }
        check(id == 0 ? o == null : o != null && game.object(id) == o);
        return o;
    }

    Npc npc(Npc n) throws IOException {
        return (Npc) ref(n);
    }

    void actors(Collection<Npc> group) throws IOException {
        int size = count(group.size(), game.objectCount());
        if (reading) {
            group.clear();
            for (int i = 0; i < size; i++) {
                Npc n = npc(null);
                check(n != null && group.add(n));
            }
        } else {
            for (Npc n : group) {
                npc(n);
            }
        }
    }

    void objects(Collection<ObjectEntry> objects) throws IOException {
        int size = count(objects.size(), game.objectCount());
        if (reading) {
            for (int i = 0; i < size; i++) {
                var o = ref(null);
                check(o != null && objects.add(o));
            }
        } else {
            for (var o : objects) {
                ref(o);
            }
        }
    }

    private void world() throws IOException {
        var current = game.worldMap;
        int roster = game.npcs.size();
        check(number(roster) == roster);
        int total = count(game.objectCount(), 2_000_000);
        check(total >= roster);
        // Initial registration interleaves each NPC with their starting gear.
        // Rebuild the same IDs even when that gear has moved or been destroyed.
        for (int id = 1; id <= total; id++) {
            if (reading) {
                int kind = in.readInt();
                game.register(switch (kind) {
                    case -2 ->
                        new ObjectEntry(0, 0);
                    case -1 ->
                        new Npc(-1, "", 0, 0, true, -1, null);
                    default ->
                        game.npcs.get(kind);
                });
            } else {
                out.writeInt(game.object(id) instanceof Npc n ? n.id : -2);
            }
        }
        for (Npc n : game.npcs) {
            check(n.objectId != 0);
        }
        for (int id = 1; id <= total; id++) {
            object(game.object(id));
        }
        for (int id = 1; id <= total; id++) {
            ObjectEntry owner = game.object(id);
            int children = count(owner.contents.size(), total);
            if (reading) {
                for (int i = 0; i < children; i++) {
                    var child = ref(null);
                    check(child != null && !(child instanceof Npc));
                    owner.contain(child, child.inventorySlot);
                }
            } else {
                for (var child : owner.contents) {
                    ref(child);
                }
            }
        }
        for (var map : WorldMap.values()) {
            boolean visited = bool(game.visited.containsKey(map));
            if (!visited) {
                check(map != current);
                continue;
            }
            if (reading) {
                var area = new Area(new Region[GameData.REGIONS_PER_AXIS][GameData.REGIONS_PER_AXIS], new WorldCollision(game));
                game.visited.put(map, area);
                game.select(map, area);
                GameDataLoader.loadTerrain(game);
            }
            for (var row : game.visited.get(map).regions()) {
                for (var region : row) {
                    for (var chunks : region.chunks) {
                        for (var chunk : chunks) {
                            chunk(chunk);
                        }
                    }
                }
            }
        }
        if (reading) {
            game.select(current, game.visited.get(current));
            game.collision.prepareNavigation();
        }
        actors(game.members);
        check(!game.members.isEmpty() && game.members.getFirst() == game.avatar
                && game.members.size() == new HashSet<>(game.members).size()
                && game.npcs.containsAll(game.members)
                && game.avatar.currentChunk == game.chunkAt(game.avatar.x, game.avatar.y));
        game.step = number(game.step);
        game.facing = number(game.facing);
        game.awaitingFirstMove = bool(game.awaitingFirstMove);
        game.roofs = bool(game.roofs);
        game.inventory.castleKey = ref(game.inventory.castleKey);
        objects(game.eggs.spent);
        scripts(game.usecode);
        game.simulation.saveState(this);
        game.combat.saveState(this);
    }

    private void chunk(Chunk chunk) throws IOException {
        if (!reading) {
            objects(chunk.objects);
            return;
        }
        int size = count(0, game.objectCount());
        for (int i = 0; i < size; i++) {
            var o = ref(null);
            check(o != null && o.currentChunk == null && NavigationMap.inside(o.x, o.y)
                    && game.chunkAt(o.x, o.y) == chunk);
            game.place(o, o.x, o.y, o.z);
            if (!(o instanceof Npc)) {
                game.collision.index(o);
            }
        }
    }

    private void object(ObjectEntry o) throws IOException {
        o.x = number(o.x);
        o.y = number(o.y);
        o.z = number(o.z);
        o.shapeIndex = number(o.shapeIndex);
        o.frameIndex = number(o.frameIndex);
        o.quality = number(o.quality);
        o.quantity = number(o.quantity);
        o.inventorySlot = number(o.inventorySlot);
        o.flags = number(o.flags);
        o.usecode = number(o.usecode);
        o.bodyNpc = number(o.bodyNpc);
        o.bargeWidth = number(o.bargeWidth);
        o.bargeHeight = number(o.bargeHeight);
        o.stoneDestination = number(o.stoneDestination);
        check(o.shapeIndex >= 0 && o.shapeIndex < game.records.size());
        o.fixed = bool(o.fixed);
        o.temporary = bool(o.temporary);
        o.hidden = bool(o.hidden);
        o.corpse = bool(o.corpse);
        o.deceased = string(o.deceased);
        if (bool(o.egg != null)) {
            if (reading) {
                o.egg = new EggData(in.readInt(), in.readInt(), in.readInt(), in.readInt());
            } else {
                out.writeInt(o.egg.typeWord);
                out.writeInt(o.egg.probability);
                out.writeInt(o.egg.data1);
                out.writeInt(o.egg.data2);
            }
            o.egg.data3 = number(o.egg.data3);
        }
        if (bool(o.spellbook != null)) {
            if (reading) {
                o.spellbook = new Spellbook();
                in.readFully(o.spellbook.circles);
            } else {
                out.write(o.spellbook.circles);
            }
            o.spellbook.bookmark = number(o.spellbook.bookmark);
        }
        int specials = count(o.specials.size(), 65536);
        if (reading) {
            for (int i = 0; i < specials; i++) {
                int type = in.readInt();
                byte[] data = new byte[count(0, 1_000_000)];
                in.readFully(data);
                o.specials.add(new Special(type, data));
            }
        } else {
            for (var s : o.specials) {
                out.writeInt(s.type);
                count(s.data.length, 1_000_000);
                out.write(s.data);
            }
        }
        if (o instanceof Npc n) {
            actor(n);
        }
    }

    private void actor(Npc n) throws IOException {
        n.name = string(n.name);
        n.map = number(n.map);
        n.strength = number(n.strength);
        n.dexterity = number(n.dexterity);
        n.intelligence = number(n.intelligence);
        n.combat = number(n.combat);
        n.magic = number(n.magic);
        n.mana = number(n.mana);
        n.hp = number(n.hp);
        n.experience = number(n.experience);
        n.level = number(n.level);
        n.castDelay = number(n.castDelay);
        n.status = number(n.status);
        n.schedule = number(n.schedule);
        n.attackMode = number(n.attackMode);
        n.food = number(n.food);
        n.met = bool(n.met);
        n.guarded = bool(n.guarded);
        n.autoAid = bool(n.autoAid);
        n.body = ref(n.body);
        bits(n.scriptFlags);
    }

    private void scripts(Usecode u) throws IOException {
        for (int i = 0; i < u.globalFlags.length; i++) {
            u.globalFlags[i] = bool(u.globalFlags[i]);
        }
        u.humilityAwarded = bool(u.humilityAwarded);
        u.cellarKeyGiven = bool(u.cellarKeyGiven);
        u.letterRecovered = bool(u.letterRecovered);
        bits(u.mapPiecesGiven);
        var items = u.items;
        items.returned = bool(items.returned);
        items.gate = ref(items.gate);
        if (items.gate != null) {
            if (reading) {
                items.destination = GoToDestination.valueOf(in.readUTF());
            } else {
                out.writeUTF(items.destination.name());
            }
        }
        int events = count(u.pending.size(), 65536);
        if (reading) {
            for (int i = 0; i < events; i++) {
                var action = Usecode.Action.valueOf(in.readUTF());
                check(action != Usecode.Action.CALLBACK);
                double remaining = time(0);
                var item = ref(null);
                var source = ref(null);
                int frame = number(0);
                String message = string(null);
                check(action == Usecode.Action.MESSAGE ? message != null : item != null);
                check(action != Usecode.Action.BAKE || source != null);
                u.pending.add(new Usecode.Delayed(game.worldMap, remaining, action, item, source, frame, message, null));
            }
        } else {
            for (var event : u.pending) {
                check(event.action() != Usecode.Action.CALLBACK);
                out.writeUTF(event.action().name());
                time(event.due() - u.elapsed);
                ref(event.item());
                ref(event.source());
                number(event.frame());
                string(event.message());
            }
        }
    }
}
