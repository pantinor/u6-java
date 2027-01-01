package ultima6;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import ultima6.GameData.ObjectEntry;
import ultima6.NpcLoader.Npc;
import static ultima6.Usecode.*;

final class CombatSystem {

    private final GameData game;
    final Random random = new Random();
    final List<Npc> creatures = new ArrayList<>();
    private final Set<Npc> enemies = new java.util.LinkedHashSet<>();
    private final Set<Npc> engaged = new HashSet<>();
    private final Set<Npc> pursuers = new HashSet<>();
    private final Set<Npc> attackedFirst = new HashSet<>();
    private final Map<Npc, Integer> cooldown = new HashMap<>();
    private final Map<Npc, Integer> brawlers = new HashMap<>();
    private final Map<Npc, Movement.Actor> animations = new HashMap<>();
    final CombatResolver resolver;
    private int clock, brawlEnd;
    private Npc focus;
    boolean enabled;
    String notice;
    boolean partyChanged;

    CombatSystem(GameData game) {
        this.game = game;
        resolver = new CombatResolver(game, this);
    }

    void saveState(WorldSave save) throws java.io.IOException {
        enabled = save.bool(enabled);
        clock = save.number(clock);
        brawlEnd = save.number(brawlEnd);
        focus = save.npc(focus);
        save.actors(creatures);
        save.actors(enemies);
        save.actors(engaged);
        save.actors(pursuers);
        save.actors(attackedFirst);
        for (var timers : List.of(cooldown, brawlers)) {
            int count = save.count(timers.size(), game.objectCount());
            if (save.reading) {
                for (int i = 0; i < count; i++) {
                    var actor = save.npc(null);
                    WorldSave.check(actor != null);
                    timers.put(actor, save.number(0));
                }
            } else {
                for (var entry : timers.entrySet()) {
                    save.npc(entry.getKey());
                    save.number(entry.getValue());
                }
            }
        }
        resolver.saveState(save);
    }

    static int distance(ObjectEntry a, ObjectEntry b) {
        return Math.max(Math.abs(a.x - b.x), Math.abs(a.y - b.y));
    }

    boolean present(Npc n) {
        return n.currentChunk != null && n.map == game.worldMap.id && !n.hidden && n.hp > 0;
    }

    boolean busy(Npc n) {
        return engaged.contains(n) || enemies.contains(n) || brawlers.containsKey(n);
    }

    boolean hostile(Npc n) {
        return enemies.contains(n) && !n.scriptFlags.get(2);
    }

    boolean disabled(Npc n) {
        return n.hp <= 0 || n.scriptFlags.get(1) || n.scriptFlags.get(7);
    }

    boolean threatened() {
        return enemies.stream().anyMatch(n -> present(n) && distance(n, game.avatar) <= 16 && hostile(n));
    }

    void beginOpening() {
        for (Npc n : enemies) {
            if (n.shapeIndex == 883 && present(n)) {
                pursuers.add(n);
            }
        }
        if (!pursuers.isEmpty()) {
            enabled = true;
        }
    }

    boolean openingBattle() {
        return !pursuers.isEmpty();
    }

    boolean recover() {
        if (game.avatar.hp > 0 || !game.travelTo(WorldMap.BRITANNIA, 935, 1071, 0)) {
            return false;
        }
        for (Npc n : game.members) {
            if (n.body != null) {
                continue;
            }
            n.hp = n.strength;
            for (int flag : new int[]{1, 2, 3, 7, 8}) {
                n.scriptFlags.clear(flag);
            }
            motion(n).stand();
        }
        notice = null;
        return true;
    }

    void relocated() {
        game.renderer.clearMissiles();
        pursuers.clear();
        enabled = false;
        focus = null;
        engaged.clear();
        finishBrawl();
    }

    void provoke(Npc n) {
        if (!present(n) || game.members.contains(n)) {
            return;
        }
        n.schedule = NpcSimulation.IN_COMBAT;
        n.scriptFlags.clear(1);
        enemies.add(n);
    }

