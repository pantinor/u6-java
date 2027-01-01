package ultima6;

import java.io.IOException;
import java.util.Arrays;
import org.testng.annotations.Test;
import static org.testng.Assert.*;
import static ultima6.GameData.*;

public class WorldSystemsTest {
    private GameData castle() throws IOException {
        return GameDataLoader.newGame(new ShapeArchive(), false);
    }

    private ObjectEntry put(GameData game, int shape, int x, int y, int z) {
        var item = new ObjectEntry(shape, 0);
        game.register(item);
        game.place(item, x, y, z);
        return item;
    }

    @Test
    public void waterCyclesOnlyItsU7Highlights() throws IOException {
        try (var g = castle()) {
            var camera = g.renderer;
            camera.look(100, 100);
            // Isolate the underlying ocean tiles from independently animated waves.
            for (int y = 48; y <= 144; y += 16) {
                for (int x = 48; x <= 144; x += 16) {
                    for (var o : g.chunkAt(x, y).objects) o.hidden = true;
                }
            }
            int[] before = new int[WIDTH * HEIGHT], after = new int[before.length];
            int[] palette = g.art.palettes[0].colors.clone();
            camera.render(before, false);
            assertTrue(camera.advance(.1f));
            camera.render(after, false);
            int changed = 0;
            for (int i = 0; i < before.length; i++) {
                if (before[i] == after[i]) continue;
                changed++;
                boolean rotated = false;
                for (int k = 0; k < 8; k++) {
                    if (before[i] == palette[224 + k] && after[i] == palette[224 + ((k + 7) & 7)]) rotated = true;
                }
                assertTrue(rotated);
            }
            assertTrue(changed > 0);
            for (int i = 1; i < 8; i++) camera.advance(.1f);
            camera.render(after, false);
            assertTrue(Arrays.equals(before, after));
            assertTrue(Arrays.equals(palette, g.art.palettes[0].colors));
        }
    }

    @Test
    public void oceanWavesAreStaggeredAndSurfStaysAligned() throws IOException {
        try (var g = castle()) {
            var sprites = new ObjectRendering(g, g.renderer);
            var a = put(g, 384, 104, 104, 0);
            var b = put(g, 384, 110, 107, 0);
            var left = put(g, 834, 100, 100, 0);
            var right = put(g, 834, 108, 100, 0);
            assertSame(sprites.frameFor(a), g.art.frame(384, 0));
            sprites.advance(.1f);
            assertSame(sprites.frameFor(left), sprites.frameFor(right));
            assertSame(sprites.frameFor(left), g.art.frame(834, 1));
            boolean independent = false;
            int previous = 0;
            for (int i = 0; i < 60; i++) {
                var current = sprites.frameFor(a);
                assertSame(sprites.frameFor(a), current);
                independent |= current != sprites.frameFor(b);
                if (previous != 0 || current != g.art.frame(384, 0)) {
                    previous = (previous + 1) % 17;
                    assertSame(current, g.art.frame(384, previous));
                }
                sprites.advance(.1f);
            }
            assertTrue(independent);
            assertEquals(a.frameIndex, 0);
        }
    }

    @Test
    public void travelRetainsPartyAndWorldChanges() throws IOException {
        var g = castle();
        var home = g.regions;
        var item = put(g, 642, 935, 1071, 0);
        var cheese = g.inventory.giveOnce(g.avatar, Shapes.FOOD, 27, 0);
        var pad = put(g, 275, 936, 1071, 0);
        pad.egg = new EggData(0x4b, 100, 0x301, 153 << 8 | (891 & 255));
        assertTrue(new Movement(g).move(1, 0));
        assertEquals(g.worldMap, WorldMap.DUNGEONS_1);
        assertEquals(g.avatar.x, 891);
        assertEquals(g.avatar.y, 153);
        assertNull(g.npcs.get(148).currentChunk);
        assertSame(g.inventory.find(g.avatar, Shapes.FOOD, 27, 0), cheese);
        for (var member : g.members) assertEquals(member.map, 1);
        assertFalse(g.travelTo(WorldMap.GARGOYLE, -1, 0, 0));
        assertEquals(g.worldMap, WorldMap.DUNGEONS_1);
        assertTrue(g.travelTo(WorldMap.DUNGEONS_2, 150, 87, 0));
        assertTrue(g.travelTo(WorldMap.GARGOYLE, 376, 408, 3));
        assertEquals(g.avatar.z, 3);
        assertTrue(g.travelTo(WorldMap.BRITANNIA, 935, 1071, 0));
        assertSame(g.regions, home);
        assertTrue(g.chunkAt(935, 1071).objects.contains(item));
        assertNotNull(g.npcs.get(148).currentChunk);
        var exit = g.chunkAt(1543, 276).objects.stream()
                .filter(o -> o.x == 1543 && o.y == 276 && o.egg != null && o.egg.type() == 11)
                .findFirst().orElseThrow();
        assertTrue(g.eggs.teleport(exit));
        assertEquals(g.worldMap, WorldMap.DUNGEONS_1);
        assertTrue(Math.abs(g.avatar.x - 1848) <= 8 && Math.abs(g.avatar.y - 1444) <= 8);
    }

