package ultima6;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import java.nio.ByteOrder;
import static ultima6.GameData.*;

final class AreaPeek {

    static final int ZOOM = 4;
    static final int SIZE_PX = WIDTH * ZOOM / 2;
    static final int TILES = WIDTH * ZOOM / 8;
    private final GameData game;
    private final U7MapRenderer camera;
    private final int[] section = new int[WIDTH * HEIGHT];
    private final int[] pixels = new int[SIZE_PX * SIZE_PX];
    private Table overlay;
    private Pixmap buffer;
    private Texture texture;
    private boolean remote;
    private int x = -1, y, lift;
    private float elapsed;

    AreaPeek(GameData game, int x, int y) {
        this.game = game;
        camera = new U7MapRenderer(game);
        camera.look(x, y);
    }

    boolean remote() {
        return remote;
    }

    void open(ConversationPanel panel, boolean remote) {
        this.remote = remote;
        var skin = panel.skin;
        overlay = new Table();
        overlay.setFillParent(true);
        overlay.setBackground(skin.newDrawable("white", new Color(0x000000a6)));
        Table frame = new Table();
        frame.setBackground(skin.newDrawable("white", GameFrame.PANEL));
        frame.pad(10);
        String title = remote ? "Remote view     Arrows to pan     Esc to return" : "Area peek     Release P to return";
        frame.add(GameFrame.heading(skin, GameFrame.headingLabel(skin, title))).growX().height(32).row();
        buffer = new Pixmap(SIZE_PX, SIZE_PX, Pixmap.Format.RGBA8888);
        texture = new Texture(buffer);
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        frame.add(new Image(texture)).size(SIZE_PX);
        overlay.add(new Container<>(frame).background(skin.newDrawable("white", GameFrame.BRASS)).pad(2));
        panel.stage.addActor(overlay);
        update(0);
    }

    void pan(int dx, int dy) {
        camera.pan(dx, dy);
        update(0);
    }

    void update(float delta) {
        if (!remote) {
            camera.look(game.avatar.x, game.avatar.y);
        }
        int z = remote ? 0 : game.avatar.z;
        elapsed += delta;
        if (camera.centerX() == x && camera.centerY() == y && lift == z && (remote || elapsed < .25f)) {
            return;
        }
        camera.advance(elapsed);
        elapsed = 0;
        capture(z);
        buffer.getPixels().order(ByteOrder.BIG_ENDIAN).asIntBuffer().put(pixels);
        texture.draw(buffer, 0, 0);
    }

    int[] capture(int z) {
        lift = z;
        x = camera.centerX();
        y = camera.centerY();
        for (int row = 0; row < ZOOM; row++) {
            for (int col = 0; col < ZOOM; col++) {
                int dx = col * WIDTH / 8 - (ZOOM - 1) * WIDTH / 16;
                int dy = row * HEIGHT / 8 - (ZOOM - 1) * HEIGHT / 16;
                camera.section(section, dx, dy, z);
                for (int j = 0; j < HEIGHT; j += 2) {
                    int dest = (row * HEIGHT / 2 + j / 2) * SIZE_PX + col * WIDTH / 2;
                    int wy = (y + dy) * 8 + 4 - z * 4 - HEIGHT / 2 + j;
                    for (int i = 0; i < WIDTH; i += 2) {
                        int wx = (x + dx) * 8 + 4 - z * 4 - WIDTH / 2 + i;
                        pixels[dest++] = wx < 0 || wy < 0 || wx >= SIZE * 8 || wy >= SIZE * 8
                                ? 0x000000ff : section[j * WIDTH + i];
                    }
                }
            }
        }
        return pixels;
    }

    void close() {
        overlay.remove();
        texture.dispose();
        buffer.dispose();
    }
}
