package ultima6;

import ultima6.GameData.ObjectEntry;

final class ItemInteraction {

    enum Action {
        TAKE, SPELLBOOK, FOOD, TORCH, MAP, READ, RUNE, ORB, STONE, CUBE, TOOL, USE, UNLOCK, CONTAINER, EQUIP,
        BED, WINCH, SWITCH, DOOR, SCRIPT, NONE
    }

    private ObjectEntry previous;
    private Object source;
    private long time;
    private float x, y;

    void reset() {
        previous = null;
        source = null;
    }

    boolean twice(ObjectEntry item, Object surface, float px, float py) {
        long now = System.nanoTime();
        float dx = x - px, dy = y - py;
        if (item != null && previous == item && source == surface && now - time <= 350_000_000L
                && dx * dx + dy * dy <= 144) {
            reset();
            return true;
        }
        previous = item;
        source = surface;
        time = now;
        x = px;
        y = py;
        return false;
    }

    Action action(Inventory inventory, ObjectEntry item, boolean loot, boolean explicit) {
        if (loot) {
            return Action.TAKE;
        }
        if (item.spellbook != null) {
            return Action.SPELLBOOK;
        }
        if (ObjectUse.targeted(item.shapeIndex) && (explicit || item.shapeIndex == 641
                || item.shapeIndex == 627 || item.shapeIndex == Shapes.POTION || inventory.readied(item))) {
            return Action.TOOL;
        }
        if (ObjectUse.portable(item.shapeIndex) || ObjectUse.churn(item)
                || item.shapeIndex == 681 && item.frameIndex == 8) {
            return Action.USE;
        }
        if (UsecodeItems.tool(item.shapeIndex) && (item.shapeIndex != 675 || item.frameIndex == 0)) {
            boolean equip = item.shapeIndex == 594
                    || item.shapeIndex == 662 && item != game.avatar.equipped(Equipment.Slot.HAND);
            if (explicit || !equip) {
                return Action.TOOL;
            }
        }
        if (UsecodeItems.usable(item.shapeIndex)) {
            return Action.USE;
        }
        if (item.shapeIndex == Inventory.ORB) {
            return Action.ORB;
        }
        if (item.shapeIndex == Shapes.MOONSTONE) {
            return Action.STONE;
        }
        if (UsecodeItems.cube(item)) {
            return Action.CUBE;
        }
        if (item.shapeIndex == Shapes.RUNE) {
            return Action.RUNE;
        }
        if (book(item)) {
            return Action.READ;
        }
        if (item.shapeIndex == Shapes.FOOD) {
            return Action.FOOD;
        }
        if (Inventory.isTorch(item)) {
            return Action.TORCH;
        }
        if (item.shapeIndex == 178) {
            return Action.MAP;
        }
        if (inventory.locked(item)) {
            return Action.UNLOCK;
        }
        if (inventory.container(item)) {
            return Action.CONTAINER;
        }
        if (bed(item)) {
            return Action.BED;
        }
        var info = inventory.record(item);
        if (!explicit && item.shapeIndex != 641 && (inventory.readied(item)
                || info.readyType >= 0 || info.damage >= 0 || info.armor >= 0)) {
            return Action.EQUIP;
        }
        return Action.SCRIPT;
    }
    private final GameData game;

    ItemInteraction(GameData game) {
        this.game = game;
    }

    String examine(ObjectEntry item) {
        var info = game.records.get(item.shapeIndex);
        String text = ItemNames.name(item);
        if (item.corpse) {
            if (!game.inventory.reachable(item)) {
                return text + "    Double-click to approach and search.";
            }
            int count = game.inventory.loot(item, "").size();
            return text + (count == 0 ? "    Empty" : "    " + count + (count == 1 ? " item" : " items")
                    + "    Double-click to search.");
        }
        if (info.damage >= 0) {
            text += "   Damage " + info.damage;
        }
        if (info.armor >= 0) {
            text += "   Armor " + info.armor;
        }
        if (game.inventory.movable(item)) {
            text += "   Weight " + game.inventory.weight(item) / 10f;
        }
        if (game.inventory.locked(item)) {
            text += "   Locked";
        }
        return text;
    }

    boolean book(ObjectEntry item) {
        int id = item.shapeIndex;
        return switch (id) {
            case UsecodeItems.CODEX, 642, 1171, 1137, 1251, 1230, 797, 1141, 715 ->
                true;
            default ->
                false;
        };
    }

    boolean bed(ObjectEntry item) {
        return item.shapeIndex == 696 || item.shapeIndex == 1011 || item.shapeIndex == 583;
    }

