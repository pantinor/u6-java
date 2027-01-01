package ultima6;

import java.io.IOException;
import java.nio.file.Files;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class SaveGameTest {

    @Test
    public void openingAndSlotIntegrity() throws IOException {
        var path = Files.createTempFile("opening", ".u6save");
        var art = new ShapeArchive();
        try (var g = GameDataLoader.newGame(art, false)) {
            g.avatar.name = "Paul";
            g.avatar.experience = 1234;
            g.roofs = true;
            g.usecode.mapPiecesGiven.set(3);
            g.npcs.get(148).met = true;
            g.npcs.get(148).scriptFlags.set(42);
            byte[] picture = {1, 2, 3};
            SaveGame.write(g, path, "The castle", picture);
            assertEquals(SaveGame.metadata(path).name, "The castle");
            assertEquals(SaveGame.preview(path), picture);
            try {
                SaveGame.write(g, path, "Bad", new byte[1000001]);
                fail("Oversized preview should be rejected");
            } catch (IOException expected) {
                assertEquals(SaveGame.metadata(path).name, "The castle");
            }
            try (var restored = SaveGame.load(art, path)) {
                assertEquals(restored.objectCount(), g.objectCount());
                assertEquals(restored.avatar.name, "Paul");
                assertEquals(restored.avatar.experience, 1234);
                assertTrue(restored.roofs);
                assertTrue(restored.awaitingFirstMove);
                assertTrue(restored.combat.openingBattle());
                assertEquals(restored.combat.creatures.size(), g.combat.creatures.size());
                assertTrue(restored.usecode.mapPiecesGiven.get(3));
                assertTrue(restored.npcs.get(148).met);
                assertTrue(restored.npcs.get(148).scriptFlags.get(42));
                assertSame(restored.avatar.currentChunk, restored.chunkAt(g.avatar.x, g.avatar.y));
                restored.renderer.render(new int[GameData.WIDTH * GameData.HEIGHT], true);
            }
            Files.write(path, picture);
            try (var ignored = SaveGame.load(art, path)) {
                fail("Corrupt archive should be rejected");
            } catch (IOException expected) {
                assertEquals(g.avatar.name, "Paul");
            }
        } finally {
            Files.deleteIfExists(path);
        }
    }

    @Test
    public void inactiveMapCorpseAndGateTimer() throws IOException {
        var art = new ShapeArchive();
        var path = Files.createTempFile("travel", ".u6save");
        try (var g = GameDataLoader.load(art, WorldMap.BRITANNIA)) {
            g.inventory.castleStart();
            g.simulation.startCaravan();
            var ally = g.members.get(1);
            var pack = ally.equipped(Equipment.Slot.BACKPACK);
            g.combat.resolver.damage(null, ally, 127, 0);
            assertTrue(g.travelTo(WorldMap.DUNGEONS_2, 150, 87, 0));
            assertTrue(g.travelTo(WorldMap.GARGOYLE, 376, 408, 3));
            assertTrue(g.travelTo(WorldMap.DUNGEONS_1, 891, 153, 0));
            g.simulation.advanceMinutes(60, true);
            SaveGame.write(g, path, "Dungeons", null);
            try (var loaded = SaveGame.load(art, path)) {
                assertEquals(loaded.worldMap, WorldMap.DUNGEONS_1);
                assertEquals(loaded.visited.size(), 4);
                assertEquals(loaded.npcs.get(44).timetable.size(), g.npcs.get(44).timetable.size());
                assertEquals(loaded.simulation.gameMinutes(), g.simulation.gameMinutes());
                var fallen = loaded.members.get(1);
                assertSame(loaded.object(pack.objectId).owner, fallen.body);
                assertTrue(loaded.travelTo(WorldMap.BRITANNIA, 935, 1071, 0));
                assertSame(fallen.body.currentChunk, loaded.chunkAt(fallen.body.x, fallen.body.y));
                assertSame(loaded.combat.fallen(fallen.body), fallen);
                loaded.usecode.setFlag(Usecode.ASKED_LB_ABOUT_ORB);
                assertTrue(loaded.teleport(1554, 1141));
                var orb = loaded.usecode.partyItem(Inventory.ORB, 0, 0);
                assertTrue(loaded.usecode.items.openGate(orb, loaded.avatar.x, loaded.avatar.y - 4).startsWith("Moongate"));
                loaded.usecode.update(10);
                SaveGame.write(loaded, path, "Gate", null);
            }
            try (var loaded = SaveGame.load(art, path)) {
                assertTrue(loaded.usecode.flag(Usecode.ASKED_LB_ABOUT_ORB));
                var gate = loaded.usecode.items.gate;
                assertNotNull(gate);
                loaded.usecode.update(4);
                assertFalse(gate.hidden);
                loaded.usecode.update(2);
                assertTrue(gate.hidden);
            }
        } finally {
            Files.deleteIfExists(path);
        }
    }
}
