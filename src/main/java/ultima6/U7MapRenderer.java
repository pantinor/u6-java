package ultima6;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static ultima6.GameData.*;

final class U7MapRenderer {

    private final List<ObjectEntry> visible = new ArrayList<>();
    ObjectEntry dragged;
    private final GameData game;
    private int viewX = -1, viewY, originX, originY;

    private int offsetX, offsetY, viewLift;
    int shift;

    int centerX() {
        return looking() ? viewX + offsetX : game.avatar.x;
    }

    int centerY() {
        return looking() ? viewY + offsetY : game.avatar.y;
    }

    // Render a section of the overview with the same roof cutoff as its neighbors.
    void section(int[] pixels, int dx, int dy, int lift) {
        offsetX = dx - lift / 2;
        offsetY = dy - lift / 2;
        shift = (lift & 1) * 4;
        viewLift = lift;
        try {
            render(pixels, false);
        } finally {
            offsetX = offsetY = shift = viewLift = 0;
        }
    }

    boolean looking() {
        return viewX >= 0;
    }

    void endView() {
        viewX = -1;
    }

    void look(int x, int y) {
        viewX = originX = x;
        viewY = originY = y;
    }

    void pan(int dx, int dy) {
        viewX = Math.clamp(viewX + dx, Math.max(0, originX - 40), Math.min(SIZE - 1, originX + 40));
        viewY = Math.clamp(viewY + dy, Math.max(0, originY - 40), Math.min(SIZE - 1, originY + 40));
    }
    private final ObjectRendering objects;
    final Visibility visibility;

    private final List<Missile> missiles = new ArrayList<>();
    private float time;

    private record Missile(int shape, int x, int y, int dx, int dy, int lift, float start, float duration) {

    }

    void launch(ObjectEntry from, ObjectEntry to, int shape, int speed) {
        if (shape <= 0 || shape >= game.records.size()) {
            return;
        }
        int dx = (to.x - from.x) * 8 - (to.z - from.z) * 4;
        int dy = (to.y - from.y) * 8 - (to.z - from.z) * 4;
        float duration = Math.clamp(CombatSystem.distance(from, to) / (speed * 10f), .10f, .5f);
        missiles.add(new Missile(shape, from.x, from.y, dx, dy, from.z, time, duration));
    }

    void clearMissiles() {
        missiles.clear();
        time = 0;
    }

    boolean advance(float delta) {
        boolean changed = objects.advance(delta);
        int tick = objects.waterTick();
        if (tick != waterTick) {
            waterTick = tick;
            // Exult rotates the eight water colors upward every 100 ms.
            // Remap source indices before translucency and day/night lighting.
            for (int i = 0; i < 8; i++) {
                waterIndices[0xe0 + i] = 0xe0 + ((i - tick) & 7);
            }
            changed |= waterVisible;
        }
        if (missiles.isEmpty()) {
            return changed;
        }
        time += delta;
        missiles.removeIf(m -> time - m.start >= m.duration);
        return true;
    }
    private final int[] indices = new int[256];
    private final int[] waterIndices = new int[256];
    private int waterTick;
    private boolean waterVisible;
    private final int[][] colors = new int[33][256];
    private final byte[] intensity = new byte[WIDTH * HEIGHT];
    private boolean shaded;

    U7MapRenderer(GameData game) {
        this.game = game;
        objects = new ObjectRendering(game, this);
        visibility = new Visibility(game);
        for (int i = 0; i < indices.length; i++) {
            indices[i] = waterIndices[i] = i;
        }
    }

