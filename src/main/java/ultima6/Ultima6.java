package ultima6;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import java.io.IOException;
import java.nio.ByteOrder;
import java.nio.IntBuffer;

public class Ultima6 extends Game {

    public static final int SCREEN_WIDTH = 1456, SCREEN_HEIGHT = 912, MAP_VIEWPORT_DIM = 768;

    enum Start {
        CASTLE, HOUSE
    }

    final FitViewport viewport = new FitViewport(SCREEN_WIDTH, SCREEN_HEIGHT);
    SpriteBatch batch;
    ConversationPanel panel;

    final GameAudio audio = new GameAudio();
    private ShapeArchive art;
    private GameData session;
    private Texture backdrop;
    private Texture mapTexture;
    private Pixmap buffer;
    private IntBuffer rgba;
    private final int[] pixels = new int[GameData.WIDTH * GameData.HEIGHT];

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
        audio.load();
        panel = new ConversationPanel(viewport, batch, audio);
        buffer = new Pixmap(GameData.WIDTH, GameData.HEIGHT, Pixmap.Format.RGBA8888);
        rgba = buffer.getPixels().order(ByteOrder.BIG_ENDIAN).asIntBuffer();
        mapTexture = new Texture(buffer);
        menu();
    }

    void cinematic() {
        try {
            replaceScreen(new IntroScreen(this, new IntroArt()), null);
        } catch (IOException failure) {
            Gdx.app.error("Ultima6", "Cannot load static/intro.dat", failure);
            menu();
        }
    }

    void playMusic(String track) {
        audio.playMusic(track);
    }

    void menu() {
        try {
            if (art == null) {
                art = new ShapeArchive();
            }
            if (backdrop == null) {
                // Keep only the rendered castle, never a live game behind the menu.
                try (var preview = GameDataLoader.load(art, WorldMap.BRITANNIA)) {
                    renderMap(preview, false);
                    backdrop = new Texture(buffer);
                }
            }
        } catch (IOException | RuntimeException failure) {
            loadFailed(failure);
            return;
        }
        replaceScreen(new StartScreen(this, backdrop, null), null);
    }

    void start(Start location) {
        start(location, "");
    }

    void start(Start location, String name) {
        GameData game = null;
        Screen next;
        try {
            game = GameDataLoader.newGame(art, location != Start.CASTLE);
            if (!name.isBlank()) {
                game.avatar.name = name.strip();
            }
            next = new GameScreen(this, game);
        } catch (IOException | RuntimeException failure) {
            if (game != null) {
                game.close();
            }
            loadFailed(failure);
            return;
        }
        playMusic("ultima");
        replaceScreen(next, game);
    }

    byte[] mapPreview() throws IOException {
        return SaveGameDialog.screenshot(buffer);
    }

    void load(java.nio.file.Path path) throws IOException {
        GameData game = SaveGame.load(art, path);
        GameScreen next;
        try {
            next = new GameScreen(this, game);
        } catch (RuntimeException failure) {
            game.close();
            throw new IOException("Could not start saved game", failure);
        }
        playMusic("ultima");
        replaceScreen(next, game);
    }

    private void loadFailed(Exception failure) {
        Gdx.app.error("Ultima6", "Could not load game data", failure);
        String message = "Could not load game data. Check the packaged static resources.\n" + failure;
        replaceScreen(new StartScreen(this, backdrop, message), null);
    }

    private void replaceScreen(Screen next, GameData nextSession) {
        Screen previous = getScreen();
        setScreen(next);
        if (previous != null) {
            previous.dispose();
        }
        if (session != null) {
            session.close();
        }
        session = nextSession;
    }

    private void renderMap(GameData world, boolean roofs) {
        world.renderer.render(pixels, roofs);
        rgba.clear();
        rgba.put(pixels);
    }

    void upload(GameData world, boolean roofs) {
        renderMap(world, roofs);
        mapTexture.draw(buffer, 0, 0);
    }

    void drawWorld() {
        panel.draw(batch, mapTexture);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        super.resize(width, height);
    }

    @Override
    public void render() {
        ScreenUtils.clear(Color.BLACK);
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.setColor(Color.WHITE);
        super.render();
    }

    @Override
    public void dispose() {
        replaceScreen(null, null);
        audio.dispose();
        if (backdrop != null) {
            backdrop.dispose();
        }
        panel.dispose();
        mapTexture.dispose();
        buffer.dispose();
        batch.dispose();
    }
}
