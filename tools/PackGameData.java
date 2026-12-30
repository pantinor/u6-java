import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipFile;

/** Run with Java 13+ against an unpacked Exult patch folder and an empty output directory. */
public final class PackGameData {
    private static final int REGIONS = 144;

    public static void main(String[] args) throws IOException {
        if (args.length < 2 || args.length > 3)
            throw new IllegalArgumentException("Usage: java tools/PackGameData.java PATCH OUTPUT [BASE_STATIC]");
        Path patch = Path.of(args[0]), output = Files.createDirectories(Path.of(args[1]));
        if (args.length == 3) packAssets(Path.of(args[2]), patch, output);
        // Only extract IREG regions from the original mod ZIP. NPCs, schedules and flags live in Java.
        Map<String, byte[]> regions = new LinkedHashMap<>();
        try (ZipFile zip = new ZipFile(patch.resolve("initgame.dat").toFile())) {
            var entries = zip.entries();
            while (entries.hasMoreElements()) {
                var entry = entries.nextElement();
                if (entry.isDirectory() || !entry.getName().matches("(?:map[0-9a-f]{2}/)?u7ireg[0-9a-f]{2}")) continue;
                try (var input = zip.getInputStream(entry)) {
                    if (regions.put(entry.getName(), input.readAllBytes()) != null)
                        throw new IOException("Duplicate map region " + entry.getName());
                }
            }
        }
        // Keep the original FLEX titles and Exult input paths for reproducible archives.
        var archives = Map.of("overworld", "britannia.dat", "map01", "dungeons1.dat",
                "map02", "dungeons2.dat", "map03", "gargoyle.dat");
        for (String name : archives.keySet()) {
            Path folder = name.equals("overworld") ? patch : patch.resolve(name);
            List<byte[]> entries = new ArrayList<>();
            entries.add(Files.readAllBytes(folder.resolve("u7map")));
            if (entries.get(0).length != 73728) throw new IOException("Invalid map in " + folder);
            int present = 0;
            Map<String, Path> files = new LinkedHashMap<>();
            try (var paths = Files.list(folder)) {
                paths.forEach(path -> files.put(path.getFileName().toString().toLowerCase(Locale.ROOT), path));
            }
            for (int id = 0; id < REGIONS; id++) {
                Path file = files.get(String.format(Locale.ROOT, "u7ifix%02x", id));
                if (file == null && name.equals("overworld")) throw new IOException("Missing region " + id);
                if (file != null) present++;
                entries.add(file == null ? null : Files.readAllBytes(file));
            }
            if (files.containsKey("u7ifix0") && !Arrays.equals(entries.get(1), Files.readAllBytes(files.get("u7ifix0"))))
                throw new IOException("Conflicting region zero data");
            // Slot 0 is U7MAP. Preserve all 144 IFIX slots, then append 144 raw IREG regions.
            String prefix = name.equals("overworld") ? "" : name + "/";
            for (int id = 0; id < REGIONS; id++) {
                String key = prefix + String.format(Locale.ROOT, "u7ireg%02x", id);
                byte[] data = regions.remove(key);
                if (data == null || data.length == 0) throw new IOException("Missing or empty " + key);
                entries.add(data);
            }
            write(output.resolve(archives.get(name)), flex(name, entries));
            System.out.println(archives.get(name) + " fixed regions: " + present + ", dynamic regions: " + REGIONS);
        }

        if (!regions.isEmpty()) throw new IOException("Unassigned map regions " + regions.keySet());
    }

    private static void packAssets(Path base, Path patch, Path output) throws IOException {
        for (String name : List.of("shapes.vga", "faces.vga", "gumps.vga")) {
            List<byte[]> slots = new ArrayList<>();
            overlay(base.resolve(name.toUpperCase(Locale.ROOT)), slots);
            overlay(patch.resolve(name), slots);
            if (name.equals("faces.vga")) slots = portraits(slots);
            write(output.resolve(name), flex(name, slots));
        }
        for (String name : List.of("palettes.flx", "xform.tbl"))
            Files.copy(base.resolve(name.toUpperCase(Locale.ROOT)), output.resolve(name));
        for (String name : List.of("shpdims.dat", "tfa.dat", "u7chunks", "wgtvol.dat"))
            Files.copy(patch.resolve(name), output.resolve(name));
    }

    // Party, conversation and altar speakers. UsecodeTest checks these against the live roster.
    private static List<byte[]> portraits(List<byte[]> slots) throws IOException {
        int[][] ranges = {{0, 1}, {3, 9}, {11, 56}, {58, 128}, {130, 131}, {133, 165},
                {180, 193}, {197, 197}, {208, 208}, {220, 230}, {232, 242}, {245, 245},
                {247, 255}, {287, 287}, {354, 355}};
        List<byte[]> faces = new ArrayList<>();
        for (int[] range : ranges) {
            for (int id = range[0]; id <= range[1]; id++) {
                while (faces.size() < id) faces.add(null);
                byte[] shape = id < slots.size() ? slots.get(id) : null;
                if (shape == null || shape.length < 8) throw new IOException("Missing portrait " + id);
                ByteBuffer data = ByteBuffer.wrap(shape).order(ByteOrder.LITTLE_ENDIAN);
                int start = data.getInt(4);
                if (data.getInt(0) != shape.length || start < 8 || start > shape.length || start % 4 != 0)
                    throw new IOException("Invalid portrait directory " + id);
                // The UI displays frame zero. Preserve its RLE bytes and rebuild the frame directory.
                int end = start == 8 ? shape.length : data.getInt(8);
                if (end > shape.length || end - start < 10 || end < start)
                    throw new IOException("Invalid portrait frame " + id);
                int size = 8 + end - start;
                faces.add(ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN)
                        .putInt(size).putInt(8).put(shape, start, end - start).array());
            }
        }
        return faces;
    }

    // A sparse patch inherits empty slots. Never compact the shape IDs.
    private static void overlay(Path file, List<byte[]> slots) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        ByteBuffer data = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        if (bytes.length < 128 || data.getInt(80) != 0xffff1a00)
            throw new IOException("Invalid FLEX header in " + file);
        int count = data.getInt(84);
        if (count < 0 || count > (bytes.length - 128) / 8)
            throw new IOException("Invalid FLEX count in " + file);
        data.position(128);
        for (int id = 0; id < count; id++) {
            if (id == slots.size()) slots.add(null);
            int offset = data.getInt(), length = data.getInt();
            if (length == 0) continue;
            if (length < 0 || offset < 128 + 8 * count || offset > bytes.length - length)
                throw new IOException("Invalid slot " + id + " in " + file);
            slots.set(id, Arrays.copyOfRange(bytes, offset, offset + length));
        }
    }

    private static byte[] flex(String title, List<byte[]> entries) {
        int start = 128 + entries.size() * 8;
        ByteBuffer index = ByteBuffer.allocate(start).order(ByteOrder.LITTLE_ENDIAN);
        index.put(("Ultima VI - " + title).getBytes(StandardCharsets.US_ASCII));
        index.position(80);
        index.putInt(0xffff1a00).putInt(entries.size()).putInt(0xcc);
        index.position(128);
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        for (byte[] entry : entries) {
            if (entry == null) index.putLong(0);
            else {
                index.putInt(start + body.size()).putInt(entry.length);
                body.writeBytes(entry);
            }
        }
        return ByteBuffer.allocate(start + body.size()).put(index.array()).put(body.toByteArray()).array();
    }

    private static void write(Path path, byte[] data) throws IOException {
        Files.write(path, data, java.nio.file.StandardOpenOption.CREATE_NEW);
    }
}

