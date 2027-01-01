package ultima6;

import java.io.IOException;
import org.testng.annotations.Test;
import static org.testng.Assert.*;
import static ultima6.Magic.Spell.*;

public class MagicTest {
    private GameData game() throws IOException {
        var g = GameDataLoader.load(new ShapeArchive(), WorldMap.BRITANNIA);
        g.inventory.castleStart();
        g.combat.random.setSeed(42);
        return g;
    }

    private Magic.Cast spell(GameData g, Magic.Spell spell) {
        return new Magic.Cast(g.avatar, Magic.book(g), spell);
    }

    @Test
    public void menuAndHealingConsumeOnlyOnSuccess() throws IOException {
        try (var g = game()) {
            var a = g.avatar;
            var book = Magic.book(g);
            assertEquals(new ItemInteraction(g).action(g.inventory, book, false, false), ItemInteraction.Action.SPELLBOOK);
            var menu = new SpellMenu(g, book);
            assertTrue(menu.choose("Circle 1"));
            assertTrue(menu.choose("Heal"));
            assertTrue(menu.text().contains("Ginseng"));
            assertFalse(menu.choose("Cast"));
            var garlic = g.usecode.partyItem(Shapes.REAGENTS, 4, -1);
            var ginseng = g.usecode.partyItem(Shapes.REAGENTS, 5, -1);
            int mana = a.mana;
            assertTrue(menu.prepared.cast(g, a).contains("no effect"));
            assertEquals(a.mana, mana);
            assertEquals(garlic.quantity, 5);
            a.hp -= 8;
            assertTrue(menu.prepared.cast(g, a).contains("casts"));
            assertEquals(a.hp, a.strength - 2);
            assertEquals(a.mana, mana - 1);
            assertEquals(garlic.quantity, 4);
            assertEquals(ginseng.quantity, 4);
            assertTrue(new SpellMenu(g, book).choices().contains("Heal"));
            assertTrue(menu.prepared.cast(g, a).contains("before casting again"));
            assertEquals(a.mana, mana - 1);
            assertEquals(garlic.quantity, 4);
            for (int i = 0; i < 5; i++) g.combat.tick();
            g.usecode.remove(ginseng);
            assertTrue(menu.prepared.cast(g, a).contains("Missing"));
            assertEquals(garlic.quantity, 4);
            g.simulation.advanceMinutes(10, false);
            assertEquals(a.mana, mana);
        }
    }

    @Test
    public void hostileTargetAndSpellKillUseCombatRules() throws IOException {
        try (var g = game()) {
            var a = g.avatar;
            var fire = spell(g, FIREBALL);
            int mana = a.mana, xp = a.experience;
            assertTrue(fire.cast(g, a).contains("hostile"));
            assertEquals(a.mana, mana);
            var enemy = g.combat.spawn(a, 528, 0, 0, true);
            enemy.hp = 1;
            String result = fire.cast(g, enemy);
            assertTrue(result.contains("casts"), result);
            assertEquals(enemy.hp, 1, "Skeletons are immune to fire");
            assertEquals(a.experience, xp);
            assertEquals(a.mana, mana - 3);
            assertTrue(g.renderer.advance(.01f));
            g.combat.resolver.afflict(enemy, 7);
            for (var n : g.members) n.attackMode = 9;
            for (int i = 0; i < 5; i++) g.combat.tick();
            assertTrue(spell(g, MAGIC_ARROW).cast(g, enemy).contains("casts"));
            assertNull(enemy.currentChunk);
            assertEquals(a.experience, xp + 14);
        }
    }

    @Test
    public void utilityAndProtectionRespectLocksAndTimers() throws IOException {
        try (var g = game()) {
            var a = g.avatar;
            var chest = g.usecode.create(522, 0, a.x, a.y, a.z);
            var unlock = spell(g, UNLOCK);
            assertTrue(unlock.cast(g, chest).contains("Choose"));
            assertEquals(chest.shapeIndex, 522);
            new ItemInteraction(g).change(chest, 1187, 0);
            assertTrue(unlock.cast(g, chest).contains("opens"));
            assertEquals(chest.shapeIndex, 800);
            for (int i = 0; i < 5; i++) g.combat.tick();
            assertTrue(spell(g, PROTECTION).cast(g, a).contains("casts"));
            assertTrue(a.scriptFlags.get(9));
            for (int i = 0; i < 30; i++) g.combat.tick();
            assertFalse(a.scriptFlags.get(9));
            assertTrue(spell(g, CREATE_FOOD).cast(g, null).contains("casts"));
            assertNotNull(g.usecode.nearest(a, Shapes.FOOD, 0));
        }
    }

