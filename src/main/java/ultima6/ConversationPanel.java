package ultima6;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.Viewport;
import java.nio.ByteOrder;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.IntFunction;
import static ultima6.Ultima6.*;

final class ConversationPanel implements Disposable {

    static final int MAP_SCREEN_X = 32, MAP_SCREEN_Y = 80;
    private final Rectangle bounds = GameFrame.panelBounds(SCREEN_WIDTH, SCREEN_HEIGHT,
            MAP_SCREEN_X, MAP_SCREEN_Y, MAP_VIEWPORT_DIM);
    final Stage stage;
    final Skin skin = new FreeTypeSkin(Gdx.files.classpath("game-ui/uiskin.json"));
    private final Map<Integer, Texture> portraits = new HashMap<>();
    private final Texture pixel;
    private final GameFrame frame;
    private final Label clock = GameFrame.headingLabel(skin, "");
    private final Label title = GameFrame.headingLabel(skin, "");
    private final Label reward = label("", "hud18");
    private final Table panel = new Table();
    private final Table shortcuts = new Table();
    private final Label text = label("", "font24");
    private int minute = -1;

    ConversationPanel(Viewport viewport, SpriteBatch batch) {
        stage = new Stage(viewport, batch);
        Pixmap white = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        white.setColor(Color.WHITE);
        white.fill();
        pixel = new Texture(white);
        white.dispose();
        frame = new GameFrame(pixel);
        Table time = GameFrame.heading(skin, clock);
        time.setBounds(MAP_SCREEN_X, MAP_SCREEN_Y + MAP_VIEWPORT_DIM + 10, MAP_VIEWPORT_DIM, 52);
        stage.addActor(time);
        reward.setBounds(MAP_SCREEN_X, 8, MAP_VIEWPORT_DIM, 48);
        reward.setAlignment(Align.center);
        reward.setColor(Color.GOLD);
        stage.addActor(reward);
        Table heading = GameFrame.heading(skin, title);
        heading.setBounds(bounds.x, bounds.y + bounds.height + 10, bounds.width, 52);
        stage.addActor(heading);
        panel.setBounds(bounds.x, bounds.y, bounds.width, bounds.height);
        panel.top().pad(20);
        stage.addActor(panel);
        shortcuts.top();
        shortcuts.add(GameFrame.heading(skin, GameFrame.headingLabel(skin, "Shortcuts"))).growX().padBottom(16).row();
        Table keys = new Table();
        keys.defaults().spaceRight(12).spaceBottom(14);
        shortcut(keys, "WASD", "Walk");
        shortcut(keys, "R", "Toggle roofs");
        keys.row();
        shortcut(keys, "F1", "Toggle shortcuts");
        shortcut(keys, "Esc", "Main menu");
        keys.row();
        shortcut(keys, "Click", "Inspect or talk");
        shortcut(keys, "2 clicks", "Use object");
        keys.row();
        shortcut(keys, "I", "Inventory");
        shortcut(keys, "Right", "Walk");
        keys.row();
        shortcut(keys, "H", "Wait one hour");
        shortcut(keys, "J", "Invite companion");
        keys.row();
        shortcut(keys, "1-9", "Choose topic");
        shortcut(keys, "Shift", "Click ally to talk");
        keys.row();
        shortcut(keys, "C", "Toggle combat");
        shortcut(keys, "M", "Spellbook");
        shortcuts.add(keys).growX();
        text.setWrap(true);
        text.setAlignment(Align.topLeft);
    }

    Label label(String value, String font) {
        return new Label(value, new Label.LabelStyle(skin.getFont(font), GameFrame.TEXT));
    }

    private void shortcut(Table keys, String key, String action) {
        Label cap = new Label(key, new Label.LabelStyle(skin.getFont("medium16"), GameFrame.GOLD));
        cap.setAlignment(Align.center);
        cap.getStyle().background = skin.newDrawable("default-round", new Color(0x615951ff));
        keys.add(cap).size(56, 28);
        keys.add(label(action, "hud18")).left().growX().uniformX();
    }

    private final Map<GameData.Frame, Texture> icons = new HashMap<>();

    Texture icon(ShapeArchive art, GameData.ObjectEntry item) {
        return texture(art.frame(item.shapeIndex, item.frameIndex));
    }

    Texture texture(GameData.Frame sprite) {
        if (sprite == GameData.Frame.EMPTY) {
            return pixel;
        }
        return icons.computeIfAbsent(sprite, frame -> {
            Pixmap image = new Pixmap(frame.width, frame.height, Pixmap.Format.RGBA8888);
            image.getPixels().order(ByteOrder.BIG_ENDIAN).asIntBuffer().put(frame.pixels);
            Texture result = new Texture(image);
            image.dispose();
            return result;
        });
    }

