package ultima6;

import java.io.IOException;
import java.util.List;
import org.testng.annotations.Test;
import static org.testng.Assert.*;
import ultima6.GameData.ObjectEntry;
import ultima6.NpcLoader.Npc;
import ultima6.UsecodeItems.Virtue;

public class ProgressionTest {
    private GameData game() throws IOException {
        var g = GameDataLoader.load(new ShapeArchive(), WorldMap.BRITANNIA);
        g.combat.random.setSeed(12);
        return g;
    }

    private ObjectEntry defeat(GameData g, Npc attacker, Npc enemy) {
        g.combat.resolver.damage(attacker, enemy, 127, Equipment.Damage.NORMAL.id);
        assertNull(enemy.currentChunk);
        return g.chunkAt(enemy.x, enemy.y).objects.stream()
                .filter(o -> o.corpse && o.x == enemy.x && o.y == enemy.y && o.deceased != null)
                .findFirst().orElseThrow();
    }

    @Test
    public void questAwardsCrossThresholdsOnceAndRespectCaps() throws IOException {
        try (var g = game()) {
            var a = g.avatar;
            assertEquals(a.level, 3);
            g.usecode.learn(Usecode.FOUND_OZ_BOOK, 30);
            g.usecode.learn(Usecode.FOUND_OZ_BOOK, 30);
            assertEquals(a.experience, 400);
            assertFalse(Progression.ready(a));
            assertFalse(Progression.advance(a, Virtue.Valor));
            assertFalse(g.progression.notice(3).contains("Ready"));
            assertEquals(g.progression.award(a, 1), 1);
            assertTrue(g.progression.notice(3).contains("Ready to meditate"));
            assertEquals(StatsDialog.advancement(a), "Visit shrine");
            assertEquals(g.progression.award(a, Integer.MAX_VALUE), Progression.MAX_XP - 401);
            assertEquals(a.level, 3);
            assertEquals(g.progression.award(a, 1), 0);
            assertEquals(g.progression.award(a, -1), 0);
            for (int level = 4; level <= 8; level++) {
                assertTrue(Progression.advance(a, Virtue.Spirituality));
                assertEquals(a.level, level);
            }
            assertFalse(Progression.advance(a, Virtue.Valor));
            assertFalse(Progression.ready(a));
            assertEquals(StatsDialog.advancement(a), "Max level");
            assertEquals(a.strength, 20);
            int karma = g.npcs.get(246).experience;
            assertEquals(g.progression.award(g.npcs.get(246), 50), 0);
            assertEquals(g.npcs.get(246).experience, karma);
        }
    }

    @Test
    public void shrineThresholdsAndBonuses() {
        var n = new Npc(0, "Avatar", 0, 0, true, 0, null);
        n.hp = 10;
        for (int threshold : new int[]{101, 201, 401, 801, 1601, 3201, 6401}) {
            n.experience = threshold - 1;
            assertFalse(Progression.advance(n, Virtue.Humility));
            n.experience++;
            assertTrue(Progression.advance(n, Virtue.Humility));
            assertFalse(Progression.ready(n));
        }
        assertEquals(n.level, 8);
        assertEquals(n.strength + n.dexterity + n.intelligence, 0);
        n.level = 1;
        assertTrue(Progression.advance(n, Virtue.Honor));
        assertEquals(n.strength, 1);
        assertEquals(n.dexterity, 0);
        assertEquals(n.intelligence, 1);
        assertTrue(Progression.advance(n, Virtue.Justice));
        assertEquals(n.strength, 1);
        assertEquals(n.dexterity, 1);
        assertEquals(n.intelligence, 2);
    }

    @Test
    public void meditationPreservesWoundsAndSpentMana() throws IOException {
        try (var g = game()) {
            var a = g.avatar;
            assertEquals(a.magic, 2 * a.intelligence);
            a.hp -= 4;
            a.mana -= 5;
            g.progression.award(a, 431);
            var session = new UsecodeItems.Meditation(g, Virtue.Honesty);
            session.advance();
            session.choose("Yes");
            session.choose(a.name);
            assertEquals(a.level, 4);
            assertEquals(a.intelligence, 18);
            assertEquals(a.magic, 36);
            assertEquals(a.mana, 31);
            assertTrue(Progression.advance(a, Virtue.Valor));
            assertEquals(a.hp, 14);
            assertEquals(a.level, 5);
            assertFalse(Progression.advance(a, Virtue.Valor));
            g.progression.award(a, 800);
            a.strength = 29;
            assertFalse(Progression.advance(a, Virtue.Valor));
            assertEquals(a.level, 5);
            assertTrue(Progression.ready(a));
            assertEquals(a.strength, 29);
            var bard = g.npcs.get(1);
            g.progression.award(bard, 100);
            assertTrue(Progression.advance(bard, Virtue.Honesty));
            assertEquals(bard.magic, bard.intelligence / 2);
            assertEquals(g.npcs.get(4).magic, 0);
        }
    }

