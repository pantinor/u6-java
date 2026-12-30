package ultima6;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Read-only game data, equally accessible from an IDE and a packaged JAR.
 */
final class GameAssets {

    private GameAssets() {
    }

    private static byte[] read(String path) throws IOException {
        try (InputStream in = GameAssets.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IOException("Missing resource " + path);
            }
            return in.readAllBytes();
        }
    }

    static byte[] bytes(String name) throws IOException {
        return read("/static/" + name);
    }

    static ByteBuffer binary(String name) throws IOException {
        return ByteBuffer.wrap(bytes(name)).order(ByteOrder.LITTLE_ENDIAN);
    }

    static FlexArchive flex(String name) throws IOException {
        return new FlexArchive(binary(name));
    }

    /**
     * A FLEX directory with offsets relative to the start of this archive,
     * including nested IFIX files.
     */
    static final class FlexArchive {

        private final ByteBuffer data;
        final int count;
        final int version;

        FlexArchive(ByteBuffer bytes) throws IOException {
            data = bytes.slice().order(ByteOrder.LITTLE_ENDIAN);
            if (data.limit() < 128 || data.getInt(80) != 0xffff1a00) {
                throw new IOException("Invalid FLEX header");
            }
            count = data.getInt(84);
            version = data.getInt(88);
            if (count < 0 || count > (data.limit() - 128) / 8) {
                throw new IOException("Invalid FLEX directory size " + count);
            }
            for (int i = 0; i < count; i++) {
                int offset = data.getInt(128 + i * 8);
                int length = data.getInt(132 + i * 8);
                if (length != 0 && (length < 0 || offset < 128 + count * 8 || offset > data.limit() - length)) {
                    throw new IOException("Invalid FLEX entry " + i);
                }
            }
        }

        ByteBuffer member(int id) {
            if (id < 0 || id >= count) {
                return null;
            }
            int offset = data.getInt(128 + id * 8);
            int length = data.getInt(132 + id * 8);
            if (length == 0) {
                return null;
            }
            ByteBuffer view = data.duplicate();
            view.position(offset).limit(offset + length);
            return view.slice().order(ByteOrder.LITTLE_ENDIAN);
        }

        ByteBuffer required(int id) throws IOException {
            ByteBuffer entry = member(id);
            if (entry == null) {
                throw new IOException("Missing FLEX entry " + id);
            }
            return entry;
        }
    }
}
