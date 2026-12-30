package ultima6;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import ultima6.GameData.*;
import ultima6.Shapes.ShapeClass;

/**
 * The same records occur in map regions, NPC equipment and nested containers.
 */
final class IregReader {

    private final List<ShapeRecord> records;

    IregReader(List<ShapeRecord> records) {
        this.records = records;
    }

    List<ObjectEntry> readRegion(ByteBuffer data) throws IOException {
        List<ObjectEntry> roots = new ArrayList<>();
        read(data, roots, null, 0);
        return roots;
    }

    void readInventory(ByteBuffer data, ObjectEntry actor) throws IOException {
        read(data, null, actor, 1);
    }

    private void read(ByteBuffer data, List<ObjectEntry> roots, ObjectEntry owner, int depth) throws IOException {
        if (depth > 64) {
            throw new IOException("Excessive IREG nesting");
        }
        ObjectEntry last = null;
        int slot = -1;
        while (data.hasRemaining()) {
            int size = data.get() & 255;
            if (size <= 1) {
                if (owner != null) {
                    return;
                }
                last = null;
                continue;
            }
            if (size == 2) {
                require(data, 2);
                slot = data.getShort();
                continue;
            }
            if (size == 255) {
                if (last == null) {
                    throw new IOException("Orphan IREG special at " + data.position());
                }
                special(data, last);
                continue;
            }
            boolean extended = size == 254;
            if (extended) {
                require(data, 1);
                size = data.get() & 255;
            }
            int len = size - (extended ? 1 : 0);
            if (len != 6 && len != 10 && len != 12 && len != 13 && len != 14 && len != 18) {
                throw new IOException("Invalid IREG length " + size + " at " + (data.position() - 1));
            }
            require(data, size);
            int start = data.position(), packed = data.getChar(start + 2);
            int shape = extended ? packed : packed & 1023;
            if (shape >= records.size()) {
                throw new IOException("Unknown IREG shape " + shape);
            }
            ObjectEntry item = new ObjectEntry(shape, extended ? data.get(start + 4) & 255 : packed >>> 10);
            item.x = data.get(start) & 255;
            item.y = data.get(start + 1) & 255;
            item.rawRecord = new byte[size];
            data.get(item.rawRecord);
            int p = start + size - len;
            ShapeClass kind = records.get(shape).getShapeClass();
            boolean children = false;
            if (len == 6 || len == 10) {
                item.z = (data.get(p + 4) & 255) >>> 4;
                item.quality = data.get(p + 5) & 255;
                if (len == 10) {
                    item.flags = data.getInt(p + 6);
                    item.temporary = (item.flags & 1) != 0;
                }
                if (kind == ShapeClass.QUANTITY) {
                    item.quantity = Math.max(1, item.quality & 127);
                }
            } else if (len == 18) {
                item.z = (data.get(p + 9) & 255) >>> 4;
                if (shape == Spellbook.SHAPE) {
                    item.spellbook = Spellbook.read(data, p);
                }
            } else {
                int type = data.getChar(p + 4);
                int probability = data.get(p + 6) & 255;
                int data1 = data.getChar(p + 7);
                item.quality = data1 & 255;
                item.z = (data.get(p + (len == 13 ? 10 : 9)) & 255) >>> 4;
                if (kind == ShapeClass.HATCHABLE) {
                    item.egg = new EggData(type, probability, data1, data.getChar(p + 10));
                    if (len == 14) {
                        item.egg.data3 = data.getChar(p + 12);
                    }
                } else if (kind == ShapeClass.BARGE) {
                    item.bargeWidth = type & 255;
                    item.bargeHeight = type >>> 8;
                } else if (kind == ShapeClass.VIRTUE_STONE) {
                    item.readStone(type, probability, item.quality);
                } else {
                    item.flags = data.get(p + len - 1) & 255;
                    item.corpse = len == 13;
                    if (item.corpse) {
                        item.bodyNpc = data.getShort(p + 8);
                    }
                    children = type != 0;
                }
            }
            item.hidden = item.egg != null || Shapes.isEditorMarker(shape);
            if (owner == null) {
                roots.add(item);
            } else {
                owner.contain(item, slot);
            }
            slot = -1;
            if (children) {
                read(data, roots, item, depth + 1);
            }
            last = item;
        }
        if (owner != null) {
            throw new IOException("Unterminated inventory for shape " + owner.shapeIndex);
        }
    }

    static void scripts(ByteBuffer data, ObjectEntry actor) throws IOException {
        while (true) {
            require(data, 2);
            if ((data.get() & 255) != 255) {
                throw new IOException("Missing NPC script marker");
            }
            if (!special(data, actor)) {
                return;
            }
        }
    }

    private static boolean special(ByteBuffer data, ObjectEntry item) throws IOException {
        require(data, 1);
        int type = data.get() & 255;
        if (type == 2) {
            return false;
        }
        require(data, 2);
        int length = data.getChar();
        require(data, length);
        byte[] payload = new byte[length];
        data.get(payload);
        item.specials.add(new Special(type, payload));
        return true;
    }

    private static void require(ByteBuffer data, int n) throws IOException {
        if (data.remaining() < n) {
            throw new IOException("Truncated IREG at " + data.position());
        }
    }
}
