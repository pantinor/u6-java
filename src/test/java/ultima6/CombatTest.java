package ultima6;

import java.io.IOException;
import org.testng.annotations.Test;
import static org.testng.Assert.*;
import ultima6.GameData.ObjectEntry;
import ultima6.GameData.EggData;
import static ultima6.Usecode.*;
import static ultima6.Equipment.*;

public class CombatTest {
    private GameData game() throws IOException {
        var game = GameDataLoader.load(new ShapeArchive(), WorldMap.BRITANNIA);
        game.inventory.castleStart();
        game.combat.random.setSeed(42);
        return game;
    }

    @Test
    public void throneRoomBattleResolvesThroughOrdinaryCombat() throws IOException {
        try (var g = game()) {
            // Repeat a winning encounter, including the randomized equipment rolls.
            g.combat.random.setSeed(0);
            g.eggs.arrived();
            g.combat.beginOpening();
            assertTrue(g.combat.openingBattle());
            var opponents = java.util.List.copyOf(g.combat.creatures);
            int xp = g.members.stream().mapToInt(n -> n.experience).sum();
            for (int tick = 0; tick < 150 && g.combat.openingBattle() && g.avatar.hp > 0; tick++) {
                g.simulation.update(.21f, null);
            }
            assertTrue(g.avatar.hp > 0);
            assertFalse(g.combat.openingBattle());
            assertFalse(g.combat.enabled);
            assertTrue(opponents.stream().allMatch(n -> n.hp < 0 && n.currentChunk == null));
            assertTrue(g.members.stream().mapToInt(n -> n.experience).sum() > xp);
        }
    }

    @Test
    public void recoveryDuringOpeningDoesNotDuplicatePursuers() throws IOException {
        try (var g = GameDataLoader.newGame(new ShapeArchive(), false)) {
            var pursuers = java.util.List.copyOf(g.combat.creatures);
            g.combat.resolver.damage(null, g.avatar, 127, 0);
            assertTrue(g.combat.recover());
            assertEquals(g.combat.creatures, pursuers);
            assertTrue(g.combat.threatened());
        }
    }

    @Test
    public void castleArrivalStartsOnePlayableBattlePerGame() throws IOException {
        var art = new ShapeArchive();
        try (var g = GameDataLoader.newGame(art, false)) {
            var a = g.avatar;
            var attackers = java.util.List.copyOf(g.combat.creatures);
            assertEquals(attackers.size(), 3);
            assertTrue(g.combat.enabled);
            assertTrue(g.combat.threatened());
            var bed = g.usecode.create(696, 0, a.x, a.y, a.z);
            assertEquals(new ItemInteraction(g).rest(bed), 0);
            g.usecode.remove(bed);
            assertEquals(g.simulation.gameMinutes(), 540);
            for (var n : attackers) {
                assertEquals(n.shapeIndex, 883);
                assertTrue(g.combat.hostile(n));
                assertEquals(n.schedule, NpcSimulation.IN_COMBAT);
                assertTrue(g.usecode.nearby(n, Shapes.EGG, 0).stream()
                        .anyMatch(o -> o.egg != null && o.egg.type() == 5 && o.egg.data2 == 0));
            }
            g.eggs.arrived();
            assertEquals(g.combat.creatures.size(), 3);
            g.simulation.update(.21f, null);
            assertTrue(g.combat.busy(a));
            for (var n : attackers) g.combat.resolver.damage(a, n, 127, 0);
            assertFalse(g.combat.enabled);
            assertFalse(g.combat.threatened());
            var king = g.npcs.get(148);
            assertEquals(king.schedule, NpcSimulation.SIT);
            assertNotNull(g.usecode.interact(king, g.simulation.gameMinutes()));
            int x = a.x, y = a.y, z = a.z;
            assertTrue(g.travelTo(WorldMap.GARGOYLE, 376, 408, 3));
            assertTrue(g.travelTo(WorldMap.BRITANNIA, x, y, z));
            assertFalse(g.combat.creatures.stream().anyMatch(n -> n.map == g.worldMap.id && n.shapeIndex == 883));
        }
        try (var fresh = GameDataLoader.newGame(art, false)) {
            assertEquals(fresh.combat.creatures.size(), 3);
        }
        try (var house = GameDataLoader.newGame(art, true)) {
            assertFalse(house.combat.enabled);
            assertFalse(house.combat.threatened());
        }
    }

    private ObjectEntry script(GameData game, int id) {
        var egg = new ObjectEntry(Shapes.EGG, 0);
        egg.egg = new EggData(5, 100, 0, id);
        egg.x = game.avatar.x;
        egg.y = game.avatar.y;
        egg.z = game.avatar.z;
        return egg;
    }

