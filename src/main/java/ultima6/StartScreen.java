package ultima6;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.PixmapPacker;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import static ultima6.Ultima6.*;

final class StartScreen extends ScreenAdapter {

    private static final String TITLE = "Ultima VI";
    private static final String SUBTITLE = "The False Prophet";
    private static final String[] OPTIONS = {"Introduction", "Create a Character", "Journey Onward", "Load Game"};
    private static final Color[] GOLD = {new Color(0xffdd58ff), new Color(0xffbf32ff), new Color(0xff9a24ff), new Color(0xff8724ff)};
    private static final Color HIGHLIGHT = new Color(0xffff92ff);
    private static final int FIRST = 408, SPACING = 100;
    private final Ultima6 app;
    private final Label title, subtitle;
    private final TextureRegion pixel;

    private final BitmapFont lettering;
    private final BitmapFont hint;
    private final Vector2 mouse = new Vector2();
    private final Stage stage;
    private final TextField name;
    private SaveGameDialog saves;
    private boolean dismissed;
    private int selected = 2;
    private final Texture backdrop;
    private final String error;

    StartScreen(Ultima6 app, Texture backdrop, String error) {
        this.app = app;
        this.backdrop = backdrop;
        this.error = error;
        var skin = app.panel.skin;
        pixel = skin.getRegion("white");
        var generator = new FreeTypeFontGenerator(Gdx.files.classpath("game-ui/fonts/ultima.ttf"));
        try {
            if (!skin.has("splashTitle", BitmapFont.class)) {
                skin.add("splashTitle", createTitleFont(generator));
            }
            var p = new FreeTypeFontParameter();
            p.characters = String.join("", OPTIONS) + "Name thy AvatarBegin";
            p.size = 76;
            p.borderWidth = 2;
            p.borderColor = new Color(0x39251bff);
            p.shadowOffsetY = 4;
            p.shadowColor = new Color(0x120c0ac0);
            lettering = generator.generateFont(p);
        } finally {
            generator.dispose();
        }
        BitmapFont heading = skin.getFont("splashTitle");
        title = new Label(TITLE, new Label.LabelStyle(heading, Color.WHITE));
        title.setFontScale(1170 / title.getPrefWidth(), 184 / heading.getCapHeight());
        title.pack();
        title.setPosition(SCREEN_WIDTH / 2f, 752, Align.center);
        subtitle = new Label(SUBTITLE, new Label.LabelStyle(skin.getFont("splashSubtitle"), new Color(0xd4e2ffff)));
        subtitle.setFontScale(1.55f);
        subtitle.pack();
        subtitle.setPosition(SCREEN_WIDTH / 2f, 568, Align.center);
        hint = skin.getFont("font24");
        stage = new Stage(app.viewport, app.batch);
        var style = new TextField.TextFieldStyle(app.panel.skin.get(TextField.TextFieldStyle.class));
        style.font = hint;
        name = new TextField("", style);
        name.setMessageText("Avatar");
        name.setMaxLength(14);
        name.setTextFieldFilter((field, c) -> Character.isLetter(c) || c == ' ' || c == '-' || c == '\'');
        name.setAlignment(Align.center);
        name.setBounds(528, 278, 400, 60);
        name.setVisible(false);
        stage.addActor(name);
    }

    private static BitmapFont createTitleFont(FreeTypeFontGenerator generator) {
        FreeTypeFontParameter params = new FreeTypeFontParameter();
        params.characters = TITLE;
        params.size = 246;
        params.spaceX = 9;
        params.borderWidth = 3.5f;
        params.shadowOffsetY = 5;
        params.color = Color.RED;
        params.borderColor = Color.GREEN;
        params.shadowColor = new Color(0x000000bb);
        params.packer = new PixmapPacker(1024, 1024, Pixmap.Format.RGBA8888, 2, false);
        try {
            var data = generator.generateData(params);
            data.getGlyph(' ').xadvance = 36;
            BitmapFont.Glyph cap = data.getGlyph('U');
            TITLE.chars().distinct().filter(c -> c != ' ').forEach(c -> {
                BitmapFont.Glyph glyph = data.getGlyph((char) c);
                Pixmap page = params.packer.getPages().get(glyph.page).getPixmap();
                shade(page, glyph, cap);
            });
            Array<TextureRegion> pages = new Array<>();
            params.packer.updateTextureRegions(pages, TextureFilter.Linear, TextureFilter.Linear, false);
            BitmapFont font = new BitmapFont(data, pages, false);
            font.setOwnsTexture(true);
            return font;
        } finally {
            params.packer.dispose();
        }
    }

    private static void shade(Pixmap page, BitmapFont.Glyph glyph, BitmapFont.Glyph cap) {
        ByteBuffer pixels = page.getPixels().duplicate().order(ByteOrder.BIG_ENDIAN);
        Color face = new Color(), edge = new Color();
        Color blue = new Color(0x142471ff), silver = new Color(0xf1f8ffff);
        int offset = cap.yoffset + cap.height - glyph.yoffset - glyph.height;
        for (int y = 0; y < glyph.height; y++) {
            float t = Math.max(0, Math.min(1, (offset + y) / (cap.height - 10f)));
            face.set(0x000008ff).lerp(blue, t * (.45f + .55f * t));
            float highlight = Math.max(0, 1 - Math.abs(y - 3) / 10f);
            float distance = Math.abs(2 * t - 1);
            edge.set(0x4564adff).lerp(silver, Math.max(highlight, distance * distance * distance));
            int index = ((glyph.srcY + y) * page.getWidth() + glyph.srcX) * 4;
            for (int x = 0; x < glyph.width; x++, index += 4) {
                int mask = pixels.getInt(index);
                if ((mask & 255) == 0) {
                    continue;
                }
                float fill = (mask >>> 24) / 255f, rim = (mask >>> 16 & 255) / 255f;
                pixels.putInt(index, Color.rgba8888(
                        face.r * fill + edge.r * rim, face.g * fill + edge.g * rim,
                        face.b * fill + edge.b * rim, (mask & 255) / 255f));
            }
        }
    }