    void book(String page, int number, int count) {
        title.setText("Book    " + number + " / " + count);
        panel.clearChildren();
        text.setText(page);
        panel.add(text).grow().minWidth(0).row();
        panel.add(label("Left / Right    Turn page       Esc    Close", "hud18")).pad(12);
    }

    Object hit(float x, float y) {
        for (var actor = stage.hit(x, y, true); actor != null; actor = actor.getParent()) {
            if (actor.getUserObject() != null) {
                return actor.getUserObject();
            }
        }
        return null;
    }

    Texture portrait(ShapeArchive art, int id) {
        return portraits.computeIfAbsent(id, key -> {
            GameData.Frame face = art.portrait(key);
            if (face == GameData.Frame.EMPTY) {
                return null;
            }
            Pixmap image = new Pixmap(face.width, face.height, Pixmap.Format.RGBA8888);
            image.getPixels().order(ByteOrder.BIG_ENDIAN).asIntBuffer().put(face.pixels);
            Texture texture = new Texture(image);
            image.dispose();
            return texture;
        });
    }

    void party(GameData world, ShapeArchive art) {
        title.setText(world.combat.enabled ? "Party   •   Combat" : "Party");
        panel.clearChildren();
        panel.add(new PartyOverview(skin, world.members, id -> portrait(art, id))).growX().minWidth(0).row();
        Table commands = new Table();
        String[] captions = {"Inventory  (I)", "Go To  (G)", "Party Stats  (Z)"};
        String[] names = {"inventory", "goto", "stats"};
        int[] icons = {Shapes.BACKPACK, 178, Shapes.DESK_ITEM};
        for (int i = 0; i < names.length; i++) {
            Table button = new Table();
            button.setUserObject(names[i]);
            button.setBackground(skin.newDrawable("default-round", new Color(0x514b41ff)));
            var icon = new Image(texture(art.frame(icons[i], i == 2 ? 11 : 0)));
            icon.setScaling(Scaling.fit);
            button.add(icon).size(30).padRight(8);
            button.add(label(captions[i], "medium16"));
            commands.add(button).growX().uniformX().height(44).space(6);
        }
        panel.add(commands).growX().padTop(16).row();
        panel.add(shortcuts).growX().padTop(20);
        shortcuts.setVisible(true);
        notice.setText("");
        notice.setWrap(true);
        panel.row();
        panel.add(notice).growX().padTop(20);
        setMinute(world.simulation.gameMinutes());
    }

    private void speaker(ShapeArchive art, int id, String name, String hint) {
        title.setText("Conversation");
        panel.clearChildren();
        Table header = new Table();
        Texture face = portrait(art, id);
        Image photo = face == null ? new Image() : new Image(face);
        photo.setScaling(Scaling.fit);
        header.add(photo).size(96).padRight(16);
        Table caption = new Table().left();
        caption.add(GameFrame.headingLabel(skin, name)).left().row();
        caption.add(label(hint, "medium16")).left();
        header.add(caption).left().growX().row();
        header.add(new Image(skin.newDrawable("white", GameFrame.BRASS))).colspan(2).height(1).growX().padTop(16);
        panel.add(header).growX().padBottom(16).row();
        panel.add(text).grow().minWidth(0).row();
    }

    private final Label notice = label("", "hud18");

    void notice(String message) {
        notice.setText(message);
    }

    void reward(String message) {
        reward.setText(message);
    }

    void conversation(ShapeArchive art, Usecode.Session session) {
        var choices = session.choices();
        speaker(art, session.speaker.id, session.speakerName(), choices.isEmpty()
                ? "Click or press Space to continue    Esc to close"
                : session instanceof SpellMenu ? "Select with mouse or 1-9    Esc to close" : "Choose a topic    Esc to close");
        if (session instanceof SpellMenu) title.setText("Spellbook");
        text.setText(session.text());
        Table buttons = new Table();
        var style = new TextButton.TextButtonStyle(skin.get(TextButton.TextButtonStyle.class));
        style.font = skin.getFont("hud18");
        style.fontColor = GameFrame.TEXT;
        style.up = skin.newDrawable("default-round", new Color(0x58534dff));
        for (int i = 0; i < choices.size(); i++) {
            if (i % 2 == 0 && i > 0) {
                buttons.row();
            }
            TextButton button = new TextButton((i + 1) + ".   " + choices.get(i), style);
            button.setUserObject(choices.get(i));
            buttons.add(button).growX().uniformX().height(36).space(8);
        }
        panel.add(buttons).growX();
    }

    String topicAt(float x, float y) {
        for (var actor = stage.hit(x, y, true); actor != null; actor = actor.getParent()) {
            if (actor.getUserObject() instanceof String) {
                return (String) actor.getUserObject();
            }
        }
        return null;
    }

    void toggleShortcuts() {
        shortcuts.setVisible(!shortcuts.isVisible());
    }

