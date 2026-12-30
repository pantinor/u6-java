package ultima6;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.utils.Align;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.time.LocalTime;
import java.util.Arrays;
import ultima6.Intro.Shot;
import static ultima6.Ultima6.*;

final class IntroScreen extends ScreenAdapter {

    private static final float SCALE = SCREEN_WIDTH / 320f;
    private static final float LOGO_SECONDS = 2.5f;
    private final Ultima6 app;
    private final Intro intro;
    private final Intro.Part part;
    private final IntroArt art;
    private final Pixmap frame = new Pixmap(320, 200, Pixmap.Format.RGBA8888);
    private final Texture texture = new Texture(frame);
    private final IntBuffer buffer = frame.getPixels().order(ByteOrder.BIG_ENDIAN).asIntBuffer();
    private final int[] pixels = new int[320 * 200];
    private final int[] palette = new int[256];
    private final BitmapFont font;
    private final GlyphLayout caption = new GlyphLayout();
    private IntroArt.Sprite scroll;
    private int scrollY;
    private float elapsed, time, shotTime, prelude;
    private int lastTick = -1;

    IntroScreen(Ultima6 app, Intro.Part part, IntroArt art) {
        this.app = app;
        this.part = part;
        this.art = art;
        intro = new Intro(part);
        prelude = part == Intro.Part.OPENING ? 2 * LOGO_SECONDS : 0;
        var generator = new FreeTypeFontGenerator(Gdx.files.classpath("game-ui/fonts/AlegreyaSans-Medium.ttf"));
        try {
            var params = new FreeTypeFontGenerator.FreeTypeFontParameter();
            params.size = 36;
            font = generator.generateFont(params);
        } finally {
            generator.dispose();
        }
        layout();
    }

    @Override
    public void show() {
        app.playMusic(part == Intro.Part.OPENING ? "bootup" : "intro");
    }

    private void layout() {
        for (var block : art.scenes[4]) {
            scroll = block;
            caption.setText(font, intro.page().text(), Color.valueOf("291911"), (block.width() - 24) * SCALE,
                    Align.center, true);
            if (caption.height <= (block.height() - 13) * SCALE) {
                break;
            }
        }
        scrollY = switch (intro.page().shot()) {
            case CIRCLE, ORB ->
                8;
            default ->
                200 - scroll.height();
        };
        elapsed = 0;
        lastTick = -1;
    }

    @Override
    public void render(float delta) {
        var input = Gdx.input;
        if (input.isKeyJustPressed(Keys.ESCAPE) || input.isButtonJustPressed(Buttons.RIGHT)) {
            app.menu();
            return;
        }
        boolean advance = input.isKeyJustPressed(Keys.SPACE) || input.isKeyJustPressed(Keys.ENTER)
                || input.isButtonJustPressed(Buttons.LEFT);
        time += delta;
        float light = 1;
        if (prelude > 0) {
            prelude = advance ? 0 : Math.max(0, prelude - delta);
            float remaining = prelude % LOGO_SECONDS;
            light = Math.min(1, 3 * Math.min(remaining, LOGO_SECONDS - remaining));
            if (prelude == 0) {
                light = 1;
                lastTick = -1;
            }
        } else {
            elapsed += delta;
            shotTime += delta;
            if (advance || elapsed >= intro.page().duration()) {
                Shot previous = intro.page().shot();
                if (!intro.advance()) {
                    app.menu();
                    return;
                }
                if (previous != intro.page().shot()) {
                    shotTime = 0;
                }
                layout();
            }
        }
        int tick = (int) (time * 25);
        if (tick != lastTick) {
            paint(intro.page().shot(), tick);
            buffer.clear().put(pixels);
            texture.draw(frame, 0, 0);
            lastTick = tick;
        }
        var batch = app.batch;
        batch.begin();
        batch.setColor(light, light, light, 1);
        batch.draw(texture, 0, 1, SCREEN_WIDTH, SCREEN_HEIGHT - 2);
        batch.setColor(Color.WHITE);
        if (prelude == 0) {
            float middle = 1 + (200 - scrollY - scroll.height() / 2f) * SCALE;
            font.draw(batch, caption, (SCREEN_WIDTH - (scroll.width() - 24) * SCALE) / 2, middle + caption.height / 2);
        }
        batch.end();
    }

