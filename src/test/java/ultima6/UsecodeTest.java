package ultima6;

import java.io.IOException;
import org.testng.annotations.Test;
import static org.testng.Assert.*;
import static ultima6.Usecode.*;

public class UsecodeTest {
    private GameData game() throws IOException {
        return GameDataLoader.newGame(new ShapeArchive(), false);
    }

    @Test
    public void marneyRequiresTheLetterAtTheDocks() throws IOException {
        for (boolean proof : new boolean[]{false, true}) {
            var g = game();
            int xp = g.avatar.experience;
            g.usecode.setFlag(MICHAEL_AT_DOCKS);
            if (proof) g.inventory.giveOnce(g.avatar, 797, 0, 62);
            var session = new MarneyAtDocks(g);
            assertTrue(session.choose("wait!"));
            assertTrue(session.choose("Michael killed Quenton"));
            assertFalse(g.usecode.flag(MICHAEL_AT_DOCKS));
            assertEquals(g.usecode.flag(MARNEY_SAVED), proof);
            assertEquals(g.usecode.flag(MARNEY_GONE), !proof);
            assertEquals(g.avatar.experience, xp + (proof ? 100 : 0));
        }
    }

    @Test
    public void allShrinesReleaseTheirOwnStoneAndAllowMeditation() throws IOException {
        var g = game();
        int[][] sites = {{1552,1119}, {431,2895}, {2848,816}, {912,111}, {2800,2848},
                {2512,511}, {944,2559}, {2456,1176}};
        var cube = g.inventory.giveOnce(g.avatar, 1255, 0, 0);
        int xp = g.avatar.experience;
        for (var v : UsecodeItems.Virtue.values()) {
            int[] site = sites[v.altar];
            assertTrue(g.travelTo(v.altar == 7 ? WorldMap.DUNGEONS_1 : WorldMap.BRITANNIA, site[0], site[1], 0), v.title);
            var objects = g.chunkAt(site[0], site[1]).objects;
            var stone = objects.stream().filter(o -> o.shapeIndex == Shapes.MOONSTONE).findFirst().orElseThrow();
            var altar = objects.stream().filter(o -> o.shapeIndex == 1245).findFirst().orElseThrow();
            var field = g.inventory.protectingField(stone);
            assertEquals(stone.frameIndex, v.stone);
            assertEquals(field.quality, v.rune);
            assertNull(g.usecode.items.meditate(altar));
            var rune = g.inventory.giveOnce(g.avatar, Shapes.RUNE, v.rune, 0);
            assertNull(g.usecode.runeError(rune, field), v.title);
            g.usecode.setFlag(v.learned);
            var session = new Shrine(g, rune, field);
            assertTrue(session.choose(v.mantra));
            assertTrue(session.choose("Yes"));
            assertTrue(g.usecode.flag(v.freed));
            assertTrue(g.inventory.carried(stone), v.title);
            g.usecode.items.insert(stone, cube);
            assertTrue(stone.hidden);
            var meditation = g.usecode.items.meditate(altar);
            assertNotNull(meditation, v.title);
            g.avatar.strength = g.avatar.dexterity = g.avatar.intelligence = 25;
            g.avatar.training = 4;
            meditation.advance();
            meditation.choose("Yes");
            meditation.choose(g.avatar.name);
            assertTrue(g.usecode.flag(v.meditation), v.title);
            assertEquals(g.avatar.training, 4 - v.str - v.dex - v.intel);
        }
        assertEquals(g.avatar.experience, xp + 800);
        assertTrue(g.usecode.flag(VORTEX_CUBE_FULL));
        assertEquals(g.usecode.items.stoneCount(), 8);
        var duplicate = g.inventory.giveOnce(g.avatar, Shapes.MOONSTONE, 1, 0);
        g.usecode.items.insert(duplicate, cube);
        assertTrue(g.inventory.carried(duplicate));
    }

    @Test
    public void orbRequiresKnowledgeAndTimesOut() throws IOException {
        var g = game();
        var orb = g.usecode.partyItem(Inventory.ORB, 0, 0);
        var items = g.usecode.items;
        assertNotNull(orb);
        assertTrue(items.openGate(orb, 935, 1067).contains("Lord British"));
        assertNull(items.destination(0, 0));
        assertNull(items.destination(4, -4));
        g.usecode.setFlag(FOUND_PASSION);
        assertEquals(items.destination(4, -4).map, 3);
        g.usecode.setFlag(ASKED_LB_ABOUT_ORB);
        assertTrue(g.teleport(1554, 1141));
        int x = g.avatar.x, y = g.avatar.y;
        assertTrue(items.openGate(orb, x, y-4).startsWith("Moongate"));
        var gate = g.usecode.nearest(g.avatar, 779, 5);
        assertTrue(items.isGate(gate));
        assertFalse(g.inventory.movable(gate));
        g.usecode.update(16);
        assertTrue(gate.hidden);
        assertFalse(items.isGate(gate));
        items.openGate(orb, x, y-4);
        var movement = new Movement(g);
        for (int i=0; i<3; i++) assertTrue(movement.move(0,-1));
        assertTrue(movement.relocated);
        assertTrue(Math.abs(g.avatar.x - 935) <= 8);
        assertTrue(g.inventory.carried(orb));
    }

    @Test
    public void placementsAndTimedEventsStayOnTheirMap() throws IOException {
        var g = game();
        var state = g.usecode;
        assertTrue(g.teleport(2804,2590));
        var lens = state.create(726, 0, 2804,2590,1);
        g.eggs.objectChanged(lens);
        assertTrue(state.flag(HUMAN_LENS_PLACED));
        assertFalse(state.flag(GARG_LENS_PLACED));
        assertEquals(g.inventory.transfer(lens,g.avatar,null), "");
        assertFalse(state.flag(HUMAN_LENS_PLACED));
        state.after(1, () -> state.setFlag(HUMAN_LENS_PLACED));
        assertTrue(g.travelTo(WorldMap.DUNGEONS_1,891,153,0));
        state.update(2);
        assertFalse(state.flag(HUMAN_LENS_PLACED));
    }

