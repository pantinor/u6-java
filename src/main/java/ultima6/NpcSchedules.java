package ultima6;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.List;

final class NpcSchedules {

    static final class Entry {

        final int x, y, lift, period, type, days;

        Entry(ByteBuffer data) {
            x = data.getChar();
            y = data.getChar();
            lift = data.get() & 255;
            period = data.get() & 255;
            type = data.get() & 255;
            days = data.get() & 255;
        }
    }

    // A missing time slot inherits the last applicable entry, including yesterday.
    static Entry at(NpcLoader.Npc npc, int minutes) {
        int period = Math.floorDiv(minutes, 180);
        Entry best = null;
        int youngest = 56;
        for (Entry entry : npc.timetable) {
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

    static void read(ByteBuffer data, List<NpcLoader.Npc> npcs, boolean castle) throws IOException {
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
                Entry entry = new Entry(data);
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
