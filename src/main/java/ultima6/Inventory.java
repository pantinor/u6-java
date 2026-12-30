package ultima6;

import java.util.ArrayList;
import java.util.List;
import ultima6.GameData.ObjectEntry;
import ultima6.NpcLoader.Npc;

/**
 * Runtime inventory is the same ownership tree as the loaded IREG records.
 */
final class Inventory {

    static final int CASTLE_KEY = 641, KEY_FRAME = 28, KEY_QUALITY = 1;
    static final int ORB = 785, BOOK_OF_PROPHECIES = 1137;
    final GameData game;
    final ObjectEntry holder;
    private ObjectEntry castleKey;

    Inventory(GameData game) {
        this(game, game.avatar);
    }

    Inventory(GameData game, ObjectEntry holder) {
        this.holder = holder;
        this.game = game;
    }

    ObjectEntry find(ObjectEntry owner, int shape, int frame, int quality) {
        for (ObjectEntry item : owner.contents) {
            if (item.shapeIndex == shape && (frame < 0 || item.frameIndex == frame)
                    && (quality < 0 || item.quality == quality)) {
                return item;
            }
            ObjectEntry nested = find(item, shape, frame, quality);
            if (nested != null) {
                return nested;
            }
        }
        return null;
    }

    ObjectEntry giveOnce(Npc recipient, int shape, int frame, int quality) {
        for (Npc member : game.members) {
            ObjectEntry found = find(member, shape, frame, quality);
            if (found != null) {
                return found;
            }
        }
        ObjectEntry item = new ObjectEntry(shape, frame);
        item.quality = quality;
        ObjectEntry bag = recipient.equipped(Equipment.Slot.BACKPACK);
        (bag == null ? recipient : bag).contain(item, -1);
        game.register(item);
        return item;
    }

    void castleStart() {
        // teleportCastle.uc gives the companions these items after the intro.
        giveOnce(game.avatar, ORB, 0, 0);
        giveOnce(game.npcs.get(1), BOOK_OF_PROPHECIES, 0, 0);
    }

    void giveCastleKey() {
        if (castleKey == null) {
            castleKey = giveOnce(game.avatar, CASTLE_KEY, KEY_FRAME, KEY_QUALITY);
        }
    }

    static ObjectEntry root(ObjectEntry item) {
        while (item.owner != null) {
            item = item.owner;
        }
        return item;
    }

    int weight(ObjectEntry item) {
        int w = item instanceof Npc ? 0 : game.records.get(item.shapeIndex).weight * item.quantity;
        if (item.shapeIndex == Shapes.GOLD || item.shapeIndex == Shapes.REAGENTS) {
            w = Math.max(1, w / 10);
        }
        for (ObjectEntry child : item.contents) {
            w += weight(child);
        }
        return w;
    }

    boolean container(ObjectEntry item) {
        if (item == null) {
            return false;
        }
        return item instanceof Npc || item.corpse || !item.contents.isEmpty()
                || game.records.get(item.shapeIndex).getShapeClass() == Shapes.ShapeClass.CONTAINER;
    }

    ObjectEntry protectingField(ObjectEntry item) {
        if (item.shapeIndex != Shapes.MOONSTONE || item.currentChunk == null) {
            return null;
        }
        for (var field : item.currentChunk.objects) {
            if (!field.hidden && field.shapeIndex == Shapes.FORCEFIELD
                    && field.x == item.x && field.y == item.y && field.z == item.z + 1) {
                return field;
            }
        }
        return null;
    }

    boolean movable(ObjectEntry item) {
        if (game.usecode.items.isGate(item) || protectingField(item) != null) {
            return false;
        }
        var info = game.records.get(item.shapeIndex);
        return !item.fixed && !item.hidden && !(item instanceof Npc) && item.egg == null
                && !info.isNpc() && !info.isDoor() && info.weight > 0 && !Shapes.isSurface(item.shapeIndex);
    }

    boolean reachable(ObjectEntry item) {
        if (game.object(item.objectId) != item || item.hidden) {
            return false;
        }
        ObjectEntry outer = root(item);
        if (outer instanceof Npc) {
            return game.members.contains(outer);
        }
        if (outer.currentChunk == null || outer.hidden || Math.abs(outer.z - game.avatar.z) > 4) {
            return false;
        }
        var r = game.records.get(outer.shapeIndex);
        int x = Math.min(outer.x, Math.max(game.avatar.x, outer.x - r.get3dXtiles(outer.frameIndex) + 1));
        int y = Math.min(outer.y, Math.max(game.avatar.y, outer.y - r.get3dYtiles(outer.frameIndex) + 1));
        return clearReach(x, y);
    }