    @Test
    public void timedEffectsAndEquipmentUsecode() throws IOException {
        try (var g = game()) {
            var a = g.avatar;
            var enemy = g.combat.spawn(a, 528, 0, 0, true);
            g.combat.resolver.afflict(enemy, 7);
            assertTrue(g.combat.disabled(enemy));
            for (int i = 0; i < 30; i++) g.combat.resolver.tick();
            assertFalse(g.combat.disabled(enemy));
            var amulet = g.inventory.giveOnce(a, 1234, 0, 0);
            assertNull(g.inventory.unready(a.equipped(Slot.NECK)));
            assertNull(g.inventory.ready(amulet, Slot.NECK));
            g.usecode.setFlag(SUBMITTED_TO_DRAXINUSOM);
            int hp = a.hp;
            assertNotNull(g.inventory.unready(amulet));
            assertTrue(a.hp < hp);
            assertSame(a.equipped(Slot.NECK), amulet);
            var gavel = g.inventory.giveOnce(a, 675, 0, 0);
            var perch = g.usecode.create(675, 10, a.x + 1, a.y, a.z);
            g.usecode.items.target(gavel, perch);
            assertEquals(perch.frameIndex, 21);
            assertEquals(g.combat.creatures.getLast().shapeIndex, 1263);
        }
    }

    @Test
    public void placedDragonEncounter() throws IOException {
        try (var g = GameDataLoader.load(new ShapeArchive(), WorldMap.DUNGEONS_1)) {
            g.combat.random.setSeed(5);
            for (int i = 1; i <= g.objectCount(); i++) {
                var trigger = g.object(i);
                if (trigger.egg == null || trigger.egg.type() != 5 || trigger.egg.data2 != 3029) continue;
                if (!g.land(trigger.x, trigger.y, trigger.z)) continue;
                for (var egg : g.usecode.nearby(trigger, Shapes.EGG, 31)) {
                    if (egg.egg == null || egg.egg.type() != 1 || (egg.egg.data2 & 1023) != 504) continue;
                    if (!g.combat.hatch(egg)) continue;
                    assertNotNull(g.eggs.trigger(trigger));
                    assertTrue(g.combat.creatures.stream().anyMatch(n -> n.shapeIndex == 504 && g.combat.hostile(n)));
                    return;
                }
            }
            fail("No placed dragon encounter hatched");
        }
    }

    @Test
    public void wallsBlockShotsAndBandagesRevive() throws IOException {
        try (var g = game()) {
            var a = g.avatar;
            var enemy = g.combat.spawn(a, 528, 0, 0, true);
            g.place(enemy, a.x + 4, a.y, a.z);
            var wall = g.usecode.create(357, 0, a.x + 2, a.y, 0);
            var wand = new ObjectEntry(629, 0);
            wand.quality = 1;
            a.contain(wand, Slot.HAND.id);
            assertFalse(g.combat.resolver.attack(a, enemy));
            assertEquals(wand.quality, 1);
            g.usecode.remove(wall);
            assertTrue(g.combat.resolver.attack(a, enemy));
            assertEquals(wand.quality, 0);
            assertTrue(g.renderer.advance(.05f));
            g.renderer.render(new int[GameData.WIDTH * GameData.HEIGHT], true);
            assertFalse(g.combat.resolver.attack(a, enemy));
            var patient = g.members.get(1);
            patient.hp = 0;
            var cloth = g.inventory.giveOnce(a, 827, 0, 0);
            g.usecode.items.target(cloth, patient);
            assertEquals(patient.hp, 5);
            assertTrue(cloth.hidden);
        }
    }

    @Test
    public void rollsAndReadiedMissiles() throws IOException {
        assertFalse(CombatResolver.wins(0, 30, 0));
        assertTrue(CombatResolver.wins(29, 0, 30));
        assertFalse(CombatResolver.wins(13, 15, 15));
        assertTrue(CombatResolver.wins(14, 15, 15));
        try (var g = game()) {
            var a = g.avatar;
            var enemy = g.combat.spawn(a, 528, 0, 0, true);
            assertNotNull(enemy);
            var resolver = g.combat.resolver;
            var bow = new ObjectEntry(597, 0);
            a.contain(bow, Slot.HAND.id);
            assertFalse(resolver.attack(a, enemy));
            var bolt = new ObjectEntry(723, 0);
            a.contain(bolt, Slot.QUIVER.id);
            var arrow = new ObjectEntry(558, 0);
            a.equipped(Slot.BACKPACK).contain(arrow, -1);
            assertTrue(resolver.attack(a, enemy));
            assertTrue(arrow.hidden);
            assertEquals(bolt.quantity, 1);
            assertEquals(resolver.damage(a, enemy, 40, Damage.FIRE.id), 0);
            int xp = a.experience;
            resolver.damage(a, enemy, 127, Damage.NORMAL.id);
            assertNull(enemy.currentChunk);
            assertTrue(a.experience > xp);
            assertEquals(resolver.damage(a, enemy, 127, 0), 0);
            assertTrue(g.chunkAt(enemy.x, enemy.y).objects.stream().anyMatch(o -> o.corpse && o.x == enemy.x && o.y == enemy.y));
        }
    }

