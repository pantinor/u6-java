package ultima6;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import ultima6.GameData.ObjectEntry;
import ultima6.NpcLoader.Npc;
import ultima6.NpcLoader.ScheduleEntry;

/**
 * U7 scheduling and formation rules applied to a single U6 map session.
 */
final class NpcSimulation implements AutoCloseable {

    static final int ACTIVE_RADIUS = 40, INACTIVE_RADIUS = 48;
    static final double STEP_SECONDS = .2, GAME_MINUTE_SECONDS = 5;
    static final int IN_COMBAT = 0, PACE_HORIZONTAL = 1, PACE_VERTICAL = 2, TALK = 3, DANCE = 4,
            EAT = 5, FARM = 6, TEND_SHOP = 7, MINE = 8, HOUND = 9, STAND = 10, LOITER = 11,
            WANDER = 12, BLACKSMITH = 13, SLEEP = 14, WAIT = 15, SIT = 16, GRAZE = 17,
            BAKE = 18, SEW = 19, SHY = 20, LAB = 21, THIEF = 22, WAITER = 23, SPECIAL = 24,
            TAG = 25, EAT_AT_INN = 26, PREACH = 28, PATROL = 29, DESK_WORK = 30, FOLLOW = 31;
    private static final int[][] FORMATION = {
        {-2, 2}, {2, 2}, {-4, 4}, {0, 4}, {4, 4}, {-2, 6}, {2, 6}
    };
    // Companion IDs from the mod's u6_npcs.uc.
    private static final Set<Integer> COMPANIONS = Set.of(1, 3, 4, 5, 7, 8, 9, 27, 87, 138, 191, 221, 223, 232);
    private final GameData game;
    private final State[] states;
    private final Set<ObjectEntry> furniture = new HashSet<>();
    private int minute;
    private double seconds, tick;
    private final NpcTaskExecutor planner = new NpcTaskExecutor();
    private boolean skipping, closed;

    private static final class State {

        final Movement.Actor motion;
        final Npc actor;
        final Random random;
        final ArrayDeque<NpcPathfinder.PathStep> path = new ArrayDeque<>();
        NpcTaskExecutor.Request pending;

        void cancelPath() {
            pending = null;
            path.clear();
        }
        ScheduleEntry daily;
        int x, y, phase, retry, cooldown;
        boolean active, travel;
        ObjectEntry station;

        State(GameData game, Npc actor) {
            this.actor = actor;
            motion = new Movement.Actor(game, actor);
            random = new Random(0x7531L + actor.id);
        }
    }

    NpcSimulation(GameData game) {
        this.game = game;
        minute = game.startMinute;
        states = new State[game.npcs.size()];
        for (Npc n : game.npcs) {
            states[n.id] = new State(game, n);
        }
    }

    int gameMinutes() {
        return minute;
    }

    // Pending path requests belong to the old worker. Replan from the saved
    // position, retaining the schedule, activity phase and reserved furniture.
    void saveState(WorldSave save) throws java.io.IOException {
        minute = save.number(minute);
        seconds = save.time(seconds);
        tick = save.time(tick);
        save.objects(furniture);
        if (save.reading && game.usecode.flag(Usecode.GYPSY_TIMER_STARTED)) {
            installCaravanSchedules();
        }
        for (State s : states) {
            int daily = save.number(s.actor.timetable.indexOf(s.daily));
            if (save.reading && daily >= 0) {
                s.daily = s.actor.timetable.get(daily);
            }
            s.x = save.number(s.x);
            s.y = save.number(s.y);
            s.phase = save.number(s.phase);
            s.retry = save.number(s.retry);
            s.cooldown = save.number(s.cooldown);
            s.active = save.bool(s.active);
            s.travel = save.bool(s.travel);
            s.station = save.ref(s.station);
        }
    }

    void start() {
        game.collision.prepareNavigation();
        for (State s : states) {
            s.x = s.actor.x;
            s.y = s.actor.y;
        }
        for (Npc n : game.members) {
            n.schedule = FOLLOW;
        }
        schedules(false);
    }

