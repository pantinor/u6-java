package ultima6;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import ultima6.GameAssets.FlexArchive;
import ultima6.GameData.*;

/**
 * Premerged U6 FLEX shapes and portraits.
 */
final class ShapeArchive {

    private final ByteBuffer[] shapes;
    private final FlexArchive faces;
    private final int[] palette;
    final List<ShapeRecord> records;
    final Palette[] palettes;
    final Xform[] xforms;
    final Shape[][] terrain;
    final int[][] terrainObjects;
    private final Map<Integer, Frame> frames = new HashMap<>();

    ShapeArchive() throws IOException {
        var colors = GameAssets.flex("palettes.flx");
        palettes = new Palette[colors.count];
        for (int i = 0; i < colors.count; i++) {
            var entry = colors.member(i);
            if (entry != null) {
                palettes[i] = new Palette(entry);
            }
        }
        palette = palettes[0].colors;
        var transforms = GameAssets.flex("xform.tbl");
        xforms = new Xform[transforms.count];
        for (int i = 0; i < transforms.count; i++) {
            var entry = transforms.member(i);
            if (entry != null) {
                xforms[i] = new Xform(entry);
            }
        }
        faces = GameAssets.flex("faces.vga");
        FlexArchive archive = GameAssets.flex("shapes.vga");
        shapes = new ByteBuffer[archive.count];
        for (int i = 0; i < shapes.length; i++) {
            shapes[i] = archive.member(i);
        }
        byte[] flags = GameAssets.bytes("tfa.dat");
        byte[] dims = GameAssets.bytes("shpdims.dat");
        byte[] weights = GameAssets.bytes("wgtvol.dat");
        BitSet occludes = BitSet.valueOf(GameAssets.bytes("occlude.dat"));
        List<ShapeRecord> definitions = new ArrayList<>();
        for (int i = 0; i < shapes.length; i++) {
            definitions.add(new ShapeRecord(i, flags, dims, weights, occludes));
        }
        records = List.copyOf(definitions);
        Equipment.load(records);
        MonsterData.load(records);
        terrain = readTerrain(GameAssets.binary("u7chunks"));
        terrainObjects = new int[terrain.length][];
        for (int i = 0; i < terrain.length; i++) {
            int[] indices = new int[256];
            int count = 0;
            for (int j = 0; j < 256; j++) {
                ByteBuffer shape = shapes[terrain[i][j].shapeIndex];
                if (shape != null && shape.getInt(0) == shape.limit()) {
                    indices[count++] = j;
                }
            }
            terrainObjects[i] = java.util.Arrays.copyOf(indices, count);
        }
    }

    // A template is shared by all placed chunks with that id. Mutable objects
    // are created separately for each location by GameDataLoader.
    private Shape[][] readTerrain(ByteBuffer chunks) throws IOException {
        if (chunks.remaining() < 10 || chunks.getInt() != -1 || chunks.getInt() != 0x746c7865
                || chunks.getShort() != 0 || chunks.remaining() % 768 != 0) {
            throw new IOException("Invalid extended U7CHUNKS");
        }
        Shape[][] templates = new Shape[chunks.remaining() / 768][256];
        Map<Integer, Shape> unique = new HashMap<>();
        for (Shape[] template : templates) {
            for (int i = 0; i < template.length; i++) {
                int shape = chunks.getChar(), frame = chunks.get() & 255;
                if (shape < 0 || shape >= shapes.length) {
                    throw new IOException("Invalid terrain shape " + shape);
                }
                template[i] = unique.computeIfAbsent(shape << 8 | frame, key -> new Shape(shape, frame));
            }
        }
        return templates;
    }

    private final FlexArchive gumps = GameAssets.flex("gumps.vga");
    private final Map<Integer, Frame> equipmentArt = new HashMap<>();

    Frame gump(int id) throws IOException {
        var data = gumps.required(id);
        return equipmentArt.computeIfAbsent(id, key -> decode(data, 0));
    }

    Frame portrait(int id) {

        ByteBuffer face = faces.member(id == 0 ? Shapes.AVATAR_FACE : id);
        return face == null ? Frame.EMPTY : decode(face, id == 0 ? Shapes.AVATAR_FACE_FRAME : 0);
    }

    int frameCount(int shape) {
        ByteBuffer data = shapes[shape];
        if (data == null) {
            return 0;
        }
        return data.getInt(0) == data.limit() ? (data.getInt(4) - 4) / 4 : data.limit() / 64;
    }

    Frame frame(int shape, int index) {
        if (shape < 0 || shape >= shapes.length || shapes[shape] == null) {
            return Frame.EMPTY;
        }
        int key = shape << 8 | index;
        Frame cached = frames.get(key);
        if (cached == null) {
            cached = decode(shapes[shape], index);
            frames.put(key, cached);
        }
        return cached;
    }

    Frame decode(ByteBuffer source, int index) {
        ByteBuffer data = source.duplicate().order(ByteOrder.LITTLE_ENDIAN);
        if (data.getInt(0) != data.limit()) {
            if (index >= data.limit() / 64) {
                return Frame.EMPTY;
            }
            Frame tile = new Frame(8, 8, 8, 8, true);
            for (int i = 0; i < 64; i++) {
                tile.indices[i] = data.get(index * 64 + i);
                tile.pixels[i] = palette[tile.indices[i] & 255];
            }
            return tile;
        }
        int number = index & 31;
        if (4 + number * 4 >= data.getInt(4)) {
            return Frame.EMPTY;
        }
        data.position(data.getInt(4 + number * 4));
        int right = data.getShort(), left = data.getShort();
        int above = data.getShort(), below = data.getShort();
        boolean reflect = (index & 32) != 0;
        int width = left + right + 1, height = above + below + 1;
        Frame frame = reflect ? new Frame(height, width, above, left, false)
                : new Frame(width, height, left, above, false);
        // Scan lines store signed offsets relative to the shape hotspot.
        for (int line; (line = data.getShort() & 65535) != 0;) {
            int x = left + data.getShort(), y = above + data.getShort();
            int remaining = line >>> 1;
            while (remaining > 0) {
                int run = (line & 1) == 0 ? remaining * 2 : data.get() & 255;
                int count = run >>> 1;
                if (count == 0 || count > remaining) {
                    throw new IllegalArgumentException("Invalid shape run");
                }
                boolean repeat = (run & 1) != 0;
                byte repeated = repeat ? data.get() : 0;
                for (int i = 0; i < count; i++, x++) {
                    int pos = reflect ? x * height + y : y * width + x;
                    frame.indices[pos] = repeat ? repeated : data.get();
                    frame.pixels[pos] = palette[frame.indices[pos] & 255];
                }
                remaining -= count;
            }
        }
        return frame;
    }
}
