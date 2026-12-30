package ultima6;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.BitSet;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import static org.testng.Assert.*;
import ultima6.Equipment.Slot;
import ultima6.GameData.ObjectEntry;

public class GameDataLoaderTest {
    private ShapeArchive art;

    @BeforeClass
    public void loadDefinitions() throws IOException {
        art = new ShapeArchive();
    }

    @Test
    public void blondeAvatarAtBothStartingLocations() throws IOException {
        for (boolean house : new boolean[]{false, true}) {
            var avatar = GameDataLoader.newGame(art, house).avatar;
            assertEquals(avatar.shapeIndex, 1028);
            assertEquals(art.frameCount(avatar.shapeIndex), 32);
            assertTrue(art.frame(avatar.shapeIndex, avatar.frameIndex).width > 0);
            assertEquals(Shapes.AVATAR_FACE, 0);
            assertEquals(Shapes.AVATAR_FACE_FRAME, 0);
            assertTrue(art.portrait(avatar.id).width > 0);
            assertEquals(InventoryDialog.Artwork.gumpShape(avatar), 57);
            assertTrue(art.gump(57).width > 29);
        }
    }

    @Test
    public void frameAndQualityOverrides() {
        assertEquals(ItemNames.name(new ObjectEntry(1245, 32)), "Shrine of Compassion");
        assertEquals(ItemNames.name(new ObjectEntry(1144, 0)), "map 1");
        assertEquals(ItemNames.name(new ObjectEntry(1143, 1)), "lever");
        assertNull(ShapeInfo.getFrameName(1143, 1, 0));
        assertEquals(ShapeInfo.getUsecode(637, 9, 0).function(), "chaosSword");
        assertNull(ShapeInfo.getUsecode(637, 9, 1));
        assertEquals(ShapeInfo.getUsecode(1171, 2, 100), new ShapeInfo.Usecode(true, "1592"));
        assertEquals(ShapeInfo.getUsecode(1234, 17, 99).function(), "amuletOfSubmission");
        assertTrue(ShapeInfo.hasUsecodeEvents(1234));
        assertFalse(ShapeInfo.isOnFire(1234));
        assertTrue(ShapeInfo.isOnFire(1242));
        assertEquals(ShapeInfo.getFieldType(1242), 0);
        assertEquals(ShapeInfo.getFieldType(1221), -1);
    }

    @Test
    public void occludersIncludeWallsRoofsAndUpperFloors() {
        assertEquals(java.util.stream.IntStream.range(0, 2048).filter(Shapes::isOccluder).count(), 75L);
        assertTrue(Shapes.isOccluder(151));
        assertTrue(Shapes.isOccluder(156));
        assertTrue(Shapes.isOccluder(Shapes.FLOOR));
        assertTrue(Shapes.isOccluder(1246));
        assertFalse(Shapes.isOccluder(Shapes.CARPET));
        assertFalse(Shapes.isOccluder(Shapes.AVATAR));
        assertFalse(Shapes.isOccluder(2048));
    }

    @Test
    public void typedShapeProperties() {
        assertEquals(ShapeInfo.getExplosion(1177), new ShapeInfo.Explosion(4, 9));
        assertEquals(ShapeInfo.getSound(1185), new ShapeInfo.Sound(113, 100, 20, false, 0));
        assertNull(ShapeInfo.getSound(1010));
        assertEquals(ShapeInfo.getAnimation(160), new ShapeInfo.Animation(ShapeInfo.Mode.LOOP, -1, 1, -1, 20, 0));
        assertNull(ShapeInfo.getAnimation(9999));
        assertEquals(ShapeInfo.getLightIntensity(779, 17), 4);
        assertEquals(ShapeInfo.getLightIntensity(9999, 0), 0);
        assertTrue(ShapeInfo.isMountainTop(1170));
        assertTrue(ShapeInfo.isMirror(1266));
        assertTrue(ShapeInfo.getActorFlags(805).teleports());
        assertTrue(ShapeInfo.getActorFlags(1174).summons());
        assertEquals(ShapeInfo.getMonsterFood(1193), 23);
        assertTrue(ShapeInfo.isLockedContainer(1187));
        assertEquals(ShapeInfo.getContentRule(786, 1139), Boolean.TRUE);
        assertNull(ShapeInfo.getContentRule(786, 1140));
    }