    private static int distance(Npc n, int x, int y) {
        return Math.max(Math.abs(n.x - x), Math.abs(n.y - y));
    }

    private void release(State s) {
        furniture.remove(s.station);
        s.station = null;
        s.cancelPath();
        s.cooldown = s.phase = s.retry = 0;
        s.actor.scriptFlags.clear(1);
    }

    private void schedules(boolean skip) {
        for (State s : states) {
            Npc n = s.actor;
            if (n.currentChunk == null || game.combat.busy(n) || n.timetable.isEmpty() || game.members.contains(n) || n.hp <= 0) {
                continue;
            }
            ScheduleEntry entry = NpcLoader.scheduleAt(n, minute);
            if (entry == null || entry.x >= GameData.SIZE || entry.y >= GameData.SIZE) {
                continue;
            }
            if (entry != s.daily) {
                release(s);
                s.daily = entry;
                n.schedule = entry.type;
                s.x = entry.x;
                s.y = entry.y;
                s.travel = distance(n, s.x, s.y) > 1;
                if (n.schedule != SLEEP && (n.frameIndex & 15) == 13) {
                    s.motion.stand();
                }
            }
            if (s.travel && (skip || distance(game.avatar, n.x, n.y) > INACTIVE_RADIUS
                    && distance(game.avatar, s.x, s.y) > INACTIVE_RADIUS)) {
                s.travel = !placeNear(s, s.x, s.y, 4);
            }
            if (!s.travel && n.schedule == SLEEP) {
                n.scriptFlags.set(1);
                s.motion.pose(n.frameIndex & 48, 13);
            }
            if (skip && !s.travel) {
                s.cancelPath();
                s.cooldown = 0;
                activity(s);
            }
        }
    }

    boolean update(float delta, Npc conversationTarget) {
        if (closed) {
            return false;
        }
        seconds += delta;
        tick += delta;
        boolean dirty = false;
        while (seconds >= GAME_MINUTE_SECONDS) {
            seconds -= GAME_MINUTE_SECONDS;
            advanceMinutes(1, false);
            dirty = true;
        }
        dirty |= processCompletedPaths(conversationTarget);
        if (tick < STEP_SECONDS) {
            return dirty;
        }
        tick %= STEP_SECONDS;
        dirty |= game.combat.tick();
        for (State s : states) {
            Npc n = s.actor;
            if (n.currentChunk == null || n.hidden || game.combat.busy(n) || n.hp <= 0) {
                s.cancelPath();
                continue;
            }
            if (n == conversationTarget || game.members.contains(n)) {
                continue;
            }
            if (s.daily == null && (n.schedule != LOITER || !game.records.get(n.shapeIndex).isNpc())) {
                continue;
            }
            int d = distance(game.avatar, n.x, n.y);
            s.active = d <= (s.active ? INACTIVE_RADIUS : ACTIVE_RADIUS);
            if (!s.active) {
                s.cancelPath();
                if (s.travel && distance(game.avatar, s.x, s.y) <= ACTIVE_RADIUS) {
                    // Enter from outside the viewport when a distant routine leads here.
                    int x = game.avatar.x + (n.x - game.avatar.x) * 35 / d;
                    int y = game.avatar.y + (n.y - game.avatar.y) * 35 / d;
                    dirty |= placeNear(s, x, y, 5);
                } else if (s.travel && distance(game.avatar, s.x, s.y) > INACTIVE_RADIUS) {
                    s.travel = !placeNear(s, s.x, s.y, 4);
                    if (!s.travel && n.schedule == SLEEP) {
                        n.scriptFlags.set(1);
                        s.motion.pose(n.frameIndex & 48, 13);
                    }
                    dirty |= !s.travel;
                }
                continue;
            }
            if (s.pending != null) {
                continue;
            }
            if (s.cooldown > 0) {
                s.cooldown--;
                continue;
            }
            dirty |= activity(s);
        }
        if (game.step == 0) {
            dirty |= regroup();
        }
        return dirty;
    }

