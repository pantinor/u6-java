package ultima6;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.math.Vector2;
import java.io.IOException;
import ultima6.GameData.ObjectEntry;
import ultima6.NpcLoader.Npc;
import static ultima6.ConversationPanel.*;

final class GameScreen extends ScreenAdapter implements InventoryDialog.WorldActions {

    private final Ultima6 app;
    private final GameData game;
    private final Movement movement;
    private final ConversationPanel panel;
    private final Vector2 mouse = new Vector2();
    private Usecode.Session session;
    private Npc target;
    private ObjectEntry hovered, pending, held;
    private final Vector2 start = new Vector2();
    private InventoryDialog inventory;
    private StatsDialog stats;
    private GoToDialog goTo;
    private java.util.List<String> pages;
    private int page;
    private boolean dismissed;
    private ObjectEntry preview;
    private final ItemInteraction actions;
    private boolean dragging, dirty;
    private int px, py, tileX, tileY;
    private boolean inside;
    private SaveGameDialog saves;
    private ItemPrompt prompt;
    private AreaPeek peek;
    private ObjectEntry instrument;
    private float delay;
    private ObjectEntry targetingItem;
    private Magic.Cast casting;

    GameScreen(Ultima6 app, GameData game) {
        this.app = app;
        this.game = game;
        movement = new Movement(game);
        panel = app.panel;
        actions = new ItemInteraction(game);

        panel.party(game, game.art);
        app.upload(game, game.roofs);
    }

    private static boolean pressed(int key) {
        return Gdx.input.isKeyJustPressed(key);
    }

    private static int axis(int a, int b, int c, int d) {
        return (Gdx.input.isKeyPressed(a) || Gdx.input.isKeyPressed(b) ? 1 : 0)
                - (Gdx.input.isKeyPressed(c) || Gdx.input.isKeyPressed(d) ? 1 : 0);
    }

    private int minute() {
        return game.simulation.gameMinutes();
    }

    @Override
    public void show() {
        app.audio.enter(game);
        Gdx.input.setInputProcessor(panel.stage);
    }

    @Override
    public void render(float delta) {
        app.viewport.unproject(mouse.set(Gdx.input.getX(), Gdx.input.getY()));
        String command = panel.pollCommand();
        if (saves != null) {
            app.drawWorld();
            return;
        }
        boolean click = Gdx.input.isButtonJustPressed(Buttons.LEFT) && mouse.y >= MAP_SCREEN_Y;
        try {
            if (dismissed) {
                dismissed = false;
            } else if (prompt != null) {
                if (pressed(Keys.ESCAPE) || prompt.question() && pressed(Keys.N)) {
                    prompt.cancel();
                } else if (pressed(Keys.ENTER) || pressed(Keys.NUMPAD_ENTER) || prompt.question() && pressed(Keys.Y)) {
                    prompt.submit();
                }
            } else if (peek != null) {
                viewKeys(delta);
            } else if (instrument != null) {
                if (pressed(Keys.ESCAPE)) {
                    instrument = null;
                    panel.notice("");
                } else {
                    for (int key = 0; key < 8; key++) {
                        if (pressed(Keys.NUM_1 + key)) {
                            app.audio.note(key);
                        }
                    }
                }
            } else if (modal()) {
                dialogKeys(click);
            } else if (session != null) {
                dialogue(click);
            } else if (casting != null) {
                if (pressed(Keys.ESCAPE) || Gdx.input.isButtonJustPressed(Buttons.RIGHT)) {
                    casting = null;
                    panel.notice("");
                } else if (click) {
                    castAt(hit() instanceof ObjectEntry item ? item : null);
                }
            } else if (targetingItem != null) {
                chooseTarget(click || targetingItem.shapeIndex == Shapes.POTION
                        && Gdx.input.isButtonJustPressed(Buttons.LEFT));
            } else if (held == null && pressed(Keys.P) && game.avatar.hp > 0) {
                stop();
                peek = new AreaPeek(game, game.avatar.x, game.avatar.y);
                peek.open(panel, false);
            } else if (held == null && ("save".equals(command) || pressed(Keys.F2) || pressed(Keys.F3)
                    || pressed(Keys.F5) || pressed(Keys.F9))) {
                if (saveRequest()) {
                    return;
                }
            } else if (pressed(Keys.ESCAPE) && held == null) {
                app.menu();
                return;
            } else {
                update(delta, click, command);
            }
        } catch (IOException failure) {
            Gdx.app.error("Ultima6", "Could not open game resources", failure);
            closeDialog();
            closeConversation();
            panel.notice("Could not load the requested game resources.");
        }
        app.audio.update(game, delta);
        panel.setMinute(minute());
        panel.reward(session == null && !modal() ? game.progression.notice(delta) : "");
        app.drawWorld();
        if (saves == null && inside && hovered != null && !dragging && !modal() && session == null && targetingItem == null && casting == null) {
            String label = ItemNames.name(hovered);
            if (hovered instanceof Npc n && (game.combat.enabled || game.combat.hostile(n))) {
                label += "  " + n.hp + " HP";
            }
            panel.hover(app.batch, label, mouse.x, mouse.y);
        }
        if (preview != null || dragging && held != null) {
            app.batch.begin();
            var icon = panel.icon(game.art, preview == null ? held : preview);
            float scale = 42f / Math.max(icon.getWidth(), icon.getHeight());
            app.batch.draw(icon, mouse.x + 6, mouse.y + 6, icon.getWidth() * scale, icon.getHeight() * scale);
            app.batch.end();
        }
    }

