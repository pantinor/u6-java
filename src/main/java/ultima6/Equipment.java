package ultima6;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;
import java.util.ArrayList;
import ultima6.GameData.ObjectEntry;
import ultima6.Shapes.ShapeClass;
import ultima6.GameData.ShapeRecord;

final class Equipment {

    enum Slot {
        HEAD(0, "Head"),
        BACKPACK(1, "Backpack"),
        BELT(2, "Belt"),
        HAND(3, "Weapon hand"),
        FINGER(4, "Left finger"),
        LEGS(5, "Legs"),
        FEET(6, "Feet"),
        OTHER_FINGER(7, "Right finger"),
        OTHER_HAND(8, "Other hand"),
        TORSO(9, "Torso"),
        NECK(10, "Neck"),
        QUIVER(11, "Quiver"),
        BACK_WEAPON(12, "Back weapon"),
        BACK_SHIELD(13, "Back shield"),
        EARS(14, "Ears"),
        CLOAK(15, "Cloak"),
        GLOVES(16, "Gloves"),
        USECODE(17, "Special");

        final int id;
        final String label;

        Slot(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }

        static Slot of(int id) {
            for (Slot slot : values()) {
                if (slot.id == id) {
                    return slot;
                }
            }
            return null;
        }
    }

    static int fromBlackGate(int id) {
        int[] slots = {1, 3, 8, 2, 20, 9, 4, 7, 11, 0, 5, 6, 17, 15, 16, 22, 14, 13, 3, 12, 18, 19, 10, 21};
        return id >= 0 && id < slots.length ? slots[id] : -1;
    }

    static int normalize(int type) {
        return type == 18 ? 3 : type == 19 ? 4 : type == 20 ? 10 : type == 21 ? 2 : type;
    }

    static void load(List<ShapeRecord> records) throws IOException {
        read(GameAssets.bytes("ready.dat"), 9, records, 0);
        read(GameAssets.bytes("armor.dat"), 10, records, 1);
        read(GameAssets.bytes("weapons.dat"), 21, records, 2);
        read(GameAssets.bytes("ammo.dat"), 13, records, 3);
    }

    static void read(byte[] bytes, int size, List<ShapeRecord> records, int kind) {
        ByteBuffer data = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        if (!data.hasRemaining()) {
            throw new IllegalArgumentException("Empty equipment data");
        }
        int count = data.get() & 255;
        if (count == 255) {
            if (data.remaining() < 2) {
                throw new IllegalArgumentException("Truncated equipment count");
            }
            count = data.getShort() & 65535;
        }
        if (data.remaining() != count * size) {
            throw new IllegalArgumentException("Invalid equipment data length");
        }
        for (int n = 0; n < count; n++) {
            int start = data.position(), shape = data.getShort() & 65535;
            if (shape < records.size() && records.get(shape) != null) {
                ShapeRecord info = records.get(shape);
                if (kind == 0) {
                    int raw = data.get() & 255;
                    info.readyType = fromBlackGate(raw >>> 3);
                    info.readySpell = (raw & 1) != 0;
                } else if (kind == 1) {
                    info.armor = data.get() & 255;
                    info.armorImmunity = data.get(start + 4) & 255;
                } else if (kind == 3) {
                    info.ammunition = new Ammunition(data, start);
                } else {
                    info.damage = data.get(start + 6) & 255;
                    int flags = data.get(start + 7) & 255;
                    info.damageType = flags >> 4;
                    info.lucky = (flags & 1) != 0;
                    int range = data.get(start + 8) & 255;
                    info.autoHit = (range & 1) != 0;
                    info.weaponUse = (range >> 1) & 3;
                    info.weaponRange = range >> 3;
                    // Exploding and unblockable weapons add one each, each power adds two.
                    info.weaponBonus = Integer.bitCount(flags & 6) + 2 * Integer.bitCount(data.get(start + 11) & 255);
                    info.attackAnimation = data.get(start + 10) & 3;
                    info.attackSound = data.getShort(start + 15) - 1;
                    info.ammo = data.getShort(start + 2);
                    info.projectile = data.getShort(start + 4);
                    info.explodes = (flags & 2) != 0;
                    info.noBlocking = (flags & 4) != 0;
                    info.deleteDepleted = (flags & 8) != 0;
                    int missile = data.get(start + 9) & 255;
                    info.returns = (missile & 1) != 0;
                    info.rotation = missile >>> 4;
                    int speed = (data.get(start + 10) & 255) >>> 5;
                    info.missileSpeed = (missile & 12) != 0 ? 4 : speed == 0 ? 3 : speed < 3 ? 2 : 1;
                    info.weaponPowers = data.get(start + 11) & 255;
                    info.weaponUsecode = data.getShort(start + 13) & 0xffff;
                    info.noDamage = (info.weaponPowers & 128) != 0;
                }
            }
            data.position(start + size);
        }
    }