    int rest(ObjectEntry item) {
        if (game.combat.threatened() || !bed(item) || !game.inventory.reachable(item)) {
            return 0;
        }
        game.simulation.advanceMinutes(60, true);
        for (var actor : game.members) {
            if (actor.food == 0 || actor.hp <= 0) {
                continue;
            }
            actor.hp = Math.min(actor.strength, actor.hp + 2);
            actor.mana = Math.min(actor.magic, actor.mana + 2);
        }
        return 60;
    }

    static boolean lever(ObjectEntry item) {
        return item.shapeIndex == 787 || item.shapeIndex == 788 || item.shapeIndex == 1143;
    }

    boolean actionable(ObjectEntry item) {
        if (ObjectUse.fixture(item)) {
            return true;
        }
        if (UsecodeItems.usable(item.shapeIndex)) {
            return true;
        }
        if (UsecodeItems.shrine(item.shapeIndex) || game.usecode.items.isGate(item)) {
            return true;
        }
        if (item.shapeIndex == Shapes.FORCEFIELD || item.shapeIndex == Shapes.MOONSTONE) {
            return true;
        }
        return game.inventory.container(item) || game.records.get(item.shapeIndex).isDoor()
                || lever(item) || bed(item) || book(item) || game.inventory.movable(item);
    }

    private boolean key(int quality) {
        for (var actor : game.members) {
            var key = game.inventory.find(actor, 641, -1, quality);
            if (key != null && !game.inventory.locked(key.owner)) {
                return true;
            }
        }
        return false;
    }

    String unlockChest(ObjectEntry item) {
        if (!game.inventory.reachable(item)) {
            return "Out of reach.";
        }
        if (ShapeInfo.isLockedContainer(item.shapeIndex)) {
            return "The chest is magically locked.";
        }
        if (item.shapeIndex == 522) {
            if (!key(item.quality)) {
                return "You need the matching key.";
            }
            change(item, 800, 0);
        }
        return "";
    }

    static int pairedDoor(int shape) {
        return switch (shape) {
            case 270 ->
                376;
            case 376 ->
                270;
            case 432 ->
                433;
            case 433 ->
                432;
            case 828 ->
                845;
            case 845 ->
                828;
            default ->
                -1;
        };
    }

    boolean openForNpc(ObjectEntry door) {
        return (door.frameIndex & 3) == 0 && "Door opened.".equals(swing(door));
    }

    String toggle(ObjectEntry item) {
        if (!game.inventory.reachable(item)) {
            return "Out of reach.";
        }
        int shape = item.shapeIndex, frame = item.frameIndex;
        if (lever(item)) {
            if (game.art.frame(shape, frame ^ 1) == GameData.Frame.EMPTY) {
                return "The switch is stuck.";
            }
            change(item, shape, frame ^ 1);
            // lever.uc stores dungeon switch state on the dummy NPC WRONG.
            if (shape == 1143 && item.quality != 0) {
                var flags = game.npcs.get(272).scriptFlags;
                flags.set(38, item.quality == 1 && frame == 3);
                flags.set(35, item.quality == 2 && frame == 3);
            }
            return "Switch flipped.";
        }
        return swing(item);
    }

    private String swing(ObjectEntry item) {
        int frame = item.frameIndex;
        if ((item.shapeIndex == 828 || item.shapeIndex == 845) && !ObjectUse.fixture(item)) {
            return "This grate needs a mechanism.";
        }
        int paired = pairedDoor(item.shapeIndex);
        if (paired < 0) {
            return "This needs a special mechanism.";
        }
        if ((frame & 3) == 3) {
            return "The door is magically locked.";
        }
        if ((frame & 3) == 2 && !key(item.quality)) {
            return "You need the matching key.";
        }
        int next = (frame & ~2) ^ 1;
        if (game.art.frame(paired, next) == GameData.Frame.EMPTY) {
            return "The door is stuck.";
        }
        var info = game.records.get(paired);
        for (var npc : game.npcs) {
            if (npc.currentChunk != null && npc.x <= item.x && npc.y <= item.y
                    && npc.x > item.x - info.get3dXtiles(next) && npc.y > item.y - info.get3dYtiles(next)
                    && Math.abs(npc.z - item.z) < 3) {
                return "Someone is in the way.";
            }
        }
        change(item, paired, next);
        return (next & 1) == 1 ? "Door opened." : "Door closed.";
    }

    void change(ObjectEntry item, int shape, int frame) {
        if (item.currentChunk != null) {
            game.collision.remove(item);
        }
        item.shapeIndex = shape;
        item.frameIndex = frame;
        if (item.currentChunk != null) {
            game.collision.index(item);
        }
    }
}
