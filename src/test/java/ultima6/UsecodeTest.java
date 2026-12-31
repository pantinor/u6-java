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

    private Session talk(GameData g, int id, String... topics) {
        var s = g.usecode.interact(g.npcs.get(id), 600);
        assertNotNull(s, "NPC " + id);
        for (var topic : topics) {
            while (s.choices().isEmpty() && s.advance()) { }
            assertTrue(s.choices().contains(topic), id + " " + topic + " " + s.choices());
            assertTrue(s.choose(topic), id + " " + topic);
        }
        return s;
    }

    private GameData.ObjectEntry pickup(GameData g, WorldMap map, int x, int y, int z, int shape, int frame) {
        assertTrue(g.travelTo(map, x, y, z));
        var object = g.chunkAt(x, y).objects.stream().filter(o -> o.x == x && o.y == y)
                .map(o -> o.shapeIndex == shape && o.frameIndex == frame ? o : g.inventory.find(o, shape, frame, -1))
                .filter(java.util.Objects::nonNull).findFirst().orElseThrow();
        assertEquals(g.inventory.transfer(object, g.avatar, null), "");
        return object;
    }

    @Test
    public void papaAcceptsLocalFlounderAndTroutOnce() throws IOException {
        for (int frame : new int[]{13, ShapeInfo.getMonsterFood(509)}) {
            try (var g = game()) {
                var meal = g.inventory.giveOnce(g.avatar, Shapes.FOOD, 30, 0);
                talk(g, 107, "cube");
                assertNull(g.usecode.partyItem(641, 15, 11));
                var fish = frame == 13
                        ? pickup(g, WorldMap.BRITANNIA, 1828, 914, 0, Shapes.FOOD, frame)
                        : g.inventory.giveOnce(g.members.get(1), Shapes.FOOD, frame, 0);
                assertTrue(g.teleport(1859, 937));
                talk(g, 107, frame == 13 ? "cube" : "fish");
                assertTrue(fish.hidden);
                assertFalse(meal.hidden);
                var key = g.usecode.partyItem(641, 15, 11);
                assertNotNull(key);
                var another = g.inventory.giveOnce(g.avatar, Shapes.FOOD, 31, 0);
                talk(g, 107, "cube");
                assertFalse(another.hidden);
                assertSame(g.usecode.partyItem(641, 15, 11), key);
            }
        }
    }

    @Test
    public void earnRunesAndMantrasThroughConversationsAndMapObjects() throws IOException {
        try (var g = game()) {
            talk(g, 43, "job", "rune");
            talk(g, 39, "compassion", "mantra");
            talk(g, 24, "rune", "Yes", "Yes");
            talk(g, 37, "rune");
            talk(g, 24, "Yes");
            talk(g, 63, "mantra", "rune");
            talk(g, 68, "rune");
            talk(g, 18, "mantra");
            talk(g, 81, "mantra");
            talk(g, 156, "rune");
            talk(g, 150, "Beyvin", "mantra", "Yes");
            int xp = g.avatar.experience;
            talk(g, 150, "mantra");
            assertEquals(g.avatar.experience, xp);
            talk(g, 136, "mantra");
            talk(g, 134, "rune", "Antonio");
            assertNull(g.usecode.partyItem(Shapes.RUNE, 2, -1));
            talk(g, 134, "rune", "Conor");
            talk(g, 89, "mantra");
            talk(g, 88, "guild");
            assertFalse(g.usecode.flag(JOINED_ARTISANS_GUILD));
            talk(g, 116, "yew log", "Yes");
            talk(g, 91, "boards", "Yes");
            talk(g, 8, "panpipes", "Yes");
            talk(g, 87, "Stones");
            talk(g, 88, "guild", "Yes");
            assertTrue(g.usecode.flag(JOINED_ARTISANS_GUILD));
            assertEquals(g.members.stream().mapToInt(g.inventory::gold).sum(), 95);
            pickup(g, WorldMap.BRITANNIA, 717, 492, 0, Shapes.RUNE, 1);
            pickup(g, WorldMap.BRITANNIA, 1208, 2279, 2, Shapes.RUNE, 6);
            pickup(g, WorldMap.BRITANNIA, 396, 2556, 0, Shapes.RUNE, 4);
            pickup(g, WorldMap.BRITANNIA, 195, 1496, 0, Shapes.RUNE, 3);
            Books.read(g, pickup(g, WorldMap.BRITANNIA, 195, 1496, 0, 1171, 13));
            pickup(g, WorldMap.DUNGEONS_1, 2344, 2953, 1, Shapes.RUNE, 7);
            var cube = pickup(g, WorldMap.DUNGEONS_1, 1319, 1170, 2, 1255, 0);
            for (var v : UsecodeItems.Virtue.values()) {
                assertTrue(g.usecode.flag(v.learned), v.name());
                assertNotNull(g.usecode.partyItem(Shapes.RUNE, v.rune, -1), v.name());
            }
            freeShrines(g, cube);
            obtainLenses(g);
            seekCodex(g);
            assertTrue(g.travelTo(WorldMap.BRITANNIA, 2804, 2592, 1));
            for (int frame = 0; frame <= 1; frame++) {
                int x = frame == 0 ? 2804 : 2812;
                assertTrue(g.teleport(x, 2592));
                assertEquals(g.inventory.drop(g.usecode.partyItem(726, frame, -1), x, 2590), "");
            }
            assertTrue(g.teleport(2807, 2594));
            assertEquals(g.inventory.drop(cube, 2807, 2592), "");
            var codex = g.usecode.nearest(cube, 1102, 4);
            assertNotNull(codex);
            assertEquals(g.usecode.items.activateCube(cube), "");
            assertTrue(g.usecode.pendingConversation.choose("No"));
            assertFalse(codex.hidden);
            assertEquals(g.usecode.items.activateCube(cube), "");
            assertTrue(g.usecode.pendingConversation.choose("Yes"));
            assertTrue(codex.hidden);
            assertFalse(g.usecode.items.activateCube(cube).isEmpty());
        }
    }

    @Test
    public void failedTradesAndDeclinedOffersPreserveInventory() throws IOException {
        try (var g = game()) {
            talk(g, 116, "yew log", "No");
            assertTrue(talk(g, 91, "boards").text().contains("yew log"));
            assertNull(g.usecode.partyItem(1169, -1, -1));
            talk(g, 156, "house", "Yes");
            assertFalse(g.usecode.flag(MOONGLOW_HOUSE_CLEAN));
            assertEquals(g.members.stream().mapToInt(g.inventory::gold).sum(), 110);
            talk(g, 19, "Boskin");
            talk(g, 18, "Boskin");
            talk(g, 19, "Boskin");
            assertNull(g.usecode.partyItem(797, -1, 52));
            assertNotNull(g.usecode.partyItem(641, 18, 45));
        }
    }

    private void obtainLenses(GameData g) {
        talk(g, 110, "Gargish");
        Books.read(g, g.usecode.partyItem(797, -1, 54));
        talk(g, 197, "submission");
        talk(g, 180, "submit", "Yes");
        var amulet = g.usecode.partyItem(1234, 0, -1);
        assertNull(g.inventory.unready(g.avatar.equipped(Equipment.Slot.NECK)));
        assertEquals(g.inventory.transfer(amulet, g.avatar, Equipment.Slot.NECK), "");
        talk(g, 182, "Codex");
        assertTrue(g.usecode.flag(START_CODEX_QUEST));
        var broken = pickup(g, WorldMap.GARGOYLE, 1558, 1624, 2, 726, 34);
        talk(g, 188, "lens");
        assertEquals(broken.frameIndex, 1);
        talk(g, 151, "lens");
        assertNotNull(g.usecode.partyItem(726, 0, -1));
        assertNotNull(g.usecode.partyItem(726, 1, -1));
    }

    private void seekCodex(GameData g) {
        var state = g.usecode;
        assertTrue(g.teleport(1578, 1179));
        var altar = state.nearest(g.avatar, 1239, 3);
        var start = state.items.meditate(altar);
        assertTrue(start.choose("Codex"));
        assertTrue(start.choose("both races"));
        int[][] places = {{377,294}, {888,330}, {1704,347}};
        for (int index = 0; index < places.length; index++) {
            int[] place = places[index];
            assertTrue(g.teleport(place[0], place[1] + 1));
            var statue = state.nearest(g.avatar, 906, 3);
            var lesson = state.items.meditate(statue);
            assertTrue(lesson.choose("job"));
            assertTrue(lesson.choose(java.util.List.of("Control", "Passion", "Diligence").get(index)));
        }
        assertTrue(g.teleport(1578, 1179));
        var finish = state.items.meditate(altar);
        assertTrue(finish.choose("Yes"));
        assertTrue(finish.choose("un-or-us"));
        assertTrue(state.flag(FINAL_QUEST_GIVEN));
    }

    @Test
    public void gatherEvidenceAndCompleteTheDocksConversation() throws IOException {
        try (var g = game()) {
            talk(g, 147, "ghost");
            talk(g, 50, "murder");
            assertTrue(g.usecode.flag(STARTED_INVESTIGATION));
            talk(g, 76, "debt");
            Books.read(g, g.usecode.partyItem(797, -1, 62));
            assertTrue(g.usecode.flag(READ_MICHAELS_SCROLL));
            g.simulation.advanceMinutes(12 * 60, false);
            assertTrue(g.teleport(134, 1477));
            var timer = g.usecode.nearby(g.avatar, Shapes.EGG, 2).stream()
                    .filter(e -> e.egg != null && e.egg.data2 == 3016).findFirst().orElseThrow();
            g.eggs.trigger(timer);
            assertTrue(g.usecode.flag(MICHAEL_AT_DOCKS));
            var docks = g.usecode.nearby(g.avatar, Shapes.EGG, 16).stream()
                    .filter(e -> e.egg != null && e.egg.data2 == 3013).findFirst().orElseThrow();
            g.eggs.trigger(docks);
            assertNotNull(g.usecode.pendingConversation);
            g.usecode.pendingConversation.choose("wait!");
            g.usecode.pendingConversation.choose("Michael killed Quenton");
            talk(g, 50, "murder");
            assertTrue(g.usecode.flag(QUENTON_MURDER_SOLVED));
        }
    }

    @Test
    public void conversationCoverageAndRecruitment() throws IOException {
        try (var g = game()) {
            var portraits = new java.util.BitSet();
            for (var member : g.members) portraits.set(member.id);
            for (var virtue : UsecodeItems.Virtue.values()) portraits.set(virtue.face);
            portraits.set(163, 166); // Principle statues
            portraits.set(247); // Singularity
            int count = 0;
            for (var n : g.npcs) {
                var s = g.usecode.interact(n, 600);
                if (s == null) continue;
                portraits.set(s.speaker.id);
                assertNotNull(s.text(), n.name);
                assertTrue(s.choices().size() <= 9, n.name);
                count++;
            }
            assertTrue(count >= 195, "NPCs with a greeting: " + count);
            var faces = GameAssets.flex("faces.vga");
            assertEquals(faces.count, portraits.length());
            for (int id = 0; id < faces.count; id++) {
                var shape = faces.member(id);
                assertEquals(shape != null, portraits.get(id), "Portrait " + id);
                if (shape == null) continue;
                assertEquals(shape.getInt(4), 8, "Expected only frame zero for portrait " + id);
                assertTrue(g.art.portrait(id).width > 0, "Cannot decode portrait " + id);
            }
            var julia = g.npcs.get(8);
            g.place(julia, g.avatar.x + 1, g.avatar.y, g.avatar.z);
            var s = talk(g, 8);
            assertTrue(s.choices().contains("panpipes"));
            assertTrue(s.choose("join"));
            assertTrue(g.members.contains(julia));
            talk(g, 8, "leave");
            assertFalse(g.members.contains(julia));
        }
    }

    @Test
    public void innsTradeAndTrainingDebitOnlyOnce() throws IOException {
        try (var g = game()) {
            talk(g, 25, "room", "Yes");
            assertNotNull(g.usecode.partyItem(641, 1, 3));
            assertFalse(talk(g, 25).choices().contains("room"));
            talk(g, 25, "return key");
            assertNull(g.usecode.partyItem(641, 1, 3));
            int skill = g.avatar.combat;
            talk(g, 236, "lesson", "Yes");
            talk(g, 236, "lesson");
            assertEquals(g.avatar.combat, skill + 1);
            assertEquals(g.members.stream().mapToInt(g.inventory::gold).sum(), 8);
            var shovel = g.inventory.giveOnce(g.avatar, 625, 0, 0);
            talk(g, 13, "shovel", "Yes");
            assertTrue(shovel.hidden);
            assertTrue(g.usecode.flag(GAVE_MOLE_SHOVEL));
        }
    }

    @Test
    public void fishingCookingAndToolTargets() throws IOException {
        try (var g = game()) {
            var items = g.usecode.items;
            var rod = pickup(g, WorldMap.BRITANNIA, 737, 222, 0, 662, 0);
            assertTrue(items.fish(rod, 737, 223).contains("Ready"));
            assertEquals(g.inventory.transfer(rod, g.avatar, Equipment.Slot.HAND), "");
            assertEquals(new ItemInteraction(g).action(g.inventory, rod, false, false), ItemInteraction.Action.TOOL);
            assertTrue(items.fish(rod, -1, 0).contains("closer"));
            for (int i = 0; i < 7; i++) g.usecode.create(509, 0, g.avatar.x + i, g.avatar.y, 0);
            assertTrue(items.fish(rod, g.avatar.x, g.avatar.y).contains("fresh fish"));
            var fresh = g.usecode.nearest(g.avatar, Shapes.FOOD, 0);
            assertEquals(fresh.frameIndex, 31);
            assertEquals(g.inventory.transfer(fresh, g.avatar, null), "");
            talk(g, 107, "cube");
            assertTrue(fresh.hidden);
            assertNotNull(g.usecode.partyItem(641, 15, 11));
            var meat = g.inventory.giveOnce(g.avatar, 1203, 0, 0);
            var pan = g.usecode.create(944, 0, g.avatar.x, g.avatar.y, g.avatar.z);
            assertTrue(items.target(meat, pan).contains("campfire"));
            assertEquals(meat.shapeIndex, 1203);
            g.usecode.create(825, 0, pan.x, pan.y, pan.z);
            assertTrue(items.target(meat, pan).contains("cooked"));
            assertEquals(meat.shapeIndex, Shapes.FOOD);
            assertEquals(meat.frameIndex, 9);
        }
    }

    @Test
    public void injuredPatientAndShipChartExchanges() throws IOException {
        try (var g = game()) {
            g.avatar.hp = g.avatar.strength - 3;
            talk(g, 79, "heal", "Avatar", "No");
            assertEquals(g.avatar.hp, g.avatar.strength - 3);
            talk(g, 79, "heal", "Avatar", "Yes");
            assertEquals(g.avatar.hp, g.avatar.strength);
            assertEquals(g.members.stream().mapToInt(g.inventory::gold).sum(), 70);
            talk(g, 222, "map");
            talk(g, 81, "pirate", "Yes");
            assertNotNull(g.usecode.partyItem(1144, 1, -1));
            talk(g, 53, "map", "Yes");
            assertNull(g.usecode.partyItem(1144, 2, -1));
            g.inventory.giveOnce(g.avatar, 760, 0, 0);
            talk(g, 92, "sell gem", "Yes");
            talk(g, 53, "map", "Yes");
            assertNotNull(g.usecode.partyItem(1144, 2, -1));
            assertEquals(g.members.stream().mapToInt(g.inventory::gold).sum(), 0);
            var shield = pickup(g, WorldMap.BRITANNIA, 854, 1932, 0, 663, 0);
            talk(g, 238, "map", "Yes");
            assertTrue(shield.hidden);
            assertNotNull(g.usecode.partyItem(1144, 5, -1));
            assertNull(g.inventory.find(g.npcs.get(238), 1144, 5, -1));
        }
    }

    @Test
    public void balloonManufactureAndGuildShield() throws IOException {
        try (var g = game()) {
            g.inventory.giveOnce(g.avatar, Shapes.GOLD, 0, 0).quantity = 500;
            g.inventory.giveOnce(g.avatar, Shapes.REAGENTS, 6, 0).quantity = 40;
            var plans = pickup(g, WorldMap.DUNGEONS_1, 2008, 2488, 0, 797, 1);
            assertEquals(plans.quality, 59);
            Books.read(g, plans);
            talk(g, 120, "silk thread", "Yes");
            talk(g, 133, "silk cloth", "Yes");
            talk(g, 119, "balloon bag", "Yes");
            talk(g, 90, "basket", "Yes");
            talk(g, 118, "rope", "Yes");
            g.inventory.giveOnce(g.avatar, 995, 0, 0);
            Books.read(g, plans);
            assertTrue(g.usecode.flag(MADE_BALLOON));
            assertNotNull(g.usecode.partyItem(1232, 0, -1));
            talk(g, 235, "Order");
            g.inventory.giveOnce(g.avatar, 760, 0, 0);
            g.inventory.giveOnce(g.avatar, 645, 0, 0);
            g.inventory.giveOnce(g.avatar, 545, 0, 0);
            talk(g, 242, "shield", "Yes");
            talk(g, 235, "Order");
            assertTrue(g.usecode.flag(JOINED_OSS));
        }
    }

    private void freeShrines(GameData g, GameData.ObjectEntry cube) {
        int[][] sites = {{1552,1119}, {431,2895}, {2848,816}, {912,111}, {2800,2848},
                {2512,511}, {944,2559}, {2456,1176}};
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
            var rune = g.usecode.partyItem(Shapes.RUNE, v.rune, -1);
            assertNull(g.usecode.runeError(rune, field), v.title);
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
            // Exercise each altar independently, including those beyond the level cap.
            g.avatar.level = 3;
            meditation.advance();
            meditation.choose("Yes");
            meditation.choose(g.avatar.name);
            assertTrue(g.usecode.flag(v.meditation), v.title);
            assertEquals(g.avatar.level, 4);
            assertEquals(g.avatar.strength, 25 + v.str);
            assertEquals(g.avatar.dexterity, 25 + v.dex);
            assertEquals(g.avatar.intelligence, 25 + v.intel);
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
