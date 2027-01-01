package ultima6;

import java.io.IOException;
import org.testng.annotations.Test;
import static org.testng.Assert.*;
import ultima6.Equipment.Slot;
import ultima6.GameData.ObjectEntry;
import ultima6.NpcLoader.Npc;

public class ResurrectionTest {
    private GameData game() throws IOException {
        var g = GameDataLoader.load(new ShapeArchive(), WorldMap.BRITANNIA);
        g.inventory.castleStart();
        return g;
    }

    private ObjectEntry kill(GameData g, Npc n) {
        var origin = n.currentChunk;
        g.combat.resolver.damage(null, n, 127, 0);
        assertNull(n.currentChunk);
        assertFalse(origin.objects.contains(n));
        assertTrue(n.contents.isEmpty());
        assertTrue(origin.objects.contains(n.body));
        assertSame(g.combat.fallen(n.body), n);
        assertEquals(n.body.bodyNpc, n.id);
        assertEquals(ItemNames.name(n.body), "Body of " + n.name);
        return n.body;
    }

    private void talk(GameData g, int id, String... options) {
        var session = g.usecode.interact(g.npcs.get(id), 600);
        for (var option : options) {
            while (session.choices().isEmpty() && session.advance()) { }
            assertTrue(session.choices().contains(option), session.choices().toString());
            assertTrue(session.choose(option));
        }
    }

    @Test
    public void britishRestoresOnlyRecoveredBodiesAndUnlootedEquipment() throws IOException {
        try (var g = game()) {
            var n = g.members.get(1);
            var pack = n.equipped(Slot.BACKPACK);
            var sword = n.equipped(Slot.HAND);
            int xp = n.experience;
            var body = kill(g, n);
            assertSame(pack.owner, body);
            assertEquals(g.inventory.transfer(sword, g.avatar, null), "");
            assertTrue(g.teleport(1360, 1247));
            talk(g, 148, "resurrect");
            assertSame(n.body, body);
            assertNull(n.currentChunk);
            assertTrue(g.teleport(body.x, body.y));
            assertEquals(g.inventory.transfer(body, g.members.get(3), null), "");
            assertTrue(g.travelTo(WorldMap.DUNGEONS_1, 891, 153, 0));
            assertNull(n.currentChunk);
            assertTrue(g.travelTo(WorldMap.BRITANNIA, 935, 1071, 0));
            talk(g, 148, "heal", "resurrect");
            assertNull(n.body);
            assertTrue(body.hidden);
            assertNull(body.owner);
            assertTrue(body.contents.isEmpty());
            assertSame(n.equipped(Slot.BACKPACK), pack);
            assertNull(n.equipped(Slot.HAND));
            assertSame(sword.owner, g.avatar);
            assertEquals(n.experience, xp);
            assertEquals(n.hp, n.strength);
            assertTrue(g.combat.present(n));
            assertNotNull(g.combat.resurrect(n, true));
            assertNotSame(kill(g, n), body);
            assertNull(g.combat.fallen(body));
        }
    }

    private int gold(GameData g) {
        return g.members.stream().mapToInt(g.inventory::gold).sum();
    }

    @Test
    public void healerChargesOnlyAfterRestoringChosenCompanion() throws IOException {
        try (var g = game()) {
            var a = g.members.get(1);
            var b = g.members.get(2);
            var body = kill(g, a);
            kill(g, b);
            g.inventory.giveOnce(g.avatar, Shapes.GOLD, 0, 0).quantity = 100;
            int before = gold(g);
            talk(g, 79, "resurrect", a.name, "No");
            assertSame(a.body, body);
            assertEquals(gold(g), before);
            assertTrue(g.teleport(1360, 1247));
            talk(g, 79, "resurrect", a.name, "Yes");
            assertSame(a.body, body);
            assertEquals(gold(g), before);
            assertTrue(g.teleport(body.x, body.y));
            int recovered = g.inventory.gold(body);
            talk(g, 79, "resurrect", a.name, "Yes");
            assertEquals(gold(g), before + recovered - 80);
            assertEquals(a.hp, a.strength);
            assertNull(a.body);
            assertNotNull(b.body);
        }
    }

    @Test
    public void healerRefusesAnUnpaidResurrectionWithoutMovingTheBody() throws IOException {
        try (var g = game()) {
            var n = g.members.get(1);
            var body = kill(g, n);
            for (var member : g.members) {
                for (var item : g.inventory.visible(member)) {
                    if (item.shapeIndex == Shapes.GOLD) g.usecode.remove(item);
                }
            }
            assertEquals(gold(g), 0);
            talk(g, 79, "resurrect", n.name, "Yes");
            assertSame(n.body, body);
            assertNotNull(body.currentChunk);
            assertNull(n.currentChunk);
            assertTrue(g.inventory.reachable(body));
            g.simulation.dismiss(n);
            assertTrue(g.members.contains(n));
        }
    }

    @Test
    public void spellNeedsTheActualBodyAndAvatarRecoveryLeavesItBehind() throws IOException {
        try (var g = game()) {
            var a = g.avatar;
            var n = g.members.get(1);
            var book = Magic.book(g);
            a.level = 8;
            book.spellbook.learn(Magic.Spell.RESURRECT.id);
            var cast = new Magic.Cast(a, book, Magic.Spell.RESURRECT);
            assertTrue(g.travelTo(WorldMap.DUNGEONS_1, 891, 153, 0));
            var body = kill(g, n);
            var bandage = g.inventory.giveOnce(a, 827, 0, 0);
            g.usecode.items.target(bandage, n);
            assertEquals(n.hp, 0);
            assertFalse(bandage.hidden);
            g.combat.resolver.damage(null, a, 127, 0);
            assertTrue(g.combat.recover());
            assertNull(n.currentChunk);
            assertSame(n.body, body);
            var fake = g.usecode.create(body.shapeIndex, body.frameIndex, a.x, a.y, a.z);
            fake.corpse = true;
            fake.bodyNpc = n.id;
            int mana = a.mana;
            var root = g.usecode.partyItem(Shapes.REAGENTS, 3, -1);
            assertFalse(cast.cast(g, fake).contains("casts"));
            assertFalse(cast.cast(g, n).contains("casts"));
            assertEquals(a.mana, mana);
            assertEquals(root.quantity, 5);
            assertTrue(g.travelTo(WorldMap.DUNGEONS_1, body.x, body.y, body.z));
            assertTrue(cast.cast(g, body).contains("casts"));
            assertEquals(a.mana, mana - 8);
            assertEquals(root.quantity, 4);
            assertEquals(n.hp, n.strength / 2);
            assertTrue(g.combat.present(n));
            assertTrue(body.hidden);
            assertNull(body.currentChunk);
        }
    }
}