    private boolean saveRequest() {
        try {
            if (pressed(Keys.F9)) {
                app.load(SaveGame.slot(0));
                return true;
            }
            Runnable done = () -> {
                saves = null;
                dismissed = true;
            };
            if (game.avatar.hp <= 0) {
                saves = new SaveGameDialog(panel.stage, panel.skin, app::load, done);
            } else {
                byte[] picture = app.mapPreview();
                SaveGameDialog.Save writer = (path, name) -> {
                    SaveGame.write(game, path, name, picture);
                    panel.notice("Saved " + name);
                };
                if (pressed(Keys.F5)) {
                    writer.write(SaveGame.slot(0), "Quick Save");
                } else {
                    saves = new SaveGameDialog(panel.stage, panel.skin, app::load, writer, picture, !pressed(Keys.F3), done);
                }
            }
        } catch (IOException | RuntimeException failure) {
            Gdx.app.error("Saved games", "Operation failed", failure);
            panel.notice(pressed(Keys.F9) ? "No readable quick save." : "Could not save game.");
        }
        return false;
    }

    private void castAt(ObjectEntry target) {
        String result = casting.cast(game, target);
        if (casting.caster().castDelay > 0) {
            game.awaitingFirstMove = false;
        }
        casting = null;
        panel.party(game, game.art);
        panel.notice(result);
        app.upload(game, game.roofs);
    }

    private void chooseTarget(boolean click) {
        if (pressed(Keys.ESCAPE) || Gdx.input.isButtonJustPressed(Buttons.RIGHT)) {
            targetingItem = null;
            panel.notice("");
            return;
        }
        Object picked = hit();
        var items = game.usecode.items;
        if (targetingItem.shapeIndex == Inventory.ORB) {
            var place = inside ? items.destination(tileX - game.avatar.x, tileY - game.avatar.y) : null;
            panel.notice("Orb of the Moons — " + (place == null ? "Void" : place.label) + "    Esc to cancel");
            if (click && inside) {
                panel.notice(items.openGate(targetingItem, tileX, tileY));
                targetingItem = null;
                app.upload(game, game.roofs);
            }
            return;
        }
        if (!click) {
            return;
        }
        if (targetingItem.shapeIndex == 702 || ObjectUse.targeted(targetingItem.shapeIndex)) {
            ObjectEntry targetItem = picked instanceof ObjectEntry item ? item : null;
            if (targetingItem.shapeIndex == 702 && inside) {
                panel.notice(game.objectUse.fire(targetingItem, tileX, tileY));
            } else if (targetingItem.shapeIndex != 702 && (inside || targetItem != null)) {
                panel.notice(game.objectUse.target(targetingItem, targetItem, inside ? tileX : -1, inside ? tileY : -1));
            } else {
                return;
            }
            targetingItem = null;
            app.upload(game, game.roofs);
            return;
        }
        if (targetingItem.shapeIndex == 662) {
            if (inside) {
                panel.notice(items.fish(targetingItem, tileX, tileY));
                targetingItem = null;
                app.upload(game, game.roofs);
            }
            return;
        }
        if (UsecodeItems.tool(targetingItem.shapeIndex)) {
            panel.notice(items.target(targetingItem, picked instanceof ObjectEntry item ? item : null));
            targetingItem = null;
            app.upload(game, game.roofs);
            return;
        }
        if (targetingItem.shapeIndex == Shapes.MOONSTONE) {
            panel.notice(picked instanceof ObjectEntry item && UsecodeItems.cube(item)
                    ? items.insert(targetingItem, item) : inside ? game.travel.bury(targetingItem, tileX, tileY) : "Choose open ground.");
            targetingItem = null;
            app.upload(game, game.roofs);
            return;
        }
        var field = inside ? game.renderer.pickField(px, py) : null;
        String error = game.usecode.runeError(targetingItem, field);
        if (error != null) {
            panel.notice(error + "  Esc to cancel.");
            return;
        }
        session = new Usecode.Shrine(game, targetingItem, field);
        targetingItem = null;
        panel.conversation(game.art, session);
    }