    void advanceMinutes(int amount, boolean skip) {
        if (amount <= 0) {
            return;
        }
        if (skip) {
            beforeRelocation();
        }
        for (Npc member : game.members) {
            for (var item : member.contents) {
                if (item.shapeIndex != Shapes.LIT_TORCH || item.inventorySlot < 0) {
                    continue;
                }
                int remaining = (item.quality == 0 ? 60 : item.quality) - amount;
                if (remaining <= 0) {
                    item.shapeIndex = Shapes.TORCH;
                }
                item.quality = remaining <= 0 ? 255 : remaining;
            }
        }
        int previous = minute;
        minute += amount;
        int recovered = minute / 10 - previous / 10;
        if (recovered > 0) {
            for (Npc n : game.members) {
                if (n.hp > 0 && n.hp < n.strength && ObjectUse.wearing(n, 298)) {
                    n.hp = Math.min(n.strength, n.hp + recovered);
                    game.combat.partyChanged = true;
                }
                if (n.hp > 0 && n.mana < n.magic) {
                    n.mana = Math.min(n.magic, n.mana + recovered);
                    game.combat.partyChanged = true;
                }
            }
        }
        for (int h = previous / 60; h < minute / 60; h++) {
            for (Npc n : game.members) {
                if (n.hp <= 0) {
                    continue;
                }
                n.food = Math.max(0, n.food - 1);
                if (n.food <= 9) {
                    var food = game.inventory.partyFood();
                    if (!food.isEmpty()) {
                        game.inventory.eat(food.get(0), n);
                    }
                }
            }
        }
        if (previous / 180 != minute / 180 || skip) {
            skipping = skip;
            try {
                schedules(skip);
            } finally {
                skipping = false;
            }
        }
    }

    private boolean placeNear(State s, int x, int y, int radius) {
        for (int r = 0; r <= radius; r++) {
            for (int dy = -r; dy <= r; dy++) {
                for (int dx = -r; dx <= r; dx++) {
                    if (Math.max(Math.abs(dx), Math.abs(dy)) != r) {
                        continue;
                    }
                    int tx = x + dx, ty = y + dy;
                    if (!game.collision.passable(s.actor, tx, ty)) {
                        continue;
                    }
                    s.cancelPath();
                    game.place(s.actor, tx, ty, game.collision.lift(tx, ty, s.actor.z));
                    s.motion.stand();
                    return true;
                }
            }
        }
        return false;
    }

    private boolean activity(State s) {
        Npc n = s.actor;
        int type = n.schedule;
        if (!s.path.isEmpty()) {
            if (s.motion.step(s.path.remove())) {
                return true;
            }
            s.cancelPath();
        }
        if (s.travel) {
            int tolerance = game.collision.passable(n, s.x, s.y) ? 0 : 1;
            if (distance(n, s.x, s.y) <= tolerance) {
                s.travel = false;
            } else {
                return walk(s, s.x, s.y, tolerance);
            }
        }
        s.cooldown = 5 + s.random.nextInt(6);
        int phase = s.phase++;
        switch (type) {
            case WAIT:
            case STAND:
            case IN_COMBAT:
            case SPECIAL:
                return s.motion.stand();
            case PACE_HORIZONTAL:
            case PACE_VERTICAL:
                int offset = phase % 2 == 0 ? 4 : -4;
                return walk(s, s.x + (type == PACE_HORIZONTAL ? offset : 0), s.y + (type == PACE_VERTICAL ? offset : 0), 0);
            case TALK:
            case HOUND:
                return walk(s, game.avatar.x, game.avatar.y, 3);
            case DANCE:
                return s.motion.pose(Direction.values()[phase % 8].standingFrame(), 15);
            case SLEEP:
            case SIT:
            case EAT_AT_INN:
            case DESK_WORK:
                return settle(s);
            default:
                int pose = workPose(type, phase);
                if (pose >= 0) {
                    if (s.station == null) {
                        s.station = nearestStation(s, 12);
                    }
                    int facing = n.frameIndex & 48;
                    if (s.station != null) {
                        ObjectEntry o = s.station;
                        if (distance(n, o.x, o.y) > 2) {
                            return walk(s, o.x, o.y, 2);
                        }
                        facing = Direction.direction(o.x - n.x, o.y - n.y).standingFrame();
                    }
                    return s.motion.pose(facing, phase % 3 == 2 ? 0 : pose);
                }
                int range = type == PATROL ? 8 : 4;
                int x = s.x + s.random.nextInt(2 * range + 1) - range;
                int y = s.y + s.random.nextInt(2 * range + 1) - range;
                if (game.collision.passable(n, x, y)) {
                    return walk(s, x, y, 0);
                }
                return s.motion.stand();
        }
    }