    @Test
    public void oneShotUsecodeOnlyRunsOnEntry() throws IOException {
        var g = castle();
        var pad = put(g, 275, 936, 1071, 0);
        pad.egg = new EggData(0x145, 100, 0, 3039);
        var movement = new Movement(g);
        assertTrue(movement.move(1, 0));
        assertTrue(g.usecode.flag(Usecode.TOLD_ABOUT_CUBE));
        g.usecode.clearFlag(Usecode.TOLD_ABOUT_CUBE);
        assertTrue(movement.move(-1, 0));
        assertTrue(movement.move(1, 0));
        assertFalse(g.usecode.flag(Usecode.TOLD_ABOUT_CUBE));
    }

    @Test
    public void stackedFloorsAndAnimatedInterior() throws IOException {
        var g = castle();
        int[] pixels = new int[WIDTH * HEIGHT];
        g.renderer.render(pixels, false);
        assertEquals(g.renderer.visibility.getCutoffLift(), 10);
        int before = Arrays.hashCode(pixels);
        g.renderer.advance(.25f);
        g.renderer.render(pixels, false);
        assertNotEquals(Arrays.hashCode(pixels), before);
        var floor = put(g, 1014, 935, 1071, 5);
        g.collision.index(floor);
        assertEquals(g.collision.landing(g.avatar, 935, 1071, 0), 0);
        assertEquals(g.collision.landing(g.avatar, 935, 1071, 6), 6);
        floor.hidden = true;
        g.collision.remove(floor);
        assertEquals(g.collision.landing(g.avatar, 935, 1071, 6), -1);
    }

    private void choose(Usecode.Session session, String... answers) {
        for (String answer : answers) {
            while (session.choices().isEmpty() && session.advance()) {}
            assertTrue(session.choices().contains(answer), answer + " in " + session.choices());
            session.choose(answer);
        }
    }

    private Usecode.Session talk(GameData game, int id) {
        var npc = game.npcs.get(id);
        assertNotNull(npc.currentChunk, npc.name);
        assertTrue(game.teleport(npc.x, npc.y), npc.name);
        assertTrue(new Movement(game).walkTo(npc.x, npc.y, 3), npc.name);
        return game.usecode.interact(npc, game.simulation.gameMinutes());
    }