    @Test
    public void eggHatchesOnceAndPartyFightsOnSimulationClock() throws IOException {
        try (var g = game()) {
            var a = g.avatar;
            var egg = script(g, 0);
            egg.egg = new EggData(1 | 0x100 | 16 | 1024, 100, 6, 528);
            g.register(egg);
            g.place(egg, a.x, a.y, a.z);
            g.eggs.moved(a.x - 2, a.y, a.z);
            g.eggs.moved(a.x - 2, a.y, a.z);
            assertEquals(g.combat.creatures.size(), 1);
            var skeleton = g.combat.creatures.getFirst();
            assertTrue(g.combat.hostile(skeleton));
            assertFalse(g.collision.passable(a, skeleton.x, skeleton.y));
            g.combat.select(skeleton);
            for (int i = 0; i < 100 && skeleton.hp > 0; i++) g.simulation.update(.21f, null);
            assertTrue(skeleton.hp <= 0);
            assertFalse(g.combat.threatened());
            assertTrue(g.combat.creatures.isEmpty());
        }
    }

    @Test
    public void scriptedAmbushesAndSubmission() throws IOException {
        try (var g = game()) {
            for (int shape : new int[]{504, 528}) {
                var enemy = g.combat.spawn(g.avatar, shape, 0, NpcSimulation.SLEEP, true);
                assertFalse(g.combat.hostile(enemy));
                assertNotNull(g.eggs.trigger(script(g, shape == 504 ? 3029 : 3007)));
                assertTrue(g.combat.hostile(enemy));
            }
            g.usecode.setFlag(SUBMITTED_TO_DRAXINUSOM);
            assertNotNull(g.eggs.trigger(script(g, 3040)));
            var gargoyle = g.combat.creatures.getLast();
            assertEquals(gargoyle.shapeIndex, 883);
            assertFalse(g.combat.hostile(gargoyle));
            assertTrue(gargoyle.hp > 0);
            g.usecode.clearFlag(SUBMITTED_TO_DRAXINUSOM);
            assertNotNull(g.eggs.trigger(script(g, 3040)));
            assertTrue(g.combat.hostile(g.combat.creatures.getLast()));
        }
    }

    @Test
    public void michaelCaptureAndBritishImmunity() throws IOException {
        try (var g = game()) {
            var michael = g.npcs.get(76);
            var british = g.npcs.get(148);
            var a = g.avatar;
            g.place(michael, a.x + 1, a.y, a.z);
            g.place(british, a.x - 1, a.y, a.z);
            assertNull(g.eggs.trigger(script(g, 3022)));
            g.members.add(g.npcs.get(101));
            g.usecode.setFlag(MARNEY_SAVED);
            assertNotNull(g.eggs.trigger(script(g, 3022)));
            var resolver = g.combat.resolver;
            resolver.damage(a, michael, 127, 0);
            assertTrue(g.usecode.flag(MICHAEL_CAPTURED));
            assertFalse(g.combat.hostile(michael));
            assertNotNull(g.eggs.trigger(script(g, 3025)));
            assertTrue(g.combat.hostile(british));
            resolver.damage(a, british, 127, 0);
            assertTrue(british.hp > 0);
            assertNotNull(g.eggs.trigger(script(g, 3026)));
            assertFalse(g.combat.hostile(british));
            assertNotEquals(british.schedule, NpcSimulation.IN_COMBAT);
        }
    }

    @Test
    public void brawlEndsAndVolcanoCanDownParty() throws IOException {
        try (var g = game()) {
            var a = g.avatar;
            assertNull(g.eggs.trigger(script(g, 3006)));
            g.simulation.advanceMinutes(720, true);
            for (int id : new int[]{59, 63}) g.place(g.npcs.get(id), a.x + id % 5, a.y, a.z);
            assertNotNull(g.eggs.trigger(script(g, 3006)));
            assertTrue(g.usecode.flag(BRAWLING));
            for (int i = 0; i < 61; i++) g.combat.tick();
            assertFalse(g.usecode.flag(BRAWLING));
            g.combat.erupt(a);
            assertEquals(a.hp, 0);
            assertTrue(g.combat.recover());
            assertEquals(a.hp, a.strength);
        }
    }
}