    @Override
    public void dispose() {
        font.dispose();
        texture.dispose();
        frame.dispose();
    }

    private void paint(Shot shot, int tick) {
        Arrays.fill(pixels, 0x000000ff);
        if (prelude > 0) {
            art.scenes[0][prelude > LOGO_SECONDS ? 69 : 70].draw(pixels, art.palettes[0], 0, 0, 200);
            return;
        }
        switch (shot) {
            case CLOCK, ROOM, TV, WIND ->
                lounge(shot, tick);
            case STORM, FLASH, FOREST ->
                window(shot, tick);
            case CIRCLE, ORB, GATE, SINK ->
                stones(shot, tick);
            default ->
                altar(shot, tick);
        }
        scroll.draw(pixels, palette, (320 - scroll.width()) / 2, scrollY, 200);
    }

    private void colors(int index) {
        System.arraycopy(art.palettes[index], 0, palette, 0, 256);
    }

    private void cycle(int index, int first, int count, int offset) {
        for (int i = 0; i < count; i++) {
            palette[first + i] = art.palettes[index][first + (i + offset) % count];
        }
    }

    private void draw(int scene, int id, int x, int y) {
        art.scenes[scene][id].draw(pixels, palette, x, y, 200);
    }

    private static int move(int from, int to, float progress) {
        return Math.round(from + (to - from) * Math.clamp(progress, 0, 1));
    }

    private void lounge(Shot shot, int tick) {
        colors(1);
        int pan = shot == Shot.WIND ? move(0, 320, elapsed / 4) : 0;
        draw(0, 15, 210 - Math.max(0, pan - 154) / 2, 0);
        draw(0, 0, -pan, 0);
        draw(0, 1, 320 - pan, 0);
        LocalTime now = LocalTime.now();
        int hour = (now.getHour() + 11) % 12 + 1;
        draw(0, hour < 10 ? 12 : 3, 221 - pan, 20);
        draw(0, 2 + hour % 10, 225 - pan, 20);
        draw(0, 2 + now.getMinute() / 10, 231 - pan, 20);
        draw(0, 2 + now.getMinute() % 10, 235 - pan, 20);
        draw(0, 13, -2 * pan, 63);
        int x = 229 - pan;
        if (shot == Shot.CLOCK) {
            draw(0, 31, x, 50);
            draw(0, 21 + tick / 24 % 3, x + 31, 52);
            draw(0, 32 + tick / 4 % 3, x + 9, 57);
        } else if (shot == Shot.ROOM) {
            int step = tick / 5 % 6;
            draw(0, step == 0 ? 20 : 23 + step, x, 50);
        } else {
            draw(0, 55 + tick / 4 % 10, x, 50);
        }
        if (elapsed < .3f) {
            draw(0, 14, 143 - 2 * pan, 91);
        }
    }

    private void window(Shot shot, int tick) {
        colors(2);
        int pan = switch (shot) {
            case FLASH ->
                move(0, 320, (elapsed - 1) / 4);
            case FOREST ->
                320;
            default ->
                0;
        };
        int open = shot == Shot.FOREST ? move(0, 68, elapsed / 2) : 0;
        draw(1, 1, 0, 0);
        int cloud = tick % 306;
        draw(1, 0, cloud - 306, -5);
        draw(1, 0, cloud, -5);
        for (int i = 0; i < 5; i++) {
            draw(1, 2 + i % 2, (tick * 2 + i * 101) % 480 - 155, i * 7);
        }
        boolean flash = tick % 76 < 5;
        if (flash) {
            draw(1, 11 + tick % 8, 155, 0);
        }
        draw(1, 10, 0, 76);
        draw(1, 8, 0, 0);
        if (shot == Shot.FLASH && elapsed < 2 && tick % 14 < 6) {
            draw(1, 19 + tick % 5, 158, 114);
        }
        for (int i = 0; i < 100; i++) {
            draw(1, 4 + i % 4, (i * 107 + tick * 2) % 320, (i * 43 + tick * 8) % 204 - 4);
        }
        draw(1, 28, -pan, 0);
        draw(1, flash ? 27 : 26, 57 - pan, 0);
        draw(1, 24, 320 - pan - open, 0);
        draw(1, 25, 573 - pan + open, 0);
    }