    @Test
    public void singularityRequiresAllThreePrinciplesAndAwardsKarmaOnce() throws IOException {
        var g = game();
        var state = g.usecode;
        var altar = state.create(1239,0,934,1071,0);
        var first = state.items.meditate(altar);
        first.choose("Codex");
        first.choose("both races");
        assertTrue(state.flag(MET_ALTAR_SINGULARITY));
        var early = state.items.meditate(altar);
        early.choose("Yes");
        assertFalse(early.choices().contains("un-or-us"));
        int xp = g.avatar.experience;
        for (int i=0; i<3; i++) {
            var statue = state.create(906,i,939,1071,0);
            for (int j=0; j<2; j++) {
                var teacher = state.items.meditate(statue);
                teacher.choose("job");
                teacher.choose(java.util.List.of("Control","Passion","Diligence").get(i));
            }
            state.remove(statue);
        }
        assertEquals(g.avatar.experience,xp+300);
        int karma = g.npcs.get(246).experience;
        var finalQuest = state.items.meditate(altar);
        finalQuest.choose("Yes");
        finalQuest.choose("un-or-us");
        assertTrue(state.flag(FINAL_QUEST_GIVEN));
        assertEquals(g.npcs.get(246).experience,karma+10);
        assertTrue(state.items.meditate(altar).choices().isEmpty());
        assertTrue(state.items.codex().get(1).contains("convex"));
    }

    @Test
    public void scriptItemsAndQuestReading() throws IOException {
        var g = game();
        var state = g.usecode;
        var note = new GameData.ObjectEntry(797, 0);
        note.quality = 53;
        assertTrue(Books.read(g, note).get(0).contains("Drudgeworth"));
        assertTrue(state.flag(READ_LEAFLET));
        var ritual = new GameData.ObjectEntry(1251, 0);
        assertTrue(Books.read(g, ritual).get(0).contains("translation"));
        note.quality = 54;
        Books.read(g, note);
        assertTrue(Books.read(g, ritual).get(0).contains("Ritual"));
        assertTrue(state.flag(READ_BOOK_RITUAL));
        var items = state.items;
        var cloth = g.inventory.giveOnce(g.avatar,851,0,0);
        var shears = g.inventory.giveOnce(g.avatar,698,0,0);
        items.target(shears,cloth);
        assertEquals(cloth.shapeIndex,827);
        var lamp = g.inventory.giveOnce(g.avatar,1161,0,0);
        items.use(lamp);
        assertEquals(lamp.shapeIndex,1162);
        items.use(lamp);
        assertEquals(lamp.shapeIndex,1161);
        note.quality = 59;
        Books.read(g,note);
        for (int id : new int[]{1200,1220,995}) g.inventory.giveOnce(g.avatar,id,0,0);
        Books.read(g,note);
        assertFalse(state.flag(MADE_BALLOON));
        assertNotNull(state.partyItem(1200,0,-1));
        g.inventory.giveOnce(g.avatar,1134,0,0);
        Books.read(g,note);
        assertTrue(state.flag(MADE_BALLOON));
        assertNotNull(state.partyItem(1232,0,-1));
    }

    @Test
    public void draggingExposesTheUnderlyingObjectAndNeverPicksAnOwnedItem() throws IOException {
        var g = game();
        var a = g.avatar;
        var item = g.usecode.create(1161,0,a.x+2,a.y,0);
        int[] pixels = new int[GameData.WIDTH * GameData.HEIGHT];
        g.renderer.render(pixels,false);
        for (int y=130;y<240;y++) for (int x=150;x<245;x++) {
            if (g.renderer.pick(x,y)!=item) continue;
            var clicks = new ItemInteraction(g);
            assertFalse(clicks.twice(item,g.renderer,x,y));
            assertTrue(clicks.twice(item,g.renderer,x,y));
            g.renderer.dragged = item;
            assertNotSame(g.renderer.pick(x,y),item);
            g.renderer.dragged = null;
            assertSame(g.renderer.pick(x,y),item);
            assertEquals(g.inventory.transfer(item,a,null),"");
            assertNotSame(g.renderer.pick(x,y),item);
            return;
        }
        fail("No selectable pixel for the lamp");
    }

    @Test
    public void delayedBakingRechecksTheDoughAndHearth() throws IOException {
        var g = game();
        var egg = g.usecode.create(Shapes.EGG,0,935,1071,0);
        egg.egg = new GameData.EggData(0x65,100,0,1589);
        egg.hidden = true;
        g.usecode.create(831,0,935,1072,0);
        var dough = g.usecode.create(658,3,935,1071,0);
        g.eggs.objectChanged(dough);
        g.usecode.update(10);
        assertEquals(dough.shapeIndex,658);
        g.usecode.update(2);
        assertEquals(dough.shapeIndex,Shapes.FOOD);
        assertEquals(dough.frameIndex,5);
    }

    @Test
    public void caravanKeepsSevenDaysOfSchedules() throws IOException {
        var g = game();
        g.simulation.startCaravan();
        g.simulation.startCaravan();
        for (int id : new int[]{56,27,44,45,98,104}) {
            var npc = g.npcs.get(id);
            assertEquals(npc.timetable.size(), 21, npc.name);
            for (int day=0; day<7; day++) assertEquals(NpcLoader.scheduleAt(npc,day*1440).days,1<<day);
        }
    }
}