    @Test
    public void combatCreditsOnlyTheKillerAndOnlyOnce() throws IOException {
        try (var g = game()) {
            var companion = g.npcs.get(1);
            int xp = g.avatar.experience;
            companion.experience = 390;
            var skeleton = g.combat.spawn(g.avatar, 528, 0, 0, true);
            var corpse = defeat(g, companion, skeleton);
            assertEquals(corpse.shapeIndex, 762);
            assertEquals(corpse.frameIndex, 16);
            assertEquals(companion.experience, 404);
            assertEquals(companion.level, 3);
            assertTrue(Progression.ready(companion));
            assertEquals(g.combat.resolver.damage(companion, skeleton, 127, 0), 0);
            assertEquals(companion.experience, 404);
            var rabbit = g.combat.spawn(g.avatar, 811, 0, 0, false);
            g.combat.select(rabbit);
            defeat(g, g.avatar, rabbit);
            assertEquals(g.avatar.experience, xp);
        }
    }

    @Test
    public void poisonKeepsItsSourceButEnvironmentalDeathsGiveNoXp() throws IOException {
        try (var g = game()) {
            var wolf = g.combat.spawn(g.avatar, 537, 0, 0, true);
            wolf.hp = 1;
            int xp = g.avatar.experience;
            g.combat.resolver.afflict(wolf, 8, g.avatar);
            for (int i = 0; i < 6; i++) g.combat.resolver.tick();
            assertNull(wolf.currentChunk);
            assertEquals(g.avatar.experience, xp + 11);
            var other = g.combat.spawn(g.avatar, 537, 0, 0, true);
            g.combat.resolver.damage(null, other, 127, 0);
            assertEquals(g.avatar.experience, xp + 11);
        }
    }

    @Test
    public void throneRoomLootSupportsSingleTakeSearchAndDistribution() throws IOException {
        try (var g = GameDataLoader.newGame(new ShapeArchive(), false)) {
            var n = g.combat.creatures.stream().filter(o -> CombatSystem.distance(g.avatar, o) == 1)
                    .findFirst().orElseThrow();
            var items = List.copyOf(n.contents);
            var body = defeat(g, g.avatar, n);
            assertEquals(g.avatar.experience, 396);
            assertEquals(body.frameIndex, 1);
            assertTrue(ItemNames.name(body).contains("Gargoyle"));
            var action = new ItemInteraction(g);
            assertTrue(action.actionable(body));
            assertTrue(action.examine(body).contains("search"));
            assertTrue(n.contents.isEmpty());
            for (var item : items) {
                assertSame(item.owner, body);
                assertEquals(item.inventorySlot, -1);
                assertSame(g.object(item.objectId), item);
            }
            var coins = g.inventory.loot(body, "GOLD").stream()
                    .filter(o -> o.shapeIndex == Shapes.GOLD).findFirst().orElseThrow();
            int oldGold = g.inventory.gold(g.avatar);
            assertEquals(action.action(g.inventory, coins, true, false), ItemInteraction.Action.TAKE);
            assertNull(g.inventory.take(coins));
            assertEquals(g.inventory.gold(g.avatar), oldGold + coins.quantity);
            assertFalse(g.inventory.loot(body, "gold").contains(coins));
            assertEquals(g.inventory.takeAll(body, g.members), items.size() - 1);
            assertTrue(body.contents.isEmpty());
            assertTrue(action.examine(body).contains("Empty"));
            assertEquals(g.inventory.takeAll(body, g.members), 0);
            for (var item : items) assertTrue(g.members.contains(Inventory.root(item)));
        }
    }

    @Test
    public void nestedLootRespectsSearchWeightAndReach() throws IOException {
        try (var g = game()) {
            var body = defeat(g, g.avatar, g.combat.spawn(g.avatar, 528, 0, 0, true));
            var bag = new ObjectEntry(802, 0);
            var gold = new ObjectEntry(Shapes.GOLD, 0);
            var sword = new ObjectEntry(599, 0);
            bag.contain(gold, -1);
            bag.contain(sword, -1);
            body.contain(bag, -1);
            g.register(bag);
            assertEquals(g.inventory.takeAll(body, g.members, "gold"), 1);
            assertSame(sword.owner, bag);
            assertSame(bag.owner, body);
            g.avatar.strength = 1;
            assertEquals(g.inventory.takeAll(body, List.of(g.avatar)), 0);
            var member = g.members.get(1);
            member.hp = 0;
            assertEquals(g.inventory.takeAll(body, List.of(member)), 0);
            member.hp = member.strength;
            int x = body.x, y = body.y;
            g.place(body, x + 20, y, body.z);
            assertEquals(g.inventory.takeAll(body, g.members), 0);
            g.place(body, x, y, body.z);
            assertEquals(g.inventory.takeAll(body, g.members), 1);
            assertSame(sword.owner, bag);
            assertTrue(g.members.contains(bag.owner));
            assertTrue(body.contents.isEmpty());
        }
    }

    @Test
    public void foodAndTreasureFollowCreatureData() throws IOException {
        try (var g = game()) {
            var cow = g.combat.spawn(g.avatar, 500, 0, 0, false);
            var body = defeat(g, g.avatar, cow);
            var food = g.inventory.find(body, Shapes.FOOD, 9, -1);
            assertNotNull(food);
            assertEquals(food.quantity, 5);
            var sheep = g.combat.spawn(g.avatar, 970, 0, 0, false);
            assertNotNull(g.inventory.find(sheep, Shapes.FOOD, 8, -1));
            var dragon = g.combat.spawn(g.avatar, 504, 0, 0, true);
            assertEquals(g.progression.killReward(dragon), 73);
            var dragonBody = defeat(g, g.avatar, dragon);
            assertEquals(dragonBody.shapeIndex, 778);
            assertNull(g.inventory.find(dragonBody, 857, -1, -1));
        }
    }
}
