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
    public void travelRetainsPartyAndWorldChanges() throws IOException {
        var g = castle();
        var home = g.regions;
        var item = put(g, 642, 935, 1071, 0);
        var cheese = g.inventory.giveOnce(g.avatar, Shapes.FOOD, 27, 0);
        var pad = put(g, 275, 936, 1071, 0);
        pad.egg = new EggData(0x4b, 100, 0x301, 153 << 8 | (891 & 255));
        assertTrue(new PlayerMovement(g).move(1, 0));
        assertEquals(g.worldMap, WorldMap.DUNGEONS_1);
        assertEquals(g.avatar.x, 891);
        assertEquals(g.avatar.y, 153);
        assertNull(g.npcs.get(148).currentChunk);
        assertSame(g.inventory.find(g.avatar, Shapes.FOOD, 27, 0), cheese);
        for (var member : g.members) assertEquals(member.map, 1);
        assertFalse(g.travel.to(WorldMap.GARGOYLE, -1, 0, 0));
        assertEquals(g.worldMap, WorldMap.DUNGEONS_1);
        assertTrue(g.travel.to(WorldMap.DUNGEONS_2, 150, 87, 0));
        assertTrue(g.travel.to(WorldMap.GARGOYLE, 376, 408, 3));
        assertEquals(g.avatar.z, 3);
        assertTrue(g.travel.to(WorldMap.BRITANNIA, 935, 1071, 0));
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
        var movement = new PlayerMovement(g);
        assertTrue(movement.move(1, 0));
        assertTrue(g.usecode.flag(1036));
        g.globalFlags[1036] = 0;
        assertTrue(movement.move(-1, 0));
        assertTrue(movement.move(1, 0));
        assertFalse(g.usecode.flag(1036));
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

    @Test
    public void castleConversationsAffectFlagsAndParty() throws IOException {
        var g = castle();
        choose(g.usecode.interact(g.npcs.get(55), 600), "job", "Lord British", "Mr. Nose");
        assertTrue(g.usecode.flag(1106));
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
            assertTrue(g.usecode.flag(1193));
            assertEquals(g.avatar.experience, xp + 100);
            assertEquals(g.avatar.contents.stream().filter(o -> o.shapeIndex == 760).count(), gems + 10);
        }
        assertNotNull(g.inventory.find(g.avatar, 642, 0, 6));
    }

    @Test
    public void lycaeumPlacesBothQuestBooksOnlyOnce() throws IOException {
        var g = castle();
        assertTrue(g.travel.to(WorldMap.DUNGEONS_2, 2454, 648, 0));
        assertTrue(g.usecode.flag(1190));
        var books = new java.util.ArrayList<ObjectEntry>();
        for (int i = 1; i <= g.objectCount(); i++) {
            var o = g.object(i);
            if (o.shapeIndex == 642 && o.currentChunk != null && Math.abs(o.x - 2454) <= 72
                    && Math.abs(o.y - 648) <= 72) books.add(o);
        }
        assertEquals(books.stream().filter(b -> b.quality == 6).count(), 1L);
        assertEquals(books.stream().filter(b -> b.quality == 29).count(), 1L);
        var initial = books.stream().map(b -> b.quality).toList();
        assertTrue(g.travel.to(WorldMap.DUNGEONS_2, 2454, 648, 0));
        assertEquals(books.stream().map(b -> b.quality).toList(), initial);
    }

    @Test
    public void incompleteMapRestoresResidentsAndObjectRegistry() throws IOException {
        var save = new java.util.HashMap<>(GameAssets.initialFiles());
        assertNotNull(save.remove("map02/u7ireg02"));
        var g = GameDataLoader.load(new ShapeArchive(), WorldMap.BRITANNIA, save);
        int count = g.objectCount();
        var resident = g.npcs.get(148);
        var home = resident.currentChunk;
        var start = g.avatar.currentChunk;
        assertFalse(g.travel.to(WorldMap.DUNGEONS_2, 150, 87, 0));
        assertEquals(g.worldMap, WorldMap.BRITANNIA);
        assertEquals(g.objectCount(), count);
        assertSame(g.avatar.currentChunk, start);
        assertSame(resident.currentChunk, home);
        assertEquals(java.util.Collections.frequency(home.objects, resident), 1);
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
