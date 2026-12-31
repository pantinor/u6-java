package ultima6;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import ultima6.GameData.ObjectEntry;
import static ultima6.Usecode.*;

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
        evaluate(-100, -100, 0, true);
    }

    private boolean evaluate(int oldX, int oldY, int oldZ, boolean arrival) {
        var a = game.avatar;
        int initialX = a.x, initialY = a.y;
        var matches = new ArrayList<ObjectEntry>();
        for (int cy = Math.max(0, a.y - 32) / 16; cy <= Math.min(GameData.SIZE - 1, a.y + 32) / 16; cy++) {
            for (int cx = Math.max(0, a.x - 32) / 16; cx <= Math.min(GameData.SIZE - 1, a.x + 32) / 16; cx++) {
                for (var o : game.chunkAt(cx * 16, cy * 16).objects) {
                    if (o.egg == null || spent.contains(o)) {
                        continue;
                    }
                    if (arrival && (o.egg.type() != 5 && o.egg.type() != 1 || o.egg.criteria() != 0)) {
                        continue;
                    }
                    if (triggered(o, oldX, oldY, oldZ)) {
                        matches.add(o);
                    }
                }
            }
        }
        // Wake scripts must see creatures from the same movement event.
        matches.sort(java.util.Comparator.comparingInt(o -> o.egg.type() == 1 ? 0 : 1));
        for (var o : matches) {
            var egg = o.egg;
            int bits = egg.typeWord;
            if ((bits & HATCHED) != 0 && (bits & RESET) == 0) {
                continue;
            }
            int hour = game.simulation.gameMinutes() / 60 % 24;
            if ((bits & NIGHT) != 0 && hour >= 5 && hour < 21) {
                continue;
            }
            if (egg.probability <= ThreadLocalRandom.current().nextInt(100)) {
                continue;
            }
            boolean moved = egg.type() == 7 || egg.type() == 11;
            if (moved) {
                if (!teleport(o)) {
                    continue;
                }
            } else if (egg.type() == 1) {
                if (!game.combat.hatch(o)) {
                    continue;
                }
            } else if (egg.type() == 5) {
                String message = trigger(o);
                if (message == null) {
                    continue;
                }
                if (!message.isEmpty()) {
                    notice = message;
                }
                moved = a.x != initialX || a.y != initialY;
            } else {
                continue;
            }
            if ((bits & ONCE) != 0 || !moved && (bits & RESET) == 0) {
                spent.add(o);
            }
            if (moved) {
                return true;
            }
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
            case 0 ->
                now <= 31 && before > 31;
            case 1, 2 ->
                now <= radius && Math.abs(a.z - o.z) < height
                && (before > radius || Math.abs(oldZ - o.z) >= height);
            case 3 ->
                before <= radius && now > radius;
            case 4, 5 ->
                onPad(o, a.x, a.y, a.z) && !onPad(o, oldX, oldY, oldZ);
            default ->
                false;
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
            if (destination == null) {
                return false;
            }
        } else if (link != 255) {
            ObjectEntry nearest = null;
            int best = 257;
            for (int cy = Math.max(0, o.y - 256) / 16; cy <= Math.min(GameData.SIZE - 1, o.y + 256) / 16; cy++) {
                for (int cx = Math.max(0, o.x - 256) / 16; cx <= Math.min(GameData.SIZE - 1, o.x + 256) / 16; cx++) {
                    for (var marker : game.chunkAt(cx * 16, cy * 16).objects) {
                        if (marker == o || marker.shapeIndex != 275 || marker.frameIndex != 6 || marker.quality != link) {
                            continue;
                        }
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

    void objectChanged(ObjectEntry item) {
        if (item.shapeIndex == 658 && item.currentChunk != null && item.frameIndex > 0) {
            for (var egg : game.usecode.nearby(item, Shapes.EGG, 0)) {
                if (egg.egg != null && egg.egg.type() == 5 && egg.egg.data2 == 1589) {
                    trigger(egg);
                    return;
                }
            }
        }
        if (item.shapeIndex != UsecodeItems.LENS_SHAPE && !UsecodeItems.cube(item)
                && item.shapeIndex != 999) {
            return;
        }
        for (var egg : game.usecode.nearby(item, Shapes.EGG, 10)) {
            if (egg.egg == null || egg.egg.type() != 5 || egg.egg.criteria() != 6 || spent.contains(egg)) {
                continue;
            }
            int function = egg.egg.data2;
            if (function != 3005 && function != 3048 && function != 3049 && function != 3051) {
                continue;
            }
            String message = trigger(egg);
            if (message != null && !message.isEmpty()) {
                notice = message;
            }
        }
    }

    private boolean near(int id, ObjectEntry center, int range) {
        var n = game.npcs.get(id);
        return n.currentChunk != null && n.hp > 0 && !n.hidden
                && Math.max(Math.abs(n.x - center.x), Math.abs(n.y - center.y)) <= range;
    }

    private void faceEachOther(int first, int second) {
        var a = game.npcs.get(first);
        var b = game.npcs.get(second);
        if (near(first, game.avatar, 24) && near(second, a, 8) && !a.scriptFlags.get(1) && !b.scriptFlags.get(1)) {
            a.frameIndex = Direction.direction(b.x - a.x, b.y - a.y).standingFrame();
            b.frameIndex = Direction.direction(a.x - b.x, a.y - b.y).standingFrame();
        }
    }

    private boolean prepareDocks() {
        var state = game.usecode;
        if (state.flag(MARNEY_GONE) || state.flag(MARNEY_SAVED) || state.flag(FAILED_QUENTON_QUEST)
                || state.flag(MICHAEL_AT_DOCKS) || game.worldMap != WorldMap.BRITANNIA) {
            return false;
        }
        if (!game.simulation.scriptedSchedule(76, 134, 1459, 1, NpcSimulation.WAIT)) {
            return false;
        }
        game.simulation.scriptedSchedule(75, 132, 1468, 2, NpcSimulation.WAIT);
        state.setFlag(MICHAEL_AT_DOCKS);
        return true;
    }

    private static final class ShortcutWarning extends Session {

        ShortcutWarning(GameData game) {
            super(game, game.npcs.get(55), game.simulation.gameMinutes());
            say("Chuckles blocks the shortcut. Lost thy way, Avatar? Shall I send thee back to the castle?");
            ask(yes -> {
                if (yes && game.travelTo(WorldMap.BRITANNIA, 935, 1071, 0)) {
                    say("Back to the castle!");
                } else {
                    say("Then watch thy step.");
                }
            });
        }

        @Override
        void greet() {
        }
    }

    boolean randomizeBooks(ObjectEntry source) {
        if (game.usecode.flag(BOOKS_ARE_RANDOMIZED)) {
            return false;
        }
        var books = game.usecode.nearby(source, 642, 72);
        books.removeIf(book -> book.quality == 26);
        if (books.size() < 2) {
            return false;
        }
        Collections.shuffle(books);
        books.get(0).quality = 6;
        books.get(1).quality = 29;
        game.usecode.setFlag(OZ_SNILWITS_BOOKS_PLACED);
        game.usecode.setFlag(MANTRA_BOOK_PLACED);
        game.usecode.setFlag(BOOKS_ARE_RANDOMIZED);
        return true;
    }

    // Exult stores named usecode in a type 4 IREG special, often with a trailing NUL.
    private static String functionName(ObjectEntry source) {
        for (var special : source.specials) {
            if (special.type != 4) {
                continue;
            }
            int length = 0;
            while (length < special.data.length && special.data[length] != 0) {
                length++;
            }
            return new String(special.data, 0, length, StandardCharsets.US_ASCII);
        }
        return "";
    }

    String trigger(ObjectEntry source) {
        int function = source.egg.data2;
        int hour = game.simulation.gameMinutes() / 60 % 24;
        var sim = game.simulation;
        var state = game.usecode;
        switch (function) {
            case 1589:
                var dough = state.nearest(source, 658, 0);
                if (dough == null || dough.frameIndex == 0) {
                    return null;
                }
                state.after(12, () -> {
                    if (dough.currentChunk == null || dough.shapeIndex != 658 || dough.x != source.x
                            || dough.y != source.y || state.nearest(dough, 831, 2) == null) {
                        return;
                    }
                    int bread = switch (dough.frameIndex) {
                        case 1 ->
                            6;
                        case 2 ->
                            ThreadLocalRandom.current().nextInt(3);
                        case 3 ->
                            5;
                        case 4 ->
                            ThreadLocalRandom.current().nextInt(3) == 0 ? 3 : 4;
                        default ->
                            -1;
                    };
                    if (bread >= 0) {
                        new ItemInteraction(game).change(dough, Shapes.FOOD, bread);
                        notice = "The baking is done.";
                    }
                });
                return "";
            case 3006:
                boolean pirates = source.quality == 1;
                if (!(pirates && hour <= 3 || source.quality == 0 && hour >= 21)) {
                    return null;
                }
                return game.combat.brawl(pirates) ? "A tavern brawl breaks out!" : null;
            case 3007:
                return game.combat.ambush(528, 105) ? "The dead rise against thee!" : null;
            case 3022:
                if (state.flag(MICHAEL_CAPTURED) || !near(76, source, 31)) {
                    return null;
                }
                if (!state.flag(FAILED_QUENTON_QUEST) && !(game.members.contains(game.npcs.get(101))
                        && (state.flag(MARNEY_SAVED) || state.flag(MARNEY_GONE)))) {
                    return null;
                }
                game.combat.provoke(game.npcs.get(76));
                spent.add(source);
                return "Michael draws his weapon!";
            case 3025:
                if (!near(148, source, 31)) {
                    return null;
                }
                game.npcs.get(148).scriptFlags.set(35);
                game.combat.provoke(game.npcs.get(148));
                spent.add(source);
                return "Lord British cries, \"My fork!\"";
            case 3029:
                return game.combat.ambush(504, -1) ? "The dragons awaken!" : null;
            case 0:
            case 3040:
                // The named function creates one actor. Its numeric variant creates a group.
                if (function == 0 && !functionName(source).equals("createWinglessGargoyle")) {
                    return null;
                }
                boolean hostile = !game.combat.peacefulGargoyles();
                int schedule = switch (source.quality) {
                    case 1 ->
                        NpcSimulation.FARM;
                    case 2 ->
                        NpcSimulation.WANDER;
                    case 3 ->
                        NpcSimulation.PATROL;
                    default ->
                        NpcSimulation.LOITER;
                };
                int count = function == 0 ? 1 : 2 + game.combat.random.nextInt(4);
                int spawned = 0;
                for (int i = 0; i < count; i++) {
                    if (game.combat.spawn(source, 883, 0, schedule, hostile) != null) {
                        spawned++;
                    }
                }
                if (spawned == 0) {
                    return null;
                }
                return hostile ? "Gargoyles attack!" : "Gargoyles approach peacefully.";
            case 3002:
                sim.startCaravan();
                return "";
            case 3004:
                if (source.quality == 1) {
                    state.setFlag(MOONGLOW_HOUSE_CLEAN);
                }
                if (!state.flag(MOONGLOW_HOUSE_CLEAN)) {
                    return null;
                }
                for (int shape : new int[]{912, 667}) {
                    state.nearby(source, shape, 8).forEach(state::remove);
                }
                spent.add(source);
                return "";
            case 3005:
                if (state.nearby(source, 999, 10).stream().filter(f -> f.frameIndex == 2).count() < 2) {
                    return null;
                }
                spent.add(source);
                game.progression.award(game.avatar, 30);
                state.karma(10);
                return "You leave daffodils in remembrance.";
            case 3001: // trinsic_time.uc uses the older binding for TrinsicSched.
            case 3010:
                switch (hour) {
                    case 11 -> {
                        sim.scriptedSchedule(84, 0x4d1, 0x8c7, 0, NpcSimulation.STAND);
                        sim.scriptedSchedule(81, 0x4e8, 0x8d2, 0, 26);
                    }
                    case 13 ->
                        sim.scriptedSchedule(81, 0x51e, 0x8e7, 2, 12);
                    case 14 ->
                        sim.scriptedSchedule(84, 0x4bb, 0x9a7, 0, NpcSimulation.LOITER);
                    case 19 ->
                        sim.scriptedSchedule(81, 0x4a8, 0x8e6, 0, NpcSimulation.SLEEP);
                    case 20 ->
                        sim.scriptedSchedule(84, 0x4cf, 0x9a7, 0, NpcSimulation.SLEEP);
                    default -> {
                        return null;
                    }
                }
                return "";
            case 3012:
                if (!state.flag(STARTED_INVESTIGATION) || state.flag(MARNEY_SAVED) || state.flag(MARNEY_GONE)
                        || state.flag(FAILED_QUENTON_QUEST) || state.flag(MICHAEL_AT_DOCKS)) {
                    return null;
                }
                if (hour >= 21) {
                    state.setFlag(MICHAEL_TO_SKARA);
                    prepareDocks();
                    return "";
                }
                state.setFlag(MICHAEL_TO_SKARA);
                game.teleport(632, 1393);
                return "Michael pushes you out of his house. Try coming back after dark.";
            case 3013:
                if (hour < 21 || !state.flag(MICHAEL_AT_DOCKS) || !near(75, source, 30)
                        || !near(76, source, 30) || state.flag(MARNEY_GONE) || state.flag(MARNEY_SAVED)) {
                    return null;
                }
                state.pendingConversation = new MarneyAtDocks(game);
                return "";
            case 3016:
                if (!state.flag(STARTED_INVESTIGATION) || state.flag(FAILED_QUENTON_QUEST)
                        || state.flag(MARNEY_SAVED) || state.flag(MARNEY_GONE)) {
                    return null;
                }
                if (hour >= 21 && prepareDocks()) {
                    return "";
                }
                if (hour < 9 && state.flag(MICHAEL_AT_DOCKS)) {
                    state.setFlag(MARNEY_GONE);
                    state.setFlag(FAILED_QUENTON_QUEST);
                    state.clearFlag(MICHAEL_AT_DOCKS);
                    return "You missed the boat.";
                }
                return null;
            case 3017:
                var jester = game.npcs.get(55);
                if (state.flag(CHUCKLES_KILLED)) {
                    return "";
                }
                if (hour < 6 && state.flag(CHUCKLES_WAITS) && sim.scriptedSchedule(55, 1200, 1251, 0, NpcSimulation.WAIT)) {
                    jester.frameIndex = 16;
                    jester.scriptFlags.set(30);
                } else {
                    jester.scriptFlags.clear(30);
                }
                return "";
            case 3018:
                if (hour == 14) {
                    sim.scriptedSchedule(87, 0x6e7, 0x137, 0, NpcSimulation.LOITER);
                } else if (hour == 16 || hour == 17) {
                    sim.scriptedSchedule(87, 0x75c, 0xf5, 1, NpcSimulation.SIT);
                } else {
                    return null;
                }
                return "";
            case 3019:
                return near(87, source, 16) && game.npcs.get(87).schedule == NpcSimulation.STAND
                        ? "Gwenno plays her flute." : null;
            case 3020:
                if (state.partyItem(Shapes.RUNE, 7, -1) == null) {
                    return null;
                }
                var door = state.nearest(game.avatar, 270, 10);
                if (door == null) {
                    return null;
                }
                new ItemInteraction(game).change(door, 270, 12);
                game.progression.award(game.avatar, 50);
                spent.add(source);
                return "We have the rune. Let's go.";
            case 3023:
                if (source.quality == 1) {
                    sim.scriptedSchedule(50, 759, 424, 0, NpcSimulation.WAIT);
                } else if (!state.flag(MICHAEL_CAPTURED) && (!state.flag(MARNEY_SAVED)
                        || !state.flag(MARNEY_GONE) && !near(76, game.avatar, 24) && !state.flag(STARTED_INVESTIGATION))) {
                    sim.scriptedSchedule(76, 630, 1387, 0, NpcSimulation.LOITER);
                }
                return "";
            case 3024:
                return !state.flag(INTRO) && near(139, source, 16) ? "The palace guards sound their trumpets." : null;
            case 3026:
                var british = game.npcs.get(148);
                if (!british.scriptFlags.get(35)) {
                    return null;
                }
                british.scriptFlags.clear(35);
                game.combat.calm(british);
                spent.add(source);
                return "";
            case 3027:
                if (state.flag(INTRO) || state.pendingConversation != null) {
                    return null;
                }
                state.pendingConversation = new ShortcutWarning(game);
                return "";
            case 3028:
                if (state.flag(INTRO)) {
                    return null;
                }
                for (int person : new int[]{139, 35, 148}) {
                    var npc = game.npcs.get(person);
                    sim.scriptedSchedule(person, npc.x, npc.y, npc.z, person == 148 ? NpcSimulation.SIT : NpcSimulation.STAND);
                }
                return "";
            case 3035:
                var keySwitch = state.nearest(source, 788, 25);
                var stoneWall = state.nearest(source, 1223, 25);
                if (stoneWall == null || keySwitch == null || keySwitch.frameIndex != 0) {
                    return null;
                }
                state.after(.2, () -> state.remove(stoneWall));
                return "You hear stone grinding.";
            case 3041:
                if (!state.flag(AVATAR_IS_SHERRY) || state.partyItem(Shapes.RUNE, 4, -1) == null) {
                    return null;
                }
                var sherry = game.npcs.get(6);
                if (sherry.currentChunk == null) {
                    return null;
                }
                state.after(.4, () -> {
                    if (!state.flag(AVATAR_IS_SHERRY)) {
                        return;
                    }
                    int x = game.avatar.x, y = game.avatar.y, z = game.avatar.z;
                    game.place(game.avatar, sherry.x, sherry.y, sherry.z);
                    game.place(sherry, x, y, z);
                    state.clearFlag(AVATAR_IS_SHERRY);
                    state.setFlag(GOT_VALOR_RUNE);
                });
                return "Sherry has the Rune of Valor!";
            case 3042:
                if (!state.flag(AVATAR_IS_SHERRY)) {
                    return null;
                }
                game.teleport(0x187, 0xa0c);
                return "Aren't you forgetting something, Sherry?";
            case 3043:
                var volcanoes = state.nearby(source, 1177, 31);
                if (volcanoes.isEmpty()) {
                    return null;
                }
                int roll = game.combat.random.nextInt(100);
                if (roll < 24) {
                    game.combat.erupt(volcanoes.get(game.combat.random.nextInt(volcanoes.size())));
                    return "The volcano erupts!";
                }
                return roll < 70 ? "Smoke rises from the volcano." : "";
            case 3044:
                if (!near(148, source, 16) || !near(6, source, 16)) {
                    return null;
                }
                state.after(8, () -> notice = "Lord British says, \"But conceit of this sort is not proper at all...\"");
                state.after(12, () -> notice = "Lord British says, \"And Hubert the Lion was due for a fall.\"");
                state.after(4, () -> notice = "Lord British says, \"And especially proud of his elegant mane...\"");
                return "Lord British says, \"Hubert the Lion was haughty and vain...\"";
            case 3046:
                if (!state.flag(SIXTH_MEMBER_LEAVES)) {
                    return null;
                }
                for (var n : game.npcs) {
                    if (!n.scriptFlags.get(36) || game.members.contains(n)) {
                        continue;
                    }
                    if (n.currentChunk != null) {
                        n.currentChunk.objects.remove(n);
                    }
                    n.currentChunk = null;
                    n.map = WorldMap.BRITANNIA.id;
                    n.x = n.y = n.z = 0;
                    n.scriptFlags.clear(36);
                    if (game.worldMap == WorldMap.BRITANNIA) {
                        game.place(n, 0, 0, 0);
                    }
                    return "";
                }
                return null;
            case 3047:
                if (state.flag(FINAL_QUEST_GIVEN)) {
                    return "";
                }
                game.teleport(0xaf8, 0xa6e);
                return "Thou art not on a sacred quest. Passage denied!";
            case 3048:
            case 3049:
                int frame = function - 3048;
                int lensFlag = frame == 0 ? HUMAN_LENS_PLACED : GARG_LENS_PLACED;
                boolean placed = state.nearby(source, UsecodeItems.LENS_SHAPE, 1).stream().anyMatch(l -> l.frameIndex == frame);
                if (placed == state.flag(lensFlag)) {
                    return null;
                }
                if (placed) {
                    state.setFlag(lensFlag);
                } else {
                    state.clearFlag(lensFlag);
                }
                return placed ? "The lens focuses the light." : "The light fades.";
            case 3050:
                int[] keepers = {140, 25, 61, 96, 220};
                if (source.quality >= keepers.length) {
                    return null;
                }
                int id = keepers[source.quality];
                var keeper = game.npcs.get(id);
                if (!near(id, source, 16) || !keeper.scriptFlags.get(id == 61 ? 30 : 35)) {
                    return null;
                }
                sim.scriptedSchedule(id, keeper.x, keeper.y, keeper.z, 3);
                return keeper.name + " wishes to speak with you.";
            case 3051:
                var cube = state.nearest(source, UsecodeItems.CUBE, 2);
                if (cube == null) {
                    cube = state.nearest(source, 786, 2);
                }
                return cube == null ? null : state.items.useCube(cube);
            case 3052:
                if (hour < 3) {
                    faceEachOther(12, 11);
                }
                if (game.npcs.get(35).schedule == NpcSimulation.STAND && game.npcs.get(139).schedule == NpcSimulation.STAND) {
                    faceEachOther(35, 139);
                }
                return "";
            case 3008:
                if (source.quality == 12) {
                    game.usecode.setFlag(FOUND_CONTROL);
                    game.usecode.setFlag(FOUND_PASSION);
                    game.usecode.setFlag(FOUND_DILIGENCE);
                    game.usecode.setFlag(FOUND_SLAB);
                    return "I don't think we're in Britannia anymore.";
                }
                if (!game.members.contains(game.npcs.get(3)) || source.quality >= DUNGEONS.length) {
                    return null;
                }
                return "Shamino says, \"This is " + DUNGEONS[source.quality] + ".\"";
            case 3021:
                return randomizeBooks(source) ? "" : null;
            case 3031:
            case 3033:
                var lever = game.usecode.nearest(source, 787, 20);
                if (lever == null || lever.frameIndex != 2) {
                    return null;
                }
                game.usecode.setFlag(function == 3031 ? SWITCH_WRONG : SWITCH_WRONG_2);
                return "You hear a click.";
            case 3030:
            case 3034:
                if (!game.usecode.flag(function == 3030 ? SWITCH_WRONG : SWITCH_WRONG_2)) {
                    return null;
                }
                var wall = game.usecode.nearest(source, 828, 25);
                if (wall == null) {
                    return null;
                }
                new ItemInteraction(game).change(wall, 845, wall.frameIndex);
                return "A hidden passage opens.";
            case 3037:
            case 3045:
                int flag = function == 3037 ? SWITCH_CONTROL : SWITCH_TOMBKINGS;
                if (game.usecode.flag(flag) || game.usecode.nearby(game.avatar, 788, 30).stream()
                        .noneMatch(control -> control.frameIndex == 0)) {
                    return null;
                }
                game.usecode.setFlag(flag);
                return "The mechanism clicks.";
            case 3038:
                boolean removed = false;
                for (var barrier : game.usecode.nearby(source, 1146, 30)) {
                    // Control, basement and Tomb of Kings use qualities 0, 1 and 2.
                    if (barrier.quality >= BARRIER_FLAGS.length || !game.usecode.flag(BARRIER_FLAGS[barrier.quality])) {
                        continue;
                    }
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
