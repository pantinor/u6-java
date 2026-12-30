package ultima6;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import ultima6.GameData.ObjectEntry;

final class NpcLoader {

    private static final int HEADER_SIZE = 117;

    static final class Npc extends ObjectEntry {

        final int id;
        int map, strength, dexterity, intelligence, combat, magic, mana, hp, training, experience;
        int status, schedule, attackMode;
        final String name, usecodeName;
        final boolean used;
        boolean met, guarded, autoAid;
        int food = 18;
        final java.util.BitSet scriptFlags = new java.util.BitSet();
        final List<ScheduleEntry> timetable = new ArrayList<>();

        Npc(int id, ByteBuffer data, int p, int extra) {
            super(data.getChar(p + 64), data.getChar(p + 2) >>> 10);
            this.id = id;
            if (shapeIndex == 0) {
                shapeIndex = data.getChar(p + 2) & 1023;
            }
            int region = data.get(p + 6) & 255;
            x = region % 12 * 256 + (data.get(p) & 255);
            y = region / 12 * 256 + (data.get(p + 1) & 255);
            int packed = data.getChar(p + 8);
            z = packed >>> 12;
            usecode = packed & 4095;
            map = data.get(p + 7) & 255;
            used = data.getChar(p + 14) != 0;
            status = data.getChar(p + 16);
            // The NPC header packs conditions differently from Usecode flags.
            int[] sourceBits = {7, 8, 9, 11, 12, 13, 14};
            int[] targetBits = {1, 2, 3, 6, 7, 8, 9};
            for (int n = 0; n < sourceBits.length; n++) {
                scriptFlags.set(targetBits[n], (status & (1 << sourceBits[n])) != 0);
            }
            hp = data.get(p + 10);
            strength = data.get(p + 18) & 63;
            dexterity = data.get(p + 19) & 255;
            intelligence = data.get(p + 20) & 31;
            combat = data.get(p + 21) & 127;
            schedule = data.get(p + 22) & 255;
            attackMode = data.get(p + 23) & 15;
            magic = data.get(p + 27) & 31;
            mana = Math.min(magic, data.get(p + 28) & 31);
            met = id == 0 || (data.get(p + 28) & 1) != 0;
            experience = data.getInt(p + 32);
            training = data.get(p + 36) & 255;
            flags = data.getInt(p + 69);
            rawRecord = new byte[HEADER_SIZE + extra];
            data.get(rawRecord);
            usecodeName = extra == 0 ? null : new String(rawRecord, 79, extra - 1, StandardCharsets.ISO_8859_1);
            int n = 0;
            while (n < 16 && rawRecord[101 + extra + n] != 0) {
                n++;
            }
            name = id == 0 ? "Avatar" : new String(rawRecord, 101 + extra, n, StandardCharsets.ISO_8859_1).trim();
        }
    }

    static List<Npc> read(ByteBuffer source, IregReader reader) throws IOException {
        ByteBuffer data = source.slice().order(ByteOrder.LITTLE_ENDIAN);
        if (data.remaining() < 4) {
            throw new IOException("Missing NPC header");
        }
        int count = data.getChar() + data.getChar();
        List<Npc> npcs = new ArrayList<>();
        for (int id = 0; id < count; id++) {
            int p = data.position();
            if (data.remaining() < HEADER_SIZE) {
                throw new IOException("Truncated NPC " + id);
            }
            int flags = data.getChar(p + 4);
            int extra = (flags & 8) == 0 ? 0 : 1 + (data.get(p + 78) & 255);
            if (data.remaining() < HEADER_SIZE + extra) {
                throw new IOException("Truncated NPC name");
            }
            Npc npc = new Npc(id, data, p, extra);
            npcs.add(npc);
            if ((flags & 1) != 0) {
                reader.readInventory(data, npc);
            }
            if ((flags & 2) != 0) {
                IregReader.scripts(data, npc);
            }
        }
        if (data.hasRemaining()) {
            throw new IOException("Trailing NPC data at " + data.position());
        }
        return List.copyOf(npcs);
    }

