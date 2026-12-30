package ultima6;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * A FLEX directory with offsets relative to the start of this archive,
 * including nested IFIX files.
 */
final class FlexArchive {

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
