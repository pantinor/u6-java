package ultima6;

import java.util.Locale;
import java.util.Set;
import ultima6.GameData.ObjectEntry;
import ultima6.NpcLoader.Npc;

final class ObjectUse {

    private final GameData game;
    private final ItemInteraction actions;
    private static final Set<String> WISHES = Set.of("food", "mutton", "wine", "fruit", "mead");

    static final String[] POTIONS = {"Awaken", "Heal", "Cure", "Poison", "Sleep", "Protect", "X-ray", "Invisibility"};

    ObjectUse(GameData game) {
        this.game = game;
        actions = new ItemInteraction(game);
    }

    static int[] coordinates(String input) {
        var m = java.util.regex.Pattern.compile("(\\d{1,4})\\s*([NS]?)\\s*[, ]\\s*(\\d{1,4})\\s*([EW]?)")
                .matcher(input.strip().toUpperCase(Locale.ROOT));
        if (!m.matches() || m.group(2).isEmpty() != m.group(4).isEmpty()) {
            return null;
        }
        int x = Integer.parseInt(m.group(1)), y = Integer.parseInt(m.group(3));
        if (!m.group(2).isEmpty()) {
            int latitude = x;
            x = 0x3a5 + (m.group(4).equals("W") ? -10 : 10) * y;
            y = 0x46e + (m.group(2).equals("N") ? -10 : 10) * latitude;
        }
        return NavigationMap.inside(x, y) ? new int[]{x, y} : null;
    }

    static boolean churn(ObjectEntry item) {
        return item.shapeIndex == 863 && item.frameIndex >= 15 && item.frameIndex <= 17;
    }

    static boolean fixture(ObjectEntry item) {
        return churn(item) || Travel.horse(item) || switch (item.shapeIndex) {
            case 290, 291, 322, 372, 435, 481, 500, 1195 ->
                true;
            case 1116, 1117 ->
                true;
            case 828, 845 ->
                (item.frameIndex & 31) < 20;
            case 252, 268, 284, 442, 470, 526, 689, 690, 692, 695, 702, 704, 705, 714, 740, 744, 745, 791, 825, 889, 949, 950, 1017, 1136, 1185, 1201, 1232, 1233, 1241, 1258, 1266 ->
                true;
            default ->
                false;
        };
    }

    static boolean targeted(int shape) {
        return switch (shape) {
            case Shapes.POTION, 624, 625, 627, 641, 1164, 1260, 1261, 1262 ->
                true;
            default ->
                false;
        };
    }

    static boolean portable(int shape) {
        return switch (shape) {
            case 650, 689, 690, 692, 704, 729, 745, 760, 810, 1165, 1232 ->
                true;
            default ->
                false;
        };
    }

    static boolean wearing(Npc n, int shape) {
        for (var item : n.contents) {
            if (item.inventorySlot >= 0 && item.shapeIndex == shape) {
                return true;
            }
        }
        return false;
    }

    static boolean invisible(Npc n) {
        return n.scriptFlags.get(0) || wearing(n, 296);
    }

    boolean storm() {
        for (Npc n : game.members) {
            if (game.combat.present(n) && wearing(n, 1247)) {
                return true;
            }
        }
        return false;
    }

    String wish(ObjectEntry fountain, String word) {
        if (fountain.shapeIndex != 1258 || !game.inventory.reachable(fountain)) {
            return "Out of reach.";
        }
        if (!WISHES.contains(word.strip().toLowerCase(Locale.ROOT))) {
            return "Failed.";
        }
        if (game.combat.random.nextInt(4) != 0) {
            return "No effect.";
        }
        var meat = new ObjectEntry(Shapes.FOOD, 14);
        if (!give(meat)) {
            return "You got food, but cannot carry it.";
        }
        return "You got food!";
    }