    private void dialogue(boolean click) throws IOException {
        if (pressed(Keys.ESCAPE)) {
            closeConversation();
            return;
        }
        var choices = session.choices();
        boolean active;
        if (choices.isEmpty()) {
            if (!click && !pressed(Keys.ENTER) && !pressed(Keys.SPACE)) {
                return;
            }
            active = session.advance();
        } else {
            String option = click ? panel.topicAt(mouse.x, mouse.y) : null;
            if (pressed(Keys.J) && choices.contains("join")) {
                option = "join";
            }
            for (int i = 0; i < choices.size() && i < 9; i++) {
                if (pressed(Keys.NUM_1 + i)) {
                    option = choices.get(i);
                }
            }
            if (option == null) {
                return;
            }
            active = session.choose(option);
        }
        // Conversations can move actors, change the party or alter nearby objects.
        app.upload(game, game.roofs);
        if (active) {
            panel.conversation(game.art, session);
        } else if (session instanceof SpellMenu menu && menu.prepared != null) {
            casting = menu.prepared;
            closeConversation();
            if (casting.spell().target == Magic.Target.SELF) {
                castAt(casting.caster());
            } else {
                String prompt = switch (casting.spell().target) {
                    case FOE ->
                        "Select an enemy";
                    case LOCK ->
                        "Select a magical lock";
                    default ->
                        "Select a party member";
                };
                if (casting.spell() == Magic.Spell.RESURRECT) {
                    prompt = "Select a body or fallen companion";
                }
                panel.notice(casting.spell().label + " - " + prompt + ". Esc to cancel.");
            }
        } else {
            closeConversation();
        }
    }

    private void closeConversation() {
        session = null;
        panel.party(game, game.art);
    }

    private Object hit() {
        px = (int) Math.floor((mouse.x - MAP_SCREEN_X) / 2);
        py = (int) Math.floor((MAP_SCREEN_Y + Ultima6.MAP_VIEWPORT_DIM - mouse.y) / 2);
        inside = px >= 0 && py >= 0 && px < GameData.WIDTH && py < GameData.HEIGHT;
        if (!inside) {
            return panel.hit(mouse.x, mouse.y);
        }
        int lowest = Math.max(0, game.avatar.z - WorldCollision.GRAB_RANGE);
        for (int z = game.avatar.z + WorldCollision.GRAB_RANGE; z >= lowest; z--) {
            tileX = game.avatar.x + Math.floorDiv(px - GameData.WIDTH / 2 + 4 + z * 4, 8);
            tileY = game.avatar.y + Math.floorDiv(py - GameData.HEIGHT / 2 + 4 + z * 4, 8);
            if (tileX >= 0 && tileY >= 0 && tileX < GameData.SIZE && tileY < GameData.SIZE
                    && game.collision.lift(tileX, tileY, game.avatar.z) == z) {
                break;
            }
        }
        return game.renderer.pick(px, py);
    }

    private void stop() {
        movement.cancel();
        pending = target = null;
        dirty |= game.step != 0;
        movement.stand();
    }

    private void ask(String title, String hint, java.util.function.Consumer<String> action) {
        prompt = new ItemPrompt(panel, title, null, hint, value -> {
            prompt = null;
            dismissed = true;
            panel.notice("");
            if (value != null) {
                action.accept(value);
            }
        });
    }