    void calm(Npc n) {
        enemies.remove(n);
        attackedFirst.remove(n);
        engaged.remove(n);
        if (focus == n) {
            focus = null;
        }
        game.simulation.resume(n);
    }

    String select(Npc n) {
        if (!present(n) || game.members.contains(n)) {
            return "Choose a living opponent.";
        }
        if (!enemies.contains(n)) {
            attackedFirst.add(n);
            if (n.id >= 0) {
                game.usecode.karma(-5);
            }
        }
        provoke(n);
        enabled = true;
        focus = n;
        return "Attacking " + n.name + " (" + n.hp + " HP)";
    }

    String toggle() {
        enabled = !enabled;
        focus = null;
        return enabled ? "Combat on. Click an opponent." : "Combat off.";
    }

    boolean peacefulGargoyles() {
        return game.members.contains(game.npcs.get(191)) || game.usecode.flag(WEARING_AMULET_SUBMISSION)
                || game.usecode.flag(SUBMITTED_TO_DRAXINUSOM);
    }

    boolean hatch(ObjectEntry egg) {
        var e = egg.egg;
        int shape = e.data3 > 0 ? e.data3 : e.data2 & 1023;
        int frame = e.data3 > 0 ? e.data2 & 255 : e.data2 >>> 10;
        if (shape <= 0 || shape >= game.records.size()) {
            return false;
        }
        var info = game.records.get(shape);
        if (!info.isNpc() && info.monster == null) {
            game.usecode.create(shape, frame, egg.x, egg.y, egg.z).temporary = true;
            if (shape == 895 || shape == 900 || shape == 768) {
                game.sound.accept(7);
            }
            return true;
        }
        int count = (e.data1 & 255) >>> 2;
        if (count == 0) {
            return false;
        }
        int total = 1 + random.nextInt(count);
        boolean placed = false;
        for (int i = 0; i < total; i++) {
            placed |= spawn(egg, shape, frame, e.data1 >>> 8, (e.data1 & 3) >= 2) != null;
        }
        return placed;
    }

    Npc spawn(ObjectEntry origin, int shape, int frame, int schedule, boolean evil) {
        var n = new Npc(-1, ItemNames.name(new ObjectEntry(shape, frame)), shape, frame, true, -1, null);
        var m = game.records.get(shape).monster;
        n.map = game.worldMap.id;
        n.z = origin.z;
        n.schedule = schedule;
        n.hp = n.strength = m == null || m.strength == 0 ? 15 : m.strength;
        n.dexterity = m == null || m.dexterity == 0 ? 12 : m.dexterity;
        n.combat = m == null || m.combat == 0 ? 12 : m.combat;
        n.intelligence = m == null ? 10 : m.intelligence;
        if (Magic.enemyCaster(n)) {
            n.magic = n.mana = n.intelligence;
        }
        for (int r = 0; r <= 5; r++) {
            for (int y = origin.y - r; y <= origin.y + r; y++) {
                for (int x = origin.x - r; x <= origin.x + r; x++) {
                    if (Math.max(Math.abs(x - origin.x), Math.abs(y - origin.y)) != r) {
                        continue;
                    }
                    int z = game.collision.landing(n, x, y, origin.z);
                    if (z < 0) {
                        continue;
                    }
                    if (m != null && m.loot != null) {
                        for (var loot : m.loot) {
                            if (loot.shape() > 0 && loot.shape() < game.records.size()
                                    && random.nextInt(100) < loot.chance()) {
                                equip(n, loot.shape(), Math.max(1, loot.quantity()));
                            }
                        }
                    }
                    if (shape == 883) {
                        equip(n, new int[]{605, 590, 593}[random.nextInt(3)], 1);
                        equip(n, random.nextBoolean() ? 1004 : 572, 1);
                        equip(n, random.nextInt(10) < 6 ? 569 : 570, 1);
                        equip(n, random.nextBoolean() ? 801 : 802, 1);
                        equip(n, 644, 15 + random.nextInt(41));
                        // createWinglessGargoyle also gives each worker one personal item.
                        switch (random.nextInt(10)) {
                            case 0 ->
                                equip(n, 645, 1);
                            case 1 ->
                                equip(n, 937, 1);
                            case 2, 3 ->
                                equip(n, Shapes.GOLD, 1);
                            default ->
                                equip(n, Shapes.FOOD, 1);
                        }
                        if (peacefulGargoyles()) {
                            evil = false;
                        }
                    }
                    game.register(n);
                    game.place(n, x, y, z);
                    creatures.add(n);
                    if (evil && schedule != NpcSimulation.SLEEP && schedule != NpcSimulation.WAIT) {
                        provoke(n);
                    }
                    return n;
                }
            }
        }
        return null;
    }