    private boolean give(ObjectEntry item) {
        var a = game.avatar;
        if (game.inventory.weight(a) + game.inventory.weight(item) > game.inventory.capacity(a)) {
            return false;
        }
        var pack = a.equipped(Equipment.Slot.BACKPACK);
        game.register(item);
        (pack == null ? a : pack).contain(item, -1);
        return true;
    }

    String target(ObjectEntry tool, ObjectEntry target, int x, int y) {
        if (!game.usecode.items.carried(tool)) {
            return "Carry this item first.";
        }
        switch (tool.shapeIndex) {
            case Shapes.POTION:
                if (!(target instanceof Npc n) || !game.members.contains(n) || !game.combat.present(n)) {
                    return "Select a living party member.";
                }
                return drink(tool, n);
            case 627, 641:
                return lock(tool, target);
            case 624, 625:
                if (tool.shapeIndex == 625 && target != null && (target.shapeIndex == 1190 || target.shapeIndex == 1191)) {
                    return game.usecode.items.target(tool, target);
                }
                return dig(tool, x, y);
            default:
                return staff(tool, target);
        }
    }

    private String drink(ObjectEntry potion, Npc n) {
        int color = potion.frameIndex & 31;
        var resolver = game.combat.resolver;
        switch (color) {
            case 0 ->
                n.scriptFlags.clear(1);
            case 1 ->
                n.hp = Math.min(n.strength, n.hp + Math.max(5, n.strength / 2));
            case 2 ->
                n.scriptFlags.clear(8);
            case 3 ->
                resolver.afflict(n, 8);
            case 4 ->
                resolver.afflict(n, 1);
            case 5 ->
                resolver.afflict(n, 9);
            case 6 ->
                resolver.afflict(n, 10);
            case 7 ->
                resolver.afflict(n, 0);
            default -> {
                return "Unknown potion.";
            }
        }
        game.inventory.consumeOne(potion);
        game.combat.partyChanged = true;
        return n.name + " drinks the potion. " + POTIONS[color] + ".";
    }

    private String lock(ObjectEntry key, ObjectEntry door) {
        if (door == null || !game.inventory.reachable(door) || game.inventory.locked(door.owner)) {
            return "Choose a nearby door or chest.";
        }
        boolean chest = door.shapeIndex == 522 || door.shapeIndex == 800;
        if ((door.shapeIndex == 828 || door.shapeIndex == 845) && !fixture(door)) {
            return "This grate needs a mechanism.";
        }
        if (!chest && ItemInteraction.pairedDoor(door.shapeIndex) < 0) {
            return "Choose a door or chest.";
        }
        int state = door.frameIndex & 3;
        if (!chest && state == 3) {
            return "Magically locked.";
        }
        if (!chest && state == 1) {
            return "Close the door first.";
        }
        if (key.shapeIndex == 627) {
            if (door.quality != 0) {
                return "This lock requires a key.";
            }
            if (game.combat.random.nextInt(30) >= game.avatar.dexterity) {
                game.inventory.consumeOne(key);
                return "The pick broke.";
            }
        } else if (door.quality == 0 || door.quality != key.quality) {
            return "That key does not fit.";
        }
        boolean locked = chest ? door.shapeIndex == 522 : state == 2;
        if (chest) {
            actions.change(door, locked ? 800 : 522, 0);
        } else {
            actions.change(door, door.shapeIndex, door.frameIndex ^ 2);
        }
        return locked ? "Unlocked." : "Locked.";
    }

