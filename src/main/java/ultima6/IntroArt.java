package ultima6;

import java.io.IOException;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;

final class IntroArt {

    record Sprite(int width, int height, int hotX, int hotY, byte[] pixels) {

        void draw(int[] frame, int[] palette, int x, int y, int bottom) {
            x -= hotX;
            y -= hotY;
            int left = Math.max(0, -x), right = Math.min(width, 320 - x);
            for (int row = Math.max(0, -y); row < Math.min(height, bottom - y); row++) {
                int dest = (y + row) * 320 + x;
                for (int col = left; col < right; col++) {
                    int color = pixels[row * width + col] & 255;
                    if (color != 255) {
                        frame[dest + col] = palette[color];
                    }
                }
            }
        }
    }

    final Sprite[][] scenes = new Sprite[5][];
    final int[][] palettes = new int[8][256];

    IntroArt() throws IOException {
        var archive = GameAssets.flex("intro.dat");
        int[] counts = {71, 29, 27, 13, 4};
        if (archive.count != 6) {
            throw new IOException("Expected six intro.dat entries");
        }
        for (int i = 0; i < counts.length; i++) {
            try {
                scenes[i] = library(archive.required(i), counts[i]);
            } catch (BufferUnderflowException | IOException e) {
                throw new IOException("Invalid intro.dat scene " + i, e);
            }
        }
        ByteBuffer colors = archive.required(5);
        if (colors.remaining() != 8 * 576) {
            throw new IOException("Invalid intro palette size");
        }
        Bits bits = new Bits(colors);
        for (int[] palette : palettes) {
            for (int i = 0; i < palette.length; i++) {
                palette[i] = bits.read(6) << 26 | bits.read(6) << 18 | bits.read(6) << 10 | 255;
            }
        }
    }

    private static Sprite[] library(ByteBuffer compressed, int count) throws IOException {
        ByteBuffer data = unpack(compressed);
        if (data.getInt() != data.limit() || data.getInt(4) != 4 + count * 4) {
            throw new IOException("Invalid SHP directory");
        }
        Sprite[] sprites = new Sprite[count];
        for (int i = 0; i < count; i++) {
            int offset = data.getInt(4 + i * 4);
            int end = i + 1 == count ? data.limit() : data.getInt(8 + i * 4);
            if (offset < 4 + count * 4 || end <= offset || end > data.limit()) {
                throw new IOException("Invalid SHP offset " + i);
            }
            sprites[i] = decode(data.slice(offset, end - offset).order(ByteOrder.LITTLE_ENDIAN));
        }
        return sprites;
    }

    private static Sprite decode(ByteBuffer data) throws IOException {
        int right = data.getShort(), x = data.getShort(), y = data.getShort(), below = data.getShort();
        int width = x + right + 1, height = y + below + 1;
        if (width < 1 || width > 320 || height < 1 || height > 200) {
            throw new IOException("Invalid sprite dimensions");
        }
        byte[] pixels = new byte[width * height];
        Arrays.fill(pixels, (byte) 255);
        for (int span; (span = data.getShort() & 65535) != 0;) {
            int col = x + data.getShort(), row = y + data.getShort(), length = span >> 1;
            if (col < 0 || row < 0 || row >= height || col + length > width) {
                throw new IOException("Invalid sprite span");
            }
            int pos = row * width + col;
            if ((span & 1) == 0) {
                data.get(pixels, pos, length);
                continue;
            }
            for (int end = pos + length; pos < end;) {
                int run = data.get() & 255, n = run >> 1;
                if (n == 0 || pos + n > end) {
                    throw new IOException("Invalid sprite run");
                }
                if ((run & 1) == 0) {
                    data.get(pixels, pos, n);
                } else {
                    Arrays.fill(pixels, pos, pos + n, data.get());
                }
                pos += n;
            }
        }
        return new Sprite(width, height, x, y, pixels);
    }

    private static ByteBuffer unpack(ByteBuffer data) throws IOException {
        int size = data.getInt();
        if (size < 8 || size > 1_048_576) {
            throw new IOException("Invalid SHP size");
        }
        byte[] out = new byte[size];
        Bits bits = new Bits(data);
        int[] start = new int[4096], length = new int[4096];
        int width = 9, next = 258, pos = 0, previous = -1;
        while (pos < size) {
            int code = bits.read(width);
            if (code == 256) {
                width = 9;
                next = 258;
                previous = -1;
                continue;
            }
            if (code == 257 || code > next || (code == next && previous < 0)) {
                throw new IOException("Invalid LZW code");
            }
            int entry = pos;
            if (code < 256) {
                out[pos++] = (byte) code;
            } else {
                // An entry references the previous decoded string plus the following byte.
                int from = code == next ? previous : start[code];
                int n = code == next ? pos - previous + 1 : length[code];
                if (n > size - pos) {
                    throw new IOException("SHP output overflow");
                }
                for (int i = 0; i < n; i++) {
                    out[pos++] = out[from + i];
                }
            }
            if (previous >= 0 && next < 4096) {
                start[next] = previous;
                length[next++] = entry - previous + 1;
                if (next == (1 << width) && width < 12) {
                    width++;
                }
            }
            previous = entry;
        }
        return ByteBuffer.wrap(out).order(ByteOrder.LITTLE_ENDIAN);
    }

    private static final class Bits {

        private final ByteBuffer data;
        private int buffer, available;

        Bits(ByteBuffer data) {
            this.data = data;
        }

        int read(int width) {
            while (available < width) {
                buffer |= (data.get() & 255) << available;
                available += 8;
            }
            int code = buffer & ((1 << width) - 1);
            buffer >>>= width;
            available -= width;
            return code;
        }
    }
}
