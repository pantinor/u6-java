package ultima6;

import ultima6.GameData.ObjectEntry;

final class ItemNames {

    private ItemNames() {
    }

    static String name(ObjectEntry item) {
        if (item.corpse && item.deceased != null) {
            return "Body of " + item.deceased;
        }
        if (item instanceof NpcLoader.Npc) {
            return ((NpcLoader.Npc) item).name;
        }
        int shape = item.shapeIndex, frame = item.frameIndex & 31;
        if (shape == Shapes.POTION && frame < ObjectUse.POTIONS.length) {
            return ObjectUse.POTIONS[frame] + " potion";
        }
        if (shape == 810 && (frame == 0 || frame == 1 || frame == 7)) {
            return frame == 0 ? "Empty bucket" : frame == 1 ? "Bucket of water" : "Bucket of milk";
        }
        if (shape == 681 && (frame == 0 || frame == 8)) {
            return frame == 8 ? "Jar of honey" : "Empty jar";
        }
        if (ObjectUse.churn(item)) {
            return "Butter churn";
        }
        if (shape == Shapes.RUNE || shape == Shapes.MOONSTONE) {
            for (var virtue : UsecodeItems.Virtue.values()) {
                if (shape == Shapes.RUNE && frame == virtue.rune) {
                    return "Rune of " + virtue.title;
                }
                if (shape == Shapes.MOONSTONE && frame == virtue.stone) {
                    return "Moonstone of " + virtue.title;
                }
            }
        }
        String override = ShapeInfo.getFrameName(shape, frame, item.quality);
        if (override != null) {
            return format(override.trim(), item.quantity);
        }
        int id = -1;
        if (shape == Shapes.FOOD) {
            id = 11 + frame;
        }
        if (shape == Shapes.REAGENTS && frame < 8) {
            id = frame;
        }
        if (shape == Shapes.AMULET && frame < 3) {
            id = 8 + frame;
        }
        if (shape == Shapes.SEXTANT && frame < 2) {
            id = 44 - frame;
        }
        if (shape == Shapes.DESK_ITEM && frame <= 20) {
            id = 45 + frame;
        }
        String raw = Shapes.MISC_NAMES.getOrDefault(id, Shapes.SHAPE_NAMES.getOrDefault(shape, "Item " + shape));
        return format(raw.trim(), item.quantity);
    }

    static String format(String raw, int quantity) {
        String[] parts = raw.split("/", -1);
        if (parts.length != 4) {
            return quantity <= 1 ? raw : quantity + " " + raw;
        }
        if (quantity > 1) {
            return quantity + " " + parts[1] + parts[3];
        }
        return (parts[0].isEmpty() ? "" : parts[0] + " ") + parts[1] + parts[2];
    }
}