    private void stones(Shot shot, int tick) {
        colors(3);
        cycle(3, 144, 16, tick / 2);
        boolean gate = shot == Shot.GATE || shot == Shot.SINK;
        draw(2, gate ? 5 : 0, 0, 0);
        if (shot == Shot.ORB) {
            draw(2, 3, 150, 100);
            draw(2, 1, 189, move(199, 84, elapsed / 2));
        }
        if (!gate) {
            return;
        }
        float progress = elapsed / intro.page().duration();
        int y = shot == Shot.GATE ? move(100, 5, shotTime / 3) : move(5, 100, (progress - .7f) / .3f);
        art.scenes[2][2].draw(pixels, palette, 124, y, 102);
        draw(2, 4, 94, 102);
        if (shot == Shot.GATE && shotTime < 4) {
            draw(2, 1, 189, move(84, 200, (shotTime - 2) / 2));
        }
        if (shot == Shot.SINK && progress < .7f) {
            int step = move(0, 19, progress / .7f);
            draw(2, 7 + step, -2, 18 - 3 * step);
        }
    }

    private void altar(Shot shot, int tick) {
        colors(7);
        if (shot == Shot.DARK) {
            return;
        }
        cycle(7, 232, 8, tick / 3);
        draw(3, 6, 0, 0);
        float progress = elapsed / intro.page().duration();
        boolean rescue = switch (shot) {
            case GLOW, BOLT, RESCUE, BOOK_GATE, ESCAPE, EMBERS ->
                true;
            default ->
                false;
        };
        if (rescue) {
            int y = switch (shot) {
                case GLOW ->
                    move(135, 58, shotTime / 4);
                case EMBERS ->
                    move(58, 135, progress);
                default ->
                    58;
            };
            art.scenes[3][7].draw(pixels, palette, 120, y, 135);
        }
        float approach = switch (shot) {
            case PLAIN ->
                0;
            case FOG ->
                progress;
            default ->
                1;
        };
        int sway = (int) (3 * Math.sin(tick * .18));
        draw(3, 3, move(-84, -4, approach) + sway, move(109, 77, approach));
        draw(3, 4, move(326, 182, approach) - sway, move(199, 79, approach));
        if (shot == Shot.ALTAR || shot == Shot.BOOK || shot == Shot.BLADE || shot == Shot.GLOW || shot == Shot.BOLT) {
            int x = 144, y = 30;
            if (shot == Shot.ALTAR) {
                x = move(213, x, elapsed / 3);
                y = move(141, y, elapsed / 3);
            } else if (shot == Shot.BOLT) {
                x += move(0, 120, (elapsed - 2) / 2);
                y += move(0, 180, (elapsed - 2) / 2);
            }
            draw(3, 8, x, y);
            draw(3, shot == Shot.BOLT && elapsed > 1 ? 10 : 11, x + 78, y + 14);
        }
        if (shot == Shot.RESCUE || shot == Shot.BOOK_GATE || shot == Shot.ESCAPE) {
            float arrival = shot == Shot.RESCUE ? elapsed / 4 : 1;
            int retreat = shot == Shot.ESCAPE ? move(0, 180, shotTime / 4) : 0;
            draw(3, 1, move(168, 240, arrival), move(202, 62, arrival) + retreat);
            draw(3, 2, move(68, 183, arrival), move(122, 53, arrival) + retreat);
            draw(3, 0, move(-32, 99, arrival), move(122, 40, arrival) + retreat);
        }
        if (shot != Shot.PLAIN && shot != Shot.FOG && shot != Shot.CROWD && shot != Shot.EMBERS) {
            int y = switch (shot) {
                case CLAWS ->
                    move(200, 68, elapsed / 2);
                case ESCAPE ->
                    move(68, 200, shotTime / 4);
                default ->
                    68;
            };
            draw(3, 9, 49, y);
        }
        draw(3, 5, 0, 112);
        if (shot == Shot.BONDS || shot == Shot.ALTAR || shot == Shot.BOOK || shot == Shot.BLADE
                || shot == Shot.GLOW || shot == Shot.BOLT || shot == Shot.RESCUE && elapsed < 4) {
            draw(3, 12, 210, 132);
        }
    }
}