    void render(int[] pixels, boolean roofs) {
        int x = centerX(), y = centerY();
        lighting(looking() ? 720 : game.simulation.gameMinutes());
        Arrays.fill(pixels, 0);
        visibility.update(roofs, this);
        waterVisible = false;
        visible.clear();
        int left = Math.max(0, x - WIDTH / 16 - 12), right = Math.min(SIZE - 1, x + WIDTH / 16 + 12);
        int top = Math.max(0, y - HEIGHT / 16 - 12), bottom = Math.min(SIZE - 1, y + HEIGHT / 16 + 12);
        for (int ty = top; ty <= bottom; ty++) {
            for (int tx = left; tx <= right; tx++) {
                Shape tile = game.tileAt(tx, ty);
                Frame frame = game.art.frame(tile.shapeIndex, tile.frameIndex);
                if (frame.tile) {
                    draw(pixels, tx, ty, 0, frame, tile.shapeIndex);
                }
            }
        }
        for (int cy = top / 16; cy <= bottom / 16; cy++) {
            for (int cx = left / 16; cx <= right / 16; cx++) {
                for (ObjectEntry s : game.chunkAt(cx * 16, cy * 16).objects) {
                    if (game.travel.aboard() && (game.travel.using(s) || s instanceof NpcLoader.Npc
                            && game.members.contains(s) && !game.travel.riding())) {
                        continue;
                    }
                    if (s != dragged && !s.hidden && s.z < visibility.getCutoffLift()) {
                        visible.add(s);
                        // A light outside the viewport can still illuminate its edge.
                        if (shaded) {
                            int intensity = ShapeInfo.getLightIntensity(s.shapeIndex, s.frameIndex);
                            if (intensity > 0 || game.records.get(s.shapeIndex).isLightSource()) {
                                illuminate(s, intensity);
                            }
                        }
                    }
                }
            }
        }
        objects.orderObjects(visible);
        var gate = game.travel.activeGate();
        for (ObjectEntry s : visible) {
            var frame = objects.frameFor(s);
            if (s == gate) {
                draw(pixels, s.x, s.y, s.z, game.art.frame(779, 4), 779);
            }
            if (game.records.get(s.shapeIndex).isTranslucent()) {
                translucent(pixels, objects.left(s.x, s.z, frame), objects.top(s.y, s.z, frame), frame, game.art.xforms);
            } else {
                draw(pixels, s.x, s.y, s.z, frame, s.shapeIndex);
            }
        }
        if (game.travel.aboard()) {
            var vehicle = game.art.frame(game.travel.picture(), game.travel.riding() ? game.facing : 0);
            int vx = (game.avatar.x - x) * 8 + shift, vy = (game.avatar.y - y) * 8 + shift;
            vehicle.draw(pixels, WIDTH, vx + (WIDTH - vehicle.width) / 2, vy + (HEIGHT - vehicle.height) / 2, indices);
        }
        for (var m : missiles) {
            if (m.lift >= visibility.getCutoffLift()) {
                continue;
            }
            float t = (time - m.start) / m.duration;
            var frame = game.art.frame(m.shape, 0);
            int px = objects.left(m.x, m.lift, frame) + Math.round(t * m.dx);
            int py = objects.top(m.y, m.lift, frame) + Math.round(t * m.dy) - 8;
            frame.draw(pixels, WIDTH, px, py, indices);
        }
        if (shaded) {
            for (var member : game.members) {
                for (var item : member.contents) {
                    if (item.inventorySlot >= 0 && (item.shapeIndex == Shapes.LIT_TORCH
                            || game.records.get(item.shapeIndex).isLightSource())) {
                        illuminate(member, 0);
                    }
                }
            }
            for (int i = 0; i < pixels.length; i++) {
                pixels[i] = colors[intensity[i]][pixels[i]];
            }
        } else {
            int[] day = game.art.palettes[0].colors;
            for (int i = 0; i < pixels.length; i++) {
                pixels[i] = day[pixels[i]];
            }
        }
        visibility.mask(pixels);
    }

    static void translucent(int[] pixels, int x, int y, Frame frame, Xform[] transforms) {
        for (int row = Math.max(0, -y); row < Math.min(frame.height, HEIGHT - y); row++) {
            for (int col = Math.max(0, -x); col < Math.min(frame.width, WIDTH - x); col++) {
                int src = row * frame.width + col;
                if (frame.pixels[src] == 0) {
                    continue;
                }
                int dest = (y + row) * WIDTH + x + col;
                int color = frame.indices[src] & 255;
                int table = 254 - color;
                if (color >= 238 && table >= 0 && table < transforms.length && transforms[table] != null) {
                    pixels[dest] = transforms[table].outputIndices[pixels[dest]] & 255;
                } else {
                    pixels[dest] = color;
                }
            }
        }
    }

