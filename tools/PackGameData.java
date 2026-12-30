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
    private static final int NAME_BYTES = 13;

    public static void main(String[] args) throws IOException {
        if (args.length < 2 || args.length > 3)
            throw new IllegalArgumentException("Usage: java tools/PackGameData.java PATCH OUTPUT [BASE_STATIC]");
        Path patch = Path.of(args[0]), output = Files.createDirectories(Path.of(args[1]));
        if (args.length == 3) packAssets(Path.of(args[2]), patch, output);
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
            write(output.resolve(archives.get(name)), flex(name, entries));
            System.out.println(archives.get(name) + " fixed regions: " + present);
        }

        Map<String, byte[]> root = new LinkedHashMap<>();
        Map<String, Map<String, byte[]>> folders = new LinkedHashMap<>();
        try (ZipFile zip = new ZipFile(patch.resolve("initgame.dat").toFile())) {
            var entries = zip.entries();
            while (entries.hasMoreElements()) {
                var entry = entries.nextElement();
                if (entry.isDirectory()) continue;
                String[] parts = entry.getName().split("/", 2);
                Map<String, byte[]> dest = parts.length == 1 ? root :
                        folders.computeIfAbsent(parts[0], key -> new LinkedHashMap<>());
                try (var input = zip.getInputStream(entry)) {
                    if (dest.put(parts[parts.length - 1], input.readAllBytes()) != null)
                        throw new IOException("Duplicate save entry " + entry.getName());
                }
            }
        }
        // Separate patch fragments are not replacements for the initial save.
        for (String file : List.of("u7ireg68", "u7ireg82")) {
            if (Files.isRegularFile(patch.resolve(file)))
                folders.computeIfAbsent("patch", key -> new LinkedHashMap<>()).put(file, Files.readAllBytes(patch.resolve(file)));
        }
        for (var folder : folders.entrySet()) {
            if (root.put(folder.getKey(), named(folder.getKey(), folder.getValue())) != null)
                throw new IOException("Conflicting folder " + folder.getKey());
        }
        write(output.resolve("initgame.dat"), named("initgame", root));
    }

    private static void packAssets(Path base, Path patch, Path output) throws IOException {
        for (String name : List.of("shapes.vga", "faces.vga", "gumps.vga")) {
            List<byte[]> slots = new ArrayList<>();
            overlay(base.resolve(name.toUpperCase(Locale.ROOT)), slots);
            overlay(patch.resolve(name), slots);
            write(output.resolve(name), flex(name, slots));
        }
        mergeTable(base, patch, output, "ready.dat", 9);
        mergeTable(base, patch, output, "armor.dat", 10);
        mergeTable(base, patch, output, "weapons.dat", 21);
        mergeTable(base, patch, output, "monsters.dat", 25);
        for (String name : List.of("ammo.dat", "palettes.flx", "xform.tbl"))
            Files.copy(base.resolve(name.toUpperCase(Locale.ROOT)), output.resolve(name));
        for (String name : List.of("equip.dat", "occlude.dat", "shpdims.dat", "tfa.dat", "u7chunks", "wgtvol.dat"))
            Files.copy(patch.resolve(name), output.resolve(name));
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

    private static void mergeTable(Path base, Path patch, Path output, String name, int width) throws IOException {
        Map<Integer, byte[]> rows = new java.util.TreeMap<>();
        for (Path file : List.of(base.resolve(name.toUpperCase(Locale.ROOT)), patch.resolve(name))) {
            byte[] bytes = Files.readAllBytes(file);
            ByteBuffer data = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
            if (bytes.length == 0) throw new IOException("Empty " + file);
            int count = data.get() & 255;
            if (count == 255 && data.remaining() >= 2) count = data.getShort() & 65535;
            if (data.remaining() != count * width) throw new IOException("Invalid record count in " + file);
            for (int pos = data.position(); pos < bytes.length; pos += width)
                rows.put(data.getShort(pos) & 65535, Arrays.copyOfRange(bytes, pos, pos + width));
        }
        int count = rows.size();
        if (count > 65535 || (name.equals("monsters.dat") && count >= 255))
            throw new IOException("Too many records in " + name);
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        if (count >= 255) {
            result.write(255);
            result.write(count);
            result.write(count >>> 8);
        } else result.write(count);
        rows.values().forEach(result::writeBytes);
        write(output.resolve(name), result.toByteArray());
    }

    private static byte[] named(String title, Map<String, byte[]> files) throws IOException {
        List<byte[]> entries = new ArrayList<>();
        for (var file : files.entrySet()) {
            byte[] name = file.getKey().getBytes(StandardCharsets.US_ASCII);
            if (name.length >= NAME_BYTES || !file.getKey().equals(new String(name, StandardCharsets.US_ASCII)))
                throw new IOException("Invalid FLEX filename " + file.getKey());
            byte[] entry = Arrays.copyOf(name, NAME_BYTES + file.getValue().length);
            System.arraycopy(file.getValue(), 0, entry, NAME_BYTES, file.getValue().length);
            entries.add(entry);
        }
        return flex(title, entries);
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

