package ultima6;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import ultima6.GameData.ObjectEntry;

final class NpcLoader {

    static final class Npc extends ObjectEntry {

        final int id;
        int map, strength, dexterity, intelligence, combat, magic, mana, hp, experience;
        int level = 1;
        int castDelay;
        ObjectEntry body;
        int status, schedule, attackMode;
        String name;
        final String usecodeName;
        final boolean used;
        boolean met, guarded, autoAid;
        int food = 18;
        final java.util.BitSet scriptFlags = new java.util.BitSet();
        final List<ScheduleEntry> timetable = new ArrayList<>();

        Npc(int id, String name, int shape, int frame, boolean used, int usecode, String usecodeName) {
            super(shape, frame);
            this.id = id;
            this.name = name;
            this.used = used;
            this.usecode = usecode;
            this.usecodeName = usecodeName;
        }
    }

    static List<Npc> create(WorldMap map) {
        var npcs = NpcData.create();
        npcs.forEach(Progression::initializeMagic);
        for (var npc : npcs) {
            if (Magic.enemyCaster(npc) && npc.magic == 0) npc.magic = npc.mana = npc.intelligence;
        }
        // teleportCastle.uc resumes these schedules at 9 AM before residents are placed.
        if (map == WorldMap.BRITANNIA) {
            for (int id : new int[]{35, 139, 148}) {
                var npc = npcs.get(id);
                for (var entry : npc.timetable) {
                    if (entry.period != 3) {
                        continue;
                    }
                    npc.x = entry.x;
                    npc.y = entry.y;
                    npc.z = entry.lift;
                    npc.schedule = entry.type;
                    npc.frameIndex = entry.type == NpcSimulation.SIT ? 26 : 16;
                }
            }
        }
        return npcs;
    }

    static void populateResidents(GameData game) throws IOException {
        for (Npc npc : game.npcs) {
            if (game.members.contains(npc) || !npc.used || npc.map != game.worldMap.id
                    || npc.id == 76 && game.usecode.flag(Usecode.MICHAEL_CAPTURED)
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

        ScheduleEntry(int days, int period, int type, int x, int y, int lift) {
            this.days = days;
            this.period = period;
            this.type = type;
            this.x = x;
            this.y = y;
            this.lift = lift;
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
}