    void setMinute(int value) {
        if (value == minute) {
            return;
        }
        minute = value;
        int hour = minute / 60 % 24;
        clock.setText(String.format(Locale.ROOT, "Day %d    %d:%02d %s", value / 1440 + 1, hour % 12 == 0 ? 12 : hour % 12,
                minute % 60, hour < 12 ? "AM" : "PM"));
    }

    private final Label hover = label("", "hud18");

    void hover(SpriteBatch batch, String value, float x, float y) {
        hover.setText(value);
        hover.pack();
        hover.setPosition(Math.min(x + 14, MAP_SCREEN_X + MAP_VIEWPORT_DIM - hover.getWidth() - 6),
                Math.min(y + 18, MAP_SCREEN_Y + MAP_VIEWPORT_DIM - hover.getHeight() - 4));
        batch.begin();
        batch.setColor(0.07f, 0.06f, 0.05f, .9f);
        batch.draw(pixel, hover.getX() - 5, hover.getY() - 3, hover.getWidth() + 10, hover.getHeight() + 6);
        batch.setColor(Color.WHITE);
        hover.draw(batch, 1);
        batch.end();
    }

    void draw(SpriteBatch batch, Texture map) {
        batch.begin();
        batch.draw(map, MAP_SCREEN_X, MAP_SCREEN_Y, MAP_VIEWPORT_DIM, MAP_VIEWPORT_DIM);
        frame.draw(batch, SCREEN_WIDTH, SCREEN_HEIGHT, MAP_SCREEN_X, MAP_SCREEN_Y, MAP_VIEWPORT_DIM, bounds);
        batch.end();
        stage.act(Gdx.graphics.getDeltaTime());
        stage.draw();
    }

    @Override
    public void dispose() {
        stage.dispose();
        icons.values().forEach(Texture::dispose);
        portraits.values().forEach(Texture::dispose);
        pixel.dispose();
        skin.dispose();
    }

    private static final class PartyOverview extends Table {

        private static final Color HEALTH = new Color(0x90c49aff);
        private static final Color LOW = new Color(0xff867aff);
        private static final Color MANA = new Color(0x89bde8ff);

        PartyOverview(Skin skin, List<NpcLoader.Npc> party, IntFunction<Texture> portrait) {
            boolean compact = party.size() > 4;
            for (int i = 0; i < party.size(); i++) {
                if (i > 0 && i % 2 == 0) {
                    row();
                }
                NpcLoader.Npc actor = party.get(i);
                Table member = new Table();
                member.setUserObject(actor);
                member.setBackground(skin.newDrawable("white", new Color(0x32302cff)));
                member.pad(compact ? 5 : 12);
                Texture face = portrait.apply(actor.id);
                Image photo = face == null ? new Image() : new Image(face);
                photo.setScaling(Scaling.fit);
                member.add(photo).size(compact ? 50 : 72).padRight(12);
                Table info = new Table();
                Label name = GameFrame.headingLabel(skin, actor.name);
                name.setEllipsis(true);
                info.add(name).minWidth(0).growX().padBottom(4).row();
                Meter health = new Meter(skin, "HP", HEALTH);
                health.update(actor.hp, actor.strength, actor.hp * 3 <= actor.strength ? LOW : HEALTH);
                info.add(health).growX().row();
                Meter mana = new Meter(skin, "MP", MANA);
                mana.setVisible(actor.magic > 0);
                mana.update(actor.mana, actor.magic, MANA);
                info.add(mana).growX();
                member.add(info).growX().minWidth(0);
                add(member).growX().uniformX().minWidth(0).space(compact ? 5 : 12);
            }
            if (party.size() % 2 == 1) {
                add().growX().uniformX();
            }
        }

        private static final class Meter extends Table {

            final ProgressBar bar;
            final Label value;
            private int lastCurrent = Integer.MIN_VALUE, lastMaximum;

            Meter(Skin skin, String caption, Color color) {
                var style = new ProgressBar.ProgressBarStyle();
                style.background = skin.newDrawable("white", new Color(0x161614ff));
                style.knobBefore = skin.newDrawable("white");
                style.background.setMinHeight(6);
                style.knobBefore.setMinHeight(6);
                bar = new ProgressBar(0, 1, .001f, false, style);
                value = new Label("", skin, "section");
                value.setAlignment(Align.right);
                Label key = new Label(caption, skin, "section");
                key.setColor(color);
                add(key).width(24);
                add(bar).width(0).growX().pad(0, 4, 0, 8);
                add(value).size(48, 21);
            }

            void update(int current, int maximum, Color color) {
                if (current == lastCurrent && maximum == lastMaximum) {
                    return;
                }
                lastCurrent = current;
                lastMaximum = maximum;
                bar.setColor(color);
                bar.setValue(current / (float) Math.max(1, maximum));
                value.setColor(color);
                value.setText(current + " / " + maximum);
            }
        }
    }
}