    private void illuminate(ObjectEntry source, int brightness) {
        int cx = WIDTH / 2 + (source.x - game.avatar.x) * 8 - source.z * 4;
        int cy = HEIGHT / 2 + (source.y - game.avatar.y) * 8 - source.z * 4 - 10;
        int radius = 68 + brightness * 4;
        for (int y = Math.max(0, cy - radius); y <= Math.min(HEIGHT - 1, cy + radius); y++) {
            for (int x = Math.max(0, cx - radius); x <= Math.min(WIDTH - 1, cx + radius); x++) {
                int dx = x - cx, dy = y - cy;
                int level = 32 - (dx * dx + dy * dy) * 32 / (radius * radius);
                if (level <= 0) {
                    continue;
                }
                int pos = y * WIDTH + x;
                intensity[pos] = (byte) Math.min(32, intensity[pos] + level * level / 32);
            }
        }
    }

    // U7 WorldWeather's clear-sky palette cycle. Never recolor cached UI artwork.
    static int palette(int hour, int lights) {
        if (hour < 5 || hour >= 20) {
            if (lights > 0) {
                return lights == 1 ? 11 : 12;
            }
            return hour == 20 ? 1 : 2;
        }
        return hour == 5 ? 1 : 0;
    }

    private void lighting(int minute) {
        int hour = minute / 60 % 24, next = (hour + 1) % 24;
        shaded = palette(hour, 0) != 0 || palette(next, 0) != 0;
        if (!shaded) {
            return;
        }
        Arrays.fill(intensity, (byte) 0);
        int[] ambientFrom = game.art.palettes[palette(hour, 0)].colors;
        int[] ambientTo = game.art.palettes[palette(next, 0)].colors;
        int[] day = game.art.palettes[0].colors;
        for (int level = 0; level <= 32; level++) {
            int lights = level / 12;
            int[] from = game.art.palettes[palette(hour, lights)].colors;
            int[] to = game.art.palettes[palette(next, lights)].colors;
            int[] brighter = game.art.palettes[lights == 0 ? 11 : lights == 1 ? 12 : 0].colors;
            float blend = minute % 60 / 60f;
            float strength = (level - 12 * lights) / (lights == 2 ? 8f : 12f);
            for (int i = 0; i < 256; i++) {
                int color = 255;
                for (int shift = 8; shift <= 24; shift += 8) {
                    int a = (from[i] >>> shift) & 255, b = (to[i] >>> shift) & 255;
                    int lit = (brighter[i] >>> shift) & 255;
                    float start = hour < 5 || hour >= 20 ? a + (lit - a) * strength : a;
                    float end = next < 5 || next >= 20 ? b + (lit - b) * strength : b;
                    int low = (ambientFrom[i] >>> shift) & 255, high = (ambientTo[i] >>> shift) & 255;
                    float ambient = low + (high - low) * blend;
                    float direct = ambient + (((day[i] >>> shift) & 255) - ambient) * level / 32f;
                    // Keep the local light tint subtle at the edges of each pool.
                    color |= Math.round(direct * .8f + (start + (end - start) * blend) * .2f) << shift;
                }
                colors[level][i] = color;
            }
        }
    }

    // The violet field has a transparent centre and only a few opaque pixels.
    ObjectEntry pickField(int px, int py) {
        if (visibility.isMasked(px, py)) {
            return null;
        }
        for (int i = visible.size() - 1; i >= 0; i--) {
            var field = visible.get(i);
            if (field.hidden || field.shapeIndex != Shapes.FORCEFIELD) {
                continue;
            }
            var frame = objects.frameFor(field);
            int x = px - objects.left(field.x, field.z, frame);
            int y = py - objects.top(field.y, field.z, frame);
            if (x >= 0 && y >= 0 && x < frame.width && y < frame.height) {
                return field;
            }
        }
        var item = pick(px, py);
        return item == null ? null : game.inventory.protectingField(item);
    }