    private void equip(Npc n, int shape, int quantity) {
        var record = game.records.get(shape);
        int frame = 0;
        if (shape == Shapes.FOOD) {
            frame = ShapeInfo.getMonsterFood(n.shapeIndex);
            if (frame < 0) {
                frame = random.nextInt(Math.max(1, game.art.frameCount(shape)));
            }
        } else if (shape == 760 || shape == 937) {
            frame = random.nextInt(Math.max(1, game.art.frameCount(shape)));
        }
        var item = new ObjectEntry(shape, frame);
        if (record.ammo == Equipment.CHARGES) {
            item.quality = quantity;
        } else {
            item.quantity = quantity;
            if (record.getShapeClass() == Shapes.ShapeClass.QUANTITY) {
                item.quality = quantity;
            }
        }
        int slot = record.damage >= 0 ? Equipment.Slot.HAND.id : record.armor >= 0
                ? Equipment.preferred(item, record) : -1;
        if (slot >= 0 && (Equipment.Slot.of(slot) == null || n.equipped(Equipment.Slot.of(slot)) != null)) {
            slot = -1;
        }
        n.contain(item, slot);
    }

    boolean ambush(int shape, int id) {
        boolean found = false;
        for (var o : game.usecode.nearby(game.avatar, shape, 31)) {
            if (o instanceof Npc n && present(n) && !game.members.contains(n)) {
                provoke(n);
                found = true;
            }
        }
        if (id >= 0) {
            var n = game.npcs.get(id);
            if (present(n) && distance(n, game.avatar) <= 31) {
                provoke(n);
                found = true;
            }
        }
        return found;
    }

    boolean brawl(boolean pirates) {
        if (!brawlers.isEmpty()) {
            return false;
        }
        for (int id : pirates ? new int[]{224, 226, 230, 223, 221} : new int[]{67, 59, 66, 63, 68}) {
            Npc n = game.npcs.get(id);
            if (present(n) && !game.members.contains(n) && distance(n, game.avatar) <= 31) {
                brawlers.put(n, n.frameIndex);
            }
        }
        if (brawlers.size() < 2) {
            brawlers.clear();
            return false;
        }
        game.usecode.setFlag(BRAWLING);
        brawlEnd = clock + 60;
        return true;
    }

    private void finishBrawl() {
        if (brawlers.isEmpty()) {
            return;
        }
        brawlers.forEach((n, frame) -> n.frameIndex = frame);
        brawlers.clear();
        game.usecode.clearFlag(BRAWLING);
    }

    private Movement.Actor motion(Npc n) {
        return animations.computeIfAbsent(n, actor -> new Movement.Actor(game, actor));
    }