    private boolean clearReach(int x, int y) {
        int dx = x - game.avatar.x, dy = y - game.avatar.y;
        if (Math.abs(dx) > 2 || Math.abs(dy) > 2) {
            return false;
        }
        if (dx != 0 && dy != 0 && !game.collision.passable(game.avatar.x + Integer.signum(dx), game.avatar.y)
                && !game.collision.passable(game.avatar.x, game.avatar.y + Integer.signum(dy))) {
            return false;
        }
        if (Math.abs(dx) < 2 && Math.abs(dy) < 2) {
            return true;
        }
        return game.collision.passable(game.avatar.x + dx / 2, game.avatar.y + dy / 2)
                || game.collision.passable(x - dx / 2, y - dy / 2);
    }

    private void detach(ObjectEntry item) {
        if (item.owner != null) {
            if (item.shapeIndex == 1234 && item.inventorySlot == Equipment.Slot.NECK.id) {
                game.usecode.clearFlag(Usecode.WEARING_AMULET_SUBMISSION);
            }
            item.owner.contents.remove(item);
            item.owner = null;
        } else {
            game.collision.remove(item);
            item.currentChunk.objects.remove(item);
            item.currentChunk = null;
            game.eggs.objectChanged(item);
        }
        item.inventorySlot = -1;
    }

    // Validate both ends before changing either ownership tree.
    String transfer(ObjectEntry item, ObjectEntry destination, Equipment.Slot slot) {
        String error = storageError(item, destination);
        if (error != null) {
            return error;
        }
        if (slot != null) {
            var info = record(item);
            if (!(destination instanceof Npc) || !Equipment.slots(item, info).contains(slot)) {
                return "That item does not fit there.";
            }
            int mask = Equipment.mask(slot.id, info);
            for (var other : destination.contents) {
                if (item != other && (mask & Equipment.occupied(other, record(other))) != 0) {
                    return "That equipment slot is occupied.";
                }
            }
        }
        detach(item);
        destination.contain(item, slot == null ? -1 : slot.id);
        if (item.shapeIndex == 1234 && slot == Equipment.Slot.NECK && destination == game.avatar) {
            game.usecode.setFlag(Usecode.WEARING_AMULET_SUBMISSION);
        }
        return "";
    }

    String storageError(ObjectEntry item, ObjectEntry destination) {
        if (!movable(item)) {
            return "That cannot be moved.";
        }
        if (!reachable(item) || !reachable(destination)) {
            return "Out of reach.";
        }
        if (!container(destination)) {
            return "Choose a container or party member.";
        }
        if (locked(item.owner) || locked(destination)) {
            return "The chest is locked.";
        }
        for (ObjectEntry parent = destination; parent != null; parent = parent.owner) {
            if (parent == item) {
                return "A container cannot hold itself.";
            }
        }
        ObjectEntry holder = root(destination);
        if (holder instanceof Npc && holder != root(item)
                && weight(holder) + weight(item) > ((Npc) holder).strength * 20) {
            return "Too heavy to carry.";
        }
        return null;
    }

    boolean locked(ObjectEntry owner) {
        for (; owner != null; owner = owner.owner) {
            if (owner.shapeIndex == 522 || owner.shapeIndex == 1187) {
                return true;
            }
        }
        return false;
    }

    String drop(ObjectEntry item, int x, int y) {
        if (!movable(item) || locked(item.owner)) {
            return "That cannot be moved.";
        }
        if (!reachable(item) || x < 0 || y < 0 || x >= GameData.SIZE || y >= GameData.SIZE || !clearReach(x, y)) {
            return "Out of reach.";
        }
        if (!game.collision.passable(x, y) || Math.abs(game.collision.lift(x, y, game.avatar.z) - game.avatar.z) > 1) {
            return "No room there.";
        }
        var info = game.records.get(item.shapeIndex);
        int left = x - info.get3dXtiles(item.frameIndex) + 1;
        int top = y - info.get3dYtiles(item.frameIndex) + 1;
        for (int ty = top; ty <= y; ty++) {
            for (int tx = left; tx <= x; tx++) {
                if (!game.collision.passable(tx, ty) || game.collision.lift(tx, ty, game.avatar.z) != game.collision.lift(x, y, game.avatar.z)) {
                    return "No room there.";
                }
                for (Npc actor : game.members) {
                    if (actor.x == tx && actor.y == ty) {
                        return "Someone is standing there.";
                    }
                }
            }
        }
        detach(item);
        game.place(item, x, y, game.collision.lift(x, y, game.avatar.z));
        game.collision.index(item);
        game.eggs.objectChanged(item);
        return "";
    }

    void consumeOne(ObjectEntry item) {
        if (--item.quantity == 0) {
            detach(item);
            item.hidden = true;
        }
    }