    private boolean walk(State s, int x, int y, int tolerance) {
        Npc n = s.actor;
        if (distance(n, x, y) <= tolerance) {
            return s.motion.stand();
        }
        request(s, x, y, tolerance, false);
        return false;
    }

    private void request(State s, int x, int y, int tolerance, boolean follower) {
        if (closed || skipping || s.pending != null) {
            return;
        }
        var request = new NpcTaskExecutor.Request(s.actor, x, y, tolerance, !follower && s.travel, follower);
        if (planner.submit(game.collision.snapshot(s.actor), request)) {
            s.pending = request;
            s.cooldown = 0;
        } else {
            s.cooldown = 1;
        }
    }

    private boolean processCompletedPaths(Npc conversationTarget) {
        var completed = new java.util.ArrayList<NpcTaskExecutor.Result>();
        while (completed.size() < 16) {
            var result = planner.poll();
            if (result == null) {
                break;
            }
            completed.add(result);
        }
        completed.sort(java.util.Comparator.comparingInt(result -> result.request.npcId));
        boolean dirty = false;
        for (var result : completed) {
            var r = result.request;
            State s = states[r.npcId];
            if (s.pending != r) {
                continue;
            }
            s.pending = null;
            Npc n = s.actor;
            if (n.currentChunk == null || n.hidden || game.combat.busy(n) || n.hp <= 0 || n == conversationTarget
                    || n.x != r.startX || n.y != r.startY || n.z != r.startZ
                    || r.follower != game.members.contains(n)) {
                continue;
            }
            if (r.follower) {
                if (distance(game.avatar, r.goalX, r.goalY) > 2) {
                    continue;
                }
                if (result.path != null && !result.path.isEmpty()) {
                    s.path.add(result.path.get(0));
                } else if (distance(n, game.avatar.x, game.avatar.y) > 32) {
                    dirty |= placeNear(s, game.avatar.x, game.avatar.y, 6);
                }
                continue;
            }
            if (!s.active || distance(game.avatar, n.x, n.y) > INACTIVE_RADIUS
                    || r.travel && (!s.travel || r.goalX != s.x || r.goalY != s.y)) {
                continue;
            }
            if (result.path != null) {
                s.retry = 0;
                s.path.addAll(result.path);
                if (result.path.isEmpty()) {
                    s.travel = false;
                }
            } else {
                s.cooldown = 5 + s.random.nextInt(6);
                s.retry++;
                if (s.travel && s.retry >= 3 && distance(game.avatar, n.x, n.y) > 28) {
                    s.travel = !placeNear(s, r.goalX, r.goalY, 4);
                    dirty |= !s.travel;
                }
                dirty |= s.motion.stand();
            }
        }
        return dirty;
    }

    boolean hasPendingPaths() {
        for (State s : states) {
            if (s.pending != null) {
                return true;
            }
        }
        return false;
    }

    void resume(Npc actor) {
        var state = states[actor.id];
        release(state);
        state.daily = null;
        actor.schedule = LOITER;
        schedules(false);
    }