    private String useObject(ObjectEntry item) {
        stop();
        switch (item.shapeIndex) {
            case 1258:
                ask("Make a wish?", null, yes -> ask("Wish for...", "Enter your wish",
                        wish -> panel.notice(game.objectUse.wish(item, wish))));
                return "";
            case 268, 1266:
                prompt = new ItemPrompt(panel, game.avatar.name, panel.portrait(game.art, 0), null, v -> {
                    prompt = null;
                    dismissed = true;
                });
                return "You see your reflection.";
            case 702:
                targetingItem = item;
                return "Aim along a row or column. Click to fire. Esc cancels.";
            case 689, 690, 692, 745, 1165:
                instrument = item;
                String hint = item.shapeIndex == 1165 ? game.usecode.items.use(item) : ItemNames.name(item);
                return hint + "   Play with 1-8. Esc to stop.";
            case 729:
                if (item.frameIndex == 1) {
                    return game.usecode.items.use(item);
                }
                if (game.combat.random.nextInt(30) < (45 - game.avatar.intelligence) / 2) {
                    game.combat.resolver.damage(null, game.avatar, 1 + game.combat.random.nextInt(10), Equipment.Damage.MAGIC.id);
                    return "The crystal shocks thee!";
                }
                ask("Crystal ball", "Map coordinates X, Y or 12N 20W", input -> {
                    int[] point = ObjectUse.coordinates(input);
                    if (point == null) {
                        panel.notice("Invalid coordinates.");
                    } else {
                        panel.notice(look(point[0], point[1]));
                    }
                });
                return "";
            case 760:
                if (!game.usecode.items.carried(item)) {
                    return game.usecode.items.use(item);
                }
                if (!game.inventory.movable(item)) {
                    return "This gem is fixed in place.";
                }
                ask("Use one gem to survey the area?", null, yes -> {
                    game.inventory.consumeOne(item);
                    panel.notice(look(game.avatar.x, game.avatar.y));
                });
                return "";
            case 744:
                return look(game.avatar.x, game.avatar.y);
            default:
                return game.objectUse.use(item);
        }
    }

    private String look(int x, int y) {
        peek = new AreaPeek(game, x, y);
        peek.open(panel, true);
        return "";
    }

    private void closePeek() {
        if (peek != null) {
            peek.close();
        }
        peek = null;
    }

    private void viewKeys(float delta) throws IOException {
        if (pressed(Keys.ESCAPE) || pressed(Keys.ENTER) || Gdx.input.isButtonJustPressed(Buttons.RIGHT)
                || !peek.remote() && !Gdx.input.isKeyPressed(Keys.P)) {
            closePeek();
            return;
        }
        if (!peek.remote()) {
            update(delta, false, null);
            if (session != null || game.avatar.hp <= 0) {
                closePeek();
            } else {
                peek.update(delta);
            }
            return;
        }
        int dx = (pressed(Keys.RIGHT) ? 1 : 0) - (pressed(Keys.LEFT) ? 1 : 0);
        int dy = (pressed(Keys.DOWN) ? 1 : 0) - (pressed(Keys.UP) ? 1 : 0);
        if (dx != 0 || dy != 0) {
            peek.pan(dx * 8, dy * 8);
        }
    }

    private void activate(ObjectEntry item) throws IOException {
        if (!game.inventory.reachable(item)) {
            panel.notice("Out of reach.");
            return;
        }
        String message;
        if (item.corpse) {
            openInventory(item);
            return;
        } else if (game.usecode.items.isGate(item)) {
            message = game.usecode.items.enterGate() ? "You pass through the moongate." : "Step closer to the gate.";
        } else if (ObjectUse.fixture(item) || item.shapeIndex == 760 || item.shapeIndex == 729) {
            message = useObject(item);
        } else if (UsecodeItems.shrine(item.shapeIndex)) {
            session = game.usecode.items.meditate(item);
            if (session != null) {
                panel.conversation(game.art, session);
                return;
            }
            message = "This shrine is not free.";
        } else if (item.shapeIndex == Shapes.FORCEFIELD || game.inventory.protectingField(item) != null) {
            message = "A force field protects the moonstone. Use the matching rune from your inventory.";
        } else if (UsecodeItems.cube(item)) {
            message = game.usecode.items.activateCube(item);
        } else if (UsecodeItems.usable(item.shapeIndex)) {
            message = game.usecode.items.use(item);
        } else if (game.inventory.container(item)) {
            message = actions.unlockChest(item);
            if (message.isEmpty()) {
                openInventory(item);
            }
        } else if (actions.book(item)) {
            read(item);
            return;
        } else if (ItemInteraction.lever(item) || game.records.get(item.shapeIndex).isDoor()) {
            message = actions.toggle(item);
        } else if (actions.bed(item)) {
            message = actions.rest(item) > 0 ? "The party rests for one hour." : "It is unsafe to rest.";
        } else if (item.owner == null && game.inventory.movable(item)) {
            message = game.inventory.transfer(item, game.avatar, null);
            if (message.isEmpty()) {
                message = "Picked up " + ItemNames.name(item) + ".";
            }
        } else {
            message = actions.examine(item);
        }
        dirty = true;
        if (!modal()) {
            panel.party(game, game.art);
        }
        panel.notice(message);
    }

    private void release(Object dest) throws IOException {
        ObjectEntry item = held;
        held = null;
        if (dragging) {
            dragging = false;
            game.renderer.dragged = null;
            dirty = true;
            String error = dest instanceof ObjectEntry && game.inventory.container((ObjectEntry) dest)
                    ? game.inventory.transfer(item, (ObjectEntry) dest, null)
                    : inside ? game.inventory.drop(item, tileX, tileY) : "Drop on a companion or nearby tile.";
            panel.notice(error);
        } else if (item == dest) {
            panel.notice(ItemNames.name(item));
        }
    }

