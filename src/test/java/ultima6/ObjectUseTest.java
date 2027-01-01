package ultima6;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import static org.testng.Assert.*;
import ultima6.GameData.ObjectEntry;

public class ObjectUseTest {
    private ShapeArchive art;

    @BeforeClass
    public void init() throws IOException {
        art = new ShapeArchive();
    }

    private GameData game() throws IOException {
        return GameDataLoader.load(art, WorldMap.BRITANNIA);
    }

    private ObjectEntry at(GameData g, int shape, int x, int y) {
        var o = g.chunkAt(x, y).objects.stream()
                .filter(a -> a.shapeIndex == shape && a.x == x && a.y == y).findFirst().orElseThrow();
        assertTrue(g.teleport(x+1, y));
        assertTrue(g.inventory.reachable(o), "Reach " + shape);
        assertTrue(new ItemInteraction(g).actionable(o), "Use " + shape);
        return o;
    }

    private ObjectEntry give(GameData g, int shape, int frame) {
        var item = new ObjectEntry(shape, frame);
        g.register(item);
        g.avatar.contain(item, -1);
        return item;
    }

    @Test
    public void peekRendersFourViewportsAcrossWithoutMovingTheCamera() throws IOException {
        try (var g = game()) {
            int x = g.avatar.x, y = g.avatar.y;
            assertEquals(AreaPeek.TILES, 192);
            var normal = new int[GameData.WIDTH * GameData.HEIGHT];
            g.renderer.render(normal, false);
            var peek = new AreaPeek(g, 0, 0);
            var edge = peek.capture(0);
            assertEquals(edge[0], 0x000000ff);
            assertEquals(edge[edge.length / 2], 0x000000ff);
            var town = new AreaPeek(g, 853, 1288).capture(0);
            assertEquals(town.length, 768 * 768);
            assertTrue(java.util.Arrays.stream(town).distinct().limit(50).count() >= 50);
            assertEquals(g.renderer.centerX(), x);
            assertEquals(g.renderer.centerY(), y);
            var after = new int[normal.length];
            g.renderer.render(after, false);
            assertEquals(after, normal);
        }
    }

    @Test
    public void museumFountain() throws IOException {
        try (var g = game()) {
            var fountain = at(g,1258,853,1288);
            g.renderer.render(new int[384*384], false);
            boolean picked = false;
            for (int y=138; y<210 && !picked; y++) for (int x=156; x<211; x++)
                if (g.renderer.pick(x,y) == fountain) picked = true;
            assertTrue(picked);
            int before = g.objectCount();
            assertEquals(g.objectUse.wish(fountain,"gold"), "Failed.");
            g.combat.random.setSeed(0);
            assertEquals(g.objectUse.wish(fountain," Food "), "No effect.");
            assertEquals(g.objectCount(),before);
            g.avatar.strength = 100;
            for (String word : new String[]{"FOOD","Mutton"," wine","fruit","mead"}) {
                g.combat.random.setSeed(4096);
                assertEquals(g.objectUse.wish(fountain,word),"You got food!");
                var reward = g.object(g.objectCount());
                assertSame(Inventory.root(reward),g.avatar);
                assertEquals(reward.frameIndex,14);
                assertEquals(ItemNames.name(reward),"meat");
            }
            g.avatar.strength = 0;
            g.combat.random.setSeed(4096);
            assertTrue(g.objectUse.wish(fountain,"food").contains("cannot carry"));
            assertEquals(g.objectCount(),before+5);
        }
    }

    @Test
    public void potionColorsAndExpiry() throws IOException {
        try (var g = game()) {
            var n = g.members.get(1);
            var click = new ItemInteraction(g);
            for (int frame : new int[]{1,3,2,4,0,5,6,7}) {
                var p = give(g,340,frame);
                assertEquals(click.action(g.inventory,p,false,false), ItemInteraction.Action.TOOL);
                g.objectUse.target(p,g.npcs.get(148),0,0);
                assertFalse(p.hidden);
                n.hp = 2;
                g.objectUse.target(p,n,0,0);
                assertTrue(p.hidden);
                switch (frame) {
                    case 1 -> assertTrue(n.hp > 2);
                    case 2 -> assertFalse(n.scriptFlags.get(8));
                    case 3 -> assertTrue(n.scriptFlags.get(8));
                    case 4 -> assertTrue(n.scriptFlags.get(1));
                    case 0 -> assertFalse(n.scriptFlags.get(1));
                    case 5 -> assertTrue(n.scriptFlags.get(9));
                    case 6 -> assertTrue(n.scriptFlags.get(10));
                    case 7 -> assertTrue(ObjectUse.invisible(n));
                }
            }
            for (int i=0; i<30; i++) g.combat.resolver.tick();
            assertFalse(ObjectUse.invisible(n));
            assertFalse(n.scriptFlags.get(9));
            assertFalse(n.scriptFlags.get(10));
        }
    }

