package ultima6;

import java.io.IOException;
import java.util.Arrays;
import org.testng.annotations.Test;
import ultima6.GameAssets.FlexArchive;
import static org.testng.Assert.*;

public class WorldTest {
    @Test
    public void packagedDataIncludesAllMapsAndMergedArt() throws IOException {
        String[] maps = {"britannia.dat", "dungeons1.dat", "dungeons2.dat", "gargoyle.dat"};
        int[] expected = {144, 127, 144, 30};
        assertEquals(WorldMap.values().length, maps.length);
        for (WorldMap map : WorldMap.values()) {
            assertEquals(map.archive, maps[map.id]);
            var archive = GameAssets.flex(map.archive);
            assertEquals(archive.count, 289);
            assertEquals(archive.required(0).remaining(), 73728);
            int present = 0;
            for (int region = 0; region < 144; region++) {
                assertTrue(archive.required(145 + region).hasRemaining(), map + " IREG " + region);
                var fixed = archive.member(region + 1);
                if (fixed == null) continue;
                assertEquals(new FlexArchive(fixed).count, 256);
                present++;
            }
            assertEquals(present, expected[map.id]);
        }
        assertEquals(populatedSlots("shapes.vga"), 1216);
        assertEquals(populatedSlots("faces.vga"), 212);
    }

    private static int populatedSlots(String name) throws IOException {
        FlexArchive archive = GameAssets.flex(name);
        int populated = 0;
        for (int i = 0; i < archive.count; i++) {
            if (archive.member(i) != null) populated++;
        }
        return populated;
    }

    @Test
    public void matchesDesktopLayout() {
        assertEquals(Ultima6.SCREEN_WIDTH, 1456);
        assertEquals(Ultima6.SCREEN_HEIGHT, 912);
        assertEquals(GameData.WIDTH * 2, 768);
        assertEquals(GameData.HEIGHT * 2, 768);
        var panel = GameFrame.panelBounds(Ultima6.SCREEN_WIDTH, Ultima6.SCREEN_HEIGHT,
                ConversationPanel.MAP_SCREEN_X, ConversationPanel.MAP_SCREEN_Y, Ultima6.MAP_VIEWPORT_DIM);
        assertEquals(panel, new com.badlogic.gdx.math.Rectangle(830, 80, 594, 768));
    }

    @Test
    public void clipsTransparentSpritesAtEdges() {
        GameData.Frame sprite = new GameData.Frame(2, 2, 0, 0, false);
        sprite.pixels[1] = 3;
        sprite.pixels[2] = 4;
        int[] screen = {1, 1, 1, 1};
        sprite.draw(screen, 2, -1, 0);
        sprite.draw(screen, 2, 1, -1);
        assertEquals(screen, new int[]{3, 4, 1, 1});
    }

    @Test
    public void castleFloorsNeverCoverTheAvatar() throws IOException {
        var game = GameDataLoader.newGame(new ShapeArchive(), false);
        int[] pixels = new int[GameData.WIDTH * GameData.HEIGHT];
        var avatar = game.avatar;
        assertAvatarVisible(game, pixels);
        // Isolate scenery from legitimate overlap with other actors.
        for (var member : game.members) if (member != avatar) member.hidden = true;
        for (var creature : game.combat.creatures) creature.hidden = true;
        for (int y : new int[]{1070, 1069, 1068, 1067, 1112, 1116}) {
            game.place(avatar, 935, y, game.collision.lift(935, y));
            for (int facing = 0; facing < 64; facing += 16) {
                for (int phase = 0; phase <= 2; phase++) {
                    avatar.frameIndex = facing + phase;
                    assertAvatarVisible(game, pixels);
                }
            }
        }
    }