    @Test
    public void compassionQuestFromCoveToMoonstone() throws IOException {
        var g = castle();
        int xp = g.avatar.experience, karma = g.npcs.get(246).experience;
        var gertan = talk(g, 78);
        choose(gertan, "battle", "slay", "magic");
        assertTrue(gertan.text().contains("moonstone"));
        assertFalse(talk(g, 30).choices().contains("compassion"));
        assertFalse(talk(g, 24).choices().contains("rune"));
        assertFalse(talk(g, 37).choices().contains("rune"));
        choose(talk(g, 43), "name", "rune", "Conservatory");
        choose(talk(g, 43), "rune");
        choose(talk(g, 39), "compassion", "rune", "Ariana");
        choose(talk(g, 24), "rune", "Yes", "Yes");
        choose(talk(g, 37), "rune");
        choose(talk(g, 24), "Yes");
        assertFalse(g.usecode.flag(Usecode.ASKED_PARENTS_PERMISSION));
        assertEquals(g.npcs.get(246).experience, karma);
        var rune = g.inventory.find(g.avatar, Shapes.RUNE, Usecode.COMPASSION, -1);
        assertNotNull(rune);
        var actions = new ItemInteraction(g);
        assertEquals(actions.action(g.inventory, rune, false, false), ItemInteraction.Action.RUNE);
        assertTrue(g.teleport(1552, 1119));
        var shrine = g.chunkAt(1552, 1119);
        var stone = shrine.objects.stream().filter(o -> o.shapeIndex == Shapes.MOONSTONE).findFirst().orElseThrow();
        var field = g.inventory.protectingField(stone);
        assertNotNull(field);
        assertFalse(g.inventory.transfer(stone, g.avatar, null).isEmpty());
        assertFalse(g.inventory.drop(stone, g.avatar.x, g.avatar.y).isEmpty());
        assertNotNull(g.usecode.runeError(rune, stone));
        assertNull(g.usecode.runeError(rune, field));
        var unknown = new Usecode.Shrine(g, rune, field);
        assertEquals(unknown.choices().size(), 3);
        assertFalse(unknown.choices().contains("Mu"));
        choose(unknown, unknown.choices().get(0));
        assertFalse(field.hidden);
        choose(talk(g, 39), "compassion", "mantra");
        choose(talk(g, 30), "compassion", "mantra");
        assertEquals(g.avatar.experience, xp + 40);
        assertNotNull(g.usecode.runeError(rune, field));
        assertTrue(g.teleport(1552, 1119));
        int[] pixels = new int[WIDTH * HEIGHT];
        g.renderer.render(pixels, false);
        boolean selectable = false;
        for (int y = 140; y < 240; y++) for (int x = 140; x < 240; x++) {
            if (g.renderer.pickField(x, y) == field) selectable = true;
        }
        assertTrue(selectable);
        var attempt = new Usecode.Shrine(g, rune, field);
        choose(attempt, attempt.choices().stream().filter(s -> !s.equals("Mu")).findFirst().orElseThrow());
        assertFalse(rune.hidden);
        assertFalse(field.hidden);
        choose(new Usecode.Shrine(g, rune, field), "Mu", "No");
        assertTrue(g.usecode.flag(Usecode.COMPASSION_FREED));
        assertTrue(field.hidden);
        assertTrue(rune.hidden);
        assertNotNull(g.usecode.runeError(rune, field));
        assertEquals(g.avatar.experience, xp + 140);
        g.renderer.render(pixels, false);
        boolean visible = false;
        for (int y = 140; y < 240; y++) for (int x = 140; x < 240; x++) {
            if (g.renderer.pick(x, y) == stone) visible = true;
        }
        assertTrue(visible);
        assertEquals(g.inventory.transfer(stone, g.avatar, null), "");
        assertTrue(g.inventory.carried(stone));
        choose(talk(g, 24), "rune");
        assertNull(g.inventory.find(g.avatar, Shapes.RUNE, Usecode.COMPASSION, -1));
    }

    @Test
    public void approachingFromCompassionLandmarkAllowsDirectPickup() throws IOException {
        var g = castle();
        var rune = g.inventory.giveOnce(g.avatar, Shapes.RUNE, Usecode.COMPASSION, 0);
        g.usecode.setFlag(Usecode.LEARNED_MANTRA_COMPASSION);
        assertTrue(g.teleport(1554, 1141));
        var movement = new Movement(g);
        assertTrue(movement.walkTo(1552, 1119, 2));
        for (Direction d; (d = movement.nextStep()) != null;) assertTrue(movement.move(d.dx, d.dy));
        g.renderer.render(new int[WIDTH * HEIGHT], false);
        ObjectEntry field = null;
        for (int y = 130; y < 240 && field == null; y++) {
            for (int x = 130; x < 240 && field == null; x++) field = g.renderer.pickField(x, y);
        }
        assertNotNull(field);
        assertNull(g.usecode.runeError(rune, field));
        choose(new Usecode.Shrine(g, rune, field), "Mu", "Yes");
        assertNotNull(g.inventory.find(g.avatar, Shapes.MOONSTONE, 1, -1));
        assertTrue(g.travelTo(WorldMap.DUNGEONS_1, 891, 153, 0));
        assertTrue(g.travelTo(WorldMap.BRITANNIA, 1554, 1141, 0));
        assertTrue(field.hidden);
        assertTrue(g.usecode.flag(Usecode.COMPASSION_FREED));
        assertNotNull(g.inventory.find(g.avatar, Shapes.MOONSTONE, 1, -1));
    }

    @Test
    public void arianaAllowsRefusalAndPenalizesBluffOnlyOnce() throws IOException {
        var g = castle();
        int karma = g.npcs.get(246).experience;
        choose(talk(g, 43), "job", "rune");
        choose(talk(g, 30), "compassion", "rune", "mantra");
        assertTrue(g.usecode.flag(Usecode.LEARNED_MANTRA_COMPASSION));
        choose(talk(g, 24), "rune", "Yes", "No");
        assertFalse(g.usecode.flag(Usecode.ASKEDARIANAABOUTRUNE));
        choose(talk(g, 24), "rune", "Yes", "Yes");
        choose(talk(g, 24), "No");
        assertEquals(g.npcs.get(246).experience, karma);
        choose(talk(g, 24), "Yes");
        choose(talk(g, 24), "rune");
        assertEquals(g.npcs.get(246).experience, karma - 10);
        assertNotNull(g.inventory.find(g.avatar, Shapes.RUNE, Usecode.COMPASSION, -1));
    }