    void eat(ObjectEntry item, Npc actor) {
        if (!game.members.contains(actor) || item.shapeIndex != Shapes.FOOD || !movable(item)
                || !reachable(item) || locked(item.owner)) {
            return;
        }
        consumeOne(item);
        actor.hp = Math.min(actor.strength, actor.hp + 1);
        actor.food = Math.min(31, actor.food + 4);
    }

    GameData.ShapeRecord record(ObjectEntry item) {
        return item == null ? null : game.records.get(item.shapeIndex);
    }

    static boolean isTorch(ObjectEntry item) {
        return Shapes.isTorch(item.shapeIndex);
    }

    int capacity(ObjectEntry member) {
        return ((Npc) member).strength * 20;
    }

    int armorProtection() {
        int total = 0;
        for (var item : holder.contents) {
            if (readied(item)) {
                total += Math.max(0, record(item).armor);
            }
        }
        return total;
    }

    boolean carried(ObjectEntry item) {
        return item != null && item != holder && root(item) == holder;
    }

    boolean readied(ObjectEntry item) {
        return item.owner == holder && item.inventorySlot >= 0;
    }

    int quantity(ObjectEntry item) {
        return item.quantity;
    }

    List<ObjectEntry> visible(ObjectEntry owner) {
        List<ObjectEntry> result = new ArrayList<>();
        if (!locked(owner)) {
            for (var item : owner.contents) {
                result.add(item);
                if (!item.contents.isEmpty()) {
                    result.addAll(visible(item));
                }
            }
        }
        return result;
    }

    String ready(ObjectEntry item, Equipment.Slot slot) {
        String error = transfer(item, holder, slot);
        return error.isEmpty() ? null : error;
    }

    String unready(ObjectEntry item) {
        return store(item, holder);
    }

    String take(ObjectEntry item) {
        return store(item, holder);
    }

    String store(ObjectEntry item, ObjectEntry target) {
        String error = transfer(item, target, null);
        return error.isEmpty() ? null : error;
    }

    int takeAll(ObjectEntry container, List<ObjectEntry> party) {
        int count = 0;
        var items = new ArrayList<>(container.contents);
        items.sort((a, b) -> Integer.compare(weight(b), weight(a)));
        for (var item : items) {
            ObjectEntry best = null;
            int room = -1;
            for (var member : party) {
                int free = capacity(member) - weight(member);
                if (free > room && storageError(item, member) == null) {
                    best = member;
                    room = free;
                }
            }
            if (best != null && store(item, best) == null) {
                count++;
            }
        }
        return count;
    }

    void emptyContainers() {
        for (var item : visible(holder)) {
            if (item.owner != holder) {
                store(item, holder);
            }
        }
    }

    int gold(ObjectEntry member) {
        int total = 0;
        for (var item : visible(member)) {
            if (item.shapeIndex == Shapes.GOLD) {
                total += item.quantity;
            }
        }
        return total;
    }

    int poolGold(List<ObjectEntry> party) {
        int moved = 0;
        for (var member : party) {
            if (member == holder) {
                continue;
            }
            for (var item : visible(member)) {
                if (item.shapeIndex == Shapes.GOLD && take(item) == null) {
                    moved += item.quantity;
                }
            }
        }
        return moved;
    }

    String combineItems() {
        List<ObjectEntry> partial = new ArrayList<>();
        for (var item : visible(holder)) {
            if (readied(item) || record(item).getShapeClass() != Shapes.ShapeClass.QUANTITY
                    || !item.contents.isEmpty() || !item.specials.isEmpty()) {
                continue;
            }
            for (var stack : partial) {
                if (item.shapeIndex != stack.shapeIndex || item.frameIndex != stack.frameIndex
                        || item.flags != stack.flags || (item.quality & 128) != (stack.quality & 128)) {
                    continue;
                }
                int amount = Math.min(item.quantity, 127 - stack.quantity);
                stack.quantity += amount;
                item.quantity -= amount;
                stack.quality = (stack.quality & 128) | stack.quantity;
                item.quality = (item.quality & 128) | item.quantity;
                if (item.quantity == 0) {
                    detach(item);
                    item.hidden = true;
                    break;
                }
            }
            if (item.quantity > 0 && item.quantity < 127) {
                partial.add(item);
            }
        }
        return null;
    }

    List<ObjectEntry> partyFood() {
        List<ObjectEntry> result = new ArrayList<>();
        for (var member : game.members) {
            for (var item : visible(member)) {
                if (item.shapeIndex == Shapes.FOOD && movable(item)) {
                    result.add(item);
                }
            }
        }
        return result;
    }

    int eatToFull(Npc member) {
        int used = 0;
        for (var item : partyFood()) {
            if (member.food >= 31) {
                break;
            }
            eat(item, member);
            used++;
        }
        return used;
    }
}