    private void approach(ObjectEntry item) throws IOException {
        if (game.inventory.reachable(item)) {
            activate(item);
        } else if (movement.walkTo(item.x, item.y, item.shapeIndex == Shapes.FORCEFIELD ? 2 : 1)) {
            pending = item;
        } else {
            panel.notice("No clear path.");
        }
    }

    private void point(boolean click) throws IOException {
        Object hit = hit();
        ObjectEntry item = hit instanceof ObjectEntry ? (ObjectEntry) hit : null;
        if (held != null) {
            if (!dragging && mouse.dst2(start) > 16) {
                dragging = true;
                actions.reset();
                game.renderer.dragged = held;
                dirty = true;
                hit = hit();
            }
            if (!Gdx.input.isButtonPressed(Buttons.LEFT)) {
                release(hit);
            }
            return;
        }
        hovered = item;
        if (inside && Gdx.input.isButtonJustPressed(Buttons.RIGHT)) {
            actions.reset();
            stop();
            if (!movement.walkTo(tileX, tileY, 0)) {
                panel.notice("No clear path.");
            }
            return;
        }
        if (!click) {
            return;
        }

        stop();
        if (!inside || item == null || item instanceof Npc && !ObjectUse.fixture(item)) {
            actions.reset();
        }
        if (item instanceof Npc n && n.body != null) {
            var outer = Inventory.root(n.body);
            if (outer instanceof Npc carrier) {
                panel.notice(carrier.name + " carries the body of " + n.name + ".");
            } else if (outer == n.body && game.inventory.reachable(outer)) {
                openInventory(outer);
            } else if (outer.currentChunk == game.chunkAt(outer.x, outer.y)) {
                panel.notice("The body of " + n.name + " is at " + outer.x + ", " + outer.y + ".");
            } else {
                panel.notice(n.name + " died in " + WorldMap.fromId(n.map).label + " at " + n.x + ", " + n.y + ".");
            }
        } else if (item instanceof Npc && game.members.contains(item) && item != game.npcs.get(6)
                && (item == game.avatar || !(Gdx.input.isKeyPressed(Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Keys.SHIFT_RIGHT)))) {
            openInventory(item);
        } else if (item instanceof Npc n && !game.members.contains(n)
                && (game.combat.enabled || game.combat.hostile(n))) {
            String message = game.combat.select(n);
            panel.party(game, game.art);
            panel.notice(message);
            var weapon = game.avatar.equipped(Equipment.Slot.HAND);
            int reach = weapon == null ? 1 : Math.max(1, game.records.get(weapon.shapeIndex).weaponRange);
            if (!game.collision.clearShot(game.avatar, n)) {
                reach = 1;
            }
            movement.walkTo(n.x, n.y, reach);
        } else if (item instanceof Npc n && (n.shapeIndex == 500 || n.shapeIndex == 1195 || n.shapeIndex == 727)
                && !game.members.contains(n)) {
            if (actions.twice(n, game.renderer, mouse.x, mouse.y)) {
                approach(n);
            } else {
                panel.notice(ItemNames.name(n) + "   Double-click to use.");
            }
        } else if (item instanceof Npc n && n.id < 0) {
            panel.notice(n.name + " (" + n.hp + " HP)");
        } else if (item instanceof Npc) {
            if (movement.walkTo(item.x, item.y, 3)) {
                target = (Npc) item;
            } else {
                panel.notice("No clear path.");
            }
        } else if (item != null) {
            if (actions.twice(item, game.renderer, mouse.x, mouse.y)) {
                if (actions.actionable(item)) {
                    approach(item);
                } else {
                    panel.notice(actions.examine(item) + "   That cannot be moved.");
                }
            } else if (item.corpse && game.combat.fallen(item) == null) {
                panel.notice(actions.examine(item));
            } else {
                String error = game.inventory.grabError(item);
                if (error != null) {
                    panel.notice(ItemNames.name(item) + "   " + error);
                    return;
                }
                held = item;
                start.set(mouse);
                if (!Gdx.input.isButtonPressed(Buttons.LEFT)) {
                    release(hit);
                }
            }
        } else if (inside) {
            if (!movement.walkTo(tileX, tileY, 0)) {
                panel.notice("No clear path.");
            }
        }
    }

