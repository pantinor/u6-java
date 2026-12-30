package ultima6;

import java.io.IOException;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import static org.testng.Assert.*;
import ultima6.GameData.ObjectEntry;
import ultima6.Equipment.Slot;

public class InteractionTest {
    private ShapeArchive art;

    @BeforeClass
    public void loadArt() throws IOException {
        art = new ShapeArchive();
    }

    private GameData castle() throws IOException {
        return GameDataLoader.newGame(art, false);
    }

    @Test
    public void staticNamesAndMessages() {
        assertEquals(Shapes.SHAPE_NAMES.size(), 1162);
        assertEquals(Shapes.MISC_NAMES.size(), 100);
        assertEquals(Messages.MESSAGES.size(), 243);
        assertEquals(Messages.MESSAGES.get(0), "\"Step aside!\"");
        assertEquals(Shapes.SHAPE_NAMES.get(1267), "lion statue");
        assertEquals(ItemNames.name(new ObjectEntry(696, 0)), "bed");
        assertEquals(ItemNames.name(new ObjectEntry(Shapes.FOOD, 31)), "fish");
        assertEquals(ItemNames.name(new ObjectEntry(Shapes.SEXTANT, 1)), "gold sextant");
        assertEquals(ItemNames.name(new ObjectEntry(Shapes.DESK_ITEM, 21)), "perch");
        assertEquals(ItemNames.name(new ObjectEntry(Shapes.AMULET, 0)), "Ankh");
        var pearl = new ObjectEntry(Shapes.REAGENTS, 0);
        assertEquals(ItemNames.name(pearl), "a black pearl");
        pearl.quantity = 3;
        assertEquals(ItemNames.name(pearl), "3 black pearls");
        assertEquals(ItemNames.name(new ObjectEntry(9999, 0)), "Item 9999");
    }

    @Test
    public void namesPagesAndPicking() throws IOException {
        GameData g = castle();
        g.renderer.render(new int[GameData.WIDTH * GameData.HEIGHT], false);
        assertSame(g.renderer.pick(176, 93), g.npcs.get(148));
        assertEquals(ItemNames.name(new ObjectEntry(377, 0)), "bread");
        var bolts = new ObjectEntry(723, 0);
        bolts.quantity = 7;
        assertEquals(ItemNames.name(bolts), "7 bolts");
        for (int shape : new int[]{642, 1171}) {
            var book = new ObjectEntry(shape, 0);
            book.quality = shape == 642 ? 1 : 0;
            var pages = Books.pages(book);
            assertTrue(pages.size() > 3);
            assertTrue(pages.get(0).contains("Captain's log"));
            for (String page : pages) assertTrue(page.length() <= 400);
        }
    }

    @Test
    public void nestedTransfersAndEquipment() throws IOException {
        GameData g = castle();
        Inventory inv = g.inventory;
        var pack = g.avatar.equipped(Slot.BACKPACK);
        var sword = inv.find(pack, 599, -1, -1);
        var iolo = g.members.get(2);
        var bag = iolo.equipped(Slot.BELT);
        assertEquals(inv.transfer(bag, pack, null), "");
        assertFalse(inv.transfer(pack, bag, null).isEmpty());
        assertSame(pack.owner, g.avatar);
        assertSame(bag.owner, pack);
        assertEquals(inv.transfer(sword, bag, null), "");
        assertFalse(inv.transfer(sword, iolo, Slot.OTHER_HAND).isEmpty());
        assertFalse(inv.transfer(sword, g.avatar, Slot.HEAD).isEmpty());
        assertSame(sword.owner, bag);
        assertEquals(inv.transfer(sword, g.avatar, Slot.HAND), "");
        assertSame(g.avatar.equipped(Slot.HAND), sword);
        assertTrue(bag.contents.stream().noneMatch(i -> i == sword));
        assertEquals(inv.transfer(sword, g.members.get(1), null), "");
        assertNull(g.avatar.equipped(Slot.HAND));
        assertEquals(sword.inventorySlot, -1);
        assertFalse(inv.transfer(sword, castle().avatar, null).isEmpty());
        assertSame(sword.owner, g.members.get(1));
        assertSame(g.object(sword.objectId), sword);
    }

    @Test
    public void pickupAndDropMaintainCollision() throws IOException {
        GameData g = castle();
        var orb = g.inventory.find(g.avatar, Inventory.ORB, -1, -1);
        int x = g.avatar.x, y = g.avatar.y - 1;
        assertFalse(g.inventory.drop(orb, x + 8, y).isEmpty());
        assertTrue(g.collision.passable(x, y));
        assertEquals(g.inventory.drop(orb, x, y), "");
        assertNull(orb.owner);
        assertSame(orb.currentChunk, g.chunkAt(x, y));
        assertFalse(g.collision.passable(x, y));
        assertEquals(g.inventory.transfer(orb, g.avatar, null), "");
        assertTrue(g.collision.passable(x, y));
        assertNull(orb.currentChunk);
        assertFalse(g.chunkAt(x, y).objects.contains(orb));
        assertSame(orb.owner, g.avatar);
    }

    private ObjectEntry place(GameData g, int shape, int frame) {
        ObjectEntry item = new ObjectEntry(shape, frame);
        item.quality = 1;
        g.register(item);
        g.place(item, g.avatar.x, g.avatar.y - 1, 0);
        g.collision.index(item);
        return item;
    }