    private static void assertAvatarVisible(GameData game, int[] pixels) {
        game.renderer.render(pixels, false);
        var avatar = game.avatar;
        var frame = game.art.frame(avatar.shapeIndex, avatar.frameIndex);
        int left = GameData.WIDTH / 2 + 4 - frame.left - avatar.z * 4;
        int top = GameData.HEIGHT / 2 + 4 - frame.above - avatar.z * 4;
        int count = 0;
        for (int i = 0; i < frame.pixels.length; i++) {
            if (frame.pixels[i] == 0) continue;
            int x = left + i % frame.width, y = top + i / frame.width;
            assertEquals(pixels[y * GameData.WIDTH + x], frame.pixels[i]);
            if (count++ == 0) assertSame(game.renderer.pick(x, y), avatar);
        }
        assertTrue(count > 0);
    }

    @Test
    public void loadsModAndWalksBothMaps() throws IOException {
        ShapeArchive art = new ShapeArchive();
        for (boolean house : new boolean[]{false, true}) {
            GameData world = GameDataLoader.newGame(art, house);
            Movement movement = new Movement(world);
            assertEquals(world.members.size(), house ? 1 : 4);
            for (NpcLoader.Npc member : world.members) {
                assertTrue(member.hp > 0 && member.strength >= member.hp);
                assertTrue(Arrays.stream(art.portrait(member.id).pixels).anyMatch(pixel -> pixel != 0), member.name);
            }
            int[] before = new int[GameData.WIDTH * GameData.HEIGHT];
            int[] after = new int[before.length];
            world.renderer.render(before, false);
            // Blonde Avatar with automatic roof cutoffs and palette transforms.
            assertEquals(Arrays.hashCode(before), house ? 817159169 : -1736288255);
            assertEquals(world.avatar.x, house ? 891 : 935);
            assertEquals(world.avatar.y, house ? 153 : 1071);
            assertTrue(movement.move(1, 0));
            world.renderer.render(after, false);
            assertFalse(Arrays.equals(before, after));
            assertTrue(movement.move(-1, 0));
            movement.stand();
            if (!house) {
                assertTrue(movement.move(1, 1));
                assertEquals(world.avatar.x, 936);
                assertEquals(world.avatar.y, 1072);
                assertEquals(Direction.SOUTH_EAST.standingFrame(), 48);
            }
            for (int i = 0; i < 144; i++) {
                world.place(world.avatar, i % 12 * 256, i / 12 * 256, 0);
                world.renderer.render(after, true);
            }
            world.place(world.avatar, 0, world.avatar.y, 0);
            assertFalse(movement.move(-1, 0));
        }
    }

    @Test
    public void introArchiveDecodesAndClipsSprites() throws IOException {
        var art = new IntroArt();
        assertEquals(Arrays.stream(art.scenes).mapToInt(scene -> scene.length).sum(), 144);
        assertEquals(art.palettes[1][62], 0x680800ff);
        assertEquals(art.palettes[3][144], 0xf43c3cff);
        assertEquals(art.palettes[7][232], 0xfc7800ff);

        var frame = new int[320 * 200];
        var gate = art.scenes[2][2];
        gate.draw(frame, art.palettes[3], 124, 70, 102);
        assertTrue(Arrays.stream(frame, 70 * 320, 102 * 320).anyMatch(pixel -> pixel != 0));
        assertTrue(Arrays.stream(frame, 102 * 320, frame.length).allMatch(pixel -> pixel == 0));

        var bolt = art.scenes[1][19];
        assertEquals(bolt.hotX(), 57);
        assertEquals(bolt.hotY(), 130);
        Arrays.fill(frame, 0);
        bolt.draw(frame, art.palettes[2], 158, 114, 200);
        assertTrue(Arrays.stream(frame, 0, 114 * 320).anyMatch(pixel -> pixel != 0));
    }