    private void update(float delta, boolean click, String command) throws IOException {
        dirty = game.renderer.advance(delta);
        if (game.avatar.hp <= 0) {
            stop();
            panel.notice("Thou hast fallen. Press Enter to return to the castle.");
            if (pressed(Keys.ENTER) && game.combat.recover()) {
                panel.party(game, game.art);
                panel.notice("Thou art restored to life.");
                app.upload(game, game.roofs);
            }
            return;
        }
        dirty |= game.usecode.update(delta);
        if (game.usecode.pendingConversation != null) {
            stop();
            session = game.usecode.pendingConversation;
            game.usecode.pendingConversation = null;
            panel.conversation(game.art, session);
            app.upload(game, game.roofs);
            return;
        }
        String event = game.eggs.notice();
        if (event != null) {
            panel.notice(event);
        }
        if (peek != null) {
            walk(delta);
        } else if (pressed(Keys.ESCAPE)) {
            held = null;
            game.renderer.dragged = null;
            dirty |= dragging;
            actions.reset();
            dragging = false;
        } else if (held == null && game.travel.aboard() && pressed(Keys.B)) {
            stop();
            panel.notice(game.travel.disembark());
            dirty = true;
        } else if (held == null && game.travel.flying() && pressed(Keys.F)) {
            panel.notice(game.travel.turnWind());
        } else if (game.travel.aboard() && !game.travel.riding()) {
            walk(delta);
        } else if (held == null && (pressed(Keys.M) || "spellbook".equals(command))) {
            var book = Magic.book(game);
            if (book == null) {
                panel.notice("Carry a spellbook first.");
            } else {
                openSpellbook(book);
            }
        } else if (held == null && pressed(Keys.C)) {
            stop();
            String mode = game.combat.toggle();
            panel.party(game, game.art);
            panel.notice(mode);
        } else if (held == null && pressed(Keys.H) && game.combat.threatened()) {
            panel.notice("Enemies are near!");
        } else if (held == null && pressed(Keys.H)) {
            stop();
            game.simulation.advanceMinutes(60, true);
            panel.party(game, game.art);
            panel.notice("One hour passes.");
            dirty = true;
        } else if (held == null && (command != null || pressed(Keys.I) || pressed(Keys.Z) || pressed(Keys.G))) {
            stop();
            openDialog(command != null ? command : pressed(Keys.I) ? "inventory" : pressed(Keys.Z) ? "stats" : "goto");
        } else {
            if (pressed(Keys.F1)) {
                panel.toggleShortcuts();
            }
            if (pressed(Keys.R)) {
                game.roofs = !game.roofs;
                dirty = true;
            }
            point(click);
            if (held == null && !modal()) {
                walk(delta);
            }
        }
        if (dirty) {
            app.upload(game, game.roofs);
        }
    }

    private void walk(float delta) throws IOException {
        int dx = axis(Keys.RIGHT, Keys.D, Keys.LEFT, Keys.A);
        int dy = axis(Keys.DOWN, Keys.S, Keys.UP, Keys.W);
        boolean keyboard = dx != 0 || dy != 0;
        // Let the player inspect equipment before the real-time fight starts.
        if (game.awaitingFirstMove) {
            if (game.combat.openingBattle() && !keyboard && !pressed(Keys.SPACE)
                    && !(inside && (Gdx.input.isButtonJustPressed(Buttons.LEFT)
                    || Gdx.input.isButtonJustPressed(Buttons.RIGHT)))) {
                panel.notice("Gargoyles followed thee through the gate! Click a target, move or press Space to begin.");
                return;
            }
            game.awaitingFirstMove = false;
        }
        int oldHour = minute() / 60;
        dirty |= game.simulation.update(delta, target);
        if (minute() / 60 != oldHour || game.combat.partyChanged) {
            game.combat.partyChanged = false;
            panel.party(game, game.art);
        }
        if (game.combat.notice != null) {
            panel.notice(game.combat.notice);
            game.combat.notice = null;
        }
        if (game.combat.disabled(game.avatar) || game.avatar.scriptFlags.get(2)) {
            movement.cancel();
            return;
        }
        if (keyboard) {
            actions.reset();
            movement.cancel();
            pending = target = null;
        }
        delay -= delta;
        if (delay > 0) {
            return;
        }
        Direction d = keyboard ? Direction.direction(dx, dy) : movement.nextStep();
        if (d != null) {
            if (!movement.move(d.dx, d.dy)) {
                stop();
            }
            dirty = true;
            if (movement.relocated) {
                actions.reset();
                stop();
                hovered = null;
                panel.party(game, game.art);
            }
            String notice = game.eggs.notice();
            if (notice != null) {
                panel.notice(notice);
            }
            delay = game.travel.stepTime(d) * (d.dx != 0 && d.dy != 0 ? 1.414f : 1);
        } else {
            dirty |= game.step != 0;
            if (!game.combat.busy(game.avatar) || game.step != 0) {
                movement.stand();
            }
            if (pending != null) {
                ObjectEntry item = pending;
                pending = null;
                activate(item);
            } else if (target != null) {
                var npc = target;
                target = null;
                if (npc.scriptFlags.get(1) && !game.simulation.eligible(npc)) {
                    panel.notice(npc.name + " is asleep.");
                    return;
                }
                session = game.usecode.interact(npc, minute());
                if (session != null) {
                    panel.conversation(game.art, session);
                } else {
                    panel.notice(npc.name + " has no dialogue available yet.");
                }
            }
        }
    }