    @Test
    public void castleConversationsAffectFlagsAndParty() throws IOException {
        var g = castle();
        choose(g.usecode.interact(g.npcs.get(55), 600), "job", "Lord British", "Mr. Nose");
        assertTrue(g.usecode.flag(Usecode.MR_NOSE));
        choose(g.usecode.interact(g.npcs.get(48), 600), "job");
        assertTrue(g.teleport(881, 1158));
        var mouse = g.npcs.get(6);
        g.inventory.giveOnce(g.avatar, Shapes.FOOD, 27, 0);
        choose(g.usecode.interact(mouse, 600), "help", "cheese", "Yes", "Yes", "join", "Yes");
        assertTrue(g.members.contains(mouse));
        choose(g.usecode.interact(mouse, 600), "leave", "Yes");
        assertFalse(g.members.contains(mouse));
    }

    @Test
    public void translucentPixelsUseTheBackgroundIndex() throws IOException {
        var art = new ShapeArchive();
        var frame = new Frame(3, 1, 0, 0, false);
        frame.indices[0] = (byte) 254;
        frame.indices[1] = 37;
        frame.pixels[0] = frame.pixels[1] = -1;
        int[] pixels = {55, 60, 65};
        U7MapRenderer.translucent(pixels, 0, 0, frame, art.xforms);
        assertEquals(pixels, new int[]{art.xforms[0].outputIndices[55] & 255, 37, 65});
    }

    @Test
    public void bookRewardIsGrantedOnce() throws IOException {
        var g = castle();
        g.npcs.get(6).met = true;
        int xp = g.avatar.experience;
        long gems = g.avatar.contents.stream().filter(i -> i.shapeIndex == 760).count();
        for (int i = 0; i < 2; i++) {
            g.inventory.giveOnce(g.avatar, 642, 0, 6);
            choose(g.usecode.interact(g.npcs.get(148), 600), "Sherry", "book", "Yes", "Wizard of Oz");
            assertTrue(g.usecode.flag(Usecode.FOUND_OZ_BOOK));
            assertEquals(g.avatar.experience, xp + 100);
            assertEquals(g.avatar.contents.stream().filter(o -> o.shapeIndex == 760).count(), gems + 10);
        }
        assertNotNull(g.inventory.find(g.avatar, 642, 0, 6));
    }

    @Test
    public void lycaeumPlacesBothQuestBooksOnlyOnce() throws IOException {
        var g = castle();
        assertTrue(g.travelTo(WorldMap.DUNGEONS_2, 2454, 648, 0));
        assertTrue(g.usecode.flag(Usecode.BOOKS_ARE_RANDOMIZED));
        var books = new java.util.ArrayList<ObjectEntry>();
        for (int i = 1; i <= g.objectCount(); i++) {
            var o = g.object(i);
            if (o.shapeIndex == 642 && o.currentChunk != null && Math.abs(o.x - 2454) <= 72
                    && Math.abs(o.y - 648) <= 72) books.add(o);
        }
        assertEquals(books.stream().filter(b -> b.quality == 6).count(), 1L);
        assertEquals(books.stream().filter(b -> b.quality == 29).count(), 1L);
        var initial = books.stream().map(b -> b.quality).toList();
        assertTrue(g.travelTo(WorldMap.DUNGEONS_2, 2454, 648, 0));
        assertEquals(books.stream().map(b -> b.quality).toList(), initial);
    }

    @Test
    public void failedLandingRestoresResidentsAndObjectRegistry() throws IOException {
        var g = castle();
        int count = g.objectCount();
        var resident = g.npcs.get(148);
        var home = resident.currentChunk;
        var start = g.avatar.currentChunk;
        // Load the entire destination, then fail because there is no floor at lift 27.
        assertFalse(g.travelTo(WorldMap.DUNGEONS_2, 150, 87, 27));
        assertEquals(g.worldMap, WorldMap.BRITANNIA);
        assertEquals(g.objectCount(), count);
        assertSame(g.avatar.currentChunk, start);
        assertSame(resident.currentChunk, home);
        assertEquals(java.util.Collections.frequency(home.objects, resident), 1);
        assertTrue(g.travelTo(WorldMap.DUNGEONS_2, 150, 87, 0));
    }

    @Test
    public void doorsBlockTheWholeHeightButNotTheNextStorey() {
        var terrain = new NavigationMap.Terrain();
        terrain.floors[0] = 1 | 2 | (1 << 5);
        terrain.door(0, 0, 5, new NavigationMap.Swing(0, 0, 1, 1));
        var map = new NavigationMap(new NavigationMap.Terrain[]{terrain}, true, 0);
        assertEquals(map.standing(0, 0, 1, false), -1);
        assertEquals(map.standing(0, 0, 1, true), 0);
        assertEquals(map.standing(0, 0, 5, false), 5);
    }
}