    @Test
    public void introductionPlaysThroughTheRescueAndRestartsFromTheBeginning() {
        var intro = new Intro();
        var shots = new java.util.ArrayList<Intro.Shot>();
        do {
            assertFalse(intro.page().text().isBlank());
            assertTrue(intro.page().duration() > 0);
            shots.add(intro.page().shot());
        } while (intro.advance());
        assertEquals(shots.size(), 31);
        assertEquals(shots.getFirst(), Intro.Shot.CLOCK);
        assertEquals(shots.get(11), Intro.Shot.SINK);
        assertEquals(shots.get(12), Intro.Shot.PLAIN);
        assertTrue(shots.contains(Intro.Shot.RESCUE));
        assertEquals(shots.getLast(), Intro.Shot.EMBERS);
        assertFalse(intro.advance());
        assertEquals(new Intro().page().shot(), Intro.Shot.CLOCK);
    }

    @Test
    public void castleConversations() throws IOException {
        ShapeArchive art = new ShapeArchive();
        GameData game = GameDataLoader.newGame(art, false);
        assertEquals(game.npcs.size(), 356);
        for (int id : new int[]{148, 139, 35}) {
            var npc = game.npcs.get(id);
            var path = NpcPathfinder.find(game, npc.x, npc.y, 3);
            assertTrue(art.frame(npc.shapeIndex, npc.frameIndex).width > 0);
            assertTrue(npc.currentChunk.objects.contains(npc));
            assertNotNull(path, npc.name);
            assertTrue(art.portrait(id).width > 0);
        }
        game.renderer.render(new int[GameData.WIDTH * GameData.HEIGHT], false);
        assertSame(game.renderer.pick(176, 93), game.npcs.get(148));
        Movement walker = new Movement(game);
        assertTrue(walker.walkTo(936, 1062, 3));
        for (Direction direction; (direction = walker.nextStep()) != null;) {
            assertTrue(walker.move(direction.dx, direction.dy));
        }
        assertEquals(game.avatar.y, 1065);
        assertEquals(game.collision.lift(game.avatar.x, game.avatar.y), 3);
        assertFalse(walker.walkTo(936, 1062, 0));
        var state = game.usecode;
        var british = game.npcs.get(148);
        var geoffrey = game.npcs.get(35);
        var session = state.interact(geoffrey, 540);
        assertTrue(session.advance());
        assertTrue(session.text().contains("Lord British"));
        session = state.interact(british, 540);
        assertTrue(session.text().contains("noble ruler"));
        advanceToTopics(session);
        var key = game.inventory.find(game.avatar, 641, 28, 1);
        assertNotNull(key);
        assertSame(key.owner, game.avatar.equipped(Equipment.Slot.BACKPACK));
        assertTrue(session.choices().contains("Shrine of Compassion"));
        assertFalse(session.choices().contains("orb"));
        session.choose("job");
        advanceToTopics(session);
        assertTrue(session.choices().contains("troubled times"));
        session.choose("troubled times");
        advanceToTopics(session);
        assertTrue(session.choices().contains("gargoyles"));
        game.members.get(0).hp = 1;
        session.choose("heal");
        assertEquals(game.members.get(0).hp, game.members.get(0).strength);
        assertFalse(session.choose("bye"));
        session = state.interact(geoffrey, 540);
        assertTrue(session.advance());
        assertTrue(session.text().contains("Shrine of Compassion"));
        session = state.interact(game.npcs.get(139), 540);
        advanceToTopics(session);
        assertTrue(session.choices().contains("Yes"));
        session.choose("Yes");
        assertTrue(state.flag(Usecode.ASKED_NYSTUL_ABOUT_ORB));
        session = state.interact(british, 540);
        advanceToTopics(session);
        assertTrue(session.text().contains("Good morning, Avatar"));
        assertTrue(session.choices().contains("orb"));
        session.choose("orb");
        assertTrue(state.flag(Usecode.ASKED_LB_ABOUT_ORB));
        assertSame(key, game.inventory.find(game.avatar, 641, 28, 1));
    }

    private void advanceToTopics(Usecode.Session session) {
        while (session.choices().isEmpty()) assertTrue(session.advance());
    }
}