    @Test
    public void alternateEquipmentSlots() {
        assertEquals(ShapeInfo.getAlternateSlots(1178), new ShapeInfo.AlternateSlots(8, 13));
        var staff = art.records.get(1163);
        assertTrue(Equipment.slots(new ObjectEntry(1163, 0), staff).contains(Slot.BELT));
        assertEquals(Equipment.mask(Slot.BELT.id, staff),
                (1 << Slot.BELT.id) | (1 << Slot.BACK_WEAPON.id) | (1 << Slot.BACK_SHIELD.id));
    }

    @Test
    public void bodyFlagsAndCorpseSprites() {
        for (int id : new int[]{1140, 1175, 1196, 1198, 1199}) assertTrue(Shapes.isBodyShape(id));
        assertFalse(Shapes.isBodyShape(929));
        assertEquals(Shapes.getBodyShape(929), 1140);
        assertEquals(Shapes.getBodyFrame(929), 18);
        assertEquals(Shapes.getBodyShape(1024), 0);
        assertEquals(Shapes.getBodyFrame(1024), 1);
        assertEquals(Shapes.getBodyShape(1174), 1175);
        assertEquals(Shapes.getBodyFrame(1174), 0);
        assertEquals(Shapes.getBodyShape(9999), -1);
        assertEquals(Shapes.getBodyFrame(9999), -1);
    }

    @Test
    public void sharesDefinitionsButNotRuntimeState() throws IOException {
        var one = GameDataLoader.load(art, WorldMap.BRITANNIA);
        var two = GameDataLoader.load(art, WorldMap.BRITANNIA);
        assertSame(one.records, two.records);
        assertSame(one.tileAt(935, 1071), two.tileAt(935, 1071));
        assertNotSame(one.avatar.currentChunk, two.avatar.currentChunk);
        assertNotSame(one.avatar.equipped(Slot.BACKPACK), two.avatar.equipped(Slot.BACKPACK));
        one.avatar.hp = 1;
        one.usecode.setFlag(Usecode.ASKED_NYSTUL_ABOUT_ORB);
        one.inventory.giveCastleKey();
        int count = one.objectCount();
        one.inventory.giveCastleKey();
        assertEquals(one.objectCount(), count);
        assertNull(two.inventory.find(two.avatar, 641, 28, 1));
        assertEquals(two.avatar.hp, 15);
        assertFalse(two.usecode.flag(Usecode.ASKED_NYSTUL_ABOUT_ORB));
        one.npcs.get(1).timetable.clear();
        assertEquals(two.npcs.get(1).timetable.size(), 4);
        one.usecode.clearFlag(Usecode.GOT_TRINSIC_PASSWORD);
        assertTrue(two.usecode.flag(Usecode.GOT_TRINSIC_PASSWORD));
    }

    @Test
    public void startingRosterKeepsNestedInventoryAndCastleSchedules() {
        var roster = NpcLoader.create(WorldMap.BRITANNIA);
        assertEquals(roster.size(), 356);
        assertEquals(roster.get(0).shapeIndex, Shapes.AVATAR);
        assertEquals(roster.stream().filter(n -> n.used).count(), 257L);
        assertEquals(roster.stream().mapToInt(this::carriedCount).sum(), 653);
        assertEquals(roster.get(287).usecodeName, "PegJr");
        assertTrue(roster.get(23).scriptFlags.get(1));
        var body = roster.get(260).equipped(Slot.HAND);
        assertTrue(body.corpse);
        assertEquals(body.contents.get(0).shapeIndex, Shapes.AMULET);
        assertSame(body.contents.get(0).owner, body);
        var king = roster.get(148);
        assertEquals(king.schedule, NpcSimulation.SIT);
        assertEquals(king.z, 3);
        assertEquals(king.frameIndex, 26);
        assertEquals(NpcLoader.scheduleAt(king, 9 * 60).lift, 3);
        assertEquals(NpcLoader.create(WorldMap.DUNGEONS_1).get(148).schedule, NpcSimulation.SLEEP);
    }

    private int carriedCount(ObjectEntry owner) {
        return owner.contents.size() + owner.contents.stream().mapToInt(this::carriedCount).sum();
    }