    ObjectEntry pick(int px, int py) {
        if (visibility.isMasked(px, py)) {
            return null;
        }
        for (int i = visible.size() - 1; i >= 0; i--) {
            ObjectEntry item = visible.get(i);
            var info = game.records.get(item.shapeIndex);
            if (item == dragged || item.owner != null || item.hidden || item.egg != null
                    || Shapes.isEditorMarker(item.shapeIndex) || Shapes.isSurface(item.shapeIndex)
                    || info.isNotSelectable() && !ObjectUse.fixture(item)
                    && !UsecodeItems.shrine(item.shapeIndex)
                    && !game.usecode.items.isGate(item) && !info.isDoor() && !(item instanceof NpcLoader.Npc)) {
                continue;
            }
            Frame f = objects.frameFor(item);
            int x = px - objects.left(item.x, item.z, f);
            int y = py - objects.top(item.y, item.z, f);
            if (x >= 0 && y >= 0 && x < f.width && y < f.height && f.pixels[y * f.width + x] != 0) {
                return item;
            }
        }
        return null;
    }

    private void draw(int[] pixels, int tx, int ty, int z, Frame frame, int shape) {
        // Walkable banks, fords and some fixtures also contain water. Sand,
        // equipment and other artwork reuse these indices for static details.
        boolean water = game.records.get(shape).isWater() || shape >= 84 && shape <= 109
                || switch (shape) {
            case 8, 14, 15, 29, 112, 719, 741, 794, 1121, 1123, 1253 ->
                true;
            default ->
                false;
        };
        waterVisible |= water;
        frame.draw(pixels, WIDTH, objects.left(tx, z, frame), objects.top(ty, z, frame),
                water ? waterIndices : indices);
    }

    /**
     * U7 roof cutoff and dungeon masking, projected into the software viewport.
     */
    static final class Visibility {

        static final int NO_CUTOFF = Integer.MAX_VALUE;
        private final GameData game;
        private int cutoff = NO_CUTOFF, dungeon;

        Visibility(GameData game) {
            this.game = game;
        }

        void update(boolean showRoofs, U7MapRenderer camera) {
            var a = game.avatar;
            if (camera.looking() || game.travel.flying()
                    || game.members.stream().anyMatch(n -> n.scriptFlags.get(10))) {
                cutoff = game.travel.flying() ? NO_CUTOFF : game.collision.lowestBlockedLift(
                        camera.looking() ? camera.viewX : a.x, camera.looking() ? camera.viewY : a.y,
                        (camera.looking() ? camera.viewLift : a.z) + NavigationMap.HEIGHT);
                if (cutoff < 0) {
                    cutoff = NO_CUTOFF;
                }
                dungeon = 0;
                return;
            }
            int blocked = game.collision.lowestBlockedLift(a.x, a.y, a.z + NavigationMap.HEIGHT);
            cutoff = showRoofs || blocked < 0 ? NO_CUTOFF : blocked;
            int ceiling = game.collision.dungeonLiftAt(a.x, a.y);
            dungeon = ceiling > a.z && ceiling >= cutoff ? ceiling : 0;
        }

        int getCutoffLift() {
            return cutoff;
        }

        boolean isMasked(int px, int py) {
            if (dungeon == 0) {
                return false;
            }
            int x = game.avatar.x + Math.floorDiv(px - WIDTH / 2 + 4 + dungeon * 4, 8);
            int y = game.avatar.y + Math.floorDiv(py - HEIGHT / 2 + 4 + dungeon * 4, 8);
            return game.collision.dungeonLiftAt(x, y) == 0;
        }

        void mask(int[] pixels) {
            if (dungeon == 0) {
                return;
            }
            for (int y = 0; y < HEIGHT; y++) {
                for (int x = 0; x < WIDTH;) {
                    int end = Math.min(WIDTH, x + 8 - ((x - WIDTH / 2 + 4 + dungeon * 4) & 7));
                    if (isMasked(x, y)) {
                        Arrays.fill(pixels, y * WIDTH + x, y * WIDTH + end, 0x000000ff);
                    }
                    x = end;
                }
            }
        }
    }
}