    boolean scriptedSchedule(int id, int x, int y, int z, int schedule) {
        var s = states[id];
        var n = s.actor;
        if (n.currentChunk == null || n.hp <= 0 || game.members.contains(n)) {
            return false;
        }
        release(s);
        game.place(n, x, y, z);
        n.schedule = schedule;
        s.x = x;
        s.y = y;
        s.travel = false;
        if (schedule == SLEEP) {
            n.scriptFlags.set(1);
            s.motion.pose(n.frameIndex & 48, 13);
        } else {
            s.motion.stand();
        }
        return true;
    }

    // gypsy_schedules.uc rows are NPC, weekday, period, schedule, x and y.
    private static final int[][] CARAVAN = {
        {56, 0, 0, 14, 1236, 1315},
        {56, 0, 2, 11, 1215, 1293},
        {56, 0, 7, 26, 1199, 1262},
        {27, 0, 0, 14, 1224, 1325},
        {27, 0, 2, 4, 1217, 1294},
        {27, 0, 7, 26, 1214, 1263},
        {44, 0, 0, 14, 1213, 1317},
        {44, 0, 2, 11, 1215, 1297},
        {44, 0, 7, 26, 1204, 1265},
        {45, 0, 0, 14, 1234, 1311},
        {45, 0, 2, 11, 1228, 1294},
        {45, 0, 7, 26, 1220, 1274},
        {98, 0, 0, 14, 1215, 1323},
        {98, 0, 2, 11, 1209, 1287},
        {98, 0, 7, 7, 1206, 1260},
        {104, 0, 0, 14, 1280, 2471},
        {104, 0, 4, 11, 1237, 2256},
        {104, 0, 7, 26, 1237, 2256},
        {56, 1, 0, 14, 782, 513},
        {56, 1, 2, 11, 743, 521},
        {56, 1, 7, 26, 716, 486},
        {27, 1, 0, 14, 781, 523},
        {27, 1, 2, 4, 743, 518},
        {27, 1, 7, 26, 700, 479},
        {44, 1, 0, 14, 793, 523},
        {44, 1, 2, 11, 745, 513},
        {44, 1, 7, 26, 700, 473},
        {45, 1, 0, 14, 793, 516},
        {45, 1, 2, 11, 747, 528},
        {45, 1, 7, 26, 715, 488},
        {98, 1, 0, 7, 786, 525},
        {98, 1, 2, 11, 745, 514},
        {98, 1, 7, 11, 703, 479},
        {104, 1, 0, 14, 1144, 1891},
        {104, 1, 4, 11, 1192, 1785},
        {104, 1, 7, 26, 1192, 1785},
        {56, 2, 0, 14, 782, 513},
        {56, 2, 2, 11, 743, 521},
        {56, 2, 7, 26, 716, 486},
        {27, 2, 0, 14, 781, 523},
        {27, 2, 2, 4, 743, 518},
        {27, 2, 7, 26, 700, 479},
        {44, 2, 0, 14, 793, 523},
        {44, 2, 2, 11, 745, 513},
        {44, 2, 7, 26, 700, 473},
        {45, 2, 0, 14, 793, 516},
        {45, 2, 2, 11, 747, 528},
        {45, 2, 7, 26, 715, 488},
        {98, 2, 0, 7, 786, 525},
        {98, 2, 2, 11, 745, 514},
        {98, 2, 7, 11, 703, 479},
        {104, 2, 0, 14, 1144, 1891},
        {104, 2, 4, 11, 1192, 1785},
        {104, 2, 7, 26, 1192, 1785},
        {56, 3, 0, 14, 1278, 2260},
        {56, 3, 2, 11, 1259, 2273},
        {56, 3, 7, 26, 1252, 2258},
        {27, 3, 0, 14, 1268, 2255},
        {27, 3, 2, 4, 1261, 2279},
        {27, 3, 7, 26, 1232, 2288},
        {44, 3, 0, 14, 1274, 2266},
        {44, 3, 2, 11, 1253, 2279},
        {44, 3, 7, 26, 1258, 2259},
        {45, 3, 0, 14, 1278, 2256},
        {45, 3, 2, 11, 1254, 2273},
        {45, 3, 7, 26, 1241, 2256},
        {98, 3, 0, 7, 1280, 2259},
        {98, 3, 2, 11, 1242, 2287},
        {98, 3, 7, 11, 1243, 2256},
        {104, 3, 0, 14, 1045, 1356},
        {104, 3, 4, 11, 1206, 1264},
        {104, 3, 7, 26, 1206, 1264},
        {56, 4, 0, 7, 1192, 1767},
        {56, 4, 2, 11, 1210, 1785},
        {56, 4, 7, 26, 1210, 1785},
        {27, 4, 0, 14, 1268, 2255},
        {27, 4, 2, 4, 1261, 2279},
        {27, 4, 7, 26, 1232, 2288},
        {44, 4, 0, 14, 1274, 2266},
        {44, 4, 2, 11, 1253, 2279},
        {44, 4, 7, 26, 1258, 2259},
        {45, 4, 0, 14, 1278, 2256},
        {45, 4, 2, 11, 1241, 2285},
        {45, 4, 7, 26, 1241, 2256},
        {98, 4, 0, 7, 1280, 2259},
        {98, 4, 2, 11, 1242, 2287},
        {98, 4, 7, 11, 1243, 2256},
        {104, 4, 0, 14, 1045, 1356},
        {104, 4, 4, 11, 1206, 1264},
        {104, 4, 7, 26, 1206, 1264},
        {27, 5, 0, 14, 1224, 1325},
        {27, 5, 2, 4, 1217, 1294},
        {27, 5, 7, 26, 1214, 1263},
        {44, 5, 0, 14, 1213, 1317},
        {44, 5, 2, 11, 1215, 1297},
        {44, 5, 7, 26, 1204, 1265},
        {45, 5, 0, 14, 1234, 1311},
        {45, 5, 2, 11, 1228, 1294},
        {45, 5, 7, 26, 1220, 1274},
        {98, 5, 0, 14, 1215, 1323},
        {98, 5, 2, 11, 1209, 1287},
        {98, 5, 7, 7, 1206, 1260},
        {56, 5, 0, 14, 1278, 2260},
        {56, 5, 2, 11, 1229, 2283},
        {56, 5, 7, 26, 1242, 2258},
        {104, 5, 0, 14, 1280, 2471},
        {104, 5, 4, 11, 1240, 2256},
        {104, 5, 7, 26, 1221, 2256},
        {27, 6, 0, 14, 1224, 1325},
        {27, 6, 2, 4, 1217, 1294},
        {27, 6, 7, 26, 1214, 1263},
        {44, 6, 0, 14, 1213, 1317},
        {44, 6, 2, 11, 1215, 1297},
        {44, 6, 7, 26, 1204, 1265},
        {45, 6, 0, 14, 1234, 1311},
        {45, 6, 2, 11, 1228, 1294},
        {45, 6, 7, 26, 1220, 1274},
        {98, 6, 0, 14, 1215, 1323},
        {98, 6, 2, 11, 1209, 1287},
        {98, 6, 7, 7, 1206, 1260},
        {56, 6, 0, 14, 1236, 1315},
        {56, 6, 2, 11, 1215, 1293},
        {56, 6, 7, 26, 1199, 1262},
        {104, 6, 0, 14, 1280, 2471},
        {104, 6, 4, 11, 1240, 2256},
        {104, 6, 7, 26, 1221, 2256}
    };