    @Test
    public void initialFlagsAreSharedByBothStarts() throws IOException {
        for (boolean house : new boolean[]{false, true}) {
            var state = GameDataLoader.newGame(art, house).usecode;
            assertEquals(java.util.stream.IntStream.range(0, 2048).filter(state::flag).count(), 41L);
            assertTrue(state.flag(Usecode.PLAY_ORIGINAL_TRACKS));
            assertTrue(state.flag(Usecode.MET_FINNIGAN));
            assertFalse(state.flag(Usecode.DEBUG));
        }
    }

    @Test
    public void startingEquipmentAndActorDefinitions() throws IOException {
        var game = GameDataLoader.newGame(art, false);
        var iolo = game.npcs.get(1);
        assertEquals(iolo.equipped(Slot.HAND).shapeIndex, 598);
        assertEquals(iolo.equipped(Slot.QUIVER).shapeIndex, 723);
        assertEquals(iolo.equipped(Slot.BELT).contents.size(), 11);
        assertSame(game.inventory.find(iolo, 1137, 0, 0).owner, iolo.equipped(Slot.BACKPACK));
        assertSame(game.inventory.find(game.avatar, 785, 0, 0).owner, game.avatar.equipped(Slot.BACKPACK));
        assertEquals(game.npcs.get(139).shapeIndex, 1244);
        assertEquals(game.npcs.get(148).usecode, 0x494);
        assertEquals(game.npcs.get(148).timetable.size(), 5);
        assertEquals(game.npcs.stream().mapToInt(n -> n.timetable.size()).sum(), 833);
        assertNull(game.npcs.get(50).currentChunk);
        assertEquals(art.records.get(599).damage, 6);
        assertEquals(art.records.get(599).readyType, Slot.HAND.id);
        assertEquals(art.records.get(801).getShapeClass(), Shapes.ShapeClass.CONTAINER);
        assertEquals(ShapeInfo.getUsecode(1234, 0, 0).function(), "amuletOfSubmission");
        assertNotNull(art.records.get(723).ammunition);
        assertNotNull(art.records.get(160).monster);
        assertNotNull(art.palettes[0]);
        assertNotNull(art.xforms[0]);
    }

    @Test
    public void equipmentDefinitionsKeepCombatAndSlotProperties() {
        var records = art.records;
        assertEquals(records.stream().filter(r -> r.readyType >= 0).count(), 280L);
        assertEquals(records.stream().filter(r -> r.armor >= 0).count(), 46L);
        assertEquals(records.stream().filter(r -> r.damage >= 0).count(), 125L);
        assertEquals(records.stream().filter(r -> r.ammunition != null).count(), 21L);

        var bow = records.get(598);
        assertEquals(Equipment.mask(Slot.HAND.id, bow), (1 << Slot.HAND.id) | (1 << Slot.OTHER_HAND.id));
        assertEquals(bow.weaponUse, Equipment.Use.RANGED.id);
        assertEquals(bow.weaponRange, 25);
        assertEquals(bow.ammo, 723);
        assertEquals(bow.hitSound, 1);
        var bolt = records.get(417).ammunition;
        assertEquals(bolt.family, bow.ammo);
        assertEquals(bolt.type, Equipment.Damage.MAGIC.id);
        assertTrue(bolt.lucky);
        assertTrue(records.get(554).ammunition.explodes);
        assertEquals(records.get(559).weaponPowers, Equipment.MAGEBANE);
        assertEquals(records.get(559).weaponBonus, 2);
        assertEquals(records.get(838).armorImmunity, 0x3e);
        assertEquals(records.get(609).armorFlags, 1);
        var spell = records.get(397);
        assertTrue(spell.readySpell && spell.autoHit && spell.deleteDepleted);
        assertEquals(spell.ammo, Equipment.CHARGES);
        assertEquals(spell.weaponUsecode, 1673);
    }

