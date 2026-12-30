package ultima6;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import java.io.IOException;
import java.nio.ByteOrder;

public class Ultima6 extends Game {

    public static final int SCREEN_WIDTH = 1456, SCREEN_HEIGHT = 912, MAP_VIEWPORT_DIM = 768;
    ConversationPanel panel;
    final FitViewport viewport = new FitViewport(SCREEN_WIDTH, SCREEN_HEIGHT);
    private final int[] pixels = new int[GameData.WIDTH * GameData.HEIGHT];
    SpriteBatch batch;
    private BitmapFont font;
    private Pixmap buffer;
    Texture texture;
    private ShapeArchive art;
    private GameData castle;
    private String error;

    public static void main(String[] args) {
        LwjglApplicationConfiguration config = new LwjglApplicationConfiguration();
        config.title = "Ultima VI";
        config.forceExit = false;
        config.width = SCREEN_WIDTH;
        config.height = SCREEN_HEIGHT;
        config.addIcon("data/ankh.png", com.badlogic.gdx.Files.FileType.Classpath);
        new LwjglApplication(new Ultima6(), config);
    }

    @Override
    public void create() {
        batch = new SpriteBatch();
        panel = new ConversationPanel(viewport, batch);
        font = new BitmapFont();
        font.getData().setScale(2);
        buffer = new Pixmap(GameData.WIDTH, GameData.HEIGHT, Pixmap.Format.RGBA8888);
        texture = new Texture(buffer);
        menu();
    }

    void menu() {
        error = null;
        try {
            if (art == null) {
                art = new ShapeArchive();
            }
            castle = GameDataLoader.newGame(art, false);
            upload(castle, false);
        } catch (IOException | RuntimeException failure) {
            report(failure);
        }
        replaceScreen(new StartScreen());
    }

    private void report(Exception failure) {
        Gdx.app.error("Ultima6", "Could not load game data", failure);
        error = "Could not load game data. Check the packaged static resources.\n" + failure;
    }

    private void replaceScreen(Screen next) {
        Screen previous = getScreen();
        setScreen(next);
        if (previous != null) {
            previous.dispose();
        }
    }

    void upload(GameData world, boolean roofs) {
        world.renderer.render(pixels, roofs);
        buffer.getPixels().order(ByteOrder.BIG_ENDIAN).asIntBuffer().put(pixels);
        texture.draw(buffer, 0, 0);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        super.resize(width, height);
    }

    void begin() {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        batch.setColor(1, 1, 1, 1);
    }

    private void label(String text, int y) {
        font.setColor(0, 0, 0, 1);
        font.draw(batch, text, 42, y - 2, SCREEN_WIDTH - 80, Align.center, true);
        font.setColor(1, .88f, .58f, 1);
        font.draw(batch, text, 40, y, SCREEN_WIDTH - 80, Align.center, true);
    }

    private final class StartScreen extends ScreenAdapter {

        @Override
        public void render(float delta) {
            begin();
            if (error == null) {
                batch.setColor(.32f, .32f, .32f, 1);
                batch.draw(texture, 0, (SCREEN_HEIGHT - SCREEN_WIDTH) / 2f, SCREEN_WIDTH, SCREEN_WIDTH);
                batch.setColor(1, 1, 1, 1);
            }
            font.getData().setScale(5);
            label("ULTIMA VI", 565);
            font.getData().setScale(2);
            label("THE FALSE PROPHET", 475);
            if (error == null) {
                label("I    Narrated introduction", 375);
                label("Enter    Lord British's castle", 320);
                label("H    The Avatar's house", 265);
            } else {
                label(error, 380);
                label("Enter    Retry", 145);
            }
            label("Esc    Quit", 90);
            batch.end();
            if (pressed(Keys.ESCAPE)) {
                Gdx.app.exit();
            } else if (error != null) {
                if (pressed(Keys.ENTER)) {
                    menu();
                }
            } else if (pressed(Keys.I)) {
                try {
                    replaceScreen(new IntroScreen());
                } catch (IOException | RuntimeException failure) {
                    report(failure);
                }
            } else if (pressed(Keys.ENTER) || pressed(Keys.H)) {
                try {
                    replaceScreen(new GameScreen(Ultima6.this, pressed(Keys.H) ? GameDataLoader.newGame(art, true) : castle));
                } catch (IOException | RuntimeException failure) {
                    report(failure);
                }
            }
        }
    }

    private final class IntroScreen extends ScreenAdapter {

        private final Intro intro;
        private final GameData earth;

        IntroScreen() throws IOException {
            intro = new Intro();
            earth = GameDataLoader.newGame(art, true);
            panel.narration(art, earth.startMinute);
            showPage();
        }

        private void showPage() {
            earth.show(intro.page());
            panel.setText(intro.page().text);
            upload(earth, false);
        }

        @Override
        public void render(float delta) {
            if (pressed(Keys.ESCAPE)) {
                menu();
                return;
            }
            if (pressed(Keys.SPACE) || pressed(Keys.ENTER)) {
                if (!intro.advance()) {
                    replaceScreen(new GameScreen(Ultima6.this, castle));
                    return;
                }
                showPage();
            }
            begin();
            panel.draw(batch, texture);
        }
    }

    private static boolean pressed(int key) {
        return Gdx.input.isKeyJustPressed(key);
    }

    @Override
    public void dispose() {
        replaceScreen(null);
        panel.dispose();
        texture.dispose();
        buffer.dispose();
        batch.dispose();
        font.dispose();
    }
}