    boolean tick() {
        clock++;
        for (var member : game.members) {
            if (member.castDelay > 0) {
                member.castDelay--;
            }
        }
        boolean dirty = resolver.tick();
        if (game.travel.aboard() && !game.travel.riding()) {
            return dirty;
        }
        if (clock % 30 == 10) {
            boolean equipped = false;
            for (Npc n : game.members) {
                var sword = n.equipped(Equipment.Slot.HAND);
                if (sword == null || sword.shapeIndex != 637) {
                    continue;
                }
                equipped = true;
                int karma = game.npcs.get(246).experience;
                if (karma > 40 && random.nextInt(5) == 2 && present(n)) {
                    if (karma > 80 && random.nextInt(5) == 0) {
                        game.usecode.remove(sword);
                        equipped = false;
                    }
                    resolver.damage(null, n, 1 + random.nextInt(karma / 6), Equipment.Damage.LIGHTNING.id);
                    dirty = true;
                } else if (threatened() && present(n)) {
                    resolver.afflict(n, 3);
                    if (game.members.stream().noneMatch(p -> p.scriptFlags.get(2))) {
                        var living = game.members.stream().filter(this::present).toList();
                        resolver.afflict(living.get(random.nextInt(living.size())), 2);
                    }
                    dirty = true;
                }
            }
            if (equipped) {
                game.usecode.setFlag(CHAOS_SWORD_EQUIPPED);
            } else {
                game.usecode.clearFlag(CHAOS_SWORD_EQUIPPED);
            }
        }
        if (!brawlers.isEmpty()) {
            if (clock >= brawlEnd) {
                finishBrawl();
            } else if (clock % 3 == 0) {
                for (Npc n : brawlers.keySet()) {
                    motion(n).pose(n.frameIndex & 48, 3 + random.nextInt(3));
                }
            }
            dirty = true;
        }
        for (var n : engaged) {
            if (present(n) && !disabled(n)) {
                dirty |= motion(n).stand();
            }
        }
        engaged.clear();
        var foes = new ArrayList<Npc>();
        var allies = new ArrayList<Npc>();
        for (Npc n : game.members) {
            if (present(n)) {
                (n.scriptFlags.get(2) ? foes : allies).add(n);
            }
        }
        for (Npc n : enemies) {
            if (!present(n) || distance(n, game.avatar) > 20 || Math.abs(n.z - game.avatar.z) > 5) {
                continue;
            }
            (hostile(n) ? foes : allies).add(n);
        }
        if (foes.isEmpty()) {
            focus = null;
            return dirty;
        }
        if (!foes.contains(focus)) {
            focus = null;
        }
        for (Npc n : foes) {
            dirty |= act(n, allies, false);
        }
        for (Npc n : allies) {
            dirty |= act(n, foes, true);
        }
        return dirty;
    }