    void startCaravan() {
        if (game.usecode.flag(Usecode.GYPSY_TIMER_STARTED)) {
            return;
        }
        installCaravanSchedules();
        game.usecode.setFlag(Usecode.GYPSY_TIMER_STARTED);
        schedules(false);
    }

    private void installCaravanSchedules() {
        for (int[] row : CARAVAN) {
            var npc = game.npcs.get(row[0]);
            if (row[1] == 0 && row[2] == 0) {
                npc.timetable.clear();
            }
            npc.timetable.add(new ScheduleEntry(1 << row[1], row[2], row[3], row[4], row[5], 0));
        }
    }

    void arrived() {
        schedules(false);
    }

    void beforeRelocation() {
        for (State s : states) {
            s.cancelPath();
            s.active = false;
        }
    }

    @Override
    public void close() {
        closed = true;
        beforeRelocation();
        planner.close();
    }

    private static int workPose(int type, int phase) {
        switch (type) {
            case EAT:
                return 3;
            case FARM:
                return 12;
            case PREACH:
                return 14;
            case MINE:
            case BLACKSMITH:
            case BAKE:
            case SEW:
            case LAB:
                return phase % 2 == 0 ? 4 : 6;
            default:
                return -1;
        }
    }

    private static boolean workstation(int type, int shape) {
        switch (type) {
            case BLACKSMITH:
                return shape == 991 || shape == 739 || shape == 431; // anvil, firepit, bellows
            case BAKE:
                return shape == 664 || shape == 831; // stove, oven
            case SEW:
                return shape == 651 || shape == 261; // spinning wheel, loom
            case LAB:
                return shape == 995; // cauldron
            case PREACH:
                return shape == 697; // podium
            default:
                return false;
        }
    }

