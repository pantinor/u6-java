package ultima6;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.TimeUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import static ultima6.GameData.*;

final class GoToDialog extends Dialog {

    private static final int MAP_SIZE = 820;
    private final TextField xField;
    private final TextField yField;
    private final Label error;
    private final Label destinationInfo;
    private final Label sextant;
    private final ButtonGroup<CheckBox> choices = new ButtonGroup<>();
    private final GameData game;
    private final ButtonGroup<TextButton> worlds = new ButtonGroup<>();
    private Preview preview;
    private Texture overview;
    private final Cell<ScrollPane> moonList;
    private final Cell<ScrollPane> cheatList;
    private final Cell<Label> infoCell;
    private final Cell<Label> errorCell;
    private final Table controls = new Table(), body = new Table(), coordinates = new Table();
    private final GoToMap map;
    private final Teleport teleport;
    private final Runnable closed;
    private GoToDestination selected;
    private boolean updatingFields;
    private boolean dismissed;

    @FunctionalInterface
    interface Teleport {

        boolean to(WorldMap world, int x, int y);
    }

    GoToDialog(GameData game, Skin skin, int x, int y, Teleport teleport, Runnable closed) throws IOException {
        super("", skin, "dialog");
        this.game = game;
        preview = new Preview(game.art, game.worldMap);
        this.teleport = teleport;
        this.closed = closed;
        setName("goto-dialog");
        setModal(true);
        setMovable(false);
        getTitleTable().setVisible(false);
        setBackground(skin.newDrawable("white", new Color(0x414141ff)));
        pad(0);
        Label.LabelStyle labelStyle = skin.get(Label.LabelStyle.class);
        TextField.TextFieldStyle fieldStyle = skin.get("default-16", TextField.TextFieldStyle.class);
        xField = field("goto-x", x, fieldStyle);
        yField = field("goto-y", y, fieldStyle);
        CheckBox.CheckBoxStyle radioStyle = skin.get("radio", CheckBox.CheckBoxStyle.class);

        choices.setMinCheckCount(0);
        choices.setMaxCheckCount(1);
        destinationInfo = new Label("Choose a destination or click the map.", labelStyle);
        destinationInfo.setName("goto-destination-info");
        destinationInfo.setWrap(true);
        ChangeListener edited = new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!updatingFields) {
                    clearDestination();
                    updateMapTarget();
                }
            }
        };
        xField.addListener(edited);
        yField.addListener(edited);
        Label.LabelStyle errorStyle = skin.get("error", Label.LabelStyle.class);
        error = new Label("", errorStyle);
        error.setName("goto-error");
        error.setWrap(true);
        getContentTable().pad(12);
        controls.defaults().pad(3);
        controls.add(worldSelector(skin)).colspan(2).growX().row();
        coordinates.defaults().pad(4);
        coordinates.add(new Label("X", labelStyle));
        coordinates.add(xField).width(120).height(36);
        coordinates.add(new Label("Y", labelStyle)).padLeft(20);
        coordinates.add(yField).width(120).height(36);
        controls.add(coordinates).colspan(2).left().row();

        sextant = new Label(positionText(x, y), labelStyle);
        sextant.setName("goto-sextant");
        controls.add(sextant).colspan(2).left().row();

        controls.add(new Label("Moongates", labelStyle)).left();
        controls.add(new Label("Landmarks", labelStyle)).left().row();

        moonList = controls.add(destinationList(skin, radioStyle, choices, GoToDestination.Group.MOONGATE)).growY().minHeight(80).top();
        cheatList = controls.add(destinationList(skin, radioStyle, choices, GoToDestination.Group.LANDMARK)).growY().minHeight(80).top();
        controls.row();
        infoCell = controls.add(destinationInfo).colspan(2).height(40).left();
        controls.row();
        errorCell = controls.add(error).colspan(2).height(30);
        controls.top();
        overview = WorldOverview.texture(preview);
        map = new GoToMap(overview, skin, x, y, this::selectMapPoint);
        CheckBox encounters = new CheckBox(" Show creature encounters", skin);
        encounters.setName("goto-encounters");
        encounters.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                map.showEncounters(preview, encounters.isChecked());
            }
        });
        body.add(controls).growY();
        body.add(map).grow().minSize(0).maxSize(MAP_SIZE).padLeft(16);
        getContentTable().add(body).grow();
        TextButton.TextButtonStyle buttonStyle = skin.get(TextButton.TextButtonStyle.class);
        TextButton go = new TextButton("Teleport", buttonStyle);
        go.setName("goto-submit");
        TextButton cancel = new TextButton("Cancel", buttonStyle);
        cancel.setName("goto-cancel");
        go.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                submit();
            }
        });
        cancel.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                dismiss();
            }
        });
        Table footer = getButtonTable();
        getCell(footer).growX();
        footer.add(map.zoomControls(skin)).expandX().uniformX().left().padLeft(12);
        footer.add(go).size(130, 36).pad(6);
        footer.add(cancel).size(130, 36).pad(6);
        footer.add(encounters).expandX().uniformX().right().padRight(12);
        padBottom(12);
    }

    private Table worldSelector(Skin skin) {
        Table row = new Table();
        row.add(new Label("Map", skin, "default-16")).padRight(8);
        var style = new TextButton.TextButtonStyle(skin.get(TextButton.TextButtonStyle.class));
        style.checked = style.down;
        style.checkedFontColor = new Color(0xffd679ff);
        for (WorldMap world : WorldMap.values()) {
            TextButton button = new TextButton(world.label, style);
            button.setName("goto-world-" + world.id);
            worlds.add(button);
            if (world == preview.world) {
                button.setChecked(true);
            }
            button.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    if (button.isChecked() && world != preview.world && showWorld(world)) {
                        clearDestination();
                        updateMapTarget();
                    }
                }
            });
            row.add(button).growX().height(36).space(4);
        }
        return row;
    }

    private boolean showWorld(WorldMap world) {
        if (world == preview.world) {
            return true;
        }
        try {
            Preview next = new Preview(game.art, world);
            Texture texture = WorldOverview.texture(next);
            map.replace(texture, next, world == game.worldMap);
            overview.dispose();
            overview = texture;
            preview = next;
            worlds.getButtons().get(world.ordinal()).setChecked(true);
            return true;
        } catch (IOException invalid) {
            worlds.getButtons().get(preview.world.ordinal()).setChecked(true);
            error.setText("Could not load " + world.label + ".");
            return false;
        }
    }

    private String positionText(int x, int y) {
        return preview.world == WorldMap.BRITANNIA ? sextantCoordinates(x, y) : preview.world.label;
    }

    private static CheckBox radio(String label, String name, CheckBox.CheckBoxStyle style, ButtonGroup<CheckBox> choices) {
        CheckBox button = new CheckBox(label, style);
        button.setName(name);
        button.getImageCell().padRight(8);
        button.getLabel().setWrap(true);
        button.getLabelCell().growX().minWidth(0);
        button.align(Align.left);
        choices.add(button);
        return button;
    }

    private ScrollPane destinationList(Skin skin, CheckBox.CheckBoxStyle style, ButtonGroup<CheckBox> choices,
            GoToDestination.Group group) {
        Table list = new Table();
        list.top().left();
        for (GoToDestination destination : GoToDestination.values()) {
            if (destination.group != group) {
                continue;
            }
            CheckBox button = radio(destination.label, destination.actorName(), style, choices);
            button.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    if (!button.isChecked()) {
                        if (selected == destination) {
                            selected = null;
                            destinationInfo.setText("Choose a destination or click the map.");
                            error.setText("");
                        }
                        return;
                    }
                    if (!showWorld(WorldMap.fromId(destination.map))) {
                        button.setChecked(false);
                        return;
                    }
                    selected = destination;
                    int x = destination.x, y = destination.y;
                    updatingFields = true;
                    xField.setText(Integer.toString(x));
                    yField.setText(Integer.toString(y));
                    updatingFields = false;
                    updateMapTarget();
                    error.setText("");
                    destinationInfo.setText(destination.label + "  " + x + ", " + y);
                    if (getStage() != null) {
                        getStage().setKeyboardFocus(button);
                    }
                }
            });
            list.add(button).growX().minHeight(26).padRight(18).row();
        }
        ScrollPane pane = new ScrollPane(list, skin);
        pane.setName(group == GoToDestination.Group.MOONGATE ? "goto-moons" : "goto-landmarks");
        pane.setScrollingDisabled(true, false);
        pane.setFadeScrollBars(false);
        pane.setFlickScroll(false);
        pane.setOverscroll(false, false);
        pane.addListener(new InputListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if (getStage() != null) {
                    getStage().setScrollFocus(pane);
                }
            }
        });
        return pane;
    }

    private static TextField field(String name, int value, TextField.TextFieldStyle style) {
        TextField field = new TextField(Integer.toString(value), style);
        field.setName(name);
        field.setProgrammaticChangeEvents(true);
        field.setTextFieldFilter((textField, character) -> character >= '0' && character <= '9' || character == '-');
        return field;
    }

    void open(Stage stage) {
        show(stage, null);
        centerOn(stage);
        stage.setKeyboardFocus(xField);
        xField.selectAll();
    }

    void centerOn(Stage stage) {
        setBounds(0, 0, Math.round(stage.getWidth()), Math.round(stage.getHeight()));
        float available = Math.max(1, getWidth() - getPadLeft() - getPadRight() - 40);
        float left = Math.min(680, Math.max(280, available * .42f));
        body.getCell(controls).width(left);
        moonList.width((left - 12) / 2);
        cheatList.width((left - 12) / 2);
        infoCell.width(left - 6);
        errorCell.width(left - 6);
        coordinates.getCell(xField).width(left < 400 ? 84 : 120);
        coordinates.getCell(yField).width(left < 400 ? 84 : 120);
        invalidateHierarchy();
        validate();
    }

    static String sextantCoordinates(int x, int y) {
        int latitude = (y - 0x46e) / 10;
        int longitude = (x - 0x3a5) / 10;
        return Math.abs(latitude) + (latitude < 0 ? " North, " : " South, ")
                + Math.abs(longitude) + (longitude < 0 ? " West" : " East");
    }

    private void updateMapTarget() {
        try {
            int x = parseCoordinate(xField.getText(), "X", SIZE);
            int y = parseCoordinate(yField.getText(), "Y", SIZE);
            sextant.setText(positionText(x, y));
            map.target(x, y);
        } catch (IllegalArgumentException invalid) {
            sextant.setText("");
            map.target(-1, -1);
        }
    }

    private void clearDestination() {
        selected = null;
        choices.uncheckAll();
        destinationInfo.setText("Choose a destination or click the map.");
        error.setText("");
    }

    private void selectMapPoint(int x, int y, boolean activate) {
        clearDestination();
        updatingFields = true;
        xField.setText(Integer.toString(x));
        yField.setText(Integer.toString(y));
        updatingFields = false;
        // Keep the clicked point under the pointer for the second click of a double-click.
        sextant.setText(positionText(x, y));
        map.mark(x, y);
        destinationInfo.setText(preview.world.label + "  " + x + ", " + y);
        error.setText("");
        if (getStage() != null) {
            getStage().setKeyboardFocus(map);
            getStage().setScrollFocus(map);
        }
        if (activate) {
            submit();
        }
    }

    void submit() {
        if (dismissed) {
            return;
        }
        final int x;
        final int y;
        try {
            x = parseCoordinate(xField.getText(), "X", SIZE);
        } catch (IllegalArgumentException invalid) {
            invalid(xField, invalid.getMessage());
            return;
        }
        try {
            y = parseCoordinate(yField.getText(), "Y", SIZE);
        } catch (IllegalArgumentException invalid) {
            invalid(yField, invalid.getMessage());
            return;
        }
        if (!teleport.to(preview.world, x, y)) {
            error.setText("No clear landing near those coordinates.");
            return;
        }
        dismiss();
    }

    private void invalid(TextField field, String message) {
        error.setText(message);
        getStage().setKeyboardFocus(field);
        field.selectAll();
    }

    void dismiss() {
        if (dismissed) {
            return;
        }
        dismissed = true;
        hide(null);
        overview.dispose();
        closed.run();
    }

    static int parseCoordinate(String text, String axis, int size) {
        try {
            if (text == null || !text.trim().matches("-?[0-9]+")) {
                throw new NumberFormatException();
            }
            int value = Integer.parseInt(text.trim());
            if (value >= 0 && value < size) {
                return value;
            }
        } catch (NumberFormatException invalid) {
            // Malformed numbers and integer overflow use the same actionable range message.
        }
        throw new IllegalArgumentException(axis + " must be a whole number from 0 to " + (size - 1) + ".");
    }

    enum GoToDestination {
        // U6 Orb of the Moons destinations, with Exult map IDs.
        BRITAIN(Group.MOONGATE, "Britain", 1360, 1247, 0),
        TRINSIC(Group.MOONGATE, "Trinsic", 1135, 2447, 0),
        YEW(Group.MOONGATE, "Yew", 695, 425, 0),
        SKARA(Group.MOONGATE, "Skara Brae", 175, 1535, 0),
        MINOC(Group.MOONGATE, "Minoc", 2015, 207, 0),
        JHELOM(Group.MOONGATE, "Jhelom", 400, 2688, 0),
        MAGINCIA(Group.MOONGATE, "New Magincia", 2240, 2112, 0),
        MOONGLOW(Group.MOONGATE, "Moonglow", 2751, 1504, 0),
        CASTLE(Group.LANDMARK, "Lord British's throne", 935, 1070, 0),
        AVATAR(Group.LANDMARK, "Isle of the Avatar", 2808, 2687, 0),
        HUMILITY(Group.LANDMARK, "Humility", 2800, 2858, 0),
        JUSTICE(Group.LANDMARK, "Justice", 911, 131, 0),
        HONOR(Group.LANDMARK, "Honor", 943, 2582, 0),
        SACRIFICE(Group.LANDMARK, "Sacrifice", 2513, 530, 0),
        COMPASSION(Group.LANDMARK, "Compassion", 1554, 1141, 0),
        VALOR(Group.LANDMARK, "Valor", 432, 2911, 0),
        HONESTY(Group.LANDMARK, "Honesty", 2858, 826, 0),
        SPIRITUALITY(Group.LANDMARK, "Spirituality", 2457, 1198, 1),
        SLAB(Group.LANDMARK, "The Slab", 1576, 1333, 3),
        DILIGENCE(Group.LANDMARK, "Diligence", 1568, 1740, 3),
        CONTROL(Group.LANDMARK, "Control", 1401, 1170, 3),
        PASSION(Group.LANDMARK, "Passion", 1719, 1167, 3),
        HOUSE(Group.LANDMARK, "Avatar's house", 891, 153, 1),
        CAVERNS(Group.LANDMARK, "Dungeons II", 150, 87, 2),
        GARGOYLES(Group.LANDMARK, "Gargoyle world", 376, 408, 3);

        enum Group {
            MOONGATE, LANDMARK
        }
        final Group group;
        final String label;
        final int x, y, map;

        GoToDestination(Group group, String label, int x, int y, int map) {
            this.group = group;
            this.label = label;
            this.x = x;
            this.y = y;
            this.map = map;
        }

        String actorName() {
            return "goto-" + name().toLowerCase(Locale.ROOT).replace('_', '-');
        }
    }

    static int encounterColor(GameData.EggData egg) {
        if ((egg.typeWord & 0x100) != 0) {
            return 0x00ffffff;
        }
        return egg.probability >= 100 ? 0xff0000ff : 0x39ff14ff;
    }

    record Point(float x, float y, int color) {

    }

    // Read map data without moving the party, registering objects or hatching eggs.
    static final class Preview {

        final WorldMap world;
        final ShapeArchive art;
        final List<Point> points = new ArrayList<>();
        private static final int SIDE = SIZE / TILES_PER_CHUNK;
        private final Shape[][] chunks = new Shape[SIDE * SIDE][];

        Preview(ShapeArchive art, WorldMap world) throws IOException {
            this.world = world;
            this.art = art;
            var archive = GameAssets.flex(world.archive);
            var terrain = GameDataLoader.mapChunks(archive, world);
            var reader = new IregReader(art.records);
            for (int region = 0; region < WorldMap.REGIONS; region++) {
                int cx = region % REGIONS_PER_AXIS * CHUNKS_PER_REGION;
                int cy = region / REGIONS_PER_AXIS * CHUNKS_PER_REGION;
                for (int row = 0; row < CHUNKS_PER_REGION; row++) {
                    for (int col = 0; col < CHUNKS_PER_REGION; col++) {
                        int chunk = terrain.getChar();
                        if (chunk >= art.terrain.length) {
                            throw new IOException("Invalid chunk " + chunk);
                        }
                        chunks[(cy + row) * SIDE + cx + col] = art.terrain[chunk];
                    }
                }
                for (var object : reader.readRegion(archive.required(WorldMap.IREG_START + region))) {
                    var egg = object.egg;
                    if (egg == null || egg.type() != 1 || egg.probability == 0 || (egg.data1 & 0xfc) == 0) {
                        continue;
                    }
                    int id = egg.data3 > 0 ? egg.data3 : egg.data2 & 1023;
                    if (id >= art.records.size()) {
                        continue;
                    }
                    var shape = art.records.get(id);
                    if (!shape.isNpc() && shape.monster == null) {
                        continue;
                    }
                    points.add(new Point(cx * TILES_PER_CHUNK + object.x + .5f,
                            cy * TILES_PER_CHUNK + object.y + .5f, encounterColor(egg)));
                }
            }
            points.sort((a, b) -> Integer.compareUnsigned(b.color, a.color));
        }

        Shape tileAt(int x, int y) {
            return chunks[(y / TILES_PER_CHUNK) * SIDE + x / TILES_PER_CHUNK][(y % TILES_PER_CHUNK) * TILES_PER_CHUNK + x % TILES_PER_CHUNK];
        }
    }

    private static final class EncounterOverlay extends Actor {

        private final List<Point> points;
        private final com.badlogic.gdx.scenes.scene2d.utils.Drawable pixel;
        private final Image map;

        EncounterOverlay(Preview preview, Image map, com.badlogic.gdx.scenes.scene2d.utils.Drawable white) {
            this.map = map;
            points = preview.points;
            pixel = white;
            setName("goto-encounter-overlay");
            setTouchable(Touchable.disabled);
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {
            float previous = batch.getPackedColor();
            float scale = map.getWidth() / map.getDrawable().getMinWidth();
            int current = 0;
            Color tint = getColor();
            for (Point point : points) {
                if (current != point.color) {
                    current = point.color;
                    Color.rgba8888ToColor(tint, current);
                    batch.setColor(tint.r, tint.g, tint.b, parentAlpha);
                }
                pixel.draw(batch, Math.round(map.getX() + point.x * scale),
                        Math.round(map.getTop() - point.y * scale), 1, 1);
            }
            batch.setPackedColor(previous);
        }
    }

    private static final class WorldOverview {

        private WorldOverview() {
        }

        static Texture texture(Preview preview) {

            Pixmap pixels = new Pixmap(SIZE, SIZE, Pixmap.Format.RGBA8888);
            try {
                render(preview, pixels);
                Texture texture = new Texture(pixels, true);
                texture.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);

                return texture;
            } finally {
                pixels.dispose();
            }
        }

        private static void render(Preview preview, Pixmap pixels) {
            int[][] colors = new int[preview.art.records.size()][256];
            var ground = pixels.getPixels().order(java.nio.ByteOrder.BIG_ENDIAN).asIntBuffer();
            for (int y = 0; y < SIZE; y++) {
                int previous = 0x000000ff;
                for (int x = 0; x < SIZE; x++) {
                    Shape tile = preview.tileAt(x, y);
                    int[] frames = colors[tile.shapeIndex];
                    int color = frames[tile.frameIndex];
                    if (color == 0) {
                        Frame f = preview.art.frame(tile.shapeIndex, tile.frameIndex);
                        color = frames[tile.frameIndex] = f.tile ? average(f) : 1;
                    }
                    if (color != 1) {
                        previous = color;
                    }
                    ground.put(previous);
                }
            }
        }

        private static int average(Frame frame) {
            int r = 0, g = 0, b = 0;
            int size = frame.width * frame.height;
            for (int i = 0; i < size; i++) {
                int color = frame.pixels[i];
                r += color >>> 24;
                g += color >>> 16 & 255;
                b += color >>> 8 & 255;
            }
            return (r / size << 24) | (g / size << 16) | (b / size << 8) | 255;
        }
    }

    private static final class GoToMap extends WidgetGroup {

        @FunctionalInterface
        interface Selection {

            void select(int x, int y, boolean teleport);
        }
        private final Image image;
        private final Skin skin;
        private EncounterOverlay encounters;
        private final Group current, target;
        private final int currentX, currentY;
        private int targetX, targetY;
        private int centerX, centerY;
        private int zoom = 1;
        private final ButtonGroup<TextButton> zoomLevels = new ButtonGroup<>();
        private long lastClick;
        private float lastX, lastY;

        GoToMap(Texture texture, Skin skin, int x, int y, Selection selection) {
            this.skin = skin;
            currentX = x;
            currentY = y;
            centerX = targetX = x;
            centerY = targetY = y;
            setName("goto-map");
            setTouchable(Touchable.enabled);
            image = new Image(texture);
            image.setName("goto-map-image");
            image.setTouchable(Touchable.disabled);
            addActor(image);
            current = marker(skin, Color.WHITE, "goto-map-current");
            target = marker(skin, new Color(0xe52d27ff), "goto-map-target");
            addActor(current);
            addActor(target);
            addListener(new InputListener() {
                @Override
                public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                    getStage().setScrollFocus(GoToMap.this);
                }

                @Override
                public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                    Stage stage = getStage();
                    // A button release also sends an exit for that touch pointer.
                    if (pointer == -1 && stage != null && stage.getScrollFocus() == GoToMap.this) {
                        stage.setScrollFocus(null);
                    }
                }

                @Override
                public boolean scrolled(InputEvent event, float x, float y, float amountX, float amountY) {
                    if (amountY == 0) {
                        return false;
                    }
                    int index = zoomLevels.getCheckedIndex() + (amountY < 0 ? 1 : -1);
                    var buttons = zoomLevels.getButtons();
                    if (index >= 0 && index < buttons.size) {
                        buttons.get(index).setChecked(true);
                    }
                    return true;
                }
            });
            addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    validate();
                    if (x < image.getX() || x >= image.getRight() || y < image.getY() || y >= image.getTop()) {
                        lastClick = 0;
                        return;
                    }
                    int tileX = Math.min(SIZE - 1,
                            (int) ((x - image.getX()) * SIZE / image.getWidth()));
                    int tileY = Math.min(SIZE - 1,
                            (int) ((image.getTop() - y) * SIZE / image.getHeight()));
                    long now = TimeUtils.nanoTime();
                    float dx = x - lastX, dy = y - lastY;
                    boolean twice = lastClick != 0 && now - lastClick <= 350_000_000L && dx * dx + dy * dy <= 36;
                    lastClick = twice ? 0 : now;
                    lastX = x;
                    lastY = y;
                    selection.select(tileX, tileY, twice);
                }
            });
        }

        Table zoomControls(Skin skin) {
            Table controls = new Table();
            controls.add(new Label("Zoom", skin, "default-16")).padRight(8);
            TextButton.TextButtonStyle style = new TextButton.TextButtonStyle(skin.get(TextButton.TextButtonStyle.class));
            style.checked = style.down;
            style.checkedFontColor = new Color(0xffd679ff);
            for (int level : new int[]{1, 2, 4, 8}) {
                TextButton button = new TextButton(level + "x", style);
                button.setName("goto-zoom-" + level);
                zoomLevels.add(button);
                button.addListener(new ChangeListener() {
                    @Override
                    public void changed(ChangeEvent event, Actor actor) {
                        if (!button.isChecked()) {
                            return;
                        }
                        zoom = level;
                        if (target.isVisible()) {
                            target(targetX, targetY);
                        } else {
                            invalidate();
                        }
                        validate();
                    }
                });
                controls.add(button).size(46, 32).space(4);
            }
            return controls;
        }

        @Override
        protected void drawChildren(Batch batch, float parentAlpha) {
            batch.flush();
            if (clipBegin(0, 0, getWidth(), getHeight())) {
                try {
                    super.drawChildren(batch, parentAlpha);
                } finally {
                    batch.flush();
                    clipEnd();
                }
            }
        }

        void replace(Texture texture, Preview preview, boolean here) {
            image.setDrawable(new TextureRegionDrawable(texture));
            current.setVisible(here);
            lastClick = 0;
            if (encounters != null) {
                boolean show = encounters.isVisible();
                encounters.remove();
                encounters = null;
                showEncounters(preview, show);
            }
            invalidate();
        }

        void showEncounters(Preview preview, boolean show) {
            if (encounters == null && show) {
                encounters = new EncounterOverlay(preview, image, skin.getDrawable("white"));
                addActorAfter(image, encounters);
            }
            if (encounters != null) {
                encounters.setVisible(show);
            }
        }

        private Group marker(Skin skin, Color color, String name) {
            Group marker = new Group();
            marker.setName(name);
            marker.setTouchable(Touchable.disabled);
            marker.addActor(new Image(skin.newDrawable("white", color)));
            marker.addActor(new Image(skin.newDrawable("white", color)));
            return marker;
        }

        void target(int x, int y) {
            lastClick = 0;
            mark(x, y);
            if (target.isVisible()) {
                centerX = x;
                centerY = y;
            }
        }

        void mark(int x, int y) {
            targetX = x;
            targetY = y;
            target.setVisible(x >= 0 && x < SIZE && y >= 0 && y < SIZE);
            invalidate();
        }

        @Override
        public void layout() {
            float fit = Math.min(getWidth() / SIZE, getHeight() / SIZE);
            float scale = fit * zoom;
            float focusX = zoom == 1 ? SIZE / 2f : centerX + .5f;
            float focusY = zoom == 1 ? SIZE / 2f : centerY + .5f;
            image.setBounds(getWidth() / 2 - focusX * scale, getHeight() / 2 - (SIZE - focusY) * scale,
                    SIZE * scale, SIZE * scale);
            place(current, currentX, currentY, scale);
            if (target.isVisible()) {
                place(target, targetX, targetY, scale);
            }
        }

        private void place(Group marker, int x, int y, float scale) {
            float px = image.getX() + (x + .5f) * scale;
            float py = image.getTop() - (y + .5f) * scale;
            marker.setPosition(px, py);
            marker.getChildren().get(0).setBounds(-9, -1.5f, 18, 3);
            marker.getChildren().get(1).setBounds(-1.5f, -9, 3, 18);
        }

        @Override
        public float getPrefWidth() {
            return MAP_SIZE;
        }

        @Override
        public float getPrefHeight() {
            return MAP_SIZE;
        }
    }
}