    @Test
    public void keyDoorsAndSwitches() throws IOException {
        GameData g = castle();
        var actions = new ItemInteraction(g);
        var door = place(g, 270, 2);
        assertFalse(g.collision.passable(door.x, door.y));
        assertTrue(actions.toggle(door).contains("key"));
        assertEquals(door.frameIndex, 2);
        g.inventory.giveCastleKey();
        assertEquals(actions.toggle(door), "Door opened.");
        assertTrue(g.collision.passable(door.x, door.y));
        assertEquals(actions.toggle(door), "Door closed.");
        assertFalse(g.collision.passable(door.x, door.y));
        var lever = place(g, 1143, 2);
        actions.toggle(lever);
        assertEquals(lever.frameIndex, 3);
        actions.toggle(lever);
        assertEquals(lever.frameIndex, 2);
        assertTrue(g.npcs.get(272).scriptFlags.get(38));
        actions.toggle(lever);
        assertFalse(g.npcs.get(272).scriptFlags.get(38));
    }

    @Test
    public void blockedReachAndRest() throws IOException {
        GameData g = castle();
        var actions = new ItemInteraction(g);
        var door = place(g, 270, 0);
        var bed = new ObjectEntry(696, 0);
        g.register(bed);
        g.place(bed, g.avatar.x, g.avatar.y - 2, 0);
        g.avatar.hp = 5;
        assertEquals(actions.rest(bed), 0);
        assertEquals(actions.toggle(door), "Door opened.");
        assertEquals(actions.rest(bed), 60);
        assertEquals(g.avatar.hp, 7);
        var pack = g.avatar.equipped(Slot.BACKPACK);
        assertFalse(g.inventory.drop(pack, g.avatar.x + 1, g.avatar.y).isEmpty());
        assertSame(pack.owner, g.avatar);
    }

    @Test
    public void lockedChestAndFood() throws IOException {
        GameData g = castle();
        var chest = place(g, 522, 0);
        var bread = new ObjectEntry(377, 0);
        g.register(bread);
        chest.contain(bread, -1);
        var actions = new ItemInteraction(g);
        assertFalse(actions.unlockChest(chest).isEmpty());
        assertFalse(g.inventory.transfer(bread, g.avatar, null).isEmpty());
        g.inventory.giveCastleKey();
        assertEquals(actions.unlockChest(chest), "");
        assertEquals(g.inventory.transfer(bread, g.avatar, null), "");
        g.avatar.hp = 5;
        g.inventory.eat(bread, g.avatar);
        g.inventory.eat(bread, g.avatar);
        assertEquals(g.avatar.hp, 6);
        assertFalse(g.avatar.contents.contains(bread));
        assertTrue(bread.hidden);
    }

    @Test
    public void inventoryDialogOperations() throws IOException {
        var game = castle();
        var inv = game.inventory;
        var sword = inv.find(game.avatar, 599, -1, -1);
        assertTrue(inv.visible(game.avatar).contains(sword));
        assertNull(inv.ready(sword, Slot.HAND));
        assertSame(game.avatar.equipped(Slot.HAND), sword);
        assertNull(inv.unready(sword));
        var other = new Inventory(game, game.members.get(1));
        assertNull(other.take(sword));
        assertTrue(other.carried(sword));
        assertFalse(inv.carried(sword));
        assertNotNull(other.ready(sword, Slot.HAND));
        java.util.List<ObjectEntry> party = new java.util.ArrayList<>(game.members);
        int gold = party.stream().mapToInt(inv::gold).sum();
        int before = inv.gold(game.avatar);
        assertEquals(inv.poolGold(party), gold - before);
        assertNull(inv.combineItems());
        assertEquals(inv.gold(game.avatar), gold);
        inv.emptyContainers();
        assertTrue(game.avatar.equipped(Slot.BACKPACK).contents.isEmpty());
        assertSame(inv.find(game.avatar, Inventory.ORB, -1, -1).owner, game.avatar);
    }

    @Test
    public void dialogArtStatsAndFood() throws IOException {
        var game = castle();
        for (int shape : new int[]{57, 58, 59, 61, 62, 65}) {
            assertTrue(art.gump(shape).width > 29);
            assertSame(art.gump(shape), art.gump(shape));
        }
        for (var member : game.members) {
            assertFalse(member.scriptFlags.get(8));
            assertFalse(member.scriptFlags.get(3));
        }
        int portions = game.inventory.partyFood().size();
        assertEquals(game.inventory.eatToFull(game.avatar), 4);
        assertEquals(game.avatar.food, 31);
        assertEquals(game.inventory.partyFood().size(), portions - 4);
        assertEquals(game.inventory.eatToFull(game.avatar), 0);
        assertEquals(StatsDialog.level(370), 3);
        assertEquals(StatsDialog.nextLevelXp(3), 400);
    }

    @Test
    public void goToMovesTheWholeParty() throws IOException {
        var game = castle();
        int x = game.avatar.x;
        assertFalse(game.teleport(-1, 0));
        assertEquals(game.avatar.x, x);
        assertEquals(GoToDialog.parseCoordinate("1360", "X", GameData.SIZE), 1360);
        assertTrue(game.teleport(1360, 1247));
        java.util.Set<Integer> tiles = new java.util.HashSet<>();
        for (var member : game.members) {
            assertTrue(Math.abs(member.x - 1360) <= 8 && Math.abs(member.y - 1247) <= 8);
            assertSame(member.currentChunk, game.chunkAt(member.x, member.y));
            assertTrue(member.currentChunk.objects.contains(member));
            assertTrue(tiles.add(member.y * GameData.SIZE + member.x));
        }
    }
}