    private boolean modal() {
        return inventory != null || stats != null || goTo != null || pages != null || prompt != null
                || peek != null || instrument != null;
    }

    private void dialogKeys(boolean click) {
        if (inventory != null && inventory.searching()) {
            if (pressed(Keys.ESCAPE)) {
                inventory.searchKey(Keys.ESCAPE);
            } else if (pressed(Keys.ENTER) || pressed(Keys.NUMPAD_ENTER)) {
                inventory.searchKey(Keys.ENTER);
            }
            return;
        }
        if (pressed(Keys.ESCAPE) || inventory != null && pressed(Keys.I) || stats != null && pressed(Keys.Z)
                || goTo != null && pressed(Keys.G)) {
            closeDialog();
        } else if (goTo != null && (pressed(Keys.ENTER) || pressed(Keys.NUMPAD_ENTER))) {
            goTo.submit();
        } else if (inventory != null) {
            for (int k = Keys.NUM_1; k <= Keys.NUM_8; k++) {
                if (pressed(k)) {
                    inventory.shortcut(k);
                }
            }
            for (int k : new int[]{Keys.F, Keys.U, Keys.P, Keys.C, Keys.E, Keys.D}) {
                if (pressed(k)) {
                    inventory.shortcut(k);
                }
            }
        } else if (pages != null) {
            boolean next = pressed(Keys.RIGHT) || pressed(Keys.SPACE) || click;
            if (next || pressed(Keys.LEFT)) {
                page = Math.max(0, page + (next ? 1 : -1));
                if (page == pages.size()) {
                    closeDialog();
                } else {
                    displayPage();
                }
            }
        }
    }

    private void openDialog(String name) throws IOException {
        if ("inventory".equals(name)) {
            openInventory(game.avatar);
            return;
        }
        if ("stats".equals(name)) {
            stats = new StatsDialog(panel.skin, game, id -> panel.portrait(game.art, id), this::closeDialog);
            stats.show(panel.stage, null);
            stats.fit(panel.stage);
        } else {
            goTo = new GoToDialog(game, panel.skin, game.avatar.x, game.avatar.y, (map, x, y) -> game.travelTo(map, x, y, 0), this::closed);
            goTo.open(panel.stage);
        }
    }

    private void openInventory(ObjectEntry item) throws IOException {
        inventory = new InventoryDialog(game, panel, this, this::closed, item instanceof Npc ? null : item);
        inventory.open(panel.stage);
        if (item instanceof Npc && item != game.avatar) {
            inventory.selectMember(item);
        }
    }

    private void closeDialog() {
        if (inventory != null) {
            inventory.dismiss();
        } else if (goTo != null) {
            goTo.dismiss();
        } else if (stats != null) {
            stats.hide(null);
            closed();
        } else if (pages != null) {
            pages = null;
            panel.party(game, game.art);
        }
    }

    private void closed() {
        stats = null;
        inventory = null;
        goTo = null;
        dismissed = true;
        panel.party(game, game.art);
        app.upload(game, game.roofs);
    }

    @Override
    public void pause() {
        closePeek();
    }

    @Override
    public void hide() {
        closePeek();
        if (prompt != null) {
            prompt.cancel();
        }
        if (saves != null) {
            saves.dispose();
        }
        app.audio.leave(game);
        closeDialog();
        if (Gdx.input.getInputProcessor() == panel.stage) {
            Gdx.input.setInputProcessor(null);
        }
    }

    private void read(ObjectEntry item) {
        pages = Books.read(game, item);
        page = 0;
        displayPage();
    }

    private void displayPage() {
        panel.book(pages.get(page), page + 1, pages.size());
    }

    private void openSpellbook(ObjectEntry book) {
        stop();
        if (inventory != null) {
            inventory.dismiss();
        }
        session = new SpellMenu(game, book);
        panel.conversation(game.art, session);
    }