    private String dig(ObjectEntry tool, int x, int y) {
        var a = game.avatar;
        if (tool.owner != a || tool.inventorySlot < 0) {
            return "Ready the tool first.";
        }
        if (!NavigationMap.inside(x, y) || Math.max(Math.abs(a.x - x), Math.abs(a.y - y)) > 1
                || !game.collision.canPlace(tool, x, y, a.z)) {
            return "Dig beside thee.";
        }
        if (game.worldMap != WorldMap.DUNGEONS_1 && game.worldMap != WorldMap.DUNGEONS_2) {
            return "Seek soft dirt or mine underground.";
        }
        if (!game.collision.passable(x, y) || game.tileAt(x, y).shapeIndex == 0) {
            return "The ground is too hard.";
        }
        for (var o : game.chunkAt(x, y).objects) {
            if (o.x == x && o.y == y && !o.hidden && o.z == a.z) {
                return "The ground is occupied.";
            }
        }
        if (game.combat.random.nextInt(10) != 0) {
            return "Nothing found.";
        }
        boolean water = game.combat.random.nextBoolean();
        game.usecode.create(water ? 1258 : 645, 0, x, y, game.collision.lift(x, y, a.z));
        return water ? "You uncover a wishing fountain." : "You find a gold nugget.";
    }

    private String staff(ObjectEntry staff, ObjectEntry target) {
        if (!(staff.owner instanceof Npc caster) || staff.inventorySlot < 0 || game.combat.disabled(caster)) {
            return "Ready the staff first.";
        }
        if (storm()) {
            return "The storm cloak suppresses magic.";
        }
        if (!(target instanceof Npc n) || !game.combat.present(n) || game.members.contains(n)
                || !game.collision.clearShot(caster, n) || CombatSystem.distance(caster, n) > 12) {
            return "Choose an opponent in sight.";
        }

        int type = staff.shapeIndex;
        game.combat.provoke(n);
        if (type == 1262) {
            game.combat.resolver.afflict(n, 8, caster);
        } else {
            game.combat.resolver.damage(caster, n, type == 1261 ? 127 : 12,
                    (type == 1260 ? Equipment.Damage.FIRE : type == 1164 ? Equipment.Damage.LIGHTNING : Equipment.Damage.MAGIC).id);
        }
        actions.change(staff, 1163, 0);
        return "The staff releases its spell.";
    }