    static int preferred(ObjectEntry item, ShapeRecord info) {
        if (info == null || info.weight <= 0 || info.isNpc() || info.getShapeClass() == ShapeClass.HATCHABLE) {
            return -1;
        }
        if (item.shapeIndex == Shapes.BACKPACK) {
            return 1;
        }
        if (item.shapeIndex == 802 || item.shapeIndex == 584) {
            return 2;
        }
        if (item.shapeIndex == 285) {
            return 15;
        }
        if (item.shapeIndex == 822) {
            return 5;
        }
        if (isShield(item.shapeIndex)) {
            return 8;
        }
        return normalize(info.readyType < 0 ? 3 : info.readyType);
    }

    static List<Slot> slots(ObjectEntry item, ShapeRecord info) {
        List<Slot> result = new ArrayList<>();
        Slot primary = Slot.of(preferred(item, info));
        if (primary == null) {
            return result;
        }
        result.add(primary);
        if (primary == Slot.FINGER && info.readyType != 19) {
            result.add(Slot.OTHER_FINGER);
        } else if (primary == Slot.HAND && info.readyType != 18) {
            result.add(Slot.OTHER_HAND);
        } else if (primary == Slot.OTHER_HAND) {
            result.add(Slot.HAND);
        }
        if (info.readyType == 18) {
            result.add(Slot.BACK_WEAPON);
        }
        if (info.readySpell && !result.contains(Slot.BELT)) {
            result.add(Slot.BELT);
        }
        var alternates = ShapeInfo.getAlternateSlots(item.shapeIndex);
        if (alternates != null) {
            for (int type : new int[]{alternates.first(), alternates.second()}) {
                Slot slot = Slot.of(normalize(type));
                if (slot != null && !result.contains(slot)) {
                    result.add(slot);
                }
            }
        }
        return result;
    }

    static int occupied(ObjectEntry item, ShapeRecord info) {
        return mask(item.inventorySlot, info);
    }

    static int mask(int slot, ShapeRecord info) {
        if (slot < 0) {
            return 0;
        }
        int mask = 1 << slot;
        if (info != null) {
            if (info.readyType == 18 && slot == 3) {
                mask |= 1 << 8;
            }
            if (info.readyType == 19 && slot == 4) {
                mask |= 1 << 7 | 1 << 16;
            }
            if (info.readyType == 20 && slot == 10) {
                mask |= 1 << 15;
            }
            var alternates = ShapeInfo.getAlternateSlots(info.num);
            if (slot == Slot.BELT.id && (info.readyType == 21 || alternates != null && alternates.contains(21))) {
                mask |= 1 << 12 | 1 << 13;
            }
        }
        return mask;
    }

    private static boolean isShield(int shape) {
        return shape == 543 || shape == 545 || shape == 572 || shape == 578 || shape == 609 || shape == 663;
    }

    static final class Ammunition {

        final int family, sprite, damage, type, powers, drop;
        final boolean lucky, autoHit, returns, noBlocking, explodes, homing;

        Ammunition(ByteBuffer data, int pos) {
            family = data.getShort(pos + 2);
            sprite = data.getShort(pos + 4);
            damage = data.get(pos + 6) & 255;
            int flags = data.get(pos + 7) & 255;
            lucky = (flags & 1) != 0;
            autoHit = (flags & 2) != 0;
            returns = (flags & 4) != 0;
            noBlocking = (flags & 8) != 0;
            drop = (flags >> 4) & 3;
            homing = drop == 3;
            explodes = (flags & 64) != 0;
            type = (data.get(pos + 9) & 255) >> 4;
            powers = data.get(pos + 10) & 255;
        }
    }
}