    @Test
    public void lessonsRequireGoldAndAttainedLevel() throws IOException {
        try (var g = game()) {
            var a = g.avatar;
            var heal = spell(g, GREAT_HEAL);
            assertTrue(heal.cast(g, a).contains("spellbook"));
            g.inventory.giveOnce(a, Shapes.GOLD, 0, 0).quantity = 120;
            int gold = g.members.stream().mapToInt(g.inventory::gold).sum();
            var vendor = g.usecode.interact(g.npcs.get(74), 600);
            assertTrue(vendor.choose("spells"));
            assertTrue(vendor.choose("Yes"));
            assertTrue(heal.book().spellbook.knows(GREAT_HEAL.id));
            assertTrue(vendor.choose("reagents"));
            assertTrue(vendor.choose("Yes"));
            assertEquals(g.members.stream().mapToInt(g.inventory::gold).sum(), gold - 120);
            g.progression.award(a, 31);
            assertTrue(heal.cast(g, a).contains("level 4"));
            assertTrue(Progression.advance(a, UsecodeItems.Virtue.Valor));
            a.hp = 1;
            a.mana = 3;
            assertTrue(heal.cast(g, a).contains("mana"));
            a.mana++;
            assertTrue(heal.cast(g, a).contains("casts"));
            assertEquals(a.hp, a.strength);
            assertEquals(a.mana, 0);
        }
    }

    @Test
    public void advancedMagicRestoresPartyAndUsesSharedReagents() throws IOException {
        try (var g = game()) {
            var a = g.avatar;
            var ally = g.members.get(1);
            var book = Magic.book(g);
            a.level = 8;
            for (var spell : Magic.Spell.values()) book.spellbook.learn(spell.id);
            var root = g.usecode.partyItem(Shapes.REAGENTS, 3, -1);
            assertEquals(g.inventory.transfer(root, ally, null), "");
            g.combat.resolver.afflict(a, 8);
            g.combat.resolver.afflict(ally, 8);
            assertTrue(spell(g, MASS_CURE).cast(g, null).contains("casts"));
            assertFalse(a.scriptFlags.get(8));
            assertFalse(ally.scriptFlags.get(8));
            assertEquals(root.quantity, 4);
            for (int i = 0; i < 5; i++) g.combat.tick();
            assertTrue(spell(g, MASS_PROTECTION).cast(g, null).contains("casts"));
            assertTrue(ally.scriptFlags.get(9));
            for (int i = 0; i < 5; i++) g.combat.tick();
            g.combat.resolver.damage(null, ally, 127, 0);
            assertEquals(ally.hp, 0);
            assertSame(Inventory.root(root), ally.body);
            assertTrue(spell(g, RESURRECT).cast(g, ally).contains("Missing Mandrake root"));
            assertEquals(g.inventory.transfer(root, a, null), "");
            assertTrue(spell(g, RESURRECT).cast(g, ally).contains("casts"));
            assertEquals(ally.hp, ally.strength / 2);
            assertEquals(a.mana, a.magic - 21);
        }
    }

    @Test
    public void onlyAccessibleSuppliesAndTheBookOwnerCanCast() throws IOException {
        try (var g = game()) {
            var a = g.avatar;
            var locate = spell(g, LOCATE);
            var nightshade = g.usecode.partyItem(Shapes.REAGENTS, 2, -1);
            int shape = nightshade.owner.shapeIndex;
            nightshade.owner.shapeIndex = 522;
            assertTrue(locate.cast(g, null).contains("Missing"));
            nightshade.owner.shapeIndex = shape;
            var iolo = g.npcs.get(1);
            assertEquals(g.inventory.transfer(locate.book(), iolo, null), "");
            assertTrue(locate.cast(g, null).contains("spellbook"));
            assertEquals(nightshade.quantity, 5);
            assertEquals(a.mana, a.magic);
            var result = new Magic.Cast(iolo, locate.book(), LOCATE).cast(g, null);
            assertTrue(result.contains("Britannia"), result);
            assertEquals(iolo.mana, iolo.magic - 3);
            assertEquals(nightshade.quantity, 4);
        }
    }

    @Test
    public void hostileMageCastsOnCooldownAndCanHeal() throws IOException {
        try (var g = game()) {
            var mage = g.combat.spawn(g.avatar, 154, 0, 0, true);
            int mana = mage.mana;
            assertTrue(mana >= 3);
            for (var n : g.members) n.attackMode = 9;
            g.combat.tick();
            assertEquals(mage.mana, mana - 3);
            g.combat.tick();
            assertEquals(mage.mana, mana - 3);
            mage.hp = 1;
            for (int i = 0; i < 7; i++) g.combat.tick();
            assertTrue(mage.hp > 1);
            assertEquals(mage.mana, mana - 4);
            mage.mana = 0;
            assertFalse(Magic.enemyTurn(g, mage, g.avatar));
        }
    }
}