    @Test
    public void castleCranksAndReturnJourney() throws IOException {
        try (var g = game()) {
            var winch = at(g,950,924,1196);
            assertFalse(g.collision.passable(934,1207));
            assertTrue(g.objectUse.use(winch).contains("lowers"));
            assertTrue(g.collision.passable(934,1207));
            assertTrue(g.objectUse.use(winch).contains("rises"));
            assertFalse(g.collision.passable(934,1207));
            var east = at(g,950,946,1196);
            assertTrue(g.objectUse.use(east).contains("portcullis"));
            assertTrue(g.collision.passable(936,1198));
            assertTrue(g.travelTo(WorldMap.DUNGEONS_1,367,1534,0));
            var rope = at(g,705,367,1534);
            assertTrue(g.objectUse.use(rope).contains("climb"));
            // This link is a different dungeon on the same atlas.
            assertEquals(g.worldMap,WorldMap.DUNGEONS_1);
            assertEquals(g.avatar.x,1209);
            assertEquals(g.avatar.y,2790);
        }
    }

    @Test
    public void legacyWorldWithoutTravelState() throws IOException {
        try (var g = game()) {
            var bytes = new ByteArrayOutputStream();
            WorldSave.write(g, new DataOutputStream(bytes));
            // Version 1 ends before the vehicle, wind and eight moonstone references.
            var legacy = new ByteArrayInputStream(bytes.toByteArray(), 0, bytes.size() - 10 * Integer.BYTES);
            try (var loaded = WorldSave.read(art, new DataInputStream(legacy), 1)) {
                assertEquals(legacy.available(), 0);
                assertEquals(loaded.avatar.x, g.avatar.x);
                assertFalse(loaded.travel.aboard());
                assertNull(loaded.travel.activeGate());
            }
        }
    }

    @Test
    public void travelAndSave() throws IOException {
        var path = Files.createTempFile("flight",".u6save");
        try (var g = game()) {
            var raft = at(g,1241,547,1203);
            int total = g.objectCount();
            assertTrue(g.objectUse.use(raft).contains("raft"));
            assertTrue(g.travel.aboard());
            assertTrue(g.travel.disembark().contains("disembarks"));
            assertEquals(g.objectCount(),total);
            assertTrue(g.teleport(1554,1141));
            var packed = give(g,1232,0);
            assertTrue(g.objectUse.use(packed).contains("balloon"));
            assertTrue(new Movement(g).move(1,0));
            assertFalse(g.travelTo(WorldMap.GARGOYLE,376,408,3));
            SaveGame.write(g,path,"Flight",null);
            try (var restored = SaveGame.load(art,path)) {
                assertTrue(restored.travel.flying());
                assertTrue(restored.travel.using(restored.object(packed.objectId)));
                assertEquals(restored.avatar.x,g.avatar.x);
                assertTrue(restored.travel.disembark().contains("disembarks"));
                assertFalse(restored.usecode.flag(Usecode.BALLOON_IS_FLYING));
            }
        } finally {
            Files.deleteIfExists(path);
        }
    }

    @Test
    public void householdAndEquipment() throws IOException {
        try (var g = game()) {
            var bucket = give(g,810,0);
            assertTrue(g.objectUse.use(at(g,470,478,466)).contains("water"));
            assertEquals(bucket.frameIndex,1);
            g.objectUse.use(bucket);
            assertEquals(bucket.frameIndex,0);
            bucket.frameIndex=7;
            assertTrue(g.objectUse.use(at(g,863,979,1072)).contains("butter"));
            assertEquals(bucket.frameIndex,0);
            assertNotNull(g.usecode.partyItem(377,25,-1));
            var jar = give(g,681,0);
            assertTrue(g.objectUse.use(at(g,1185,1754,284)).contains("honey"));
            assertEquals(jar.frameIndex,8);
            var ring = give(g,296,0);
            assertNull(g.inventory.ready(ring,Equipment.Slot.FINGER));
            assertTrue(ObjectUse.invisible(g.avatar));
            assertNull(g.inventory.unready(ring));
            assertFalse(ObjectUse.invisible(g.avatar));
            var cloak = give(g,1247,0);
            assertNull(g.inventory.unready(g.avatar.equipped(Equipment.Slot.NECK)));
            assertNull(g.inventory.ready(cloak,Equipment.Slot.CLOAK));
            assertTrue(g.objectUse.storm());
            assertNull(g.inventory.unready(cloak));
            assertFalse(g.objectUse.storm());
        }
    }