    @Override
    public String activate(Inventory source, ObjectEntry item, ItemInteraction.Action action) {
        switch (action) {
            case SPELLBOOK:
                if (!game.members.contains(Inventory.root(item)) || game.inventory.locked(item.owner)) {
                    return "Carry this spellbook first.";
                }
                openSpellbook(item);
                return "";
            case USE:
                if (ObjectUse.portable(item.shapeIndex) || item.shapeIndex == 681 || ObjectUse.churn(item)) {
                    if (!game.usecode.items.carried(item)) {
                        return "Carry this item first.";
                    }
                    stop();
                    inventory.dismiss();
                    panel.notice(useObject(item));
                    app.upload(game, game.roofs);
                    return null;
                }
                return game.usecode.items.use(item);
            case CUBE:
                return game.usecode.items.useCube(item);
            case STONE:
                if (Gdx.input == null || !Gdx.input.isKeyPressed(Keys.SHIFT_LEFT) && !Gdx.input.isKeyPressed(Keys.SHIFT_RIGHT)) {
                    for (var member : game.members) {
                        for (int shape : new int[]{UsecodeItems.CUBE, 786}) {
                            var cube = source.find(member, shape, -1, -1);
                            if (cube != null) {
                                return game.usecode.items.insert(item, cube);
                            }
                        }
                    }
                }
            // A cube on the ground must be targeted explicitly.
            case TOOL:
            case ORB:
            case RUNE:
                if (action == ItemInteraction.Action.ORB && !game.usecode.flag(Usecode.ASKED_LB_ABOUT_ORB)) {
                    return "Ask Lord British about the Orb of the Moons.";
                }
                if (!game.members.contains(Inventory.root(item)) || game.inventory.locked(item.owner)) {
                    return "Carry this item first.";
                }
                stop();
                inventory.dismiss();
                targetingItem = item;
                panel.notice(item.shapeIndex == Shapes.POTION ? "Choose a party portrait or companion. Esc to cancel."
                        : item.shapeIndex == 641 || item.shapeIndex == 627 ? "Choose a nearby door or chest. Esc to cancel."
                                : action == ItemInteraction.Action.TOOL ? "Select a target. Esc to cancel."
                                        : action == ItemInteraction.Action.STONE ? "Select the Vortex Cube or nearby ground to bury. Esc to cancel."
                                                : action == ItemInteraction.Action.ORB ? "Choose a destination. Esc to cancel."
                                                        : "Select the shrine's force field. Esc to cancel.");
                return null;
            case FOOD:
                source.eat(item, (Npc) source.holder);
                return ItemNames.name(source.holder) + " ate " + ItemNames.name(item) + ".";
            case READ:
                inventory.dismiss();
                read(item);
                return null;
            case UNLOCK:
                return actions.unlockChest(item);
            case BED:
                return actions.rest(item) > 0 ? "The party rests for one hour." : "It is unsafe to rest.";
            case TORCH:
                if (item.quality == 255) {
                    return "This torch is spent.";
                }
                if (item.shapeIndex == Shapes.TORCH && !source.readied(item)) {
                    String error = source.ready(item, Equipment.Slot.HAND);
                    if (error != null) {
                        error = source.ready(item, Equipment.Slot.OTHER_HAND);
                    }
                    if (error != null) {
                        return error;
                    }
                }
                item.shapeIndex = item.shapeIndex == Shapes.TORCH ? Shapes.LIT_TORCH : Shapes.TORCH;
                return null;
            case MAP:
                inventory.dismiss();
                try {
                    openDialog("goto");
                } catch (IOException error) {
                    panel.notice("Could not open the map.");
                }
                return null;
            default:
                return item.shapeIndex == 641 ? "Matching keys are used automatically on doors and chests."
                        : actions.examine(item);
        }
    }

    @Override
    public void preview(ObjectEntry item, float x, float y) {
        preview = item;
    }

    @Override
    public void cancelPreview() {
        preview = null;
    }

    @Override
    public String dropAt(Inventory source, ObjectEntry item, float x, float y) {
        mouse.set(x, y);
        hit();
        if (!inside) {
            return "Choose a nearby map tile.";
        }
        String error = source.drop(item, tileX, tileY);
        if (error.isEmpty()) {
            app.upload(game, game.roofs);
        }
        return error;
    }

    @Override
    public String dropNear(Inventory source, ObjectEntry item) {
        String error = source.grabError(item);
        if (error != null) {
            return error;
        }
        for (int radius = 1; radius <= WorldCollision.GRAB_RANGE; radius++) {
            for (Direction d : Direction.values()) {
                if (source.drop(item, game.avatar.x + d.dx * radius, game.avatar.y + d.dy * radius).isEmpty()) {
                    app.upload(game, game.roofs);
                    return null;
                }
            }
        }
        return "Cannot drop that here.";
    }
}
