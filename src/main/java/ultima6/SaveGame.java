package ultima6;

import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.zip.*;
import ultima6.GameData.*;
import static java.nio.charset.StandardCharsets.UTF_8;

final class SaveGame {

    static final Path DIRECTORY = Path.of("saves");
    static final int SLOTS = 10;

    static Path slot(int n) {
        if (n < 0 || n >= SLOTS) {
            throw new IllegalArgumentException("Unknown save slot");
        }
        return DIRECTORY.resolve(n == 0 ? "quicksave.u6save" : String.format(Locale.ROOT, "save%03d.u6save", n));
    }

    static final class Metadata {

        int formatVersion, minutes, partySize;
        String game, name, savedAt, location;
    }

    static void write(GameData game, Path path, String name, byte[] picture) throws IOException {
        Metadata metadata = new Metadata();
        metadata.game = "ULTIMA_VI";
        metadata.formatVersion = 2;
        metadata.name = name;
        metadata.savedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        metadata.minutes = game.simulation.gameMinutes();
        metadata.partySize = game.members.size();
        metadata.location = game.worldMap.label + " (" + game.avatar.x + ", " + game.avatar.y + ")";

        Path directory = Files.createDirectories(path.toAbsolutePath().getParent());
        Path temp = Files.createTempFile(directory, "saving-", ".tmp");
        try {
            try (var zip = new ZipOutputStream(new BufferedOutputStream(Files.newOutputStream(temp)))) {
                zip.setLevel(Deflater.BEST_SPEED);
                put(zip, "metadata.json", json().toJson(metadata).getBytes(UTF_8));
                if (picture != null) {
                    put(zip, "screenshot.png", picture);
                }
                zip.putNextEntry(new ZipEntry("world.bin"));
                var out = new DataOutputStream(new BufferedOutputStream(zip));
                WorldSave.write(game, out);
                out.flush();
                zip.closeEntry();
            }
            metadata(temp);
            Files.move(temp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    static GameData load(ShapeArchive art, Path path) throws IOException {
        try (var zip = new ZipFile(path.toFile())) {
            Metadata metadata = metadata(zip);
            ZipEntry entry = zip.getEntry("world.bin");
            if (entry == null || entry.getSize() < 1 || entry.getSize() > 200_000_000) {
                throw new IOException("Invalid world size");
            }
            var crc = new CRC32();
            try (var in = new DataInputStream(new BufferedInputStream(new CheckedInputStream(zip.getInputStream(entry), crc)))) {
                GameData game = WorldSave.read(art, in, metadata.formatVersion);
                if (in.read() != -1 || crc.getValue() != entry.getCrc()
                        || game.simulation.gameMinutes() != metadata.minutes || game.members.size() != metadata.partySize) {
                    game.close();
                    throw new IOException("Damaged world");
                }
                return game;
            }
        } catch (RuntimeException ex) {
            throw new IOException("Invalid save data", ex);
        }
    }

    private static Json json() {
        Json json = new Json(JsonWriter.OutputType.json);
        json.setTypeName(null);
        json.setUsePrototypes(false);
        return json;
    }

    private static void put(ZipOutputStream zip, String name, byte[] bytes) throws IOException {
        if (bytes == null || bytes.length > limit(name)) {
            throw new IOException("Missing or oversized " + name);
        }
        zip.putNextEntry(new ZipEntry(name));
        zip.write(bytes);
        zip.closeEntry();
    }

    private static int limit(String name) {
        return name.equals("metadata.json") ? 8192 : 1_000_000;
    }

    private static byte[] bytes(ZipFile zip, String name) throws IOException {
        ZipEntry entry = zip.getEntry(name);
        if (entry == null || entry.getSize() < 0 || entry.getSize() > limit(name)) {
            throw new IOException("Invalid " + name);
        }
        try (InputStream in = zip.getInputStream(entry)) {
            byte[] data = in.readNBytes((int) entry.getSize() + 1);
            CRC32 crc = new CRC32();
            crc.update(data);
            if (data.length != entry.getSize() || crc.getValue() != entry.getCrc()) {
                throw new IOException("Damaged " + name);
            }
            return data;
        }
    }

    private static Metadata metadata(ZipFile zip) throws IOException {
        Metadata m = json().fromJson(Metadata.class, new String(bytes(zip, "metadata.json"), UTF_8));
        if (m.formatVersion < 1 || m.formatVersion > 2 || !"ULTIMA_VI".equals(m.game) || m.savedAt == null || m.location == null || m.name == null || m.name.length() > 64) {
            throw new IOException("Unsupported save format");
        }
        return m;
    }

    static Metadata metadata(Path path) throws IOException {
        try (ZipFile zip = new ZipFile(path.toFile())) {
            return metadata(zip);
        }
    }

    static byte[] preview(Path path) throws IOException {
        try (ZipFile zip = new ZipFile(path.toFile())) {
            return zip.getEntry("screenshot.png") == null ? null : bytes(zip, "screenshot.png");
        }
    }

}