    private ObjectEntry nearestStation(State s, int radius) {
        ObjectEntry best = null;
        int nearest = radius + 1;
        for (int cy = Math.max(0, s.y - radius) / 16; cy <= Math.min(GameData.SIZE - 1, s.y + radius) / 16; cy++) {
            for (int cx = Math.max(0, s.x - radius) / 16; cx <= Math.min(GameData.SIZE - 1, s.x + radius) / 16; cx++) {
                for (ObjectEntry item : game.chunkAt(cx * 16, cy * 16).objects) {
                    int shape = item.shapeIndex, type = s.actor.schedule;
                    boolean matches = type == SLEEP ? shape == 696 || shape == 1011 || shape == 363 || shape == 312
                            : type == SIT || type == EAT_AT_INN || type == DESK_WORK ? shape == 873 || shape == 292
                                    : workstation(type, shape);
                    if (!matches || item.hidden || furniture.contains(item) || Math.abs(item.z - s.actor.z) > 4) {
                        continue;
                    }
                    int d = Math.max(Math.abs(item.x - s.x), Math.abs(item.y - s.y));
                    if (d < nearest) {
                        best = item;
                        nearest = d;
                    }
                }
            }
        }
        return best;
    }

    private static final int[] SEAT_DX = {0, 1, 0, -1}, SEAT_DY = {-1, 0, 1, 0};

    private boolean settle(State s) {
        Npc n = s.actor;
        boolean sleep = n.schedule == SLEEP;
        int facing = n.frameIndex & 48;
        if (s.station == null || s.station.currentChunk == null) {
            furniture.remove(s.station);
            s.station = nearestStation(s, 6);
            if (s.station != null) {
                furniture.add(s.station);
            }
        }
        if (s.station != null) {
            ObjectEntry f = s.station;
            int dir = f.frameIndex & 3;
            int x = sleep ? f.x : f.x + SEAT_DX[dir], y = sleep ? f.y : f.y + SEAT_DY[dir];
            if (distance(n, x, y) > (sleep ? 2 : 1) && s.retry < 2) {
                return walk(s, x, y, sleep ? 2 : 0);
            }
            facing = sleep ? (f.shapeIndex == 696 ? 32 : 0)
                    : Direction.direction(SEAT_DX[dir], SEAT_DY[dir]).standingFrame();
        }
        n.scriptFlags.set(1, sleep);
        int pose = sleep ? 13 : n.schedule == EAT_AT_INN && s.phase % 3 == 0 ? 3 : 10;
        return s.motion.pose(facing, pose);
    }