    private boolean act(Npc actor, List<Npc> opponents, boolean friendly) {
        if (!present(actor) || disabled(actor)) {
            return false;
        }
        int mode = friendly ? actor.attackMode : 0;
        boolean player = actor == game.avatar;
        if (player && friendly && !enabled) {
            return false;
        }
        Npc target = player && friendly ? focus : null;
        if (target == null && mode == 9) {
            return false;
        }
        Npc guard = game.avatar;
        if (mode == 4) {
            for (Npc n : game.members) {
                if (n.guarded && present(n)) {
                    guard = n;
                }
            }
        }
        int best = Integer.MAX_VALUE;
        if (target == null) {
            for (Npc other : opponents) {
                if (!present(other) || distance(actor, other) > 20
                        || ObjectUse.invisible(other) && distance(actor, other) > 1) {
                    continue;
                }
                int score = switch (mode) {
                    case 1 ->
                        other.hp;
                    case 2 ->
                        -other.strength;
                    case 4 ->
                        distance(guard, other);
                    case 8 ->
                        random.nextInt(10000);
                    default ->
                        distance(actor, other);
                };
                if (score < best) {
                    target = other;
                    best = score;
                }
            }
        }
        if (target == null || !present(target)) {
            return false;
        }
        engaged.add(actor);
        if (cooldown.getOrDefault(actor, 0) > clock) {
            return false;
        }
        if (actor.castDelay > 0) {
            return false;
        }
        if (!friendly && !game.members.contains(actor) && Magic.enemyTurn(game, actor, target)) {
            cooldown.put(actor, clock + 8);
            return true;
        }
        if (friendly && actor.autoAid && actor.hp * 3 <= actor.strength) {
            var bandage = game.inventory.find(actor, 827, -1, -1);
            if (bandage != null) {
                game.inventory.consumeOne(bandage);
                actor.hp = Math.min(actor.strength, actor.hp + 5);
                partyChanged = true;
                cooldown.put(actor, clock + 5);
                notice = actor.name + " uses a bandage.";
                return true;
            }
        }
        var direction = Direction.direction(target.x - actor.x, target.y - actor.y);
        if (mode == 7) {
            return !player && motion(actor).step(Direction.direction(-direction.dx, -direction.dy));
        }
        if (resolver.attack(actor, target)) {
            if (!present(actor)) {
                return true;
            }
            motion(actor).pose(direction.standingFrame(), 3 + random.nextInt(3));
            if (player) {
                game.facing = direction.standingFrame();
            }
            cooldown.put(actor, clock + Math.max(2, 8 - actor.dexterity / 5 - (mode == 3 ? 1 : 0)));
            return true;
        }
        if (distance(actor, target) <= 1) {
            return false;
        }
        if (player || mode == 5 || friendly && mode != 3 && distance(actor, game.avatar) > 10) {
            return false;
        }
        if (mode == 6 && distance(actor, target) > 2) {
            var side = Direction.direction(direction.dx - direction.dy, direction.dy + direction.dx);
            if (motion(actor).step(side)) {
                return true;
            }
        }
        if (motion(actor).step(direction)) {
            return true;
        }
        cooldown.put(actor, clock + 2);
        var step = NpcPathfinder.pursuit(game, actor, target);
        return step != null && motion(actor).step(step);
    }

    void erupt(ObjectEntry volcano) {
        game.sound.accept(7);
        for (var n : game.npcs) {
            blast(volcano, n);
        }
        for (var n : List.copyOf(creatures)) {
            blast(volcano, n);
        }
    }

    private void blast(ObjectEntry volcano, Npc n) {
        int d = distance(volcano, n);
        if (present(n) && d <= 6 && Math.abs(n.z - volcano.z) <= 5) {
            resolver.damage(null, n, 50 / Math.max(1, d), Equipment.Damage.FIRE.id);
        }
    }

    void defeated(Npc attacker, Npc n) {
        boolean peaceful = attackedFirst.remove(n);
        boolean enemy = enemies.remove(n) && !peaceful;
        engaged.remove(n);
        cooldown.remove(n);
        animations.remove(n);
        if (focus == n) {
            focus = null;
        }
        if (n.id == 55) {
            game.usecode.setFlag(CHUCKLES_KILLED);
        }
        if (game.members.contains(n)) {
            n.hp = 0;
            partyChanged = true;
            if (n == game.avatar) {
                motion(n).pose(n.frameIndex & 48, 13);
                notice = "Thou hast fallen. Press Enter to return to the castle.";
            } else if (n.body == null) {
                dropLoot(n);
                n.currentChunk.objects.remove(n);
                n.currentChunk = null;
                n.guarded = false;
                notice = n.name + " has died. Double-click the body to recover it.";
            }
            return;
        }
        if (n.id == 76 && game.members.contains(game.npcs.get(101))
                && (game.usecode.flag(MARNEY_SAVED) || game.usecode.flag(MARNEY_GONE))) {
            game.usecode.setFlag(MICHAEL_CAPTURED);
            n.hp = 1;
            n.schedule = NpcSimulation.WAIT;
            n.hidden = true;
            notice = "Renthar takes Michael into custody.";
        } else {
            n.hp = -n.strength / 3 - 1;
            if (enemy && attacker != null && game.members.contains(attacker)) {
                game.progression.award(attacker, game.progression.killReward(n));
            }
            dropLoot(n);
            notice = n.name + " dies.";
        }
        n.currentChunk.objects.remove(n);
        n.currentChunk = null;
        creatures.remove(n);
        if (pursuers.remove(n) && pursuers.isEmpty() && !threatened()) {
            enabled = false;
            partyChanged = true;
            notice = "The throne room is safe. Speak with Lord British.";
        }
    }