    String use(ObjectEntry o) {
        if (!game.inventory.reachable(o) || game.inventory.locked(o.owner)) {
            return "Out of reach.";
        }
        int f = o.frameIndex;
        switch (o.shapeIndex) {
            case 828, 845:
                return actions.toggle(o);
            case 1116, 1117:
                if (game.worldMap == WorldMap.BRITANNIA && o.y == 2590) {
                    if (o.shapeIndex == 1116 && o.x == 2799) {
                        return "The Flame of Infinity.";
                    }
                    if (o.shapeIndex == 1117 && o.x == 2818) {
                        return "The Flame of Singularity.";
                    }
                }
                return "A " + (o.shapeIndex == 1116 ? "blue" : "violet") + " flame burns in the urn.";
            case 290, 291, 322, 372:
                boolean open = o.shapeIndex == 322 || o.shapeIndex == 372;
                int next = switch (o.shapeIndex) {
                    case 290 ->
                        372;
                    case 291 ->
                        322;
                    case 322 ->
                        291;
                    default ->
                        290;
                };
                var shape = game.records.get(next);
                if (open && occupied(o.x, o.y, shape.get3dXtiles(f), shape.get3dYtiles(f))) {
                    return "Stand clear.";
                }
                actions.change(o, next, f);
                return open ? "Shutters closed." : "Shutters opened.";
            case 435, 481:
                actions.change(o, o.shapeIndex == 435 ? 481 : 435, f);
                return o.shapeIndex == 435 ? "Lit." : "Extinguished.";
            case 500, 1195:
                return fill(810, 0, 810, 7, "an empty bucket", "You milk the cow.");
            case 863:
                if (!churn(o)) {
                    return "That is not a churn.";
                }
                var bucket = game.usecode.partyItem(810, 7, -1);
                if (bucket == null) {
                    return "You need a bucket of milk.";
                }
                if (!give(new ObjectEntry(Shapes.FOOD, 25))) {
                    return "Too heavy to carry.";
                }
                actions.change(bucket, 810, 0);
                actions.change(o, 863, 16);
                game.usecode.after(1, Usecode.Action.RESET, o, null, 15);
                return "You churn butter.";
            case 252, 695, 284:
                int minute = game.simulation.gameMinutes();
                int hour = minute / 60 % 24;
                if (o.shapeIndex == 284 && (hour < 5 || hour > 19)) {
                    return "There is no sun to cast a shadow.";
                }
                return "The time is " + ConversationPanel.clockText(minute) + ".";
            case 650:
                return game.worldMap == WorldMap.BRITANNIA ? GoToDialog.sextantCoordinates(game.avatar.x, game.avatar.y)
                        : "You cannot take a reading here.";
            case 470, 740:
                return fill(810, 0, 810, 1, "an empty bucket", "You draw a bucket of water.");
            case 1185:
                return fill(681, 0, 681, 8, "an empty jar", "You gather honey.");
            case 681:
                if (f != 8) {
                    return "You need honey.";
                }
                actions.change(o, 681, 0);
                game.avatar.food = Math.min(31, game.avatar.food + 4);
                return "You eat the honey.";
            case 810:
                if (f != 1 && f != 7) {
                    return "This bucket contains nothing to drink.";
                }
                actions.change(o, 810, 0);
                game.avatar.food = Math.min(31, game.avatar.food + (f == 7 ? 4 : 1));
                return f == 7 ? "You drink the milk." : "You drink the water.";
            case 1136:
                game.sound.accept(47);
                if (f == 8) {
                    actions.change(o, 1136, 9);
                    game.usecode.after(.7, Usecode.Action.RESET, o, null, 8);
                }
                return "The bell rings.";
            case 442, 889, 526:
                actions.change(o, o.shapeIndex == 442 ? 442 : o.shapeIndex == 526 ? 889 : 526,
                        o.shapeIndex == 442 ? f ^ 1 : f);
                return o.shapeIndex == 526 || o.shapeIndex == 442 && (f & 1) == 0 ? "Lit." : "Extinguished.";
            case 825:
                game.usecode.pending.removeIf(e -> e.item() == o && e.action() == Usecode.Action.FIRE);
                actions.change(o, 224, 0);
                return "You douse the fire.";
            case 705, 714:
                return ladder(o);
            case 949, 950:
                return bridge(o);
            case 704:
                if (o.currentChunk == null) {
                    return "Place the keg on the ground first.";
                }
                if (game.usecode.pending.stream().anyMatch(e -> e.action() == Usecode.Action.EXPLODE)) {
                    return "A fuse is already burning.";
                }
                game.usecode.after(3, Usecode.Action.EXPLODE, o, null, 0);
                return "Powder lit! Stand clear.";
            case 727, 796, 791, 1017, 1201, 1232, 1233, 1241:
                return game.travel.board(o);
            default:
                return actions.examine(o);
        }
    }

    String fill(int shape, int frame, int next, int nextFrame, String required, String result) {
        var vessel = game.usecode.partyItem(shape, frame, -1);
        if (vessel == null) {
            return "You need " + required + ".";
        }
        actions.change(vessel, next, nextFrame);
        return result;
    }

    private String ladder(ObjectEntry ladder) {

        var links = game.usecode.nearby(ladder, 275, 5).stream()
                .filter(o -> o.egg != null && (o.egg.type() == 7 || o.egg.type() == 11))
                .sorted(java.util.Comparator.comparingInt(o -> CombatSystem.distance(ladder, o))).toList();
        for (var link : links) {
            if (game.eggs.teleport(link)) {
                return "You climb the ladder.";
            }
        }
        return "There is no clear landing.";
    }