    @Test
    public void locksAndSecretWalls() throws IOException {
        try (var g = game()) {
            var door = g.usecode.create(270,2,g.avatar.x+1,g.avatar.y,0);
            door.quality = 74;
            var key = give(g,641,0);
            var pick = give(g,627,0);
            assertTrue(g.objectUse.target(key,door,0,0).contains("does not fit"));
            assertTrue(g.objectUse.target(pick,door,0,0).contains("requires"));
            key.quality = 74;
            assertEquals(g.objectUse.target(key,door,0,0),"Unlocked.");
            assertEquals(door.frameIndex,0);
            assertEquals(g.objectUse.target(key,door,0,0),"Locked.");
            door.quality = 0;
            g.avatar.dexterity = 30;
            assertEquals(g.objectUse.target(pick,door,0,0),"Unlocked.");
            g.avatar.dexterity = 0;
            assertTrue(g.objectUse.target(pick,door,0,0).contains("broke"));
            assertTrue(pick.hidden);
            var wall = at(g,845,651,509);
            assertTrue(g.teleport(651,511));
            assertTrue(g.objectUse.use(wall).contains("opened"));
            assertEquals(wall.shapeIndex,828);
            assertFalse(ObjectUse.fixture(new ObjectEntry(828,20)));
        }
    }

    @Test
    public void delayedEffectsSurviveSaves() throws IOException {
        var path = Files.createTempFile("fuse",".u6save");
        try (var g = game()) {
            var bell = at(g,1136,1130,1241);
            assertTrue(g.objectUse.use(bell).contains("rings"));
            assertEquals(bell.frameIndex,9);
            g.usecode.update(1);
            assertEquals(bell.frameIndex,8);
            var keg = g.usecode.create(704,0,g.avatar.x+1,g.avatar.y,0);
            assertTrue(g.objectUse.use(keg).contains("lit"));
            assertFalse(g.inventory.movable(keg));
            g.usecode.update(2);
            SaveGame.write(g,path,"Fuse",null);
            try (var loaded = SaveGame.load(art,path)) {
                var k = loaded.object(keg.objectId);
                assertFalse(k.hidden);
                loaded.usecode.update(1.1f);
                assertTrue(k.hidden);
                assertNull(k.currentChunk);
                assertFalse(loaded.usecode.update(3));
            }
        } finally {
            Files.deleteIfExists(path);
        }
    }

    @Test
    public void gatesFollowBuriedStones() throws IOException {
        var path = Files.createTempFile("stones",".u6save");
        try (var g = game()) {
            assertTrue(g.teleport(1554,1141));
            var first = give(g,Shapes.MOONSTONE,3);
            assertTrue(g.travel.bury(first,g.avatar.x+1,g.avatar.y).contains("buried"));
            assertSame(g.travel.activeGate(),first);
            assertTrue(g.teleport(935,1071));
            var second = give(g,Shapes.MOONSTONE,4);
            assertTrue(g.travel.bury(second,g.avatar.x+1,g.avatar.y).contains("buried"));
            SaveGame.write(g,path,"Moonstones",null);
            try (var loaded = SaveGame.load(art,path)) {
                assertSame(loaded.travel.activeGate(),loaded.object(first.objectId));
                assertTrue(loaded.teleport(first.x,first.y));
                assertTrue(loaded.travel.cross());
                assertEquals(loaded.avatar.x,second.x);
                assertEquals(loaded.avatar.y,second.y);
                loaded.simulation.advanceMinutes(180,true);
                assertNotNull(loaded.travel.activeGate());
                assertNull(loaded.inventory.take(loaded.object(second.objectId)));
                assertNull(loaded.travel.activeGate());
            }
        } finally {
            Files.deleteIfExists(path);
        }
    }

    @Test
    public void scryingLeavesWorldAlone() throws IOException {
        assertEquals(ObjectUse.coordinates("12N 20W"),new int[]{733,1014});
        assertEquals(ObjectUse.coordinates("853,1288"),new int[]{853,1288});
        assertNull(ObjectUse.coordinates("4000,5"));
        try (var g=game()) {
            var origin = g.avatar.currentChunk;
            int[] screen = new int[384*384];
            g.renderer.look(853,1288);
            g.renderer.pan(80,0);
            g.renderer.render(screen,false);
            assertEquals(g.renderer.centerX(),893);
            assertSame(g.avatar.currentChunk,origin);
            g.renderer.endView();
            assertEquals(g.renderer.centerX(),g.avatar.x);
        }
    }
}