    boolean eligible(Npc n) {
        return COMPANIONS.contains(n.id) && n.currentChunk != null && n.hp > 0 && !game.members.contains(n);
    }

    String recruit(Npc actor) {
        if ((!eligible(actor) && actor.id != 6) || game.members.contains(actor) || actor.hp <= 0 || game.npcs.get(actor.id) != actor) {
            return "That companion cannot join.";
        }
        if (distance(game.avatar, actor.x, actor.y) > 3 || Math.abs(actor.z - game.avatar.z) > 3) {
            return "Move closer to " + actor.name + ".";
        }
        if (game.members.size() >= 8) {
            return "The party is full.";
        }
        State s = states[actor.id];
        release(s);
        game.members.add(actor);
        if (actor.id == 6) {
            game.usecode.setFlag(Usecode.SHERRY_IN_PARTY);
        }
        actor.schedule = FOLLOW;
        actor.met = true;
        s.motion.stand();
        return actor.name + " joined the party.";
    }

    void dismiss(Npc n) {
        if (n == game.avatar || n.body != null || !game.members.remove(n)) {
            return;
        }
        State s = states[n.id];
        release(s);
        if (n.id == 6) {
            game.usecode.clearFlag(Usecode.SHERRY_IN_PARTY);
        }
        n.guarded = false;
        s.daily = null;
        s.x = n.x;
        s.y = n.y;
        s.travel = false;
        n.schedule = LOITER;
        s.motion.stand();
        schedules(false);
        s.cooldown = 25;
    }

    void follow(int previousX, int previousY) {
        for (int i = 1; i < game.members.size(); i++) {
            Npc n = game.members.get(i);
            if (game.combat.busy(n) || n.hp <= 0) {
                continue;
            }
            if (n.x == game.avatar.x && n.y == game.avatar.y) {
                states[n.id].cancelPath();
                game.place(n, previousX, previousY, game.collision.lift(previousX, previousY, n.z));
            } else {
                followStep(states[n.id], i);
            }
        }
    }

    private boolean regroup() {
        boolean changed = false;
        for (int i = 1; i < game.members.size(); i++) {
            State s = states[game.members.get(i).id];
            if (game.combat.busy(s.actor) || s.actor.hp <= 0) {
                continue;
            }
            if (distance(s.actor, game.avatar.x, game.avatar.y) > FORMATION[i - 1][1] + 1) {
                changed |= followStep(s, i);
            } else {
                s.cancelPath();
                changed |= s.motion.stand();
            }
        }
        return changed;
    }

    private boolean followStep(State s, int index) {
        Npc n = s.actor, avatar = game.avatar;
        int distance = distance(n, avatar.x, avatar.y);
        if (distance > 72) {
            return placeNear(s, avatar.x, avatar.y, 6);
        }
        int[] slot = FORMATION[index - 1];
        int right = slot[0], behind = slot[1];
        int x = avatar.x, y = avatar.y;
        switch (game.facing) {
            case 48:
                x -= behind;
                y += right;
                break;
            case 16:
                x -= right;
                y -= behind;
                break;
            case 32:
                x += behind;
                y -= right;
                break;
            default:
                x += right;
                y += behind;
        }
        int dx = x - n.x, dy = y - n.y;
        if (dx == 0 && dy == 0) {
            s.cancelPath();
            return s.motion.stand();
        }
        if (s.motion.step(Direction.direction(dx, dy)) || dx != 0 && dy != 0
                && (s.motion.step(Direction.direction(dx, 0)) || s.motion.step(Direction.direction(0, dy)))) {
            s.cancelPath();
            return true;
        }
        if (distance <= behind + 1) {
            s.cancelPath();
            return s.motion.stand();
        }
        if (!s.path.isEmpty() && s.motion.step(s.path.remove())) {
            return true;
        }
        request(s, avatar.x, avatar.y, 2, true);
        return s.motion.stand();
    }
}