    static void populateResidents(GameData game) throws IOException {
        for (Npc npc : game.npcs) {
            if (game.members.contains(npc) || !npc.used || npc.map != game.worldMap.id
                    || npc.hp < -(npc.strength / 3) || npc.shapeIndex == 0) {
                continue;
            }
            // Exult parks some roster entries beyond the last superchunk.
            if (npc.y >= GameData.SIZE) {
                continue;
            }
            if (npc.shapeIndex >= game.records.size()) {
                throw new IOException("Invalid NPC " + npc.id);
            }
            game.place(npc, npc.x, npc.y, npc.z);
        }
    }

    static void populate(GameData game) throws IOException {
        populateResidents(game);
        // teleportCastle.uc and intro_functions.uc relocate the actual actors.
        if (game.worldMap != WorldMap.BRITANNIA && game.worldMap != WorldMap.DUNGEONS_1) {
            return;
        }
        // Leave room for Shamino's northwest-facing sprite beside the Avatar.
        int[][] starts = game.worldMap == WorldMap.BRITANNIA ? new int[][]{{935, 1071}, {938, 1072}, {934, 1074}, {932, 1072}}
                : new int[][]{{891, 153}};
        for (int i = 0; i < game.members.size(); i++) {
            Npc npc = game.members.get(i);
            npc.map = game.worldMap.id;
            npc.frameIndex = 16;
            int x = starts[i][0], y = starts[i][1];
            game.place(npc, x, y, game.collision.lift(x, y));
        }
    }

    static final class ScheduleEntry {

        final int x, y, lift, period, type, days;

        ScheduleEntry(int days, int period, int type, int x, int y) {
            this.days = days;
            this.period = period;
            this.type = type;
            this.x = x;
            this.y = y;
            lift = 0;
        }

        ScheduleEntry(ByteBuffer data) {
            x = data.getChar();
            y = data.getChar();
            lift = data.get() & 255;
            period = data.get() & 255;
            type = data.get() & 255;
            days = data.get() & 255;
        }
    }

    // A missing time slot inherits the last applicable entry, including yesterday.
    static ScheduleEntry scheduleAt(Npc npc, int minutes) {
        int period = Math.floorDiv(minutes, 180);
        ScheduleEntry best = null;
        int youngest = 56;
        for (ScheduleEntry entry : npc.timetable) {
            int age = Math.floorMod(period - entry.period, 8);
            while (age < youngest) {
                int day = Math.floorMod(Math.floorDiv(period - age, 8), 7);
                if ((entry.days & (1 << day)) != 0) {
                    best = entry;
                    youngest = age;
                    break;
                }
                age += 8;
            }
        }
        return best;
    }

    static void readSchedules(ByteBuffer data, List<Npc> npcs, boolean castle) throws IOException {
        if (data.remaining() < 12 || data.getInt() != -2 || data.getInt() != npcs.size() || data.getInt() != 0) {
            throw new IOException("Unexpected Exult schedule header");
        }
        int count = npcs.size();
        int start = 12 + 2 * (count - 1);
        if (data.limit() < start || data.limit() != start + 8 * data.getChar(start - 2)) {
            throw new IOException("Truncated Exult schedules");
        }
        data.position(start);
        for (int id = 1; id < count; id++) {
            int end = start + 8 * data.getChar(10 + 2 * id);
            if (end < data.position() || end > data.limit()) {
                throw new IOException("Invalid schedule for NPC " + id);
            }
            var npc = npcs.get(id);
            while (data.position() < end) {
                ScheduleEntry entry = new ScheduleEntry(data);
                npc.timetable.add(entry);
                // teleportCastle.uc resumes three schedules at 9 AM.
                if (castle && (id == 148 || id == 139 || id == 35) && entry.period == 3) {
                    npc.x = entry.x;
                    npc.y = entry.y;
                    npc.z = entry.lift;
                    npc.schedule = entry.type;
                    npc.frameIndex = entry.type == 16 ? 26 : 16;
                }
            }
        }
    }
}