    @Test
    public void monsterTraitsAndLootPreserveOriginalIdsAndRolls() {
        var monsters = art.records.stream().map(r -> r.monster).filter(java.util.Objects::nonNull).toList();
        assertEquals(monsters.size(), 75);
        assertEquals(monsters.stream().filter(m -> m.equipment != 0).map(m -> m.equipment).distinct().count(), 22L);
        var sets = MonsterData.LOADOUTS;
        assertEquals(sets.size(), 6090); // Includes the no-equipment sentinel at zero.
        assertEquals(sets.stream().filter(set -> !set.isEmpty()).distinct().count(), 68L);
        for (var monster : monsters) assertSame(monster.loot, sets.get(monster.equipment));
        var hydra = art.records.get(160).monster;
        assertEquals(hydra.movement, MonsterData.SWIM | MonsterData.WALK | MonsterData.NO_BODY);
        assertTrue(hydra.bloodless && hydra.silent && hydra.noBody);
        assertEquals(hydra.powerImmunity, Equipment.POISON);
        assertEquals(hydra.equipment, 20);
        assertEquals(hydra.loot.get(0), new MonsterData.Loot(731, 70, 12));
        assertEquals(sets.get(2).stream().filter(new MonsterData.Loot(646, 5, 1)::equals).count(), 4L);
        assertSame(sets.get(34), sets.get(1));
        assertEquals(sets.get(6088).get(0), new MonsterData.Loot(1207, 100, 5));
        assertTrue(sets.get(6089).isEmpty());
    }

    @Test
    public void indexesEveryObjectOnceAcrossAllFourMaps() throws IOException {
        int[] eggs = {881, 657, 273, 69};
        int[] bodies = {69, 111, 13, 32};
        for (WorldMap map : WorldMap.values()) {
            var game = GameDataLoader.load(art, map);
            BitSet seen = new BitSet();
            int eggCount = 0, corpseCount = 0, nested = 0;
            for (var row : game.regions) for (var region : row)
                for (var chunks : region.chunks) for (var chunk : chunks)
                    for (var root : chunk.objects) {
                        assertSame(root.currentChunk, chunk);
                        assertSame(game.chunkAt(root.x, root.y), chunk);
                        assertNull(root.owner);
                        visit(root, game, seen);
                    }
            for (var npc : game.npcs) if (npc.currentChunk == null) visit(npc, game, seen);
            assertEquals(seen.cardinality(), game.objectCount());
            for (int i = 1; i <= game.objectCount(); i++) {
                var item = game.object(i);
                if (item.egg != null) eggCount++;
                if (item.corpse) corpseCount++;
                if (item.owner != null && item.owner.owner != null) nested++;
            }
            assertEquals(eggCount, eggs[map.id]);
            assertEquals(corpseCount, bodies[map.id]);
            assertTrue(nested > 0);
        }
    }

    private void visit(ObjectEntry item, GameData game, BitSet seen) {
        assertFalse(seen.get(item.objectId));
        assertSame(game.object(item.objectId), item);
        seen.set(item.objectId);
        for (var child : item.contents) {
            assertSame(child.owner, item);
            assertNull(child.currentChunk);
            visit(child, game, seen);
        }
    }

    @Test
    public void movingAcrossChunksKeepsActorIdentityAndEquipment() throws IOException {
        var game = GameDataLoader.newGame(art, false);
        var actor = game.avatar;
        var old = actor.currentChunk;
        var bag = actor.equipped(Slot.BACKPACK);
        assertTrue(new Movement(game).move(0, 1));
        assertNotSame(actor.currentChunk, old);
        assertFalse(old.objects.contains(actor));
        assertTrue(actor.currentChunk.objects.contains(actor));
        assertSame(game.object(actor.objectId), actor);
        assertSame(actor.equipped(Slot.BACKPACK), bag);
        assertSame(bag.owner, actor);
    }

    @Test(expectedExceptions = IOException.class)
    public void rejectsUnterminatedContainer() throws IOException {
        byte[] record = {12, 0, 0, 33, 3, 1, 0, 0, 0, 0, 0, 0, 0};
        new IregReader(art.records).readRegion(ByteBuffer.wrap(record).order(ByteOrder.LITTLE_ENDIAN));
    }

    @Test(expectedExceptions = IOException.class)
    public void rejectsShortExtendedRecord() throws IOException {
        byte[] record = {(byte) 254, 11, 0, 0, 1};
        new IregReader(art.records).readRegion(ByteBuffer.wrap(record).order(ByteOrder.LITTLE_ENDIAN));
    }
}