    @Override
    public void show() {
        app.playMusic("ultima");
    }

    private void naming(boolean value) {
        app.playMusic(value ? "create" : "ultima");
        name.setVisible(value);
        Gdx.input.setInputProcessor(value ? stage : null);
        stage.setKeyboardFocus(value ? name : null);
        if (value) {
            name.selectAll();
        }
    }

    private void line(BitmapFont font, String text, Color color, float center) {
        font.setColor(color);
        font.draw(app.batch, text, 0, center + font.getCapHeight() / 2, SCREEN_WIDTH, Align.center, false);
        font.setColor(Color.WHITE);
    }

    @Override
    public void render(float delta) {
        app.viewport.unproject(mouse.set(Gdx.input.getX(), Gdx.input.getY()));
        boolean click = Gdx.input.isButtonJustPressed(Buttons.LEFT);
        int row = Math.round((FIRST - mouse.y) / SPACING);
        if (Math.abs(mouse.x - SCREEN_WIDTH / 2f) > 400 || row < 0 || row >= OPTIONS.length) {
            row = -1;
        }
        boolean back = Math.abs(mouse.x - SCREEN_WIDTH / 2f) < 120 && Math.abs(mouse.y - 90) < 25;
        if (!name.isVisible() && saves == null && row >= 0 && (click || Gdx.input.getDeltaX() != 0 || Gdx.input.getDeltaY() != 0)) {
            selected = row;
        }
        app.batch.begin();
        if (error == null) {
            app.batch.setColor(.32f, .32f, .32f, 1);
            app.batch.draw(backdrop, 0, (SCREEN_HEIGHT - SCREEN_WIDTH) / 2f, SCREEN_WIDTH, SCREEN_WIDTH);
            app.batch.setColor(Color.WHITE);
        }
        title.draw(app.batch, 1);
        subtitle.draw(app.batch, 1);
        if (error != null) {
            hint.draw(app.batch, error, 128, FIRST, SCREEN_WIDTH - 256, Align.center, true);
            line(hint, "Enter   Retry         Esc   Quit", HIGHLIGHT, 120);
        } else {

            if (name.isVisible()) {
                line(lettering, "Name thy Avatar", GOLD[0], FIRST);
                line(lettering, "Begin", row == 2 ? HIGHLIGHT : GOLD[1], FIRST - 2 * SPACING);
                line(hint, "Esc   Back", back ? HIGHLIGHT : Color.WHITE, 90);
            } else {
                for (int i = 0; i < OPTIONS.length; i++) {
                    line(lettering, OPTIONS[i], i == selected ? HIGHLIGHT : GOLD[i], FIRST - i * SPACING);
                }
                int y = FIRST - selected * SPACING;
                jewel(360, y);
                jewel(SCREEN_WIDTH - 360, y);

            }
        }
        app.batch.end();
        if (name.isVisible()) {
            stage.act(delta);
            stage.draw();
        }
        if (saves != null) {
            stage.act(delta);
            stage.draw();
        } else if (dismissed) {
            dismissed = false;
        } else {
            input(row, click, back);
        }
    }

    private void jewel(int x, int y) {
        app.batch.setColor(GOLD[0]);
        app.batch.draw(pixel, x - 34, y - 1, 68, 2);
        app.batch.draw(pixel, x - 8, y - 8, 8, 8, 16, 16, 1, 1, 45);
        app.batch.setColor(0.12f, 0.31f, 0.6f, 1);
        app.batch.draw(pixel, x - 5, y - 5, 5, 5, 10, 10, 1, 1, 45);
        app.batch.setColor(Color.WHITE);
    }

    private void input(int row, boolean click, boolean back) {
        boolean enter = pressed(Keys.ENTER) || pressed(Keys.NUMPAD_ENTER);
        if (name.isVisible()) {
            if (pressed(Keys.ESCAPE) || click && back) {
                naming(false);
            } else if (enter || click && row == 2) {
                app.start(Start.CASTLE, name.getText());
            }
        } else if (pressed(Keys.ESCAPE)) {
            Gdx.app.exit();
        } else if (error != null) {
            if (enter) {
                app.menu();
            }
        } else if (pressed(Keys.H)) {
            app.start(Start.HOUSE);
        } else if (pressed(Keys.UP)) {
            selected = (selected + OPTIONS.length - 1) % OPTIONS.length;
        } else if (pressed(Keys.DOWN)) {
            selected = (selected + 1) % OPTIONS.length;
        } else {
            int choice = pressed(Keys.I) ? 0 : pressed(Keys.C) ? 1 : pressed(Keys.J) ? 2 : pressed(Keys.L) || pressed(Keys.F3) ? 3
                    : enter || pressed(Keys.SPACE) ? selected : click ? row : -1;
            switch (choice) {
                case 0 ->
                    app.cinematic();
                case 1 ->
                    naming(true);
                case 2 ->
                    app.start(Start.CASTLE);
                case 3 ->
                    saves = new SaveGameDialog(stage, app.panel.skin, app::load, () -> {
                        saves = null;
                        dismissed = true;
                    });
            }
        }
    }

    private boolean pressed(int key) {
        return Gdx.input.isKeyJustPressed(key);
    }

    @Override
    public void dispose() {
        if (Gdx.input.getInputProcessor() == stage) {
            Gdx.input.setInputProcessor(null);
        }
        if (saves != null) {
            saves.dispose();
        }
        stage.dispose();

        lettering.dispose();
    }
}