    // A map corpse may have the same NPC number. Only the actual body left by
    // this companion's most recent death can bring that companion back.
    Npc fallen(ObjectEntry body) {
        if (body == null || !body.corpse || body.hidden) {
            return null;
        }
        for (Npc n : game.members) {
            if (n.body == body && n.hp <= 0) {
                return n;
            }
        }
        return null;
    }

    String resurrect(Npc n, boolean fullHealth) {
        if (n == null || fallen(n.body) != n) {
            return "Choose a fallen companion or their body.";
        }
        var body = n.body;
        if (!game.inventory.reachable(body) || game.inventory.locked(body.owner)) {
            return "Bring the body of " + n.name + " within reach.";
        }
        var a = game.avatar;
        for (int radius = 1; radius <= 3; radius++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dx = -radius; dx <= radius; dx++) {
                    if (Math.max(Math.abs(dx), Math.abs(dy)) != radius) {
                        continue;
                    }
                    int x = a.x + dx, y = a.y + dy;
                    int z = game.collision.landing(n, x, y, a.z);
                    if (z < 0) {
                        continue;
                    }
                    revive(n, fullHealth, x, y, z);
                    return null;
                }
            }
        }
        return "There is no room for " + n.name + " to return here.";
    }

    private void revive(Npc n, boolean fullHealth, int x, int y, int z) {
        var body = n.body;
        game.usecode.remove(body);
        // Loot transfers clear the old slot. Only equipment still on the body is readied.
        for (var item : List.copyOf(body.contents)) {
            body.contents.remove(item);
            item.owner = null;
            n.contain(item, item.inventorySlot);
        }
        n.body = null;
        n.map = game.worldMap.id;
        n.hp = fullHealth ? n.strength : Math.max(1, n.strength / 2);
        n.castDelay = 0;
        for (int flag : new int[]{0, 1, 2, 3, 7, 8, 9, 10}) {
            n.scriptFlags.clear(flag);
        }
        game.place(n, x, y, z);
        motion(n).stand();
        partyChanged = true;
    }

    private void dropLoot(Npc n) {
        boolean companion = game.members.contains(n);
        var m = game.records.get(n.shapeIndex).monster;
        int shape = Shapes.getBodyShape(n.shapeIndex);
        ObjectEntry body = null;
        if (!companion && n.shapeIndex == 509) {
            game.usecode.create(Shapes.FOOD, ShapeInfo.getMonsterFood(n.shapeIndex), n.x, n.y, n.z);
        } else if (companion || m == null || !m.noBody) {
            body = new ObjectEntry(shape <= 0 ? 400 : shape, shape <= 0 ? 0 : Shapes.getBodyFrame(n.shapeIndex));
            body.corpse = true;
            body.bodyNpc = n.id;
            body.deceased = n.name;
            game.register(body);
            game.place(body, n.x, n.y, n.z);
            if (companion) {
                n.body = body;
            }
        }
        for (var item : List.copyOf(n.contents)) {
            // Innate attacks such as dragon breath are represented by weightless weapons.
            var info = game.records.get(item.shapeIndex);
            if (n.id < 0 && info.damage >= 0 && info.weight == 0) {
                game.usecode.remove(item);
                continue;
            }
            n.contents.remove(item);
            item.owner = null;
            if (body != null) {
                body.contain(item, companion ? item.inventorySlot : -1);
            } else {
                item.inventorySlot = -1;
                game.place(item, n.x, n.y, n.z);
                game.collision.index(item);
            }
        }
    }
}