    private String bridge(ObjectEntry winch) {

        for (var gate : game.usecode.nearby(winch, 272, 15)) {
            if (gate.quality != winch.quality) {
                continue;
            }
            if (gate.z > 0 && occupied(gate.x, gate.y, 6, 1)) {
                return "Stand clear of the gate.";
            }
            move(gate, gate.shapeIndex, gate.y, gate.z == 0 ? 4 : 0);
            return gate.z == 0 ? "The portcullis lowers." : "The portcullis rises.";
        }
        var spans = new java.util.ArrayList<ObjectEntry>();
        for (int shape : new int[]{515, 870}) {
            for (var o : game.usecode.nearby(winch, shape, 16)) {
                if (o.quality == winch.quality && o.z == 0 && (o.frameIndex & 31) == 0) {
                    spans.add(o);
                }
            }
        }
        if (spans.isEmpty()) {
            return "The winch is stuck.";
        }
        boolean opening = spans.getFirst().shapeIndex == 515;
        for (var span : spans) {
            int end = span.y + (opening ? 7 : 0);
            if (!NavigationMap.inside(span.x, end) || end < 7 || occupied(span.x, end, 4, 8)) {
                return "Stand clear of the drawbridge.";
            }
        }
        for (var span : spans) {
            move(span, opening ? 870 : 515, span.y + (opening ? 7 : -7), 0);
        }
        return opening ? "The drawbridge lowers." : "The drawbridge rises.";
    }

    private boolean occupied(int x, int y, int width, int depth) {
        for (int ty = y - depth + 1; ty <= y; ty++) {
            for (int tx = x - width + 1; tx <= x; tx++) {
                if (!NavigationMap.inside(tx, ty)) {
                    return true;
                }
                for (var item : game.chunkAt(tx, ty).objects) {
                    if (item instanceof Npc && item.x == tx && item.y == ty && item.z < 4) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void move(ObjectEntry o, int shape, int y, int z) {
        game.collision.remove(o);
        o.shapeIndex = shape;
        game.place(o, o.x, y, z);
        game.collision.index(o);
    }

    String fire(ObjectEntry cannon, int x, int y) {
        if (cannon.shapeIndex != 702 || cannon.currentChunk == null || !game.inventory.reachable(cannon)) {
            return "Out of reach.";
        }
        int dx = x - cannon.x, dy = y - cannon.y;
        if (Math.max(Math.abs(dx), Math.abs(dy)) > 16 || !NavigationMap.inside(x, y)) {
            return "Out of range.";
        }
        if (Math.abs(dx) > Math.abs(dy)) {
            dy = 0;
        } else {
            dx = 0;
        }
        if (dx == 0 && dy == 0) {
            return "Choose a direction.";
        }
        actions.change(cannon, 702, dx > 0 ? 1 : dx < 0 ? 3 : dy > 0 ? 2 : 0);
        var impact = new ObjectEntry(703, 0);
        for (int i = 1; i <= Math.abs(dx) + Math.abs(dy); i++) {
            impact.x = cannon.x + Integer.signum(dx) * i;
            impact.y = cannon.y + Integer.signum(dy) * i;
            if (game.collision.blocksReach(impact.x, impact.y, cannon.z + 1, cannon)) {
                break;
            }
        }
        impact.z = cannon.z;
        game.renderer.launch(cannon, impact, 703, 4);
        game.sound.accept(EffectBank.HIT);
        blast(impact);
        return "Fire!";
    }

    void blast(ObjectEntry center) {
        if (center.shapeIndex == 704) {
            if (center.currentChunk == null || center.currentChunk != game.chunkAt(center.x, center.y)) {
                return;
            }
            game.usecode.remove(center);
        }
        game.sound.accept(EffectBank.SPECIAL_HIT);
        var actors = new java.util.ArrayList<>(game.npcs);
        actors.addAll(game.combat.creatures);
        for (Npc target : actors) {
            int distance = CombatSystem.distance(center, target);
            if (distance > 3 || Math.abs(target.z - center.z) > 3 || !game.combat.present(target)) {
                continue;
            }
            game.combat.provoke(target);
            game.combat.resolver.damage(game.avatar, target, 8 * (4 - distance), Equipment.Damage.FIRE.id);
        }
        game.combat.partyChanged = true;
    }
}
