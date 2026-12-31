package ultima6;

import java.util.ArrayList;
import java.util.List;
import ultima6.Equipment.Slot;
import ultima6.GameData.ObjectEntry;
import ultima6.NpcLoader.Npc;
import ultima6.NpcLoader.ScheduleEntry;
import static ultima6.NpcSimulation.*;
import static ultima6.WorldMap.*;

final class NpcData {

    private NpcData() {
    }

    static List<Npc> create() {
        List<Npc> roster = new ArrayList<>(356);
        actors0To31(roster);
        actors32To63(roster);
        actors64To95(roster);
        actors96To127(roster);
        actors128To159(roster);
        actors160To191(roster);
        actors192To223(roster);
        actors224To255(roster);
        actors256To287(roster);
        actors288To319(roster);
        actors320To351(roster);
        actors352To355(roster);
        return List.copyOf(roster);
    }

    private static Npc actor(List<Npc> roster, int id, String name, int shape, int frame, boolean used, int usecode, String usecodeName) {
        if (id != roster.size()) {
            throw new IllegalStateException("Unexpected NPC ID " + id);
        }
        Npc n = new Npc(id, name, shape, frame, used, usecode, usecodeName);
        roster.add(n);
        return n;
    }

    private static void stats(Npc n, int strength, int dexterity, int intelligence, int combat, int hp, int magic, int mana, int experience, int unusedTraining) {
        n.strength = strength;
        n.dexterity = dexterity;
        n.intelligence = intelligence;
        n.combat = combat;
        n.hp = hp;
        n.magic = magic;
        n.mana = mana;
        n.experience = experience;
        n.level = Progression.startingLevel(experience);
    }

    private static void start(Npc n, WorldMap map, int x, int y, int z, int schedule, int attackMode, boolean met, int status, int flags) {
        n.map = map.id;
        n.x = x;
        n.y = y;
        n.z = z;
        n.schedule = schedule;
        n.attackMode = attackMode;
        n.met = met;
        n.status = status;
        n.flags = flags;
    }

    private static void daily(Npc n, int hour, int type, int x, int y, int lift) {
        n.timetable.add(new ScheduleEntry(0x7f, hour / 3, type, x, y, lift));
    }

    private static ObjectEntry item(ObjectEntry owner, int slot, int shape, int frame, int quality, int quantity, int x, int y, int z, int flags) {
        ObjectEntry item = new ObjectEntry(shape, frame);
        item.quality = quality;
        item.quantity = quantity;
        item.x = x;
        item.y = y;
        item.z = z;
        item.flags = flags;
        item.temporary = (flags & 1) != 0;
        owner.contain(item, slot);
        return item;
    }

    private static void actors0To31(List<Npc> roster) {
        Npc n;
        ObjectEntry bag;

        n = actor(roster, 0, "Avatar", Shapes.AVATAR, 0, true, 0x400, null);
        stats(n, 15, 15, 15, 15, 15, 0, 0, 370, 0);
        start(n, DUNGEONS_1, 184, 743, 0, FOLLOW, 0, true, 0x808, 0x100000);
        n.scriptFlags.set(6);
        bag = item(n, Slot.BACKPACK.id, 801, 0, 0, 1, 96, 33, 1, 8); // backpack
        item(bag, -1, 599, 0, 8, 1, 29, 72, 0, 0); // sword
        item(n, Slot.LEGS.id, 738, 0, 8, 1, 66, 86, 1, 0); // pants
        item(n, Slot.FEET.id, 585, 0, 128, 1, 64, 109, 1, 0); // shoes
        item(n, Slot.TORSO.id, 249, 0, 8, 1, 32, 42, 1, 0); // top
        item(n, Slot.NECK.id, 955, 0, 8, 1, 20, 30, 1, 0); // amulet

        n = actor(roster, 1, "Iolo", 465, 16, true, 0x401, null);
        stats(n, 20, 26, 17, 14, 20, 0, 0, 372, 0);
        start(n, DUNGEONS_1, 1041, 154, 0, WAIT, 0, false, 0x8, 0x100);
        item(n, Slot.HEAD.id, 1004, 0, 8, 1, 0, 0, 0, 0); // leather helm
        bag = item(n, Slot.BACKPACK.id, 801, 0, 0, 1, 0, 0, 0, 8); // backpack
        item(bag, -1, 782, 0, 8, 1, 29, 32, 0, 0); // flaming oil
        item(bag, -1, 723, 31, 44, 44, 15, 15, 0, 0); // bolt
        item(bag, -1, 595, 0, 8, 1, 82, 25, 0, 0); // torch
        item(bag, -1, 644, 7, 143, 15, 55, 15, 0, 0); // gold coin
        item(bag, -1, 595, 0, 8, 1, 76, 24, 0, 0); // torch
        item(bag, -1, 782, 0, 8, 1, 23, 35, 0, 0); // flaming oil
        item(bag, -1, 692, 0, 8, 1, 40, 17, 0, 0); // lute
        item(bag, -1, 474, 0, 8, 1, 49, 32, 0, 0); // sling
        bag = item(n, Slot.BELT.id, 802, 1, 0, 1, 0, 0, 0, 8); // bag
        item(bag, -1, 388, 2, 8, 1, 64, 36, 0, 0); // eating utensils
        item(bag, -1, 616, 11, 8, 1, 58, 14, 0, 0); // bottle
        item(bag, -1, 628, 10, 8, 1, 66, 13, 0, 0); // cup
        item(bag, -1, 377, 15, 8, 1, 11, 6, 0, 0); // food item
        item(bag, -1, 377, 15, 8, 1, 6, 6, 0, 0); // food item
        item(bag, -1, 377, 0, 8, 1, 16, 23, 0, 0); // food item
        item(bag, -1, 377, 0, 8, 1, 15, 31, 0, 0); // food item
        item(bag, -1, 377, 0, 8, 1, 21, 28, 0, 0); // food item
        item(bag, -1, 377, 19, 8, 1, 24, 9, 0, 0); // food item
        item(bag, -1, 772, 0, 8, 1, 42, 8, 0, 0); // honey
        item(bag, -1, 377, 4, 8, 1, 46, 31, 0, 0); // food item
        item(n, Slot.HAND.id, 598, 0, 8, 1, 0, 0, 0, 0); // crossbow
        item(n, Slot.LEGS.id, 574, 0, 8, 1, 0, 0, 0, 0); // leather leggings
        item(n, Slot.FEET.id, 588, 0, 8, 1, 0, 0, 0, 0); // swamp boots
        item(n, Slot.TORSO.id, 569, 0, 8, 1, 0, 0, 0, 0); // leather armour
        item(n, Slot.QUIVER.id, 723, 31, 228, 100, 0, 0, 0, 0); // bolt
        daily(n, 0, SLEEP, 488, 580, 0);
        daily(n, 9, SIT, 488, 599, 0);
        daily(n, 12, LOITER, 534, 574, 0);
        daily(n, 15, LOITER, 486, 587, 0);

        n = actor(roster, 2, "dawg", 496, 16, true, 0x402, null);
        stats(n, 30, 30, 30, 30, 30, 0, 0, 12, 12);
        start(n, BRITANNIA, 1270, 2324, 0, LOITER, 0, true, 0, 0x100000);
        daily(n, 6, LOITER, 1266, 2319, 0);

        n = actor(roster, 3, "Shamino", 487, 16, true, 0x403, null);
        stats(n, 21, 23, 18, 16, 21, 0, 0, 373, 0);
        start(n, DUNGEONS_1, 1039, 154, 0, WAIT, 0, false, 0x8, 0x100);
        item(n, Slot.HEAD.id, 539, 0, 0, 1, 0, 0, 0, 0); // chain coif
        bag = item(n, Slot.BACKPACK.id, 801, 0, 0, 1, 0, 0, 0, 8); // backpack
        item(bag, -1, 377, 8, 8, 1, 44, 14, 0, 0); // food item
        item(bag, -1, 377, 8, 8, 1, 51, 14, 0, 0); // food item
        item(bag, -1, 377, 8, 8, 1, 58, 14, 0, 0); // food item
        item(bag, -1, 377, 15, 8, 1, 62, 6, 0, 0); // food item
        item(bag, -1, 377, 15, 8, 1, 67, 6, 0, 0); // food item
        item(bag, -1, 377, 15, 8, 1, 73, 6, 0, 0); // food item
        item(bag, -1, 644, 7, 193, 65, 26, 40, 0, 0); // gold coin
        item(bag, -1, 628, 6, 8, 1, 21, 13, 0, 0); // cup
        item(bag, -1, 616, 8, 0, 1, 33, 14, 0, 0); // bottle
        item(n, Slot.HAND.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        item(n, Slot.LEGS.id, 575, 0, 0, 1, 0, 0, 0, 0); // chain leggings
        item(n, Slot.FEET.id, 587, 0, 0, 1, 0, 0, 0, 0); // boots
        item(n, Slot.OTHER_HAND.id, 591, 0, 0, 1, 0, 0, 0, 0); // main gauche
        item(n, Slot.TORSO.id, 571, 0, 0, 1, 0, 0, 0, 0); // chain armour
        daily(n, 0, SLEEP, 955, 1363, 0);
        daily(n, 9, SIT, 883, 1383, 0);
        daily(n, 18, EAT_AT_INN, 888, 1363, 0);

        n = actor(roster, 4, "Dupre", 488, 16, true, 0x404, null);
        stats(n, 26, 20, 17, 18, 26, 0, 0, 374, 0);
        start(n, DUNGEONS_1, 1037, 154, 0, WAIT, 0, false, 0x8, 0x108);
        item(n, Slot.HEAD.id, 542, 0, 8, 1, 0, 0, 0, 0); // crested helm
        bag = item(n, Slot.BACKPACK.id, 801, 0, 0, 1, 0, 0, 0, 8); // backpack
        item(bag, -1, 628, 11, 8, 1, 26, 11, 0, 0); // cup
        item(bag, -1, 616, 6, 8, 1, 25, 29, 0, 0); // bottle
        item(bag, -1, 377, 8, 0, 1, 56, 14, 0, 0); // food item
        item(bag, -1, 377, 8, 0, 1, 61, 14, 0, 0); // food item
        item(bag, -1, 377, 8, 0, 1, 69, 14, 0, 0); // food item
        item(bag, -1, 616, 13, 0, 1, 36, 29, 0, 0); // bottle
        item(bag, -1, 377, 15, 8, 1, 49, 26, 0, 0); // food item
        item(bag, -1, 377, 15, 8, 1, 55, 26, 0, 0); // food item
        item(bag, -1, 377, 15, 8, 1, 62, 26, 0, 0); // food item
        bag = item(n, Slot.BELT.id, 802, 0, 0, 1, 0, 0, 0, 8); // bag
        item(bag, -1, 645, 1, 8, 1, 44, 14, 0, 0); // gold nugget
        item(bag, -1, 645, 0, 8, 1, 54, 12, 0, 0); // gold nugget
        item(bag, -1, 645, 0, 8, 1, 63, 10, 0, 0); // gold nugget
        item(bag, -1, 645, 1, 8, 1, 42, 24, 0, 0); // gold nugget
        item(bag, -1, 645, 1, 8, 1, 53, 22, 0, 0); // gold nugget
        item(bag, -1, 645, 1, 8, 1, 62, 22, 0, 0); // gold nugget
        item(bag, -1, 644, 7, 158, 30, 17, 30, 0, 0); // gold coin
        item(bag, -1, 645, 1, 0, 1, 48, 20, 0, 0); // gold nugget
        item(bag, -1, 645, 1, 0, 1, 60, 18, 0, 0); // gold nugget
        item(bag, -1, 645, 1, 0, 1, 51, 9, 0, 0); // gold nugget
        item(n, Slot.HAND.id, 599, 0, 8, 1, 0, 0, 0, 0); // sword
        item(n, Slot.LEGS.id, 575, 0, 8, 1, 0, 0, 0, 0); // chain leggings
        item(n, Slot.FEET.id, 587, 0, 8, 1, 0, 0, 0, 0); // boots
        item(n, Slot.OTHER_HAND.id, 609, 0, 8, 1, 0, 0, 0, 0); // kite shield
        item(n, Slot.TORSO.id, 573, 0, 8, 1, 0, 0, 0, 0); // plate armour
        daily(n, 9, LOITER, 267, 2599, 0);
        daily(n, 12, EAT_AT_INN, 268, 2600, 0);
        daily(n, 18, PATROL, 262, 2592, 0);
        daily(n, 0, SLEEP, 232, 2580, 0);

        n = actor(roster, 5, "Jaana", 490, 16, true, 0x405, null);
        stats(n, 16, 21, 19, 8, 16, 0, 0, 450, 0);
        start(n, BRITANNIA, 713, 423, 0, SLEEP, 0, false, 0, 0);
        bag = item(n, Slot.BACKPACK.id, 802, 0, 0, 1, 0, 0, 0, 8); // bag
        item(bag, -1, 644, 7, 100, 100, 20, 12, 0, 0); // gold coin
        item(bag, -1, 644, 7, 141, 13, 29, 12, 0, 0); // gold coin
        item(bag, -1, 616, 0, 8, 1, 18, 29, 0, 0); // bottle
        item(bag, -1, 595, 0, 40, 1, 52, 24, 0, 0); // torch
        item(bag, -1, 595, 0, 40, 1, 60, 22, 0, 0); // torch
        item(n, Slot.BELT.id, 594, 0, 8, 1, 0, 0, 0, 0); // dagger
        item(n, Slot.FEET.id, 585, 0, 0, 1, 0, 0, 0, 0); // shoes
        item(n, Slot.NECK.id, 285, 0, 0, 1, 0, 0, 0, 0); // cloak
        daily(n, 0, SLEEP, 713, 423, 0);
        daily(n, 9, EAT_AT_INN, 705, 484, 0);
        daily(n, 12, LOITER, 699, 473, 0);
        daily(n, 15, LOITER, 696, 518, 0);
        daily(n, 18, EAT_AT_INN, 696, 473, 0);

        n = actor(roster, 6, "Sherry", 478, 48, true, 0x406, null);
        stats(n, 5, 27, 12, 1, 5, 0, 0, 50, 0);
        start(n, BRITANNIA, 881, 1158, 0, SHY, 0, false, 0x8, 0);
        daily(n, 0, SHY, 976, 1073, 0);
        daily(n, 3, SHY, 984, 1067, 0);
        daily(n, 6, SHY, 881, 1158, 0);
        daily(n, 12, SHY, 1004, 1048, 0);
        daily(n, 15, SHY, 974, 1155, 0);
        daily(n, 21, SHY, 936, 1097, 0);

        n = actor(roster, 7, "Sentri", 1254, 16, true, 0x407, null);
        stats(n, 26, 18, 16, 18, 26, 0, 0, 250, 0);
        start(n, BRITANNIA, 1576, 2935, 0, SLEEP, 0, false, 0x8, 0);
        item(n, Slot.HEAD.id, 539, 0, 0, 1, 0, 0, 0, 0); // chain coif
        item(n, Slot.BACKPACK.id, 609, 0, 0, 1, 0, 0, 0, 0); // kite shield
        item(n, Slot.BELT.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        item(n, Slot.LEGS.id, 575, 0, 0, 1, 0, 0, 0, 0); // chain leggings
        item(n, Slot.FEET.id, 587, 0, 0, 1, 0, 0, 0, 0); // boots
        item(n, Slot.TORSO.id, 570, 0, 0, 1, 0, 0, 0, 0); // scale armour
        daily(n, 0, SLEEP, 1576, 2935, 0);
        daily(n, 9, SIT, 1672, 2873, 0);
        daily(n, 18, EAT_AT_INN, 1780, 2870, 0);

        n = actor(roster, 8, "Julia", 454, 32, true, 0x408, null);
        stats(n, 21, 18, 17, 8, 21, 0, 0, 130, 0);
        start(n, BRITANNIA, 1945, 228, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.HEAD.id, 1004, 0, 0, 1, 0, 0, 0, 0); // leather helm
        item(n, Slot.BACKPACK.id, 474, 0, 0, 1, 0, 0, 0, 0); // sling
        item(n, Slot.BELT.id, 623, 0, 8, 1, 0, 0, 0, 0); // hammer
        item(n, Slot.FEET.id, 587, 0, 0, 1, 0, 0, 0, 0); // boots
        daily(n, 9, SIT, 1928, 236, 0);
        daily(n, 15, LOITER, 1884, 260, 0);
        daily(n, 18, SIT, 1928, 236, 0);
        daily(n, 21, SLEEP, 1945, 228, 0);

        n = actor(roster, 9, "Katrina", 1202, 16, true, 0x409, null);
        stats(n, 19, 16, 16, 8, 19, 0, 0, 840, 0);
        start(n, BRITANNIA, 2324, 2139, 0, FARM, 0, false, 0, 0);
        item(n, Slot.HEAD.id, 1004, 0, 8, 1, 0, 0, 0, 0); // leather helm
        bag = item(n, Slot.BACKPACK.id, 802, 0, 0, 1, 0, 0, 0, 8); // bag
        item(bag, -1, 626, 0, 0, 1, 26, 28, 0, 0); // hoe
        item(bag, -1, 618, 0, 0, 1, 0, 0, 0, 0); // scythe
        item(n, Slot.BELT.id, 572, 0, 8, 1, 0, 0, 0, 0); // wooden shield
        item(n, Slot.HAND.id, 618, 0, 8, 1, 0, 0, 0, 0); // scythe
        item(n, Slot.TORSO.id, 1172, 0, 0, 1, 0, 0, 0, 0); // cloth armour
        daily(n, 6, FARM, 2323, 2140, 0);
        daily(n, 18, EAT, 2328, 2121, 0);
        daily(n, 21, SLEEP, 2328, 2121, 0);

        n = actor(roster, 10, "Corwyn", 460, 0, true, 0x40a, null);
        stats(n, 16, 17, 18, 12, 16, 0, 0, 220, 6);
        start(n, DUNGEONS_1, 2805, 1284, 0, SLEEP, 0, false, 0x10, 0);
        bag = item(n, Slot.BACKPACK.id, 801, 0, 0, 1, 0, 0, 0, 8); // backpack
        item(bag, -1, 377, 9, 0, 1, 39, 10, 0, 0); // food item
        item(bag, -1, 549, 0, 8, 1, 36, 38, 0, 0); // lightning whip
        item(n, Slot.BELT.id, 597, 0, 0, 1, 0, 0, 0, 0); // bow
        item(n, Slot.TORSO.id, 836, 0, 0, 1, 0, 0, 0, 0); // antique armor
        item(n, Slot.QUIVER.id, 722, 31, 75, 75, 0, 0, 0, 0); // arrow
        daily(n, 3, SLEEP, 2805, 1284, 0);
        daily(n, 12, PATROL, 2804, 1321, 0);
        daily(n, 18, SIT, 2804, 1321, 0);
        daily(n, 21, EAT, 2804, 1321, 0);

        n = actor(roster, 11, "Sionnach", 1148, 61, true, 0x40b, null);
        stats(n, 10, 11, 12, 3, 10, 0, 0, 0, 0);
        start(n, BRITANNIA, 234, 668, 0, SLEEP, 0, false, 0, 0);
        daily(n, 0, STAND, 361, 652, 0);
        daily(n, 3, SLEEP, 234, 668, 0);
        daily(n, 12, LOITER, 405, 695, 0);
        daily(n, 15, SIT, 330, 653, 0);
        daily(n, 21, EAT, 232, 661, 0);

        n = actor(roster, 12, "Sylania", 459, 13, true, 0x40c, null);
        stats(n, 11, 11, 12, 2, 11, 0, 0, 0, 0);
        start(n, BRITANNIA, 135, 567, 0, SLEEP, 0, false, 0, 0);
        daily(n, 0, STAND, 359, 652, 0);
        daily(n, 3, SLEEP, 135, 567, 0);
        daily(n, 12, LOITER, 194, 566, 2);

        n = actor(roster, 13, "Mole", 319, 32, true, 0x40d, null);
        stats(n, 12, 10, 5, 5, 12, 0, 0, 10, 0);
        start(n, BRITANNIA, 363, 629, 0, LOITER, 0, false, 0, 0);
        daily(n, 0, SLEEP, 367, 612, 0);
        daily(n, 6, LOITER, 363, 629, 0);

        n = actor(roster, 14, "Glen D'Arc", 318, 0, true, 0x40e, null);
        stats(n, 12, 8, 15, 5, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 360, 597, 0, TEND_SHOP, 0, false, 0, 0);
        daily(n, 0, SLEEP, 326, 599, 0);
        daily(n, 6, TEND_SHOP, 360, 600, 0);

        n = actor(roster, 15, "Andrea", 459, 0, true, 0x40f, null);
        stats(n, 23, 15, 14, 4, 23, 0, 0, 0, 0);
        start(n, BRITANNIA, 682, 471, 0, WAITER, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 616, 8, 8, 1, 0, 0, 2, 0); // bottle
        item(n, Slot.BELT.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        item(n, Slot.TORSO.id, 569, 0, 0, 1, 0, 0, 0, 0); // leather armour
        daily(n, 0, SLEEP, 680, 491, 0);
        daily(n, 6, WAITER, 680, 471, 0);

        n = actor(roster, 16, "Leroy", 394, 48, true, 0x410, null);
        stats(n, 30, 12, 12, 8, 30, 0, 0, 0, 0);
        start(n, BRITANNIA, 926, 1078, 0, STAND, 0, false, 0x8, 0);
        item(n, Slot.HAND.id, 603, 0, 0, 1, 0, 0, 0, 0); // halberd
        item(n, Slot.TORSO.id, 573, 0, 0, 1, 0, 0, 0, 0); // plate armour
        daily(n, 6, STAND, 926, 1078, 0);

        n = actor(roster, 17, "Kytyn", 456, 32, true, 0x411, null);
        stats(n, 12, 11, 13, 1, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 862, 1271, 0, TEND_SHOP, 0, false, 0, 0);
        item(n, Slot.BELT.id, 555, 0, 136, 1, 0, 0, 0, 0); // hawk
        item(n, Slot.FINGER.id, 579, 0, 0, 1, 0, 0, 0, 0); // leather gloves
        daily(n, 0, SLEEP, 823, 983, 0);
        daily(n, 6, TEND_SHOP, 862, 1271, 0);
        daily(n, 12, EAT_AT_INN, 982, 1106, 0);
        daily(n, 15, TEND_SHOP, 862, 1271, 0);
        daily(n, 18, EAT_AT_INN, 1225, 1264, 0);

        n = actor(roster, 18, "Lenora", 456, 0, true, 0x412, null);
        stats(n, 18, 16, 12, 6, 18, 0, 0, 0, 0);
        start(n, BRITANNIA, 654, 515, 0, SIT, 0, false, 0, 0);
        daily(n, 0, SLEEP, 650, 506, 0);
        daily(n, 6, SIT, 654, 515, 0);
        daily(n, 18, EAT_AT_INN, 705, 473, 0);
        daily(n, 21, SIT, 650, 513, 0);

        n = actor(roster, 19, "Pridgarm", 265, 10, true, 0x413, null);
        stats(n, 9, 11, 12, 1, 9, 0, 0, 0, 0);
        start(n, BRITANNIA, 695, 579, 0, DESK_WORK, 0, false, 0, 0);
        daily(n, 0, SLEEP, 806, 423, 0);
        daily(n, 6, DESK_WORK, 694, 582, 0);
        daily(n, 21, EAT_AT_INN, 705, 471, 0);

        n = actor(roster, 20, "Utomo", 304, 32, true, 0x414, null);
        stats(n, 18, 20, 16, 7, 18, 0, 0, 0, 0);
        start(n, BRITANNIA, 766, 572, 0, BLACKSMITH, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 668, 0, 8, 1, 0, 0, 1, 0); // sword blank
        item(n, Slot.BELT.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        item(n, Slot.HAND.id, 668, 0, 8, 1, 0, 0, 1, 0); // sword blank
        item(n, Slot.OTHER_HAND.id, 668, 1, 8, 1, 0, 0, 1, 0); // sword blank
        item(n, 255, 668, 0, 8, 1, 15, 11, 1, 0); // sword blank
        item(n, 255, 668, 0, 8, 1, 15, 11, 1, 0); // sword blank
        item(n, 255, 668, 0, 8, 1, 15, 11, 1, 0); // sword blank
        item(n, 255, 668, 4, 8, 1, 9, 10, 2, 0); // sword blank
        item(n, 255, 668, 0, 8, 1, 15, 11, 1, 0); // sword blank
        item(n, 255, 668, 0, 8, 1, 15, 11, 1, 0); // sword blank
        item(n, 255, 668, 4, 8, 1, 9, 10, 2, 0); // sword blank
        item(n, 255, 668, 0, 8, 1, 15, 11, 1, 0); // sword blank
        item(n, 255, 668, 0, 8, 1, 9, 10, 2, 0); // sword blank
        item(n, 255, 668, 0, 8, 1, 15, 11, 1, 0); // sword blank
        item(n, 255, 668, 0, 8, 1, 15, 11, 1, 0); // sword blank
        item(n, 255, 668, 1, 8, 1, 15, 11, 1, 0); // sword blank
        daily(n, 6, BLACKSMITH, 765, 566, 0);
        daily(n, 18, EAT_AT_INN, 715, 487, 0);
        daily(n, 21, SLEEP, 749, 570, 0);

        n = actor(roster, 21, "Boskin", 319, 0, true, 0x415, null);
        stats(n, 12, 12, 12, 8, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 725, 582, 0, LOITER, 0, false, 0, 0);
        daily(n, 6, LOITER, 721, 583, 0);
        daily(n, 21, SLEEP, 721, 583, 0);

        n = actor(roster, 22, "Gwenneth", 469, 26, true, 0x416, null);
        stats(n, 9, 10, 11, 1, 9, 0, 0, 0, 0);
        start(n, BRITANNIA, 1150, 1264, 0, SIT, 0, false, 0, 0);
        daily(n, 6, SIT, 1149, 1262, 0);
        daily(n, 21, SLEEP, 1197, 1323, 0);

        n = actor(roster, 23, "Matt", 455, 45, true, 0x417, null);
        stats(n, 12, 12, 12, 12, 12, 14, 0, 12, 0);
        start(n, BRITANNIA, 1109, 1316, 1, SLEEP, 0, false, 0x80, 0);
        n.scriptFlags.set(1);
        daily(n, 0, SLEEP, 1110, 1314, 0);
        daily(n, 9, TEND_SHOP, 1222, 1257, 0);
        daily(n, 21, EAT, 1144, 1323, 0);

        n = actor(roster, 24, "Ariana", 472, 45, true, 0x418, null);
        stats(n, 9, 20, 16, 2, 9, 18, 0, 12, 0);
        start(n, BRITANNIA, 1108, 1323, 1, SLEEP, 0, false, 0x80, 0);
        n.scriptFlags.set(1);
        item(n, Slot.BELT.id, 742, 1, 8, 1, 0, 0, 0, 0); // stuffed toy
        daily(n, 9, SIT, 864, 1238, 1);
        daily(n, 18, LOITER, 1190, 1263, 0);
        daily(n, 21, SLEEP, 1110, 1323, 0);

        n = actor(roster, 25, "Peyton", 265, 16, true, 0x419, null);
        stats(n, 12, 12, 12, 12, 12, 0, 0, 12, 0);
        start(n, BRITANNIA, 1018, 1335, 0, TEND_SHOP, 0, false, 0, 0);
        daily(n, 0, SLEEP, 1032, 1353, 0);
        daily(n, 6, TEND_SHOP, 1018, 1334, 0);

        n = actor(roster, 26, "Max", 304, 0, true, 0x41a, null);
        stats(n, 21, 14, 20, 8, 21, 0, 0, 0, 0);
        start(n, BRITANNIA, 1094, 1179, 0, BLACKSMITH, 0, false, 0, 0);
        bag = item(n, Slot.BACKPACK.id, 801, 0, 0, 1, 0, 0, 0, 0); // backpack
        item(bag, -1, 668, 0, 0, 1, 24, 8, 1, 0); // sword blank
        item(bag, -1, 668, 0, 0, 1, 48, 8, 2, 0); // sword blank
        item(bag, -1, 668, 4, 0, 1, 84, 8, 2, 0); // sword blank
        item(bag, -1, 668, 1, 0, 1, 24, 16, 1, 0); // sword blank
        item(bag, -1, 668, 4, 0, 1, 48, 16, 2, 0); // sword blank
        item(bag, -1, 668, 1, 0, 1, 72, 16, 1, 0); // sword blank
        item(bag, -1, 668, 4, 0, 1, 84, 16, 2, 0); // sword blank
        item(bag, -1, 668, 0, 0, 1, 24, 24, 1, 0); // sword blank
        item(bag, -1, 668, 0, 0, 1, 73, 30, 1, 0); // sword blank
        item(bag, -1, 659, 0, 0, 1, 47, 30, 0, 0); // mace
        item(bag, -1, 668, 0, 0, 1, 72, 8, 1, 0); // sword blank
        item(bag, -1, 668, 0, 0, 1, 84, 8, 1, 0); // sword blank
        item(bag, -1, 668, 0, 0, 1, 24, 16, 1, 0); // sword blank
        item(bag, -1, 668, 0, 0, 1, 48, 16, 1, 0); // sword blank
        item(bag, -1, 994, 0, 0, 1, 54, 18, 0, 0); // tongs
        item(bag, -1, 668, 0, 0, 1, 76, 16, 1, 0); // sword blank
        item(bag, -1, 668, 0, 0, 1, 84, 16, 1, 0); // sword blank
        item(bag, -1, 668, 0, 0, 1, 24, 24, 1, 0); // sword blank
        item(n, Slot.BELT.id, 994, 0, 8, 1, 0, 0, 0, 0); // tongs
        daily(n, 6, BLACKSMITH, 1094, 1179, 0);
        daily(n, 12, EAT_AT_INN, 1194, 1251, 0);
        daily(n, 15, BLACKSMITH, 1094, 1179, 0);
        daily(n, 18, SLEEP, 1098, 1182, 6);

        n = actor(roster, 27, "Blaine", 467, 16, true, 0x41b, null);
        stats(n, 16, 21, 18, 7, 16, 0, 0, 120, 0);
        start(n, BRITANNIA, 740, 518, 0, DANCE, 0, false, 0, 0);
        bag = item(n, Slot.BACKPACK.id, 801, 0, 0, 1, 0, 0, 0, 8); // backpack
        item(bag, -1, 595, 0, 8, 1, 31, 15, 0, 0); // torch
        item(bag, -1, 595, 0, 8, 1, 46, 15, 0, 0); // torch
        item(bag, -1, 595, 0, 8, 1, 23, 57, 0, 0); // torch
        daily(n, 0, SLEEP, 781, 523, 0);
        daily(n, 6, DANCE, 743, 518, 0);
        daily(n, 21, EAT_AT_INN, 700, 479, 0);

        n = actor(roster, 28, "Lazeena", 469, 16, true, 0x41c, null);
        stats(n, 11, 11, 12, 3, 11, 0, 0, 0, 0);
        start(n, BRITANNIA, 1054, 1315, 0, SLEEP, 0, false, 0, 0);
        daily(n, 0, SLEEP, 1054, 1315, 0);
        daily(n, 9, SIT, 1206, 1251, 0);
        daily(n, 21, LOITER, 1204, 1263, 0);

        n = actor(roster, 29, "Fyodor", 468, 11, true, 0x41d, null);
        stats(n, 11, 11, 12, 4, 11, 0, 0, 0, 0);
        start(n, BRITANNIA, 1094, 1222, 0, SEW, 0, false, 0, 0);
        daily(n, 6, SEW, 1098, 1221, 0);
        daily(n, 18, EAT, 1017, 982, 0);
        daily(n, 21, SLEEP, 1011, 982, 0);

        n = actor(roster, 30, "Lady_Nan", 469, 13, true, 0x41e, null);
        stats(n, 9, 9, 11, 2, 9, 0, 0, 0, 0);
        start(n, BRITANNIA, 794, 1093, 1, SLEEP, 0, false, 0x80, 0);
        n.scriptFlags.set(1);
        daily(n, 9, SIT, 861, 1239, 1);
        daily(n, 18, EAT_AT_INN, 983, 1106, 0);
        daily(n, 21, SLEEP, 792, 1094, 0);

        n = actor(roster, 31, "Daver", 318, 16, true, 0x41f, null);
        stats(n, 12, 12, 12, 12, 12, 0, 0, 12, 0);
        start(n, BRITANNIA, 1124, 1242, 0, STAND, 0, false, 0, 0);
        item(n, Slot.BELT.id, 839, 0, 8, 1, 0, 0, 0, 0); // hourglass
        item(n, Slot.FINGER.id, 579, 0, 0, 1, 0, 0, 0, 0); // leather gloves
        item(n, Slot.LEGS.id, 574, 0, 0, 1, 0, 0, 0, 0); // leather leggings
        item(n, Slot.NECK.id, 285, 2, 0, 1, 0, 0, 0, 0); // cloak
        daily(n, 0, SLEEP, 1054, 1321, 0);
        daily(n, 6, STAND, 1124, 1242, 0);
        daily(n, 18, EAT_AT_INN, 1197, 1268, 0);
    }

    private static void actors32To63(List<Npc> roster) {
        Npc n;

        n = actor(roster, 32, "Terri", 456, 48, true, 0x420, null);
        stats(n, 12, 12, 12, 12, 12, 0, 0, 12, 0);
        start(n, BRITANNIA, 1158, 1032, 0, SLEEP, 0, false, 0, 0);
        daily(n, 9, TEND_SHOP, 1025, 1226, 0);
        daily(n, 12, EAT_AT_INN, 1216, 1274, 0);
        daily(n, 15, TEND_SHOP, 1025, 1226, 0);
        daily(n, 18, SLEEP, 1158, 1032, 0);

        n = actor(roster, 33, "Lynn", 454, 32, true, 0x421, null);
        stats(n, 16, 20, 12, 1, 16, 0, 0, 25, 0);
        start(n, BRITANNIA, 1160, 1222, 0, TEND_SHOP, 0, true, 0, 0x100000);
        daily(n, 6, TEND_SHOP, 1160, 1222, 0);
        daily(n, 12, EAT, 1179, 1094, 0);
        daily(n, 15, TEND_SHOP, 1160, 1222, 0);
        daily(n, 21, SLEEP, 1179, 1094, 0);

        n = actor(roster, 34, "Wilbur", 319, 32, true, 0x422, null);
        stats(n, 12, 12, 12, 12, 12, 0, 0, 12, 0);
        start(n, BRITANNIA, 839, 1322, 0, TEND_SHOP, 0, false, 0, 0);
        daily(n, 6, TEND_SHOP, 839, 1322, 0);
        daily(n, 12, TEND_SHOP, 844, 1354, 0);
        daily(n, 15, TEND_SHOP, 853, 1329, 0);
        daily(n, 21, SLEEP, 824, 1320, 0);

        n = actor(roster, 35, "Geoffrey", 464, 16, true, 0x423, null);
        stats(n, 28, 25, 23, 25, 28, 0, 0, 0, 0);
        start(n, BRITANNIA, 990, 1129, 0, SLEEP, 0, false, 0, 0);
        daily(n, 9, STAND, 944, 1066, 1);
        daily(n, 12, EAT_AT_INN, 972, 1113, 0);
        daily(n, 18, EAT_AT_INN, 972, 1113, 0);
        daily(n, 21, SLEEP, 990, 1129, 0);

        n = actor(roster, 36, "Rufus", 304, 32, true, 0x424, null);
        stats(n, 18, 20, 16, 16, 18, 0, 0, 0, 0);
        start(n, BRITANNIA, 807, 1290, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 994, 0, 8, 1, 0, 0, 0, 0); // tongs
        item(n, Slot.BELT.id, 623, 0, 8, 1, 0, 0, 0, 0); // hammer
        item(n, Slot.HAND.id, 668, 1, 8, 1, 0, 0, 1, 0); // sword blank
        item(n, Slot.OTHER_HAND.id, 668, 1, 8, 1, 0, 0, 1, 0); // sword blank
        item(n, 255, 668, 1, 8, 1, 11, 8, 1, 0); // sword blank
        item(n, 255, 668, 4, 8, 1, 4, 3, 2, 0); // sword blank
        item(n, 255, 668, 0, 8, 1, 11, 8, 1, 0); // sword blank
        item(n, 255, 668, 0, 8, 1, 11, 8, 1, 0); // sword blank
        item(n, 255, 668, 0, 8, 1, 11, 8, 1, 0); // sword blank
        item(n, 255, 668, 0, 8, 1, 11, 8, 1, 0); // sword blank
        daily(n, 9, BLACKSMITH, 790, 1255, 0);
        daily(n, 12, EAT, 807, 1290, 0);
        daily(n, 15, BLACKSMITH, 790, 1255, 0);
        daily(n, 18, EAT, 807, 1290, 0);
        daily(n, 21, SLEEP, 806, 1289, 0);

        n = actor(roster, 37, "Anya", 454, 48, true, 0x425, null);
        stats(n, 9, 10, 10, 1, 9, 0, 0, 0, 0);
        start(n, BRITANNIA, 1189, 1261, 0, WAITER, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 628, 9, 8, 1, 0, 0, 2, 0); // cup
        item(n, Slot.BELT.id, 628, 9, 8, 1, 0, 0, 2, 0); // cup
        daily(n, 0, EAT, 1144, 1318, 0);
        daily(n, 3, SLEEP, 1111, 1319, 0);
        daily(n, 6, WAITER, 1190, 1263, 0);

        n = actor(roster, 38, "Efram", 455, 48, true, 0x426, null);
        stats(n, 12, 12, 13, 3, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 1111, 1249, 0, TEND_SHOP, 0, false, 0, 0);
        daily(n, 6, TEND_SHOP, 1110, 1251, 0);
        daily(n, 18, EAT, 1077, 1130, 0);
        daily(n, 21, SLEEP, 1074, 1126, 0);

        n = actor(roster, 39, "Kenneth", 468, 13, true, 0x427, null);
        stats(n, 10, 14, 12, 1, 10, 0, 0, 0, 0);
        start(n, BRITANNIA, 791, 1093, 1, SLEEP, 0, false, 0x80, 0);
        n.scriptFlags.set(1);
        daily(n, 9, SIT, 868, 1236, 1);
        daily(n, 18, EAT_AT_INN, 978, 1106, 0);
        daily(n, 21, SLEEP, 790, 1094, 0);

        n = actor(roster, 40, "Arty", 455, 32, true, 0x428, null);
        stats(n, 9, 12, 12, 1, 9, 0, 0, 0, 0);
        start(n, BRITANNIA, 1000, 1323, 0, SLEEP, 0, false, 0, 0);
        daily(n, 9, TEND_SHOP, 890, 1336, 0);
        daily(n, 18, STAND, 1196, 1264, 0);
        daily(n, 21, SLEEP, 1000, 1323, 0);

        n = actor(roster, 41, "Linda", 452, 45, true, 0x429, null);
        stats(n, 9, 10, 11, 1, 9, 0, 0, 0, 0);
        start(n, BRITANNIA, 1013, 986, 1, SLEEP, 0, false, 0x80, 0);
        n.scriptFlags.set(1);
        item(n, Slot.BACKPACK.id, 618, 0, 0, 1, 0, 0, 0, 0); // scythe
        item(n, Slot.BELT.id, 618, 0, 0, 1, 0, 0, 0, 0); // scythe
        daily(n, 9, FARM, 1033, 982, 0);
        daily(n, 18, EAT, 1018, 978, 0);
        daily(n, 21, SLEEP, 1014, 986, 0);

        n = actor(roster, 42, "Tiberius", 482, 16, true, 0x42a, null);
        stats(n, 11, 13, 12, 3, 11, 0, 0, 0, 0);
        start(n, BRITANNIA, 1122, 1127, 0, SLEEP, 0, false, 0, 0);
        daily(n, 9, TEND_SHOP, 1143, 1127, 0);
        daily(n, 18, EAT_AT_INN, 1215, 1265, 0);
        daily(n, 21, SLEEP, 1122, 1127, 0);

        n = actor(roster, 43, "Tholden", 451, 42, true, 0x42b, null);
        stats(n, 11, 12, 11, 4, 11, 0, 0, 0, 0);
        start(n, BRITANNIA, 1032, 1280, 0, DESK_WORK, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 675, 7, 0, 1, 0, 0, 0, 0); // desk item
        item(n, Slot.BELT.id, 675, 1, 0, 1, 0, 0, 0, 0); // desk item
        item(n, Slot.HAND.id, 675, 6, 0, 1, 0, 0, 0, 0); // desk item
        item(n, Slot.OTHER_HAND.id, 675, 2, 0, 1, 0, 0, 0, 0); // desk item
        item(n, 255, 675, 6, 0, 1, 0, 0, 0, 0); // desk item
        item(n, 255, 675, 6, 0, 1, 0, 0, 0, 0); // desk item
        item(n, 255, 675, 0, 0, 1, 0, 0, 0, 0); // desk item
        daily(n, 0, SLEEP, 820, 983, 0);
        daily(n, 6, DESK_WORK, 1034, 1280, 0);
        daily(n, 18, EAT_AT_INN, 1224, 1273, 0);

        n = actor(roster, 44, "Zoltan", 457, 48, true, 0x42c, null);
        stats(n, 12, 12, 12, 12, 12, 0, 0, 12, 0);
        start(n, BRITANNIA, 746, 515, 0, LOITER, 0, false, 0, 0);
        item(n, Slot.BELT.id, 594, 0, 8, 1, 0, 0, 0, 0); // dagger
        daily(n, 0, SLEEP, 793, 523, 0);
        daily(n, 6, LOITER, 745, 513, 0);
        daily(n, 21, EAT_AT_INN, 700, 473, 0);

        n = actor(roster, 45, "Karina", 471, 32, true, 0x42d, null);
        stats(n, 13, 12, 10, 1, 13, 0, 0, 0, 0);
        start(n, BRITANNIA, 748, 526, 0, LOITER, 0, false, 0, 0);
        daily(n, 0, SLEEP, 793, 516, 0);
        daily(n, 6, LOITER, 747, 528, 0);
        daily(n, 21, EAT_AT_INN, 715, 488, 0);

        n = actor(roster, 46, "Daros", 319, 0, true, 0x42e, null);
        stats(n, 11, 11, 12, 1, 11, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 552, 247, 0, LOITER, 0, false, 0, 0);
        daily(n, 0, SLEEP, 550, 273, 0);
        daily(n, 6, LOITER, 552, 247, 0);

        n = actor(roster, 47, "Nema", 452, 0, true, 0x42f, null);
        stats(n, 9, 12, 12, 1, 9, 0, 0, 0, 0);
        start(n, BRITANNIA, 786, 1184, 0, LOITER, 0, false, 0, 0);
        daily(n, 6, LOITER, 786, 1185, 0);
        daily(n, 12, EAT, 810, 1290, 0);
        daily(n, 15, LOITER, 786, 1185, 0);
        daily(n, 18, EAT, 810, 1290, 0);
        daily(n, 21, SLEEP, 808, 1282, 0);

        n = actor(roster, 48, "Maldric", 304, 32, true, 0x430, null);
        stats(n, 11, 12, 12, 4, 11, 0, 0, 0, 0);
        start(n, BRITANNIA, 977, 1129, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 628, 8, 8, 1, 0, 0, 3, 0); // cup
        item(n, Slot.BELT.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        item(n, Slot.TORSO.id, 569, 0, 0, 1, 0, 0, 0, 0); // leather armour
        daily(n, 0, SLEEP, 977, 1129, 0);
        daily(n, 9, WAITER, 975, 1075, 0);

        n = actor(roster, 49, "Wanda", 459, 48, true, 0x431, null);
        stats(n, 16, 16, 18, 1, 16, 0, 0, 0, 0);
        start(n, BRITANNIA, 1203, 2130, 0, LOITER, 0, false, 0, 0);
        item(n, Slot.BELT.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        daily(n, 6, LOITER, 1202, 2135, 0);
        daily(n, 18, EAT, 1188, 2136, 0);
        daily(n, 21, SLEEP, 1182, 2126, 0);

        n = actor(roster, 50, "Rinaldo", 1149, 44, true, 0x432, null);
        stats(n, 11, 12, 12, 2, 11, 0, 0, 0, 0);
        start(n, BRITANNIA, 1015, 4344, 0, WAIT, 0, false, 0, 0);
        daily(n, 6, EAT, 759, 425, 0);
        daily(n, 9, SIT, 654, 517, 0);
        daily(n, 18, EAT_AT_INN, 715, 480, 0);
        daily(n, 21, SLEEP, 760, 420, 0);

        n = actor(roster, 51, "Elroy", 394, 32, true, 0x433, null);
        stats(n, 30, 20, 12, 8, 30, 0, 0, 0, 0);
        start(n, BRITANNIA, 944, 1078, 0, STAND, 0, false, 0x8, 0);
        item(n, Slot.HAND.id, 603, 0, 0, 1, 0, 0, 0, 0); // halberd
        item(n, Slot.TORSO.id, 573, 0, 0, 1, 0, 0, 0, 0); // plate armour
        daily(n, 6, STAND, 943, 1078, 0);

        n = actor(roster, 52, "Cullen", 455, 48, true, 0x434, null);
        stats(n, 12, 11, 12, 1, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 1153, 1173, 0, BAKE, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 658, 2, 8, 1, 0, 0, 2, 0); // dough
        item(n, Slot.BELT.id, 658, 2, 8, 1, 0, 0, 0, 0); // dough
        item(n, Slot.HAND.id, 658, 2, 8, 1, 0, 0, 2, 0); // dough
        item(n, Slot.OTHER_HAND.id, 658, 2, 8, 1, 0, 0, 2, 0); // dough
        daily(n, 6, BAKE, 1151, 1173, 0);
        daily(n, 18, LOITER, 1187, 1030, 0);
        daily(n, 21, SLEEP, 1187, 1030, 0);

        n = actor(roster, 53, "Arturos", 457, 48, true, 0x435, null);
        stats(n, 9, 12, 13, 1, 9, 0, 0, 0, 0);
        start(n, BRITANNIA, 1187, 2129, 0, SLEEP, 0, false, 0, 0);
        daily(n, 0, SLEEP, 1183, 2117, 0);
        daily(n, 12, LOITER, 1183, 2117, 0);
        daily(n, 21, EAT, 1193, 2134, 0);

        n = actor(roster, 54, "Andreas", 457, 0, true, 0x436, null);
        stats(n, 12, 14, 12, 6, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 1180, 2120, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BELT.id, 802, 1, 0, 1, 0, 0, 0, 0); // bag
        daily(n, 9, THIEF, 1189, 2133, 0);
        daily(n, 18, EAT, 1187, 2135, 0);
        daily(n, 21, SLEEP, 1180, 2120, 0);

        n = actor(roster, 55, "Chuckles", 467, 0, true, 0x437, null);
        stats(n, 14, 15, 12, 8, 14, 0, 0, 0, 0);
        start(n, BRITANNIA, 990, 1149, 0, SLEEP, 0, false, 0, 0);
        daily(n, 0, SLEEP, 990, 1149, 0);
        daily(n, 9, DANCE, 934, 1126, 0);
        daily(n, 12, SIT, 937, 1062, 3);
        daily(n, 15, LOITER, 936, 1072, 0);

        n = actor(roster, 56, "Taynith", 1243, 48, true, 0x438, null);
        stats(n, 9, 12, 13, 1, 9, 0, 0, 0, 0);
        start(n, BRITANNIA, 746, 519, 0, LOITER, 0, false, 0, 0);
        daily(n, 0, SLEEP, 782, 513, 0);
        daily(n, 6, LOITER, 743, 521, 0);
        daily(n, 21, EAT_AT_INN, 716, 486, 0);

        n = actor(roster, 57, "Clint", 455, 28, true, 0x439, null);
        stats(n, 12, 13, 11, 3, -50, 0, 0, 0, 0);
        start(n, BRITANNIA, 1011, 4345, 1, IN_COMBAT, 0, true, 0, 0x100000);
        daily(n, 0, SLEEP, 950, 1461, 0);
        daily(n, 6, TEND_SHOP, 940, 1482, 0);
        daily(n, 9, TEND_SHOP, 936, 1467, 0);
        daily(n, 18, EAT_AT_INN, 896, 1363, 0);
        daily(n, 21, LOITER, 961, 1456, 0);

        n = actor(roster, 58, "Arvin", 455, 32, true, 0x43a, null);
        stats(n, 13, 12, 11, 4, 13, 0, 0, 0, 0);
        start(n, BRITANNIA, 358, 2654, 0, SLEEP, 0, false, 0, 0);
        daily(n, 0, TEND_SHOP, 406, 2550, 0);
        daily(n, 3, SLEEP, 358, 2654, 0);
        daily(n, 9, STAND, 404, 2563, 0);
        daily(n, 12, TEND_SHOP, 406, 2550, 0);
        daily(n, 21, WAITER, 421, 2562, 0);

        n = actor(roster, 59, "Jerris", 462, 0, true, 0x43b, null);
        stats(n, 17, 16, 12, 10, 17, 0, 0, 0, 0);
        start(n, BRITANNIA, 293, 2710, 0, SLEEP, 0, false, 0, 0x200000);
        item(n, Slot.BACKPACK.id, 616, 14, 8, 1, 0, 0, 0, 0); // bottle
        item(n, Slot.BELT.id, 616, 14, 8, 1, 0, 0, 0, 0); // bottle
        daily(n, 0, SLEEP, 293, 2710, 0);
        daily(n, 12, EAT_AT_INN, 415, 2567, 0);
        daily(n, 21, TAG, 415, 2567, 0);

        n = actor(roster, 60, "Peer", 265, 32, true, 0x43c, null);
        stats(n, 12, 14, 12, 2, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 449, 2661, 2, WANDER, 0, false, 0, 0x2000000);
        daily(n, 6, WANDER, 449, 2661, 2);
        daily(n, 18, SLEEP, 443, 2716, 0);

        n = actor(roster, 61, "Martin", 455, 32, true, 0x43d, null);
        stats(n, 11, 14, 10, 2, 11, 0, 0, 0, 0);
        start(n, BRITANNIA, 314, 2662, 0, TEND_SHOP, 0, false, 0, 0);
        daily(n, 0, SLEEP, 297, 2665, 0);
        daily(n, 6, TEND_SHOP, 314, 2662, 0);

        n = actor(roster, 62, "Finn", 319, 32, true, 0x43e, null);
        stats(n, 12, 13, 15, 3, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 935, 1279, 0, TALK, 0, false, 0, 0);
        daily(n, 0, SLEEP, 1052, 1356, 0);
        daily(n, 6, TALK, 935, 1279, 0);
        daily(n, 18, TALK, 1201, 1319, 0);

        n = actor(roster, 63, "Culham", 265, 32, true, 0x43f, null);
        stats(n, 17, 16, 12, 8, 17, 0, 0, 25, 0);
        start(n, BRITANNIA, 295, 2678, 0, SLEEP, 0, false, 0, 0x200000);
        item(n, Slot.BACKPACK.id, 616, 14, 8, 1, 0, 0, 0, 0); // bottle
        item(n, Slot.BELT.id, 616, 14, 8, 1, 0, 0, 0, 0); // bottle
        daily(n, 0, SLEEP, 295, 2678, 0);
        daily(n, 12, EAT_AT_INN, 411, 2567, 0);
        daily(n, 21, TAG, 411, 2567, 0);
    }

    private static void actors64To95(List<Npc> roster) {
        Npc n;
        ObjectEntry bag;

        n = actor(roster, 64, "Bonn", 1184, 32, true, 0x440, null);
        stats(n, 12, 12, 12, 12, 12, 0, 0, 12, 0);
        start(n, BRITANNIA, 2838, 684, 0, SLEEP, 0, false, 0, 0);
        daily(n, 9, WANDER, 2923, 666, 0);
        daily(n, 21, SLEEP, 2838, 684, 0);

        n = actor(roster, 65, "Lyssandra", 471, 0, true, 0x441, null);
        stats(n, 12, 13, 16, 1, 12, 0, 0, 12, 0);
        start(n, BRITANNIA, 362, 2653, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BELT.id, 616, 14, 0, 1, 0, 0, 2, 0); // bottle
        daily(n, 0, LOITER, 407, 2552, 0);
        daily(n, 3, SLEEP, 362, 2653, 0);
        daily(n, 9, TEND_SHOP, 407, 2552, 0);
        daily(n, 12, WAITER, 403, 2569, 0);

        n = actor(roster, 66, "Van Kellian", 1148, 32, true, 0x442, null);
        stats(n, 15, 21, 12, 5, 15, 0, 0, 50, 0);
        start(n, BRITANNIA, 295, 2672, 0, SLEEP, 0, false, 0, 0x200000);
        item(n, Slot.BACKPACK.id, 616, 14, 8, 1, 0, 0, 0, 0); // bottle
        item(n, Slot.BELT.id, 616, 14, 8, 1, 0, 0, 0, 0); // bottle
        daily(n, 0, SLEEP, 295, 2672, 0);
        daily(n, 12, SIT, 389, 2563, 0);
        daily(n, 21, TAG, 389, 2563, 0);

        n = actor(roster, 67, "Stelnar", 247, 32, true, 0x443, null);
        stats(n, 24, 21, 12, 16, 24, 0, 0, 103, 0);
        start(n, BRITANNIA, 425, 2723, 0, SLEEP, 0, false, 0, 0x200000);
        item(n, Slot.BACKPACK.id, 616, 14, 8, 1, 0, 0, 0, 0); // bottle
        item(n, Slot.BELT.id, 616, 14, 8, 1, 0, 0, 0, 0); // bottle
        item(n, Slot.HAND.id, 616, 14, 8, 1, 0, 0, 0, 0); // bottle
        item(n, Slot.OTHER_HAND.id, 616, 14, 8, 1, 0, 0, 0, 0); // bottle
        item(n, 255, 616, 14, 8, 1, 0, 0, 0, 0); // bottle
        item(n, 255, 616, 14, 8, 1, 0, 0, 0, 0); // bottle
        daily(n, 0, SLEEP, 425, 2723, 0);
        daily(n, 12, EAT_AT_INN, 399, 2564, 0);
        daily(n, 21, TAG, 399, 2564, 0);

        n = actor(roster, 68, "Nomaan", 304, 49, true, 0x444, null);
        stats(n, 23, 13, 12, 15, 23, 0, 0, 123, 0);
        start(n, BRITANNIA, 351, 2760, 0, BLACKSMITH, 0, false, 0, 0x200000);
        item(n, Slot.BACKPACK.id, 668, 0, 8, 1, 0, 0, 1, 0); // sword blank
        item(n, Slot.BELT.id, 994, 0, 8, 1, 0, 0, 0, 0); // tongs
        item(n, Slot.HAND.id, 668, 0, 8, 1, 0, 0, 1, 0); // sword blank
        daily(n, 0, SLEEP, 311, 2742, 0);
        daily(n, 6, BLACKSMITH, 350, 2760, 0);
        daily(n, 15, TEND_SHOP, 328, 2761, 0);
        daily(n, 18, EAT_AT_INN, 420, 2568, 0);
        daily(n, 21, TAG, 420, 2568, 0);

        n = actor(roster, 69, "Zellivan", 451, 32, true, 0x445, null);
        stats(n, 15, 18, 16, 12, 15, 0, 0, 50, 0);
        start(n, BRITANNIA, 374, 2745, 0, DESK_WORK, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 675, 5, 8, 1, 0, 0, 0, 0); // desk item
        item(n, Slot.BELT.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        item(n, Slot.HAND.id, 675, 8, 8, 1, 0, 0, 0, 0); // desk item
        item(n, Slot.OTHER_HAND.id, 675, 6, 8, 1, 0, 0, 0, 0); // desk item
        item(n, 255, 675, 0, 8, 1, 0, 0, 0, 0); // desk item
        item(n, 255, 675, 9, 8, 1, 0, 0, 0, 0); // desk item
        item(n, 255, 675, 5, 8, 1, 0, 0, 0, 0); // desk item
        item(n, 255, 675, 13, 0, 1, 0, 0, 0, 0); // desk item
        item(n, 255, 675, 7, 0, 1, 0, 0, 0, 0); // desk item
        item(n, 255, 675, 8, 0, 1, 0, 0, 0, 0); // desk item
        item(n, 255, 675, 13, 0, 1, 0, 0, 0, 0); // desk item
        daily(n, 6, DESK_WORK, 374, 2745, 0);
        daily(n, 18, EAT, 348, 2729, 0);
        daily(n, 21, SLEEP, 352, 2736, 0);

        n = actor(roster, 70, "Heftimus", 458, 16, true, 0x446, null);
        stats(n, 12, 12, 12, 12, 12, 0, 0, 12, 0);
        start(n, BRITANNIA, 385, 2600, 0, TALK, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 616, 14, 8, 1, 0, 0, 0, 0); // bottle
        item(n, Slot.BELT.id, 616, 14, 8, 1, 0, 0, 0, 0); // bottle
        daily(n, 6, TALK, 385, 2600, 0);
        daily(n, 18, EAT_AT_INN, 405, 2567, 0);
        daily(n, 21, SLEEP, 341, 2618, 0);

        n = actor(roster, 71, "Artegal", 447, 1, true, 0x447, null);
        stats(n, 12, 12, 12, 12, 12, 0, 0, 12, 0);
        start(n, BRITANNIA, 1748, 1117, 2, TEND_SHOP, 0, false, 0, 0x1000000);
        daily(n, 0, TEND_SHOP, 1748, 1116, 1);

        n = actor(roster, 72, "Ed", 447, 16, true, 0x448, null);
        stats(n, 1, 1, 1, 1, 1, 0, 0, 50, 0);
        start(n, BRITANNIA, 1773, 1117, 2, WAIT, 0, false, 0, 0);
        daily(n, 0, WAIT, 1756, 1212, 1);

        n = actor(roster, 73, "Gilron", 447, 1, true, 0x449, null);
        stats(n, 12, 12, 12, 12, 12, 0, 0, 12, 0);
        start(n, BRITANNIA, 1756, 1117, 2, TEND_SHOP, 0, false, 0, 0x1040000);
        daily(n, 6, TEND_SHOP, 1756, 1116, 1);

        n = actor(roster, 74, "Rudyom", 445, 48, true, 0x44a, null);
        stats(n, 13, 12, 22, 2, 13, 0, 0, 0, 0);
        start(n, BRITANNIA, 1818, 1045, 0, LAB, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 281, 0, 8, 1, 0, 0, 0, 0); // curse
        item(n, Slot.BELT.id, 731, 0, 8, 1, 0, 0, 0, 0);
        item(n, Slot.HAND.id, 398, 0, 8, 1, 0, 0, 0, 0);
        item(n, 255, 676, 0, 8, 1, 152, 8, 0, 0);
        daily(n, 0, SLEEP, 1806, 1067, 0);
        daily(n, 6, LAB, 1812, 1045, 0);
        daily(n, 21, LOITER, 1812, 1045, 0);

        n = actor(roster, 75, "Marney", 452, 16, true, 0x44b, null);
        stats(n, 11, 11, 14, 1, 11, 0, 0, 0, 0);
        start(n, BRITANNIA, 200, 1490, 0, LOITER, 0, false, 0, 0);
        daily(n, 0, SLEEP, 198, 1490, 0);
        daily(n, 6, LOITER, 198, 1494, 0);
        daily(n, 12, EAT, 201, 1492, 0);
        daily(n, 21, EAT, 201, 1492, 0);

        n = actor(roster, 76, "Michael", 462, 0, true, 0x44c, null);
        stats(n, 18, 16, 15, 14, 28, 0, 0, 50, 0);
        start(n, BRITANNIA, 611, 1382, 0, SLEEP, 0, false, 0, 0x200000);
        bag = item(n, Slot.BELT.id, 802, 0, 0, 1, 0, 0, 0, 8); // bag
        item(bag, -1, 377, 9, 8, 1, 10, 10, 0, 0); // food item
        item(bag, -1, 599, 0, 8, 1, 0, 0, 0, 0); // sword
        item(bag, -1, 545, 0, 8, 1, 0, 0, 0, 0); // curved heater
        item(n, Slot.LEGS.id, 576, 0, 8, 1, 0, 0, 0, 0); // plate leggings
        item(n, Slot.TORSO.id, 573, 0, 8, 1, 0, 0, 0, 0); // plate armour
        daily(n, 9, LOITER, 632, 1401, 0);
        daily(n, 18, EAT, 627, 1382, 0);
        daily(n, 21, SLEEP, 611, 1382, 0);

        n = actor(roster, 77, "Ahrmaand", 451, 48, true, 0x44d, null);
        stats(n, 12, 11, 14, 2, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 1719, 1060, 0, STAND, 0, false, 0, 0);
        daily(n, 6, STAND, 1719, 1060, 0);
        daily(n, 9, TEND_SHOP, 1757, 1111, 0);
        daily(n, 18, EAT, 1672, 1082, 0);
        daily(n, 21, SLEEP, 1672, 1082, 0);

        n = actor(roster, 78, "Gertan", 447, 16, true, 0x44e, null);
        stats(n, 9, 11, 12, 1, 9, 0, 0, 0, 0);
        start(n, BRITANNIA, 1766, 1117, 2, WAIT, 0, false, 0, 0);
        daily(n, 0, WAIT, 1739, 1213, 0);

        n = actor(roster, 79, "Sasha", 454, 0, true, 0x44f, null);
        stats(n, 9, 11, 12, 1, 9, 0, 0, 0, 0);
        start(n, BRITANNIA, 1750, 1109, 0, PATROL, 0, false, 0, 0);
        daily(n, 0, SLEEP, 1736, 1112, 0);
        daily(n, 6, PATROL, 1752, 1109, 0);
        daily(n, 21, EAT, 1736, 1112, 0);

        n = actor(roster, 80, "Sandy", 455, 0, true, 0x450, null);
        stats(n, 23, 15, 15, 8, 23, 0, 0, 0, 0);
        start(n, BRITANNIA, 1190, 2424, 0, SLEEP, 0, false, 0, 0);
        daily(n, 0, SLEEP, 1190, 2424, 0);
        daily(n, 9, TEND_SHOP, 1250, 2245, 0);

        n = actor(roster, 81, "Whitsaber", 451, 16, true, 0x451, null);
        stats(n, 9, 12, 13, 3, 9, 0, 0, 0, 0);
        start(n, BRITANNIA, 1192, 2278, 0, SLEEP, 0, false, 0, 0);
        daily(n, 9, LOITER, 1205, 2280, 0);
        daily(n, 12, EAT_AT_INN, 1255, 2257, 0);
        daily(n, 15, WANDER, 1310, 2279, 2);
        daily(n, 21, SLEEP, 1192, 2278, 0);

        n = actor(roster, 82, "Lawrence", 455, 32, true, 0x452, null);
        stats(n, 14, 14, 12, 5, 14, 0, 0, 0, 0);
        start(n, BRITANNIA, 1240, 2503, 0, SLEEP, 0, false, 0, 0);
        daily(n, 0, SLEEP, 1240, 2503, 0);
        daily(n, 9, WAITER, 1226, 2243, 0);

        n = actor(roster, 83, "Brandon", 304, 32, true, 0x453, null);
        stats(n, 22, 13, 16, 5, 22, 0, 0, 0, 0);
        start(n, BRITANNIA, 1235, 2433, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 623, 0, 8, 1, 0, 0, 0, 0); // hammer
        item(n, Slot.BELT.id, 623, 0, 8, 1, 0, 0, 0, 0); // hammer
        item(n, Slot.HAND.id, 994, 0, 8, 1, 0, 0, 0, 0); // tongs
        item(n, Slot.OTHER_HAND.id, 668, 4, 8, 1, 0, 0, 2, 0); // sword blank
        item(n, 255, 668, 0, 8, 1, 4, 7, 1, 0); // sword blank
        item(n, 255, 668, 0, 8, 1, 4, 7, 1, 0); // sword blank
        daily(n, 0, SLEEP, 1235, 2433, 0);
        daily(n, 9, BLACKSMITH, 1255, 2321, 0);
        daily(n, 12, STAND, 1225, 2248, 0);
        daily(n, 15, BLACKSMITH, 1255, 2321, 0);
        daily(n, 18, STAND, 1225, 2248, 0);

        n = actor(roster, 84, "Immanuelle", 461, 0, true, 0x454, null);
        stats(n, 15, 19, 13, 2, 15, 0, 0, 0, 0);
        start(n, BRITANNIA, 1231, 2472, 0, SLEEP, 0, false, 0, 0);
        daily(n, 9, LOITER, 1213, 2491, 0);
        daily(n, 12, STAND, 1233, 2247, 0);
        daily(n, 15, LOITER, 1212, 2471, 0);
        daily(n, 21, SLEEP, 1231, 2472, 0);

        n = actor(roster, 85, "Harold", 455, 0, true, 0x455, null);
        stats(n, 27, 20, 13, 5, 27, 0, 0, 0, 0);
        start(n, BRITANNIA, 1228, 2307, 0, BLACKSMITH, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 623, 0, 8, 1, 0, 0, 0, 0); // hammer
        item(n, Slot.BELT.id, 623, 0, 8, 1, 0, 0, 0, 0); // hammer
        item(n, Slot.HAND.id, 668, 0, 8, 1, 0, 0, 2, 0); // sword blank
        item(n, Slot.OTHER_HAND.id, 668, 0, 8, 1, 0, 0, 1, 0); // sword blank
        item(n, 255, 668, 0, 8, 1, 1, 10, 2, 0); // sword blank
        daily(n, 0, SLEEP, 1175, 2471, 0);
        daily(n, 6, BLACKSMITH, 1228, 2307, 0);
        daily(n, 12, EAT_AT_INN, 1248, 2266, 0);
        daily(n, 15, BLACKSMITH, 1228, 2307, 0);
        daily(n, 18, EAT_AT_INN, 1248, 2266, 0);

        n = actor(roster, 86, "Tobatha", 454, 16, true, 0x456, null);
        stats(n, 9, 11, 14, 1, 9, 0, 0, 0, 0);
        start(n, BRITANNIA, 1286, 2489, 0, SLEEP, 0, false, 0, 0);
        daily(n, 9, SIT, 1280, 2473, 0);
        daily(n, 18, SLEEP, 1286, 2489, 0);

        n = actor(roster, 87, "Gwenno", 1159, 16, true, 0x457, null);
        stats(n, 18, 21, 17, 9, 18, 0, 0, 160, 0);
        start(n, BRITANNIA, 1736, 233, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.HEAD.id, 1004, 0, 0, 1, 0, 0, 0, 0); // leather helm
        item(n, Slot.BACKPACK.id, 591, 0, 0, 1, 0, 0, 0, 0); // main gauche
        item(n, Slot.BELT.id, 594, 0, 8, 1, 0, 0, 0, 0); // dagger
        item(n, Slot.FEET.id, 587, 0, 0, 1, 0, 0, 0, 0); // boots
        item(n, Slot.TORSO.id, 569, 0, 0, 1, 0, 0, 0, 0); // leather armour
        daily(n, 9, LOITER, 1911, 309, 0);
        daily(n, 12, LOITER, 1766, 232, 0);
        daily(n, 15, LOITER, 1766, 309, 0);
        daily(n, 18, SIT, 1884, 246, 1);
        daily(n, 21, SLEEP, 1736, 233, 0);

        n = actor(roster, 88, "Selganor", 1148, 48, true, 0x458, null);
        stats(n, 8, 23, 13, 2, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 1880, 263, 0, TEND_SHOP, 0, false, 0, 0);
        daily(n, 6, TEND_SHOP, 1879, 263, 0);
        daily(n, 15, SIT, 1880, 246, 1);
        daily(n, 18, EAT, 1771, 219, 0);
        daily(n, 21, SLEEP, 1765, 214, 0);

        n = actor(roster, 89, "Tara", 454, 27, true, 0x459, null);
        stats(n, 15, 14, 13, 6, 15, 0, 0, 0, 0);
        start(n, BRITANNIA, 1813, 209, 0, SIT, 0, false, 0, 0);
        daily(n, 6, SIT, 1814, 207, 0);
        daily(n, 15, TEND_SHOP, 1791, 215, 0);
        daily(n, 18, EAT, 1812, 194, 0);
        daily(n, 21, SLEEP, 1812, 194, 0);

        n = actor(roster, 90, "Michelle", 469, 48, true, 0x45a, null);
        stats(n, 12, 14, 13, 2, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 1747, 278, 0, TEND_SHOP, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 642, 13, 8, 1, 0, 0, 0, 0); // book
        item(n, Slot.BELT.id, 642, 13, 8, 1, 0, 0, 0, 0); // book
        daily(n, 6, TEND_SHOP, 1748, 279, 0);
        daily(n, 18, LOITER, 1872, 260, 0);
        daily(n, 21, SLEEP, 1750, 263, 0);

        n = actor(roster, 91, "Aaron", 265, 16, true, 0x45b, null);
        stats(n, 20, 12, 13, 4, 20, 0, 0, 0, 0);
        start(n, BRITANNIA, 2040, 295, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BELT.id, 601, 0, 0, 1, 0, 0, 0, 0); // two handed axe 
        item(n, Slot.FEET.id, 588, 0, 0, 1, 0, 0, 0, 0); // swamp boots
        daily(n, 9, TEND_SHOP, 2047, 310, 0);
        daily(n, 15, WANDER, 2014, 207, 0);
        daily(n, 18, TEND_SHOP, 2047, 310, 0);
        daily(n, 21, SLEEP, 2040, 295, 0);

        n = actor(roster, 92, "Dale", 455, 0, true, 0x45c, null);
        stats(n, 12, 14, 12, 1, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 1817, 245, 0, SLEEP, 0, false, 0, 0);
        daily(n, 9, LOITER, 1864, 261, 0);
        daily(n, 12, TEND_SHOP, 1790, 262, 0);
        daily(n, 21, SLEEP, 1817, 245, 0);

        n = actor(roster, 93, "James", 304, 48, true, 0x45d, null);
        stats(n, 22, 13, 12, 5, 22, 0, 0, 0, 0);
        start(n, BRITANNIA, 1813, 329, 0, BLACKSMITH, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 994, 0, 8, 1, 0, 0, 0, 0); // tongs
        item(n, Slot.BELT.id, 623, 0, 8, 1, 0, 0, 0, 0); // hammer
        item(n, Slot.HAND.id, 668, 0, 8, 1, 0, 0, 2, 0); // sword blank
        daily(n, 6, BLACKSMITH, 1812, 328, 0);
        daily(n, 18, LOITER, 1886, 260, 0);
        daily(n, 21, SLEEP, 1911, 214, 0);

        n = actor(roster, 94, "Trebor", 265, 32, true, 0x45e, null);
        stats(n, 16, 16, 12, 14, 16, 0, 0, 0, 0);
        start(n, BRITANNIA, 1789, 347, 2, WANDER, 0, false, 0, 0x2000000);
        item(n, Slot.BELT.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        daily(n, 6, WANDER, 1789, 347, 2);
        daily(n, 12, TEND_SHOP, 1743, 325, 0);
        daily(n, 15, WANDER, 1782, 347, 2);
        daily(n, 18, STAND, 1730, 323, 0);
        daily(n, 21, SLEEP, 1730, 323, 0);

        n = actor(roster, 95, "Troy", 455, 32, true, 0x45f, null);
        stats(n, 10, 16, 14, 1, 10, 0, 0, 0, 0);
        start(n, BRITANNIA, 1814, 296, 0, SLEEP, 0, false, 0, 0);
        daily(n, 9, TEND_SHOP, 1803, 295, 0);
        daily(n, 12, SIT, 1893, 260, 0);
        daily(n, 15, TEND_SHOP, 1799, 296, 0);
        daily(n, 21, SLEEP, 1814, 296, 0);
    }

    private static void actors96To127(List<Npc> roster) {
        Npc n;
        ObjectEntry bag;

        n = actor(roster, 96, "Doris", 1167, 58, true, 0x460, null);
        stats(n, 13, 14, 21, 3, 13, 0, 0, 0, 0);
        start(n, BRITANNIA, 1722, 264, 0, SIT, 0, false, 0, 0);
        daily(n, 0, SLEEP, 1717, 264, 0);
        daily(n, 6, SIT, 1723, 273, 0);
        daily(n, 21, EAT, 1720, 263, 0);

        n = actor(roster, 97, "Isabella", 456, 32, true, 0x461, null);
        stats(n, 16, 14, 11, 5, 16, 0, 0, 0, 0);
        start(n, BRITANNIA, 1937, 264, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.TORSO.id, 249, 2, 0, 1, 0, 0, 0, 0); // top
        daily(n, 9, SIT, 1963, 279, 0);
        daily(n, 15, TEND_SHOP, 1953, 278, 0);
        daily(n, 21, SLEEP, 1937, 264, 0);

        n = actor(roster, 98, "Kador", 496, 32, true, 0x462, null);
        stats(n, 10, 14, 1, 1, 10, 0, 0, 0, 0);
        start(n, BRITANNIA, 745, 518, 0, LOITER, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 644, 6, 0, 1, 0, 0, 0, 0); // gold coin
        item(n, Slot.BELT.id, 863, 3, 8, 1, 0, 0, 0, 0); // kitchen items
        daily(n, 0, TEND_SHOP, 786, 525, 0);
        daily(n, 6, LOITER, 745, 514, 0);
        daily(n, 21, LOITER, 703, 479, 0);

        n = actor(roster, 99, "Myron", 720, 32, true, 0x463, null);
        stats(n, 22, 18, 18, 9, 22, 0, 0, 0, 0);
        start(n, BRITANNIA, 2278, 329, 0, WAIT, 0, false, 0, 0);
        item(n, Slot.HAND.id, 624, 0, 0, 1, 0, 0, 0, 0); // pick
        daily(n, 6, EAT, 2283, 327, 0);
        daily(n, 9, WANDER, 2289, 383, 0);
        daily(n, 12, WANDER, 2378, 288, 0);
        daily(n, 18, EAT, 2280, 329, 0);
        daily(n, 21, SLEEP, 2283, 327, 0);

        n = actor(roster, 100, "gypsy woman", 459, 26, true, 0x464, null);
        stats(n, 14, 13, 19, 1, 14, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 183, 690, 0, SIT, 0, true, 0, 0x100000);
        daily(n, 0, SIT, 180, 697, 0);
        daily(n, 12, SIT, 180, 697, 0);

        n = actor(roster, 101, "Renthar", 485, 0, true, 0x465, null);
        stats(n, 25, 22, 20, 27, 25, 0, 0, 0, 0);
        start(n, BRITANNIA, 820, 1880, 0, WAIT, 0, false, 0, 0);
        daily(n, 0, SLEEP, 730, 484, 0);
        daily(n, 9, LOITER, 664, 518, 0);
        daily(n, 18, EAT_AT_INN, 717, 473, 0);

        n = actor(roster, 102, "Nicodemus", 445, 0, true, 0x466, null);
        stats(n, 13, 12, 22, 3, 13, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 649, 0, LAB, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 615, 0, 0, 1, 0, 0, 0, 0); // kni
        item(n, Slot.BELT.id, 553, 0, 8, 1, 0, 0, 0, 0); // firedoom staff
        daily(n, 0, SLEEP, 1032, 658, 0);
        daily(n, 6, LAB, 1015, 649, 0);

        n = actor(roster, 103, "Ybarra", 1184, 0, true, 0x467, null);
        stats(n, 14, 17, 15, 10, 14, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 2029, 1882, 0, TEND_SHOP, 0, false, 0, 0);
        bag = item(n, Slot.BELT.id, 802, 0, 0, 1, 0, 0, 0, 0); // bag
        item(bag, -1, 599, 0, 0, 1, 9, 28, 0, 0); // sword
        item(bag, -1, 1144, 4, 0, 1, 28, 26, 0, 0); // treasure map
        daily(n, 0, TEND_SHOP, 2033, 1890, 0);

        n = actor(roster, 104, "Mandrake", 1148, 32, true, 0x468, null);
        stats(n, 15, 22, 15, 12, 15, 0, 0, 0, 0);
        start(n, BRITANNIA, 1144, 1891, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BELT.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        daily(n, 0, SLEEP, 1144, 1891, 0);
        daily(n, 12, LOITER, 1192, 1785, 0);
        daily(n, 21, EAT_AT_INN, 1192, 1785, 0);

        n = actor(roster, 105, "Morgoth", 445, 32, true, 0x469, null);
        stats(n, 19, 21, 30, 5, 20, 0, 0, 0, 0);
        start(n, DUNGEONS_2, 1755, 1839, 0, DANCE, 0, false, 0x10, 0);
        bag = item(n, Slot.BELT.id, 802, 1, 0, 1, 0, 0, 0, 8); // bag
        item(bag, -1, 842, 7, 13, 13, 11, 8, 0, 0); // reagent
        item(bag, -1, 842, 0, 7, 7, 6, 13, 1, 0); // reagent
        item(bag, -1, 842, 1, 8, 8, 11, 14, 0, 0); // reagent
        item(bag, -1, 842, 2, 9, 9, 22, 14, 0, 0); // reagent
        item(bag, -1, 842, 4, 7, 7, 29, 8, 0, 0); // reagent
        item(bag, -1, 842, 5, 8, 8, 39, 10, 0, 0); // reagent
        item(bag, -1, 842, 3, 9, 9, 51, 12, 0, 0); // reagent
        item(bag, -1, 842, 6, 9, 9, 65, 14, 0, 0); // reagent
        item(bag, -1, 553, 0, 8, 1, 0, 0, 0, 0); // firedoom staff
        item(n, Slot.LEGS.id, 574, 0, 0, 1, 0, 0, 0, 0); // leather leggings
        item(n, Slot.TORSO.id, 569, 0, 0, 1, 0, 0, 0, 0); // leather armour
        daily(n, 9, DANCE, 1753, 1836, 0);

        n = actor(roster, 106, "Faren", 265, 0, true, 0x46a, null);
        stats(n, 11, 13, 12, 1, 11, 0, 0, 0, 0);
        start(n, BRITANNIA, 405, 678, 0, TEND_SHOP, 0, false, 0, 0);
        daily(n, 6, TEND_SHOP, 406, 680, 0);
        daily(n, 21, SLEEP, 406, 716, 0);

        n = actor(roster, 107, "Papa", 380, 32, true, 0x46b, null);
        stats(n, 40, 16, 17, 13, 40, 0, 0, 0, 0);
        start(n, BRITANNIA, 1859, 937, 0, WANDER, 0, false, 0, 0);
        bag = item(n, Slot.BACKPACK.id, 801, 0, 0, 1, 0, 0, 0, 0); // backpack
        item(bag, -1, 600, 0, 0, 1, 34, 47, 0, 0); // two-handed hammer
        item(n, Slot.TORSO.id, 573, 0, 0, 1, 0, 0, 0, 0); // plate armour
        daily(n, 6, WANDER, 1859, 937, 0);
        daily(n, 18, SLEEP, 1838, 935, 0);

        n = actor(roster, 108, "Stephanie", 454, 16, true, 0x46c, null);
        stats(n, 12, 14, 15, 1, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 312, 647, 0, SLEEP, 0, false, 0, 0);
        daily(n, 9, TEND_SHOP, 329, 642, 0);
        daily(n, 12, STAND, 406, 696, 0);
        daily(n, 15, TEND_SHOP, 329, 642, 0);
        daily(n, 21, SLEEP, 312, 647, 0);

        n = actor(roster, 109, "Myles", 471, 0, true, 0x46d, null);
        stats(n, 12, 12, 13, 4, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 1825, 796, 0, HOUND, 0, false, 0, 0);
        daily(n, 6, HOUND, 1825, 796, 0);
        daily(n, 18, SLEEP, 1813, 934, 0);

        n = actor(roster, 110, "Captain John", 265, 0, true, 0x46e, null);
        stats(n, 13, 12, 16, 3, 13, 0, 0, 0, 0);
        start(n, DUNGEONS_2, 816, 1136, 0, LOITER, 0, false, 0, 0);
        daily(n, 0, SLEEP, 839, 1140, 0);
        daily(n, 6, LOITER, 816, 1136, 0);

        n = actor(roster, 111, "Mama", 380, 16, true, 0x46f, null);
        stats(n, 18, 15, 9, 8, 18, 0, 0, 0, 0);
        start(n, BRITANNIA, 1837, 917, 0, LOITER, 0, false, 0, 0);
        daily(n, 6, LOITER, 1837, 917, 0);
        daily(n, 21, SLEEP, 1823, 938, 0);

        n = actor(roster, 112, "Zeke", 957, 16, true, 0x470, null);
        stats(n, 14, 14, 11, 7, 14, 0, 0, 0, 0);
        start(n, BRITANNIA, 431, 692, 0, TEND_SHOP, 0, false, 0, 0);
        daily(n, 6, TEND_SHOP, 436, 695, 0);
        daily(n, 21, SLEEP, 406, 710, 0);

        n = actor(roster, 113, "Smith", 476, 14, true, 0x471, null);
        stats(n, 20, 18, 22, 4, 20, 0, 0, 0, 0);
        start(n, BRITANNIA, 592, 727, 0, LOITER, 0, false, 0, 0);
        daily(n, 0, LOITER, 587, 724, 0);
        daily(n, 9, GRAZE, 587, 724, 0);

        n = actor(roster, 114, "Eckhart", 318, 32, true, 0x472, null);
        stats(n, 10, 12, 15, 1, 10, 0, 0, 0, 0);
        start(n, BRITANNIA, 316, 698, 0, TEND_SHOP, 0, false, 0, 0);
        daily(n, 6, TEND_SHOP, 315, 697, 0);
        daily(n, 21, SLEEP, 406, 707, 0);

        n = actor(roster, 115, "Patrick", 1148, 16, true, 0x473, null);
        stats(n, 9, 16, 12, 4, 15, 0, 0, 27, 0);
        start(n, BRITANNIA, 1147, 1882, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BELT.id, 692, 1, 8, 1, 0, 0, 0, 0); // lute
        daily(n, 0, SLEEP, 1147, 1882, 0);
        daily(n, 9, STAND, 1193, 1781, 0);
        daily(n, 12, SIT, 1207, 1778, 0);
        daily(n, 18, STAND, 1193, 1781, 0);

        n = actor(roster, 116, "Ben", 265, 0, true, 0x474, null);
        stats(n, 26, 16, 13, 6, 26, 0, 0, 0, 0);
        start(n, BRITANNIA, 471, 473, 0, WANDER, 0, false, 0, 0);
        item(n, Slot.BELT.id, 601, 0, 0, 1, 0, 0, 0, 0); // two handed axe 
        daily(n, 6, WANDER, 471, 473, 0);
        daily(n, 12, EAT, 453, 471, 0);
        daily(n, 15, WANDER, 471, 473, 0);
        daily(n, 18, EAT, 453, 471, 0);
        daily(n, 21, SLEEP, 453, 471, 0);

        n = actor(roster, 117, "Thindle", 265, 32, true, 0x475, null);
        stats(n, 8, 15, 11, 1, 14, 0, 0, 0, 0);
        start(n, BRITANNIA, 1194, 1814, 0, SLEEP, 0, false, 0, 0);
        daily(n, 9, SEW, 1192, 1831, 0);
        daily(n, 12, EAT_AT_INN, 1211, 1787, 0);
        daily(n, 15, SEW, 1192, 1831, 0);
        daily(n, 21, SLEEP, 1194, 1814, 0);

        n = actor(roster, 118, "Mortude", 265, 0, true, 0x476, null);
        stats(n, 9, 11, 12, 1, 9, 0, 0, 0, 0);
        start(n, BRITANNIA, 1131, 1861, 0, TEND_SHOP, 0, false, 0, 0);
        daily(n, 0, SLEEP, 1130, 1864, 0);
        daily(n, 6, TEND_SHOP, 1131, 1862, 0);
        daily(n, 18, EAT, 1219, 1780, 0);

        n = actor(roster, 119, "Marissa", 469, 32, true, 0x477, null);
        stats(n, 9, 16, 12, 1, 9, 0, 0, 0, 0);
        start(n, BRITANNIA, 1153, 1814, 0, TEND_SHOP, 0, false, 0, 0);
        daily(n, 6, TEND_SHOP, 1153, 1814, 0);
        daily(n, 12, EAT_AT_INN, 1204, 1787, 0);
        daily(n, 15, TEND_SHOP, 1153, 1814, 0);
        daily(n, 21, SLEEP, 1150, 1802, 0);

        n = actor(roster, 120, "Arbeth", 455, 42, true, 0x478, null);
        stats(n, 13, 12, 14, 1, 13, 0, 0, 0, 0);
        start(n, BRITANNIA, 1177, 1866, 0, SEW, 0, false, 0, 0);
        daily(n, 6, SEW, 1176, 1865, 0);
        daily(n, 15, EAT_AT_INN, 1213, 1782, 0);
        daily(n, 18, SLEEP, 1155, 1865, 0);

        n = actor(roster, 121, "Grison", 455, 0, true, 0x479, null);
        stats(n, 15, 16, 14, 2, 15, 0, 0, 0, 0);
        start(n, BRITANNIA, 1079, 1719, 0, SLEEP, 0, false, 0, 0);
        daily(n, 9, TEND_SHOP, 1070, 1688, 0);
        daily(n, 18, EAT, 1077, 1711, 0);
        daily(n, 21, SLEEP, 1079, 1719, 0);

        n = actor(roster, 122, "Dorin", 452, 16, true, 0x47a, null);
        stats(n, 9, 12, 12, 1, 9, 0, 0, 0, 0);
        start(n, BRITANNIA, 1092, 1886, 0, SLEEP, 0, false, 0, 0);
        daily(n, 9, TEND_SHOP, 1073, 1871, 0);
        daily(n, 18, EAT, 1089, 1877, 0);
        daily(n, 21, SLEEP, 1092, 1886, 0);

        n = actor(roster, 123, "Meredith", 471, 32, true, 0x47b, null);
        stats(n, 9, 11, 10, 1, 9, 0, 0, 0, 0);
        start(n, BRITANNIA, 1174, 1786, 0, TAG, 0, false, 0, 0);
        daily(n, 6, TAG, 1174, 1786, 0);
        daily(n, 12, TAG, 1076, 1870, 0);
        daily(n, 15, LOITER, 1233, 1848, 2);
        daily(n, 18, SLEEP, 1101, 1884, 0);

        n = actor(roster, 124, "Hendle", 319, 48, true, 0x47c, null);
        stats(n, 17, 11, 14, 5, 17, 0, 0, 0, 0);
        start(n, BRITANNIA, 1128, 1828, 0, TEND_SHOP, 0, false, 0, 0);
        item(n, Slot.BELT.id, 614, 0, 0, 1, 0, 0, 0, 0); // cleaver
        daily(n, 6, TEND_SHOP, 1128, 1828, 0);
        daily(n, 12, STAND, 1198, 1779, 0);
        daily(n, 15, TEND_SHOP, 1128, 1828, 0);
        daily(n, 18, STAND, 1198, 1779, 0);
        daily(n, 21, SLEEP, 1146, 1771, 0);

        n = actor(roster, 125, "Ubermon", 455, 0, true, 0x47d, null);
        stats(n, 14, 15, 12, 2, 14, 0, 0, 0, 0);
        start(n, BRITANNIA, 1077, 1850, 0, TEND_SHOP, 0, false, 0, 0);
        daily(n, 6, TEND_SHOP, 1077, 1850, 0);
        daily(n, 9, TEND_SHOP, 1082, 1811, 0);
        daily(n, 15, TEND_SHOP, 1083, 1849, 0);
        daily(n, 18, EAT_AT_INN, 1200, 1787, 0);
        daily(n, 21, SLEEP, 1130, 1769, 0);

        n = actor(roster, 126, "Timothy", 455, 32, true, 0x47e, null);
        stats(n, 12, 17, 12, 2, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 1131, 1913, 0, SLEEP, 0, false, 0, 0);
        daily(n, 0, SLEEP, 1131, 1913, 0);
        daily(n, 9, TEND_SHOP, 1125, 1895, 0);

        n = actor(roster, 127, "Dr. Cat", 468, 16, true, 0x47f, null);
        stats(n, 11, 16, 12, 2, 11, 0, 0, 0, 0);
        start(n, BRITANNIA, 1167, 1768, 0, SLEEP, 0, false, 0, 0);
        daily(n, 0, TEND_SHOP, 1191, 1770, 0);
        daily(n, 3, SLEEP, 1167, 1768, 0);
        daily(n, 9, WAITER, 1191, 1769, 0);
        daily(n, 12, WAITER, 1208, 1782, 0);
        daily(n, 15, WAITER, 1191, 1777, 0);
        daily(n, 21, STAND, 1193, 1777, 0);
    }

    private static void actors128To159(List<Npc> roster) {
        Npc n;
        ObjectEntry bag;

        n = actor(roster, 128, "Phoenix", 1248, 0, true, 0x480, null);
        stats(n, 30, 30, 30, 30, 60, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 1011, 485, 1, LOITER, 3, false, 0, 0);
        item(n, Slot.HEAD.id, 383, 0, 0, 1, 0, 0, 0, 0); // magic helm
        bag = item(n, Slot.BACKPACK.id, 801, 0, 0, 1, 0, 0, 0, 0); // backpack
        item(bag, -1, 604, 0, 0, 1, 38, 22, 0, 0); // Glass Sword
        item(bag, -1, 604, 0, 0, 1, 59, 22, 2, 0); // Glass Sword
        item(bag, -1, 1138, 0, 0, 1, 52, 34, 0, 0); // guild belt
        item(n, Slot.BELT.id, 604, 0, 0, 1, 0, 0, 0, 0); // Glass Sword
        item(n, Slot.FINGER.id, 835, 0, 0, 1, 0, 0, 0, 0); // magic gauntlets
        item(n, Slot.LEGS.id, 686, 0, 0, 1, 0, 0, 0, 0); // magic leggings
        item(n, Slot.FEET.id, 587, 1, 0, 1, 0, 0, 0, 0); // boots
        item(n, Slot.TORSO.id, 666, 0, 0, 1, 0, 0, 0, 0); // magic armor
        daily(n, 0, SLEEP, 1010, 486, 0);
        daily(n, 6, LOITER, 1023, 485, 0);

        n = actor(roster, 129, "Russell", 451, 32, false, 0x481, null);
        stats(n, 12, 11, 12, 2, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 1015, 4343, 0, WAIT, 0, false, 0, 0);
        daily(n, 0, SLEEP, 2247, 1862, 0);
        daily(n, 9, TEND_SHOP, 2247, 1863, 0);
        daily(n, 18, EAT_AT_INN, 2034, 2180, 0);
        daily(n, 21, LOITER, 2031, 2177, 0);
        daily(n, 12, TEND_SHOP, 2233, 1863, 0);
        daily(n, 6, TEND_SHOP, 2233, 1863, 0);

        n = actor(roster, 130, "Dunbar", 455, 48, true, 0x482, null);
        stats(n, 14, 12, 11, 3, 14, 0, 0, 0, 0);
        start(n, BRITANNIA, 2269, 2074, 0, SLEEP, 0, false, 0, 0);
        daily(n, 0, SLEEP, 2269, 2074, 0);
        daily(n, 9, WAITER, 2253, 2078, 0);
        daily(n, 18, BAKE, 2269, 2080, 0);

        n = actor(roster, 131, "Magenta", 456, 0, true, 0x483, null);
        stats(n, 9, 12, 13, 2, 9, 0, 0, 0, 0);
        start(n, GARGOYLE, 386, 2540, 0, FARM, 0, true, 0, 0x100000);
        daily(n, 0, FARM, 386, 2540, 0);
        daily(n, 6, FARM, 386, 2540, 0);
        daily(n, 9, FARM, 386, 2540, 0);
        daily(n, 18, FARM, 386, 2540, 0);
        daily(n, 21, FARM, 386, 2540, 0);

        n = actor(roster, 132, "DoNotUse - chain", 265, 16, false, 0x484, null);
        stats(n, 12, 11, 15, 2, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 1019, 4349, 0, WAIT, 0, true, 0, 0x100000);
        daily(n, 0, SLEEP, 2153, 2211, 0);
        daily(n, 9, WANDER, 2169, 2195, 0);
        daily(n, 12, WANDER, 2168, 2124, 0);
        daily(n, 15, WANDER, 2168, 2276, 0);
        daily(n, 18, EAT, 2151, 2211, 0);
        daily(n, 21, LOITER, 2153, 2217, 0);

        n = actor(roster, 133, "Charlotte", 454, 0, true, 0x485, null);
        stats(n, 9, 10, 11, 1, 9, 0, 0, 0, 0);
        start(n, BRITANNIA, 2243, 2003, 0, SEW, 0, false, 0, 0);
        daily(n, 0, SLEEP, 2136, 2247, 0);
        daily(n, 6, SEW, 2243, 2003, 0);
        daily(n, 15, EAT_AT_INN, 2228, 2072, 0);
        daily(n, 18, SEW, 2243, 2003, 0);
        daily(n, 21, SLEEP, 2263, 2004, 0);

        n = actor(roster, 134, "Antonio", 451, 48, true, 0x486, null);
        stats(n, 14, 18, 14, 2, 14, 0, 0, 0, 0);
        start(n, BRITANNIA, 2209, 2035, 0, SIT, 0, false, 0, 0);
        item(n, Slot.BELT.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        daily(n, 6, SIT, 2209, 2035, 0);
        daily(n, 12, EAT_AT_INN, 2229, 2083, 0);
        daily(n, 15, SIT, 2209, 2035, 0);
        daily(n, 21, SLEEP, 2204, 2054, 0);

        n = actor(roster, 135, "Aurendir", 319, 32, true, 0x487, null);
        stats(n, 15, 16, 10, 12, 15, 0, 0, 0, 0);
        start(n, BRITANNIA, 2279, 2119, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BELT.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        daily(n, 9, TEND_SHOP, 2240, 2110, 0);
        daily(n, 18, EAT, 2279, 2119, 0);
        daily(n, 21, SLEEP, 2279, 2119, 0);

        n = actor(roster, 136, "Conor", 462, 16, true, 0x488, null);
        stats(n, 16, 15, 10, 10, 16, 0, 0, 0, 0);
        start(n, BRITANNIA, 2297, 2202, 2, LOITER, 0, false, 0, 0x2000000);
        item(n, Slot.BELT.id, 594, 0, 8, 1, 0, 0, 0, 0); // dagger
        daily(n, 6, LOITER, 2297, 2202, 2);
        daily(n, 12, EAT_AT_INN, 2251, 2074, 0);
        daily(n, 15, LOITER, 2297, 2202, 2);
        daily(n, 21, SLEEP, 2279, 2152, 0);

        n = actor(roster, 137, "William", 265, 32, true, 0x489, null);
        stats(n, 11, 14, 15, 1, 11, 0, 0, 0, 0);
        start(n, BRITANNIA, 2320, 1969, 0, FARM, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 618, 0, 0, 1, 0, 0, 0, 0); // scythe
        item(n, Slot.BELT.id, 618, 0, 0, 1, 0, 0, 0, 0); // scythe
        daily(n, 6, FARM, 2320, 1969, 0);
        daily(n, 12, EAT_AT_INN, 2248, 2082, 0);
        daily(n, 15, FARM, 2266, 1940, 0);
        daily(n, 21, SLEEP, 2295, 1944, 0);

        n = actor(roster, 138, "Gorn", 1249, 16, true, 0x48a, null);
        stats(n, 26, 21, 14, 14, 26, 0, 0, 650, 0);
        start(n, DUNGEONS_1, 2074, 2549, 0, LOITER, 0, false, 0, 0);
        item(n, Slot.HEAD.id, 542, 0, 0, 1, 0, 0, 0, 0); // crested helm
        bag = item(n, Slot.BELT.id, 802, 1, 0, 1, 0, 0, 0, 8); // bag
        item(bag, -1, 782, 0, 0, 1, 11, 13, 0, 0); // flaming oil
        item(bag, -1, 782, 0, 0, 1, 18, 12, 0, 0); // flaming oil
        item(bag, -1, 782, 0, 0, 1, 15, 18, 0, 0); // flaming oil
        item(bag, -1, 782, 0, 0, 1, 22, 18, 0, 0); // flaming oil
        item(bag, -1, 644, 6, 161, 33, 35, 13, 0, 0); // gold coin
        item(bag, -1, 595, 0, 20, 1, 66, 21, 0, 0); // torch
        item(bag, -1, 595, 0, 20, 1, 65, 25, 0, 0); // torch
        item(bag, -1, 595, 0, 20, 1, 66, 25, 0, 0); // torch
        item(n, Slot.HAND.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        item(n, Slot.FINGER.id, 579, 0, 0, 1, 0, 0, 0, 0); // leather gloves
        item(n, Slot.LEGS.id, 575, 0, 0, 1, 0, 0, 0, 0); // chain leggings
        item(n, Slot.FEET.id, 588, 0, 0, 1, 0, 0, 0, 0); // swamp boots
        item(n, Slot.OTHER_HAND.id, 578, 0, 0, 1, 0, 0, 0, 0); // spiked shield
        item(n, Slot.TORSO.id, 573, 0, 0, 1, 0, 0, 0, 0); // plate armour
        item(n, Slot.NECK.id, 586, 0, 0, 1, 0, 0, 0, 0); // gorget
        daily(n, 0, LOITER, 2079, 2552, 0);

        n = actor(roster, 139, "Nystul", 1244, 16, true, 0x48b, null);
        stats(n, 12, 12, 12, 12, 12, 0, 0, 12, 0);
        start(n, BRITANNIA, 927, 1067, 1, WAIT, 0, false, 0, 0x2000000);
        daily(n, 0, SLEEP, 897, 1130, 0);
        daily(n, 9, STAND, 927, 1066, 1);
        daily(n, 12, LOITER, 895, 1150, 0);
        daily(n, 18, EAT_AT_INN, 973, 1102, 0);
        daily(n, 21, LOITER, 895, 1150, 0);

        n = actor(roster, 140, "Gideon", 455, 32, true, 0x48c, null);
        stats(n, 12, 13, 12, 1, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 247, 1574, 0, SLEEP, 0, false, 0, 0);
        daily(n, 0, SLEEP, 247, 1574, 0);
        daily(n, 9, SIT, 227, 1573, 0);

        n = actor(roster, 141, "Horance", 318, 0, true, 0x48d, null);
        stats(n, 18, 19, 25, 12, 18, 0, 0, 0, 0);
        start(n, BRITANNIA, 86, 1399, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 553, 0, 8, 1, 0, 0, 0, 0); // firedoom staff
        item(n, Slot.BELT.id, 807, 0, 8, 1, 0, 0, 0, 0); // lightning
        daily(n, 9, LAB, 98, 1397, 0);
        daily(n, 21, SLEEP, 86, 1399, 0);

        n = actor(roster, 142, "Trenton Bell", 451, 0, true, 0x48e, null);
        stats(n, 20, 13, 15, 10, 20, 0, 0, 0, 0);
        start(n, BRITANNIA, 197, 1556, 0, LOITER, 0, false, 0, 0);
        item(n, Slot.BELT.id, 675, 14, 0, 1, 0, 0, 0, 0); // desk item
        daily(n, 6, LOITER, 198, 1556, 0);
        daily(n, 18, DESK_WORK, 116, 1555, 0);
        daily(n, 21, SLEEP, 108, 1559, 0);

        n = actor(roster, 143, "Dezana", 454, 48, true, 0x48f, null);
        stats(n, 13, 14, 20, 6, 13, 0, 0, 0, 0);
        start(n, BRITANNIA, 214, 1541, 0, TEND_SHOP, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 398, 0, 8, 1, 0, 0, 0, 0);
        item(n, Slot.BELT.id, 731, 0, 8, 1, 0, 0, 0, 0);
        daily(n, 6, TEND_SHOP, 214, 1541, 0);
        daily(n, 12, EAT, 215, 1527, 0);
        daily(n, 15, TEND_SHOP, 214, 1541, 0);
        daily(n, 21, SLEEP, 219, 1523, 0);

        n = actor(roster, 144, "Marta", 452, 32, true, 0x490, null);
        stats(n, 9, 11, 11, 1, 9, 0, 0, 0, 0);
        start(n, BRITANNIA, 254, 1572, 0, SHY, 0, false, 0, 0);
        item(n, Slot.BELT.id, 295, 3, 8, 1, 0, 0, 0, 0); // wedding ring
        daily(n, 6, SHY, 251, 1574, 0);
        daily(n, 21, SLEEP, 251, 1574, 0);

        n = actor(roster, 145, "Yorl", 458, 0, true, 0x491, null);
        stats(n, 19, 18, 15, 6, 19, 0, 0, 0, 0);
        start(n, BRITANNIA, 135, 1475, 2, LOITER, 0, false, 0, 0x2000000);
        daily(n, 6, LOITER, 135, 1475, 2);
        daily(n, 12, EAT, 203, 1496, 0);
        daily(n, 15, LOITER, 133, 1492, 0);
        daily(n, 21, SLEEP, 141, 1531, 0);

        n = actor(roster, 146, "Quenton", 317, 0, true, 0x492, null);
        stats(n, 13, 14, 14, 2, 13, 0, 0, 0, 0);
        start(n, BRITANNIA, 173, 1596, 0, SHY, 0, false, 0, 0);
        daily(n, 0, SHY, 199, 1622, 0);
        daily(n, 6, SHY, 173, 1599, 0);

        n = actor(roster, 147, "Stivius", 265, 48, true, 0x493, null);
        stats(n, 11, 12, 13, 1, 11, 0, 0, 0, 0);
        start(n, BRITANNIA, 187, 1623, 0, TEND_SHOP, 0, false, 0, 0);
        daily(n, 6, TEND_SHOP, 187, 1623, 0);
        daily(n, 12, TEND_SHOP, 183, 1597, 0);
        daily(n, 18, TEND_SHOP, 187, 1623, 0);
        daily(n, 21, SLEEP, 184, 1581, 0);

        n = actor(roster, 148, "Lord British", 466, 32, true, 0x494, null);
        stats(n, 30, 30, 30, 30, 30, 0, 0, 12, 0);
        start(n, BRITANNIA, 897, 1062, 0, SLEEP, 0, false, 0, 0x200000);
        item(n, Slot.BACKPACK.id, 807, 0, 8, 1, 0, 0, 0, 0); // lightning
        item(n, Slot.BELT.id, 807, 0, 8, 1, 0, 0, 0, 0); // lightning
        daily(n, 9, SIT, 936, 1062, 3);
        daily(n, 12, EAT_AT_INN, 972, 1107, 0);
        daily(n, 15, SIT, 936, 1062, 3);
        daily(n, 18, EAT_AT_INN, 972, 1107, 0);
        daily(n, 21, SLEEP, 898, 1062, 0);

        n = actor(roster, 149, "PushmePullyu", 1193, 16, true, 0x495, null);
        stats(n, 24, 20, 24, 16, 24, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 1603, 2539, 0, LOITER, 0, true, 0, 0x100000);
        daily(n, 0, LOITER, 1607, 2533, 0);

        n = actor(roster, 150, "Penumbra", 1155, 45, true, 0x496, null);
        stats(n, 12, 13, 18, 5, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 2790, 1532, 1, SLEEP, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 424, 0, 8, 1, 0, 0, 0, 0); // poison
        item(n, Slot.BELT.id, 281, 0, 8, 1, 0, 0, 0, 0); // curse
        item(n, Slot.HAND.id, 856, 0, 8, 1, 0, 0, 0, 0); // fire bolt
        daily(n, 9, SIT, 2812, 1502, 0);
        daily(n, 21, SLEEP, 2791, 1531, 0);

        n = actor(roster, 151, "Ephemerides", 1158, 32, true, 0x497, null);
        stats(n, 10, 22, 9, 4, 10, 0, 0, 0, 0);
        start(n, BRITANNIA, 2919, 1256, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BELT.id, 281, 0, 8, 1, 0, 0, 0, 0); // curse
        daily(n, 6, SLEEP, 2919, 1256, 0);
        daily(n, 15, TEND_SHOP, 2945, 1273, 1);
        daily(n, 18, EAT, 2928, 1272, 0);
        daily(n, 21, STAND, 2947, 1224, 0);

        n = actor(roster, 152, "Rob", 455, 13, true, 0x498, null);
        stats(n, 10, 13, 18, 2, 10, 0, 0, 0, 0);
        start(n, BRITANNIA, 2756, 1525, 1, SLEEP, 0, false, 0, 0);
        daily(n, 0, SLEEP, 2754, 1526, 0);
        daily(n, 9, WAITER, 2836, 1588, 0);
        daily(n, 21, WAITER, 2836, 1588, 0);

        n = actor(roster, 153, "Mariah", 1122, 13, true, 0x499, null);
        stats(n, 16, 23, 26, 3, 16, 0, 0, 50, 0);
        start(n, BRITANNIA, 2805, 1301, 1, SLEEP, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 676, 0, 8, 1, 0, 0, 0, 0);
        item(n, Slot.BELT.id, 398, 0, 8, 1, 0, 0, 0, 0);
        daily(n, 9, SIT, 2699, 1398, 0);
        daily(n, 15, LOITER, 2726, 1356, 0);
        daily(n, 18, EAT, 2811, 1307, 0);
        daily(n, 21, SLEEP, 2804, 1303, 0);

        n = actor(roster, 154, "Derydlus", 319, 16, true, 0x49a, null);
        stats(n, 18, 14, 10, 12, 18, 0, 0, 0, 0);
        start(n, BRITANNIA, 2859, 1583, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 802, 0, 0, 1, 0, 0, 0, 0); // bag
        item(n, Slot.BELT.id, 622, 0, 0, 1, 0, 0, 0, 0); // whip
        daily(n, 0, SLEEP, 2859, 1583, 0);
        daily(n, 12, STAND, 2844, 1586, 0);
        daily(n, 15, TEND_SHOP, 2828, 1576, 1);

        n = actor(roster, 155, "Dargoth", 468, 26, true, 0x49b, null);
        stats(n, 12, 14, 11, 3, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 2723, 1291, 0, EAT, 0, false, 0, 0);
        item(n, Slot.BELT.id, 618, 0, 0, 1, 0, 0, 0, 0); // scythe
        daily(n, 6, EAT, 2721, 1291, 0);
        daily(n, 9, TEND_SHOP, 2735, 1291, 0);
        daily(n, 21, SLEEP, 2727, 1307, 0);

        n = actor(roster, 156, "Aganar", 451, 32, true, 0x49c, null);
        stats(n, 13, 16, 15, 2, 13, 0, 0, 0, 0);
        start(n, BRITANNIA, 2738, 1549, 0, SLEEP, 0, false, 0, 0);
        daily(n, 12, EAT_AT_INN, 2829, 1562, 1);
        daily(n, 15, SIT, 2851, 1592, 0);
        daily(n, 18, LOITER, 2784, 1621, 0);
        daily(n, 21, SLEEP, 2738, 1549, 0);

        n = actor(roster, 157, "Manrel", 265, 48, true, 0x49d, null);
        stats(n, 14, 13, 12, 3, 14, 0, 0, 0, 0);
        start(n, BRITANNIA, 2845, 1621, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BELT.id, 618, 0, 0, 1, 0, 0, 0, 0); // scythe
        daily(n, 9, TEND_SHOP, 2839, 1623, 0);
        daily(n, 15, STAND, 2837, 1627, 0);
        daily(n, 21, SLEEP, 2845, 1623, 0);

        n = actor(roster, 158, "Thariand", 1157, 48, true, 0x49e, null);
        stats(n, 10, 11, 10, 2, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 2727, 1349, 0, LOITER, 0, false, 0, 0);
        item(n, Slot.BELT.id, 618, 0, 0, 1, 0, 0, 0, 0); // scythe
        daily(n, 6, LOITER, 2727, 1356, 0);
        daily(n, 12, SIT, 2691, 1395, 0);
        daily(n, 21, SLEEP, 2653, 1340, 0);

        n = actor(roster, 159, "Xiao", 1155, 48, true, 0x49f, null);
        stats(n, 11, 15, 30, 2, 11, 0, 0, 0, 0);
        start(n, BRITANNIA, 2635, 1074, 0, SLEEP, 0, false, 0, 0);
        daily(n, 9, TEND_SHOP, 2636, 1080, 0);
        daily(n, 21, SLEEP, 2630, 1062, 0);
    }

    private static void actors160To191(List<Npc> roster) {
        Npc n;

        n = actor(roster, 160, "Pegbyter", 318, 32, true, 0x4a0, null);
        stats(n, 13, 12, 14, 1, 13, 0, 0, 0, 0);
        start(n, DUNGEONS_2, 2409, 2461, 0, DESK_WORK, 0, true, 0, 0x100000);
        item(n, Slot.BACKPACK.id, 675, 1, 0, 1, 0, 0, 0, 0); // desk item
        item(n, Slot.BELT.id, 675, 4, 0, 1, 0, 0, 0, 0); // desk item
        item(n, Slot.HAND.id, 675, 6, 0, 1, 0, 0, 0, 0); // desk item
        item(n, Slot.OTHER_HAND.id, 675, 8, 0, 1, 0, 0, 0, 0); // desk item
        item(n, 255, 675, 8, 0, 1, 0, 0, 0, 0); // desk item
        item(n, 255, 675, 6, 0, 1, 0, 0, 0, 0); // desk item
        item(n, 255, 675, 3, 0, 1, 0, 0, 0, 0); // desk item
        item(n, 255, 675, 9, 0, 1, 0, 0, 0, 0); // desk item
        item(n, 255, 675, 13, 0, 1, 0, 0, 0, 0); // desk item
        daily(n, 0, SIT, 2411, 2461, 0);
        daily(n, 3, SLEEP, 2642, 1461, 0);
        daily(n, 6, DESK_WORK, 2409, 2461, 0);
        daily(n, 12, SIT, 2396, 2462, 1);
        daily(n, 18, DANCE, 2503, 2332, 0);

        n = actor(roster, 161, "Crimson Jack", 401, 16, true, 0x4a1, null);
        stats(n, 18, 18, 14, 10, 18, 0, 0, 0, 0);
        start(n, DUNGEONS_2, 2463, 2463, 0, LOITER, 0, true, 0, 0x120000);
        item(n, Slot.BELT.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        daily(n, 9, LOITER, 2502, 2411, 0);
        daily(n, 18, LOITER, 2463, 2463, 0);

        n = actor(roster, 162, "Sutek", 445, 48, true, 0x4a2, null);
        stats(n, 12, 13, 17, 2, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 2425, 2892, 0, LAB, 0, false, 0, 0);
        daily(n, 0, SLEEP, 2398, 2896, 0);
        daily(n, 6, LAB, 2424, 2893, 0);

        n = actor(roster, 163, "Phearcy", 455, 0, false, 0x4a3, null);
        stats(n, 14, 13, 12, 3, 14, 0, 0, 0, 0);
        start(n, BRITANNIA, 1020, 4341, 0, WAIT, 0, false, 0, 0);
        item(n, Slot.NECK.id, 955, 1, 0, 1, 0, 0, 0, 0); // amulet
        daily(n, 3, SLEEP, 2852, 1623, 0);
        daily(n, 12, WAITER, 2843, 1646, 0);
        daily(n, 0, LOITER, 2852, 1639, 0);
        daily(n, 21, SIT, 2774, 1483, 0);

        n = actor(roster, 164, "Addom", 462, 0, false, 0x4a4, null);
        stats(n, 14, 16, 14, 9, 14, 0, 0, 0, 0);
        start(n, BRITANNIA, 1010, 4343, 0, WAIT, 0, false, 0, 0);
        item(n, Slot.BELT.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        daily(n, 6, WANDER, 2722, 1671, 0);
        daily(n, 12, EAT_AT_INN, 2848, 1648, 0);
        daily(n, 15, SIT, 2848, 1648, 0);
        daily(n, 18, EAT_AT_INN, 2848, 1648, 0);
        daily(n, 21, SIT, 2848, 1648, 0);
        daily(n, 0, SLEEP, 2740, 1626, 0);

        n = actor(roster, 165, "Frank", 477, 16, false, 0x4a5, null);
        stats(n, 13, 12, 17, 7, 13, 0, 0, 0, 0);
        start(n, BRITANNIA, 1011, 4343, 0, WAIT, 0, false, 0, 0x4100);
        daily(n, 0, WAIT, 371, 599, 0);

        n = actor(roster, 166, "Thurston", 455, 28, true, 0x4a6, null);
        stats(n, 13, 12, 12, 2, -50, 0, 0, 0, 0);
        start(n, BRITANNIA, 1017, 4341, 0, IN_COMBAT, 0, false, 0, 0);
        daily(n, 0, SLEEP, 921, 1704, 0);
        daily(n, 6, TEND_SHOP, 904, 1718, 0);
        daily(n, 18, EAT_AT_INN, 976, 1815, 0);
        daily(n, 21, LOITER, 981, 1834, 0);

        n = actor(roster, 167, "Feridwyn", 455, 28, false, 0x4a7, null);
        stats(n, 14, 13, 15, 3, -50, 0, 0, 0, 0);
        start(n, BRITANNIA, 1011, 4345, 0, WAIT, 0, false, 0, 0);
        daily(n, 0, TEND_SHOP, 839, 1729, 0);

        n = actor(roster, 168, "Brita", 454, 60, true, 0x4a8, null);
        stats(n, 9, 11, 12, 1, -50, 0, 0, 0, 0);
        start(n, BRITANNIA, 1021, 4341, 0, IN_COMBAT, 0, false, 0, 0);
        daily(n, 0, SLEEP, 820, 1736, 0);
        daily(n, 18, LOITER, 835, 1720, 0);
        daily(n, 21, LOITER, 833, 1705, 0);
        daily(n, 6, LOITER, 831, 1734, 0);

        n = actor(roster, 169, "Alina", 452, 28, true, 0x4a9, null);
        stats(n, 9, 12, 13, 1, -50, 0, 0, 0, 0);
        start(n, BRITANNIA, 1013, 4340, 0, IN_COMBAT, 0, false, 0, 0);
        daily(n, 0, SLEEP, 822, 1702, 0);
        daily(n, 12, EAT, 825, 1712, 0);
        daily(n, 15, LOITER, 821, 1703, 0);
        daily(n, 6, LOITER, 821, 1701, 0);

        n = actor(roster, 170, "Merrick", 265, 48, false, 0x4aa, null);
        stats(n, 14, 13, 13, 3, 14, 0, 0, 0, 0);
        start(n, BRITANNIA, 1019, 4342, 0, WAIT, 0, true, 0, 0x100000);
        daily(n, 0, SLEEP, 843, 1702, 0);
        daily(n, 9, LOITER, 837, 1703, 0);
        daily(n, 12, EAT, 824, 1719, 0);
        daily(n, 15, LOITER, 838, 1704, 0);

        n = actor(roster, 171, "Garritt", 471, 44, true, 0x4ab, null);
        stats(n, 11, 11, 12, 3, -50, 0, 0, 0, 0);
        start(n, BRITANNIA, 1009, 4336, 0, IN_COMBAT, 0, false, 0, 0);
        daily(n, 6, TAG, 853, 1685, 0);
        daily(n, 18, LOITER, 824, 1730, 0);
        daily(n, 21, SLEEP, 819, 1734, 0);

        n = actor(roster, 172, "Morfin", 455, 16, false, 0x4ac, null);
        stats(n, 14, 13, 15, 4, 14, 0, 0, 0, 0);
        start(n, BRITANNIA, 1010, 4347, 0, WAIT, 0, true, 0, 0x100000);
        item(n, Slot.NECK.id, 955, 1, 0, 1, 0, 0, 0, 0); // amulet
        daily(n, 0, SLEEP, 954, 1718, 0);
        daily(n, 6, TEND_SHOP, 922, 1815, 0);
        daily(n, 18, EAT_AT_INN, 990, 1816, 0);
        daily(n, 21, SIT, 989, 1816, 0);

        n = actor(roster, 173, "Beverlea", 454, 13, true, 0x4ad, null);
        stats(n, 9, 12, 14, 1, -50, 0, 0, 0, 0);
        start(n, BRITANNIA, 1015, 4343, 0, IN_COMBAT, 0, false, 0, 0);
        daily(n, 21, SLEEP, 935, 1767, 0);
        daily(n, 9, EAT_AT_INN, 981, 1823, 0);
        daily(n, 12, TEND_SHOP, 949, 1768, 0);

        n = actor(roster, 174, "Komor", 449, 12, true, 0x4ae, null);
        stats(n, 9, 9, 15, 1, -50, 0, 0, 0, 0);
        start(n, BRITANNIA, 1008, 4350, 0, IN_COMBAT, 0, false, 0, 0);
        daily(n, 0, LOITER, 944, 1742, 0);

        n = actor(roster, 175, "Fenn", 450, 12, true, 0x4af, null);
        stats(n, 9, 7, 13, 1, -50, 0, 0, 0, 0);
        start(n, BRITANNIA, 1017, 4336, 0, IN_COMBAT, 0, false, 0, 0);
        daily(n, 0, LOITER, 953, 1746, 0);

        n = actor(roster, 176, "Andrew", 455, 28, true, 0x4b0, null);
        stats(n, 12, 13, 13, 3, -50, 0, 0, 0, 0);
        start(n, BRITANNIA, 1017, 4336, 0, IN_COMBAT, 0, false, 0, 0);
        daily(n, 6, TEND_SHOP, 841, 1776, 0);
        daily(n, 21, EAT_AT_INN, 991, 1823, 0);
        daily(n, 0, SLEEP, 824, 1784, 0);

        n = actor(roster, 177, "Camille", 452, 60, true, 0x4b1, null);
        stats(n, 9, 14, 13, 1, -50, 0, 0, 0, 0);
        start(n, BRITANNIA, 1020, 4340, 0, IN_COMBAT, 0, false, 0, 0);
        daily(n, 6, FARM, 808, 1648, 0);
        daily(n, 15, EAT_AT_INN, 975, 1822, 0);
        daily(n, 18, LOITER, 836, 1670, 0);
        daily(n, 21, SLEEP, 838, 1675, 0);

        n = actor(roster, 178, "Tobias", 471, 60, true, 0x4b2, null);
        stats(n, 11, 10, 12, 2, -50, 0, 0, 0, 0);
        start(n, BRITANNIA, 1020, 4342, 0, IN_COMBAT, 0, false, 0, 0);
        daily(n, 6, FARM, 804, 1656, 0);
        daily(n, 15, EAT_AT_INN, 976, 1815, 0);
        daily(n, 18, SHY, 839, 1655, 0);
        daily(n, 21, SLEEP, 838, 1654, 0);

        n = actor(roster, 179, "Polly", 454, 60, true, 0x4b3, null);
        stats(n, 9, 12, 13, 1, -50, 0, 0, 0, 0);
        start(n, BRITANNIA, 1021, 4341, 0, IN_COMBAT, 0, false, 0, 0);
        daily(n, 6, LOITER, 988, 1812, 0);
        daily(n, 9, WAITER, 992, 1822, 0);
        daily(n, 0, SLEEP, 963, 1831, 0);

        n = actor(roster, 180, "Draxinusom", 473, 48, true, 0x4b4, null);
        stats(n, 22, 16, 27, 8, 22, 0, 0, 0, 0);
        start(n, GARGOYLE, 1449, 1511, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 527, 0, 8, 1, 0, 0, 0, 0); // death bolt
        item(n, Slot.BELT.id, 398, 0, 8, 1, 0, 0, 0, 0);
        item(n, Slot.HAND.id, 676, 0, 8, 1, 0, 0, 0, 0);
        daily(n, 9, TEND_SHOP, 1512, 1516, 0);
        daily(n, 21, SLEEP, 1449, 1511, 0);

        n = actor(roster, 181, "Sin Vraal", 274, 32, true, 0x4b5, null);
        stats(n, 24, 12, 14, 6, 24, 0, 0, 0, 0);
        start(n, BRITANNIA, 2468, 726, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BELT.id, 602, 0, 0, 1, 0, 0, 0, 0); // two-handed sword
        daily(n, 0, SLEEP, 2468, 726, 0);
        daily(n, 9, LOITER, 2468, 741, 0);
        daily(n, 18, LOITER, 2471, 727, 0);

        n = actor(roster, 182, "Naxalitor", 473, 48, true, 0x4b6, null);
        stats(n, 19, 15, 16, 6, 19, 0, 0, 0, 0);
        start(n, GARGOYLE, 1614, 1517, 0, TEND_SHOP, 0, false, 0, 0);
        daily(n, 6, TEND_SHOP, 1614, 1517, 0);
        daily(n, 21, SLEEP, 1616, 1527, 0);

        n = actor(roster, 183, "Healer", 1250, 0, true, 0x4b7, null);
        stats(n, 14, 17, 23, 12, 14, 0, 0, 0, 0);
        start(n, GARGOYLE, 1609, 1463, 0, SLEEP, 0, false, 0, 0);
        daily(n, 0, SLEEP, 1609, 1464, 0);
        daily(n, 9, TEND_SHOP, 1620, 1475, 0);

        n = actor(roster, 184, "Bolesh", 274, 0, true, 0x4b8, null);
        stats(n, 25, 18, 12, 12, 25, 0, 0, 0, 0);
        start(n, GARGOYLE, 1620, 1464, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.NECK.id, 955, 1, 0, 1, 0, 0, 0, 0); // amulet
        daily(n, 0, SLEEP, 1622, 1462, 0);
        daily(n, 9, TEND_SHOP, 1622, 1462, 0);

        n = actor(roster, 185, "Foodmaker", 473, 0, true, 0x4b9, null);
        stats(n, 14, 12, 15, 6, 14, 0, 0, 0, 0);
        start(n, GARGOYLE, 1424, 1368, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BELT.id, 885, 0, 0, 1, 0, 0, 0, 0); // Fellowship Staff
        item(n, Slot.NECK.id, 955, 1, 0, 1, 0, 0, 0, 0); // amulet
        daily(n, 9, TEND_SHOP, 1508, 1423, 0);
        daily(n, 21, SLEEP, 1424, 1368, 0);

        n = actor(roster, 186, "Goodscrafter", 473, 32, true, 0x4ba, null);
        stats(n, 16, 12, 12, 2, 16, 0, 0, 0, 0);
        start(n, GARGOYLE, 1431, 1365, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.NECK.id, 955, 1, 0, 1, 0, 0, 0, 0); // amulet
        daily(n, 9, TEND_SHOP, 1518, 1474, 0);
        daily(n, 18, SLEEP, 1431, 1365, 0);

        n = actor(roster, 187, "Farmer Krill", 473, 0, true, 0x4bb, null);
        stats(n, 16, 12, 12, 2, 16, 0, 0, 0, 0);
        start(n, GARGOYLE, 1686, 1363, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 618, 0, 0, 1, 0, 0, 0, 0); // scythe
        item(n, Slot.BELT.id, 618, 0, 0, 1, 0, 0, 0, 0); // scythe
        item(n, Slot.HAND.id, 618, 0, 0, 1, 0, 0, 0, 0); // scythe
        daily(n, 0, SLEEP, 1686, 1363, 0);
        daily(n, 9, FARM, 1697, 1324, 0);

        n = actor(roster, 188, "Lensmaker", 473, 16, true, 0x4bc, null);
        stats(n, 15, 12, 14, 2, 15, 0, 0, 0, 0);
        start(n, GARGOYLE, 1782, 1398, 0, LOITER, 0, false, 0, 0);
        item(n, Slot.NECK.id, 955, 1, 0, 1, 0, 0, 0, 0); // amulet
        daily(n, 6, LOITER, 1782, 1398, 0);
        daily(n, 9, LOITER, 1782, 1398, 0);
        daily(n, 21, SLEEP, 1782, 1415, 0);

        n = actor(roster, 189, "Farmer Nash", 274, 16, true, 0x4bd, null);
        stats(n, 20, 12, 12, 6, 20, 0, 0, 0, 0);
        start(n, GARGOYLE, 1413, 1368, 0, SLEEP, 0, false, 0, 0);
        daily(n, 9, TEND_SHOP, 1450, 1345, 0);
        daily(n, 21, SLEEP, 1413, 1368, 0);

        n = actor(roster, 190, "Weaponsmith", 274, 16, true, 0x4be, null);
        stats(n, 15, 13, 14, 1, 15, 0, 0, 0, 0);
        start(n, GARGOYLE, 1692, 1377, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 668, 4, 8, 1, 0, 0, 2, 0); // sword blank
        item(n, Slot.BELT.id, 994, 0, 8, 1, 0, 0, 0, 0); // tongs
        item(n, Slot.HAND.id, 994, 0, 0, 1, 0, 0, 0, 0); // tongs
        item(n, Slot.OTHER_HAND.id, 668, 0, 8, 1, 0, 0, 1, 0); // sword blank
        item(n, 255, 668, 0, 0, 1, 14, 10, 1, 0); // sword blank
        daily(n, 9, BLACKSMITH, 1615, 1415, 0);
        daily(n, 21, SLEEP, 1692, 1377, 0);

        n = actor(roster, 191, "Beh Lem", 475, 16, true, 0x4bf, null);
        stats(n, 23, 24, 26, 9, 23, 0, 0, 120, 0);
        start(n, GARGOYLE, 1828, 1757, 0, LOITER, 0, false, 0, 0);
        item(n, Slot.HEAD.id, 542, 0, 0, 1, 0, 0, 0, 0); // crested helm
        item(n, Slot.BACKPACK.id, 605, 0, 8, 1, 0, 0, 0, 0); // boomerang
        item(n, Slot.BELT.id, 584, 0, 0, 1, 0, 0, 0, 0); // kidney belt
        daily(n, 0, SLEEP, 1830, 1547, 0);
        daily(n, 6, LOITER, 1828, 1757, 0);
    }

    private static void actors192To223(List<Npc> roster) {
        Npc n;
        ObjectEntry bag;

        n = actor(roster, 192, "Caretaker", 473, 32, true, 0x4c0, null);
        stats(n, 18, 15, 16, 10, 18, 0, 0, 0, 0);
        start(n, GARGOYLE, 1568, 1579, 0, TEND_SHOP, 0, false, 0, 0);
        daily(n, 6, TEND_SHOP, 1568, 1579, 0);
        daily(n, 18, SLEEP, 1445, 1513, 0);

        n = actor(roster, 193, "Snakecharmer", 274, 0, true, 0x4c1, null);
        stats(n, 16, 15, 14, 9, 16, 0, 0, 0, 0);
        start(n, GARGOYLE, 1428, 1640, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BELT.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        daily(n, 9, LOITER, 1449, 1640, 0);
        daily(n, 21, SLEEP, 1428, 1640, 0);

        n = actor(roster, 194, "Jehanne", 454, 16, false, 0x4c2, null);
        stats(n, 12, 12, 12, 1, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 1012, 4345, 0, WAIT, 0, false, 0, 0);
        daily(n, 0, SLEEP, 1514, 2760, 0);
        daily(n, 18, EAT_AT_INN, 1464, 2767, 0);
        daily(n, 21, SIT, 1465, 2767, 0);
        daily(n, 6, TEND_SHOP, 1508, 2729, 0);

        n = actor(roster, 195, "John_Paul", 451, 48, false, 0x4c3, null);
        stats(n, 12, 15, 14, 5, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 1014, 4346, 0, WAIT, 0, false, 0, 0);
        daily(n, 0, SLEEP, 1436, 2724, 0);
        daily(n, 6, WANDER, 1428, 2742, 0);
        daily(n, 12, EAT_AT_INN, 1457, 2760, 0);
        daily(n, 15, WANDER, 1462, 2810, 0);
        daily(n, 18, EAT_AT_INN, 1464, 2762, 0);
        daily(n, 21, SIT, 1464, 2762, 0);

        n = actor(roster, 196, "Richter", 304, 0, false, 0x4c4, null);
        stats(n, 14, 14, 12, 4, 14, 0, 0, 0, 0);
        start(n, BRITANNIA, 1014, 4344, 0, WAIT, 0, false, 0, 0);
        item(n, Slot.BELT.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        item(n, Slot.NECK.id, 955, 1, 0, 1, 0, 0, 0, 0); // amulet
        daily(n, 0, SLEEP, 1415, 2760, 0);
        daily(n, 18, EAT_AT_INN, 1464, 2768, 0);
        daily(n, 21, SIT, 1464, 2769, 0);
        daily(n, 6, TEND_SHOP, 1448, 2711, 0);
        daily(n, 9, BLACKSMITH, 1446, 2712, 0);

        n = actor(roster, 197, "Valkadesh", 274, 32, true, 0x4c5, null);
        stats(n, 20, 18, 22, 10, 20, 0, 0, 0, 0);
        start(n, GARGOYLE, 1820, 1547, 0, SLEEP, 0, false, 0, 0);
        daily(n, 9, LOITER, 1822, 1549, 0);
        daily(n, 21, SLEEP, 1815, 1547, 0);

        n = actor(roster, 198, "Jordan", 462, 32, false, 0x4c6, null);
        stats(n, 12, 13, 14, 8, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 1009, 4343, 0, WAIT, 0, false, 0, 0);
        item(n, Slot.BELT.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        daily(n, 0, SLEEP, 1496, 2760, 0);
        daily(n, 18, EAT, 1496, 2757, 0);
        daily(n, 21, SIT, 1450, 2771, 0);
        daily(n, 6, TEND_SHOP, 1441, 2823, 0);

        n = actor(roster, 199, "Denton", 464, 32, false, 0x4c7, null);
        stats(n, 16, 18, 15, 6, 16, 0, 0, 0, 0);
        start(n, BRITANNIA, 1008, 4338, 0, WAIT, 0, false, 0, 0);
        item(n, Slot.BELT.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        daily(n, 0, TEND_SHOP, 1471, 2765, 0);
        daily(n, 6, TEND_SHOP, 1461, 2748, 0);
        daily(n, 3, TEND_SHOP, 1451, 2749, 0);
        daily(n, 9, TEND_SHOP, 1473, 2760, 0);
        daily(n, 12, WAITER, 1470, 2761, 0);
        daily(n, 15, TEND_SHOP, 1472, 2770, 0);
        daily(n, 18, WAITER, 1470, 2762, 0);

        n = actor(roster, 200, "Tory", 469, 16, false, 0x4c8, null);
        stats(n, 12, 12, 15, 1, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 1009, 4349, 0, WAIT, 0, false, 0, 0);
        daily(n, 21, SLEEP, 1494, 2733, 0);
        daily(n, 9, LOITER, 1492, 2727, 0);
        daily(n, 12, EAT_AT_INN, 1457, 2765, 0);
        daily(n, 15, TEND_SHOP, 1477, 2711, 0);
        daily(n, 18, EAT_AT_INN, 1459, 2765, 0);

        n = actor(roster, 201, "Leigh", 456, 32, false, 0x4c9, null);
        stats(n, 11, 12, 12, 1, 11, 0, 0, 0, 0);
        start(n, BRITANNIA, 1017, 4344, 0, WAIT, 0, false, 0, 0);
        daily(n, 21, SLEEP, 1426, 2724, 0);
        daily(n, 6, TEND_SHOP, 1417, 2729, 0);
        daily(n, 18, EAT_AT_INN, 1455, 2768, 0);

        n = actor(roster, 202, "Ian", 451, 0, false, 0x4ca, null);
        stats(n, 14, 15, 16, 8, 14, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4336, 0, WAIT, 0, false, 0, 0);
        item(n, Slot.BELT.id, 885, 0, 0, 1, 0, 0, 0, 0); // Fellowship Staff
        item(n, Slot.NECK.id, 955, 1, 0, 1, 0, 0, 0, 0); // amulet
        daily(n, 6, STAND, 1768, 2928, 0);
        daily(n, 21, SLEEP, 1798, 2905, 0);

        n = actor(roster, 203, "Cador", 455, 0, false, 0x4cb, null);
        stats(n, 14, 11, 12, 1, 14, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4344, 0, WAIT, 0, false, 0, 0);
        item(n, Slot.BELT.id, 624, 0, 0, 1, 0, 0, 0, 0); // pick
        item(n, Slot.HAND.id, 624, 0, 0, 1, 0, 0, 0, 0); // pick
        item(n, Slot.NECK.id, 955, 1, 0, 1, 0, 0, 0, 0); // amulet
        daily(n, 6, TEND_SHOP, 2150, 1063, 0);
        daily(n, 9, MINE, 2120, 952, 0);
        daily(n, 18, EAT_AT_INN, 2201, 1249, 0);
        daily(n, 21, SIT, 2203, 1250, 0);
        daily(n, 0, SLEEP, 2177, 1062, 0);

        n = actor(roster, 204, "Mara", 463, 0, false, 0x4cc, null);
        stats(n, 14, 13, 12, 4, 14, 0, 0, 0, 0);
        start(n, BRITANNIA, 1023, 4341, 0, WAIT, 0, false, 0, 0);
        item(n, Slot.BELT.id, 624, 0, 0, 1, 0, 0, 0, 0); // pick
        item(n, Slot.HAND.id, 624, 0, 0, 1, 0, 0, 0, 0); // pick
        daily(n, 6, LOITER, 2151, 1080, 0);
        daily(n, 9, MINE, 2095, 949, 0);
        daily(n, 18, EAT_AT_INN, 2195, 1249, 0);
        daily(n, 21, SIT, 2195, 1250, 0);
        daily(n, 0, SLEEP, 2214, 1064, 0);

        n = actor(roster, 205, "Zaksam", 462, 0, false, 0x4cd, null);
        stats(n, 16, 15, 13, 12, 16, 0, 0, 0, 0);
        start(n, BRITANNIA, 1023, 4342, 0, WAIT, 0, false, 0, 0);
        item(n, Slot.BELT.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        daily(n, 21, SLEEP, 2212, 1174, 0);
        daily(n, 6, TEND_SHOP, 2207, 1190, 0);
        daily(n, 18, EAT_AT_INN, 2181, 1254, 0);

        n = actor(roster, 206, "Eldroth", 455, 0, false, 0x4ce, null);
        stats(n, 10, 12, 14, 1, 10, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);
        daily(n, 21, SLEEP, 2214, 1110, 0);
        daily(n, 6, EAT, 2217, 1108, 0);
        daily(n, 9, TEND_SHOP, 2216, 1124, 0);

        n = actor(roster, 207, "Yongi", 455, 0, false, 0x4cf, null);
        stats(n, 12, 12, 12, 1, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 1009, 4338, 0, WAIT, 0, false, 0, 0);
        daily(n, 3, SLEEP, 2168, 1240, 0);
        daily(n, 12, WAITER, 2193, 1250, 0);

        n = actor(roster, 208, "Blorn", 265, 0, true, 0x4d0, null);
        stats(n, 12, 13, 11, 5, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 824, 1878, 0, WAIT, 0, false, 0, 0);
        item(n, Slot.BELT.id, 594, 0, 8, 1, 0, 0, 0, 0); // dagger
        daily(n, 0, WAIT, 817, 1880, 0);

        n = actor(roster, 209, "Auston", 451, 0, false, 0x4d1, null);
        stats(n, 12, 11, 12, 2, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 1013, 4346, 0, WAIT, 0, false, 0, 0);
        daily(n, 6, LOITER, 2184, 1129, 0);
        daily(n, 9, DESK_WORK, 2165, 1146, 0);
        daily(n, 18, LOITER, 2184, 1129, 0);
        daily(n, 21, SLEEP, 2181, 1125, 0);

        n = actor(roster, 210, "Liana", 454, 0, false, 0x4d2, null);
        stats(n, 10, 12, 14, 1, 10, 0, 0, 0, 0);
        start(n, BRITANNIA, 1012, 4341, 0, WAIT, 0, false, 0, 0);
        daily(n, 6, LOITER, 2183, 1157, 0);
        daily(n, 9, TEND_SHOP, 2180, 1141, 0);
        daily(n, 18, LOITER, 2182, 1155, 0);
        daily(n, 21, SLEEP, 2183, 1158, 0);

        n = actor(roster, 211, "Hyth_Guard2", 475, 16, true, 0x4d3, null);
        stats(n, 18, 16, 16, 10, 18, 0, 0, 0, 0);
        start(n, BRITANNIA, 2918, 2821, 0, WAIT, 8, false, 0x10, 0x100);
        bag = item(n, Slot.BACKPACK.id, 801, 0, 0, 1, 0, 0, 0, 8); // backpack
        item(bag, -1, 377, 15, 0, 1, 43, 19, 1, 0); // food item
        item(bag, -1, 377, 15, 0, 1, 29, 15, 1, 0); // food item
        item(bag, -1, 377, 15, 0, 1, 33, 24, 0, 0); // food item
        item(n, Slot.HAND.id, 605, 0, 8, 1, 0, 0, 0, 0); // boomerang
        item(n, Slot.TORSO.id, 569, 0, 0, 1, 0, 0, 0, 0); // leather armour
        daily(n, 6, PATROL, 2923, 2816, 0);

        n = actor(roster, 212, "Yvella", 452, 16, false, 0x4d4, null);
        stats(n, 9, 12, 11, 1, 9, 0, 0, 0, 0);
        start(n, BRITANNIA, 1015, 4340, 0, WAIT, 0, false, 0, 0);
        item(n, Slot.NECK.id, 955, 1, 0, 1, 0, 0, 0, 0); // amulet
        daily(n, 6, LOITER, 2185, 1063, 0);
        daily(n, 9, LOITER, 2195, 1064, 0);
        daily(n, 18, EAT, 2183, 1060, 0);
        daily(n, 21, SLEEP, 2183, 1062, 0);

        n = actor(roster, 213, "Catherine", 471, 34, false, 0x4d5, null);
        stats(n, 8, 9, 11, 1, 8, 0, 0, 0, 0);
        start(n, BRITANNIA, 1022, 4340, 0, WAIT, 0, true, 0, 0x100000);
        daily(n, 6, LOITER, 2187, 1067, 0);
        daily(n, 9, LOITER, 2196, 1068, 0);
        daily(n, 12, SIT, 2035, 1226, 0);
        daily(n, 15, LOITER, 2197, 1068, 0);
        daily(n, 18, EAT, 2189, 1059, 0);
        daily(n, 21, SLEEP, 2187, 1067, 0);

        n = actor(roster, 214, "Hyth_Guard3", 475, 0, true, 0x4d6, null);
        stats(n, 20, 15, 22, 8, 20, 0, 0, 0, 0);
        start(n, BRITANNIA, 2935, 2820, 0, WAIT, 0, false, 0x10, 0x100);
        bag = item(n, Slot.BELT.id, 802, 1, 0, 1, 0, 0, 0, 8); // bag
        item(bag, -1, 377, 15, 0, 1, 3, 7, 1, 0); // food item
        item(bag, -1, 377, 11, 0, 1, 52, 42, 1, 0); // food item
        item(bag, -1, 377, 15, 0, 1, 58, 22, 0, 0); // food item
        item(n, Slot.HAND.id, 590, 0, 0, 1, 0, 0, 0, 0); // club
        item(n, Slot.TORSO.id, 569, 0, 0, 1, 0, 0, 0, 0); // leather armour
        daily(n, 6, PATROL, 2923, 2816, 0);

        n = actor(roster, 215, "Ansikart", 473, 16, false, 0x4d7, null);
        stats(n, 16, 15, 18, 10, 16, 0, 0, 0, 0);
        start(n, BRITANNIA, 1019, 4346, 0, WAIT, 0, false, 0, 0);
        daily(n, 6, LOITER, 2054, 1143, 0);
        daily(n, 9, TEND_SHOP, 2043, 1146, 0);
        daily(n, 0, SLEEP, 2007, 1142, 0);

        n = actor(roster, 216, "Wis_Sur", 473, 16, false, 0x4d8, null);
        stats(n, 18, 15, 22, 8, 18, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4343, 0, WAIT, 0, false, 0, 0x400000);
        item(n, Slot.BELT.id, 424, 0, 8, 1, 0, 0, 0, 0); // poison
        item(n, Slot.OTHER_HAND.id, 527, 0, 8, 1, 0, 0, 0, 0); // death bolt
        daily(n, 0, SLEEP, 2011, 1203, 0);
        daily(n, 9, TEND_SHOP, 2008, 1207, 0);
        daily(n, 18, STAND, 2008, 1209, 0);

        n = actor(roster, 217, "Anmanivas", 475, 0, false, 0x4d9, null);
        stats(n, 10, 14, 10, 7, 17, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4347, 0, WAIT, 0, false, 0, 0);
        daily(n, 0, SLEEP, 2072, 1190, 0);
        daily(n, 6, SIT, 2024, 1163, 0);

        n = actor(roster, 218, "Foranamo", 475, 0, false, 0x4da, null);
        stats(n, 16, 15, 10, 7, 16, 0, 0, 0, 0);
        start(n, BRITANNIA, 1009, 4351, 0, WAIT, 0, false, 0, 0);
        daily(n, 0, SLEEP, 2071, 1202, 0);
        daily(n, 6, SIT, 2023, 1162, 0);

        n = actor(roster, 219, "Hyth_Guard1", 274, 16, true, 0x4db, null);
        stats(n, 16, 14, 18, 15, 16, 0, 0, 0, 0);
        start(n, BRITANNIA, 2928, 2821, 0, WAIT, 0, false, 0x10, 0x100);
        item(n, Slot.HEAD.id, 1236, 0, 0, 1, 0, 0, 0, 0); // gargish helm
        bag = item(n, Slot.BACKPACK.id, 801, 0, 0, 1, 0, 0, 0, 8); // backpack
        item(bag, -1, 649, 0, 136, 1, 43, 13, 0, 0); // venom
        item(bag, -1, 649, 0, 136, 1, 38, 13, 0, 0); // venom
        item(bag, -1, 377, 7, 0, 1, 70, 15, 0, 0); // food item
        item(bag, -1, 377, 7, 0, 1, 69, 32, 0, 0); // food item
        item(bag, -1, 641, 27, 75, 1, 48, 38, 1, 0); // key
        item(bag, -1, 645, 0, 8, 1, 30, 28, 0, 0); // gold nugget
        item(bag, -1, 645, 0, 8, 1, 23, 18, 0, 0); // gold nugget
        item(bag, -1, 645, 0, 8, 1, 33, 20, 0, 0); // gold nugget
        item(bag, -1, 937, 4, 0, 1, 19, 13, 0, 0); // Gargoyle jewelry
        item(n, Slot.HAND.id, 603, 0, 0, 1, 0, 0, 0, 0); // halberd
        item(n, Slot.LEGS.id, 576, 0, 0, 1, 0, 0, 1, 0); // plate leggings
        item(n, Slot.TORSO.id, 573, 0, 0, 1, 0, 0, 0, 0); // plate armour
        daily(n, 6, PACE_HORIZONTAL, 2925, 2820, 0);

        n = actor(roster, 220, "Petroph", 265, 16, true, 0x4dc, null);
        stats(n, 10, 11, 13, 1, 10, 0, 0, 0, 0);
        start(n, BRITANNIA, 1704, 1851, 0, WAIT, 0, false, 0, 0);
        daily(n, 0, SLEEP, 1701, 1853, 0);
        daily(n, 6, TEND_SHOP, 1717, 1851, 0);
        daily(n, 12, TEND_SHOP, 1762, 1855, 0);

        n = actor(roster, 221, "Leodon", 459, 16, true, 0x4dd, null);
        stats(n, 15, 19, 15, 11, 15, 0, 0, 320, 0);
        start(n, BRITANNIA, 1704, 1879, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.HEAD.id, 638, 0, 0, 1, 0, 0, 1, 0); // Caddellite Helmet
        bag = item(n, Slot.BELT.id, 802, 0, 0, 1, 0, 0, 0, 8); // bag
        item(bag, -1, 644, 7, 0, 1, 12, 12, 0, 0); // gold coin
        item(bag, -1, 616, 9, 8, 1, 27, 12, 0, 0); // bottle
        item(bag, -1, 628, 11, 8, 1, 39, 11, 0, 0); // cup
        item(bag, -1, 595, 0, 8, 1, 56, 17, 0, 0); // torch
        item(bag, -1, 296, 0, 0, 1, 34, 26, 0, 0); // ring of invisibility
        item(bag, -1, 608, 0, 0, 1, 54, 36, 0, 0); // decorative sword
        item(bag, -1, 782, 0, 8, 1, 0, 0, 0, 0); // flaming oil
        item(bag, -1, 782, 0, 8, 1, 0, 0, 0, 0); // flaming oil
        item(bag, -1, 782, 0, 8, 1, 0, 0, 0, 0); // flaming oil
        item(bag, -1, 602, 0, 8, 1, 0, 0, 0, 0); // two-handed sword
        daily(n, 0, TAG, 1746, 1849, 0);
        daily(n, 3, SLEEP, 1704, 1879, 0);
        daily(n, 9, EAT_AT_INN, 1757, 1859, 0);

        n = actor(roster, 222, "Homer", 451, 16, true, 0x4de, null);
        stats(n, 15, 14, 14, 7, 15, 0, 0, 0, 0);
        start(n, BRITANNIA, 1685, 1914, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BELT.id, 594, 0, 8, 1, 0, 0, 0, 0); // dagger
        daily(n, 0, SLEEP, 1685, 1914, 0);
        daily(n, 9, SIT, 1762, 1848, 0);
        daily(n, 21, LOITER, 1832, 1895, 2);

        n = actor(roster, 223, "Leonna", 459, 16, true, 0x4df, null);
        stats(n, 15, 15, 18, 9, 15, 0, 0, 270, 0);
        start(n, BRITANNIA, 1705, 1877, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.HEAD.id, 539, 0, 0, 1, 0, 0, 0, 0); // chain coif
        item(n, Slot.BACKPACK.id, 659, 0, 0, 1, 0, 0, 0, 0); // mace
        item(n, Slot.BELT.id, 602, 0, 0, 1, 0, 0, 0, 0); // two-handed sword
        item(n, Slot.FEET.id, 587, 0, 0, 1, 0, 0, 0, 0); // boots
        item(n, Slot.OTHER_HAND.id, 609, 0, 0, 1, 0, 0, 0, 0); // kite shield
        item(n, Slot.TORSO.id, 571, 0, 0, 1, 0, 0, 0, 0); // chain armour
        daily(n, 0, TAG, 1731, 1863, 0);
        daily(n, 3, SLEEP, 1705, 1877, 0);
        daily(n, 12, EAT_AT_INN, 1748, 1856, 0);
    }

    private static void actors224To255(List<Npc> roster) {
        Npc n;
        ObjectEntry bag;

        n = actor(roster, 224, "Captain Fox", 460, 32, true, 0x4e0, null);
        stats(n, 15, 15, 20, 7, 15, 0, 0, 0, 0);
        start(n, BRITANNIA, 1737, 1879, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BELT.id, 602, 0, 0, 1, 0, 0, 0, 0); // two-handed sword
        daily(n, 0, TAG, 1740, 1857, 0);
        daily(n, 3, SLEEP, 1737, 1879, 0);
        daily(n, 9, EAT_AT_INN, 1755, 1855, 0);

        n = actor(roster, 225, "Shawn", 455, 16, true, 0x4e1, null);
        stats(n, 24, 22, 12, 20, 24, 0, 0, 0, 0);
        start(n, BRITANNIA, 1744, 1852, 0, WAITER, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 616, 14, 0, 1, 0, 0, 2, 0); // bottle
        item(n, Slot.BELT.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        daily(n, 0, SLEEP, 1700, 1847, 0);
        daily(n, 6, WAITER, 1746, 1852, 0);
        daily(n, 21, WAITER, 1719, 1851, 0);

        n = actor(roster, 226, "Captain Elad", 458, 48, true, 0x4e2, null);
        stats(n, 19, 15, 12, 7, 19, 0, 0, 0, 0);
        start(n, BRITANNIA, 1720, 1881, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BELT.id, 602, 0, 0, 1, 0, 0, 0, 0); // two-handed sword
        daily(n, 0, TAG, 1752, 1852, 0);
        daily(n, 3, SLEEP, 1720, 1881, 0);
        daily(n, 12, EAT_AT_INN, 1748, 1859, 0);

        n = actor(roster, 227, "Johann", 468, 16, true, 0x4e3, null);
        stats(n, 11, 12, 12, 5, 11, 0, 0, 0, 0);
        start(n, BRITANNIA, 1719, 1913, 0, SLEEP, 0, false, 0, 0);
        daily(n, 0, SLEEP, 1719, 1913, 0);
        daily(n, 9, STAND, 1736, 1853, 0);
        daily(n, 12, SIT, 1742, 1848, 0);
        daily(n, 15, STAND, 1736, 1853, 0);
        daily(n, 18, SIT, 1742, 1848, 0);

        n = actor(roster, 228, "Fentrissa", 463, 32, true, 0x4e4, null);
        stats(n, 14, 16, 17, 8, 14, 0, 0, 0, 0);
        start(n, BRITANNIA, 1748, 1916, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BELT.id, 594, 0, 8, 1, 0, 0, 0, 0); // dagger
        daily(n, 9, TEND_SHOP, 1751, 1910, 0);
        daily(n, 12, STAND, 1736, 1851, 0);
        daily(n, 15, TEND_SHOP, 1751, 1910, 0);
        daily(n, 18, SLEEP, 1748, 1916, 0);

        n = actor(roster, 229, "Budo", 455, 0, true, 0x4e5, null);
        stats(n, 14, 13, 13, 4, 14, 0, 0, 0, 0);
        start(n, BRITANNIA, 1720, 1831, 0, LOITER, 0, false, 0, 0);
        daily(n, 0, SLEEP, 1718, 1834, 0);
        daily(n, 6, LOITER, 1718, 1834, 0);
        daily(n, 9, TEND_SHOP, 1718, 1834, 0);
        daily(n, 21, EAT, 1718, 1834, 0);

        n = actor(roster, 230, "Enrik", 304, 32, true, 0x4e6, null);
        stats(n, 22, 14, 14, 7, 22, 0, 0, 0, 0);
        start(n, BRITANNIA, 1658, 1913, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 994, 0, 0, 1, 0, 0, 0, 0); // tongs
        item(n, Slot.BELT.id, 602, 0, 0, 1, 0, 0, 0, 0); // two-handed sword
        daily(n, 0, TAG, 1736, 1857, 0);
        daily(n, 3, SLEEP, 1658, 1913, 0);
        daily(n, 9, BLACKSMITH, 1654, 1896, 0);
        daily(n, 18, STAND, 1736, 1857, 0);

        n = actor(roster, 231, "Mandy", 454, 13, false, 0x4e7, null);
        stats(n, 9, 12, 13, 2, 9, 0, 0, 0, 0);
        start(n, BRITANNIA, 1015, 4340, 0, WAIT, 0, false, 0, 0);
        daily(n, 3, SLEEP, 1767, 1876, 0);
        daily(n, 9, LOITER, 1614, 1813, 0);
        daily(n, 12, WAITER, 1605, 1815, 0);

        n = actor(roster, 232, "Seggallion", 464, 16, true, 0x4e8, null);
        stats(n, 28, 21, 20, 21, 28, 0, 0, 850, 0);
        start(n, BRITANNIA, 1577, 2958, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.HEAD.id, 1264, 0, 0, 1, 0, 0, 0, 0); // winged helm
        bag = item(n, Slot.BACKPACK.id, 801, 0, 0, 1, 0, 0, 0, 8); // backpack
        item(bag, -1, 595, 0, 8, 1, 16, 15, 0, 0); // torch
        item(bag, -1, 645, 1, 8, 1, 34, 11, 0, 0); // gold nugget
        item(n, Slot.BELT.id, 602, 0, 8, 1, 0, 0, 0, 0); // two-handed sword
        item(n, Slot.LEGS.id, 576, 0, 0, 1, 0, 0, 0, 0); // plate leggings
        item(n, Slot.FEET.id, 587, 0, 0, 1, 0, 0, 0, 0); // boots
        item(n, Slot.TORSO.id, 573, 0, 0, 1, 0, 0, 0, 0); // plate armour
        daily(n, 0, SLEEP, 1577, 2958, 0);
        daily(n, 9, EAT_AT_INN, 1786, 2873, 0);
        daily(n, 12, SIT, 1656, 2878, 0);
        daily(n, 15, EAT_AT_INN, 1786, 2873, 0);

        n = actor(roster, 233, "Tessa", 881, 16, true, 0x4e9, null);
        stats(n, 13, 13, 15, 2, 13, 0, 0, 0, 0);
        start(n, BRITANNIA, 1666, 2869, 0, SIT, 0, false, 0, 0);
        daily(n, 6, SIT, 1666, 2869, 0);
        daily(n, 9, EAT, 1694, 2902, 0);
        daily(n, 12, SIT, 1666, 2869, 0);
        daily(n, 21, SLEEP, 1633, 2901, 0);

        n = actor(roster, 234, "Simon", 882, 16, true, 0x4ea, null);
        stats(n, 24, 21, 14, 9, 24, 0, 0, 0, 0);
        start(n, BRITANNIA, 1658, 2866, 0, SIT, 0, false, 0, 0);
        daily(n, 0, SLEEP, 1633, 2905, 0);
        daily(n, 6, SIT, 1658, 2866, 0);
        daily(n, 9, EAT, 1686, 2901, 0);
        daily(n, 12, SIT, 1658, 2866, 0);
        daily(n, 21, SLEEP, 1632, 2905, 0);

        n = actor(roster, 235, "Koranada", 462, 48, true, 0x4eb, null);
        stats(n, 12, 14, 13, 2, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 1666, 2901, 0, LOITER, 0, false, 0, 0);
        daily(n, 6, LOITER, 1666, 2901, 0);
        daily(n, 12, SIT, 1670, 2875, 0);
        daily(n, 15, TEND_SHOP, 1792, 2856, 0);
        daily(n, 21, SLEEP, 1558, 2935, 0);

        n = actor(roster, 236, "Loubet", 460, 32, true, 0x4ec, null);
        stats(n, 18, 26, 12, 24, 18, 0, 0, 300, 0);
        start(n, BRITANNIA, 1663, 2981, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.HEAD.id, 542, 0, 0, 1, 0, 0, 0, 0); // crested helm
        item(n, Slot.BELT.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        daily(n, 9, TEND_SHOP, 1710, 2977, 1);
        daily(n, 18, STAND, 1769, 2864, 0);
        daily(n, 21, SLEEP, 1663, 2981, 0);

        n = actor(roster, 237, "de Hugh", 464, 32, true, 0x4ed, null);
        stats(n, 22, 23, 15, 19, 22, 0, 0, 0, 0);
        start(n, BRITANNIA, 1558, 2943, 0, SLEEP, 0, false, 0, 0);
        daily(n, 0, SLEEP, 1558, 2943, 0);
        daily(n, 9, EAT_AT_INN, 1771, 2867, 0);
        daily(n, 12, SIT, 1663, 2882, 0);
        daily(n, 15, LOITER, 1704, 2885, 0);

        n = actor(roster, 238, "Morchella", 463, 0, true, 0x4ee, null);
        stats(n, 13, 12, 20, 7, 13, 0, 0, 0, 0);
        start(n, BRITANNIA, 1864, 2918, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 1144, 5, 8, 1, 0, 0, 0, 0); // treasure map
        item(n, Slot.BELT.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        daily(n, 9, EAT_AT_INN, 1793, 2876, 0);
        daily(n, 15, LOITER, 1864, 2918, 0);
        daily(n, 21, SLEEP, 1864, 2918, 0);

        n = actor(roster, 239, "Caradon", 464, 32, true, 0x4ef, null);
        stats(n, 22, 16, 18, 15, 22, 0, 0, 0, 0);
        start(n, BRITANNIA, 1560, 2952, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BELT.id, 624, 0, 0, 1, 0, 0, 0, 0); // pick
        daily(n, 0, SLEEP, 1560, 2952, 0);
        daily(n, 9, LOITER, 1625, 2887, 0);
        daily(n, 12, SIT, 1658, 2875, 0);
        daily(n, 15, EAT_AT_INN, 1769, 2875, 0);

        n = actor(roster, 240, "Amanda", 454, 32, true, 0x4f0, null);
        stats(n, 10, 10, 13, 1, 10, 0, 0, 0, 0);
        start(n, BRITANNIA, 1816, 2841, 0, SLEEP, 0, false, 0x8, 0);
        item(n, Slot.BACKPACK.id, 377, 0, 0, 1, 0, 0, 3, 0); // food item
        item(n, Slot.BELT.id, 377, 21, 0, 1, 0, 0, 2, 0); // food item
        daily(n, 0, EAT, 1816, 2841, 0);
        daily(n, 3, SLEEP, 1816, 2841, 0);
        daily(n, 9, WAITER, 1783, 2866, 0);

        n = actor(roster, 241, "Shubin", 455, 32, true, 0x4f1, null);
        stats(n, 12, 16, 13, 1, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 1734, 2935, 0, SLEEP, 0, false, 0, 0);
        daily(n, 0, SLEEP, 1734, 2935, 0);
        daily(n, 9, BAKE, 1767, 2847, 0);

        n = actor(roster, 242, "Gherick", 304, 16, true, 0x4f2, null);
        stats(n, 15, 15, 17, 4, 15, 0, 0, 0, 0);
        start(n, BRITANNIA, 1600, 2967, 0, TEND_SHOP, 0, false, 0, 0);
        daily(n, 6, TEND_SHOP, 1600, 2966, 0);
        daily(n, 18, EAT_AT_INN, 1764, 2873, 0);
        daily(n, 21, SLEEP, 1591, 2919, 0);

        n = actor(roster, 243, "Malloy", 265, 48, false, 0x4f3, null);
        stats(n, 16, 16, 18, 2, 16, 0, 0, 0, 0);
        start(n, BRITANNIA, 1015, 4340, 0, WAIT, 0, true, 0, 0x100000);
        bag = item(n, Slot.BACKPACK.id, 801, 0, 0, 1, 0, 0, 2, 8); // backpack
        item(bag, -1, 644, 6, 0, 1, 12, 12, 0, 0); // gold coin
        item(bag, -1, 842, 4, 8, 8, 41, 8, 0, 1); // reagent
        item(bag, -1, 842, 7, 8, 8, 52, 8, 0, 1); // reagent
        item(bag, -1, 842, 2, 8, 8, 37, 35, 0, 1); // reagent
        item(bag, -1, 644, 7, 0, 1, 12, 12, 0, 0); // gold coin
        item(bag, -1, 644, 6, 0, 1, 33, 10, 0, 0); // gold coin
        item(bag, -1, 838, 0, 0, 1, 82, 40, 0, 0); // Avatar Costume
        item(bag, -1, 644, 7, 0, 1, 16, 13, 0, 0); // gold coin
        item(bag, -1, 601, 0, 0, 1, 54, 37, 0, 0); // two handed axe 
        item(n, Slot.HAND.id, 624, 0, 0, 1, 0, 0, 0, 0); // pick
        daily(n, 0, MINE, 1531, 727, 0);

        n = actor(roster, 244, "Cairbre", 460, 16, false, 0x4f4, null);
        stats(n, 14, 15, 13, 10, 14, 0, 0, 0, 0);
        start(n, BRITANNIA, 1018, 4348, 0, WAIT, 0, false, 0, 0);
        item(n, Slot.HAND.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        daily(n, 0, LOITER, 650, 1868, 0);

        n = actor(roster, 245, "Lenard", 455, 0, true, 0x4f5, null);
        stats(n, 13, 16, 14, 5, 13, 0, 0, 0, 0);
        start(n, BRITANNIA, 757, 469, 0, SLEEP, 0, false, 0, 0);
        item(n, Slot.BACKPACK.id, 644, 7, 0, 1, 0, 0, 0, 0); // gold coin
        item(n, Slot.BELT.id, 564, 0, 0, 1, 0, 0, 0, 0); // poison dagger
        daily(n, 9, TEND_SHOP, 759, 483, 0);
        daily(n, 21, SLEEP, 757, 469, 0);

        n = actor(roster, 246, "karma1", 898, 0, true, 0x4f6, null);
        stats(n, 12, 13, 30, 4, 12, 0, 0, 75, 21);
        start(n, DUNGEONS_2, 2474, 2482, 0, WAIT, 0, true, 0, 0x500000);
        daily(n, 6, LAB, 2228, 1894, 0);
        daily(n, 18, EAT, 2213, 1893, 0);
        daily(n, 21, SLEEP, 2248, 1912, 0);

        n = actor(roster, 247, "karma2", 898, 0, true, 0x4f7, null);
        stats(n, 13, 14, 20, 5, 13, 0, 0, 0, 0);
        start(n, DUNGEONS_2, 2474, 2485, 0, WAIT, 0, true, 0, 0x100000);
        daily(n, 6, WAIT, 656, 2244, 0);

        n = actor(roster, 248, "karma3", 898, 0, true, 0x4f8, null);
        stats(n, 12, 13, 18, 1, 12, 0, 0, 0, 0);
        start(n, DUNGEONS_2, 2474, 2488, 0, WAIT, 0, true, 0, 0x100000);
        daily(n, 3, SLEEP, 2868, 1490, 0);
        daily(n, 9, PATROL, 2872, 1487, 0);

        n = actor(roster, 249, "karma4", 898, 0, true, 0x4f9, null);
        stats(n, 12, 12, 18, 1, 12, 0, 0, 0, 0);
        start(n, DUNGEONS_2, 2474, 2491, 0, WAIT, 0, true, 0, 0x100000);
        daily(n, 3, SLEEP, 2715, 1576, 0);
        daily(n, 9, LOITER, 2703, 1575, 0);
        daily(n, 12, DESK_WORK, 2710, 1568, 0);
        daily(n, 18, EAT, 2703, 1576, 0);
        daily(n, 21, DESK_WORK, 2704, 1568, 0);

        n = actor(roster, 250, "HolderGuy", 720, 0, true, 0x4fa, null);
        stats(n, 0, 0, 0, 0, 0, 0, 0, 0, 0);
        start(n, GARGOYLE, 419, 2392, 0, WAIT, 0, false, 0, 0x108);
        daily(n, 0, SLEEP, 2793, 1494, 0);
        daily(n, 9, LOITER, 2776, 1491, 0);
        daily(n, 18, EAT, 2788, 1497, 0);
        daily(n, 21, PREACH, 2775, 1479, 0);

        n = actor(roster, 251, "Rowan", 458, 16, true, 0x4fb, null);
        stats(n, 12, 13, 15, 6, 12, 0, 0, 0, 0);
        start(n, BRITANNIA, 821, 1878, 0, WAIT, 0, false, 0, 0);
        item(n, Slot.BELT.id, 885, 0, 0, 1, 0, 0, 0, 0); // Fellowship Staff
        daily(n, 9, LOITER, 678, 552, 0);
        daily(n, 21, SLEEP, 678, 552, 0);

        n = actor(roster, 252, "Kallibrus", 473, 32, false, 0x4fc, null);
        stats(n, 20, 16, 18, 9, 20, 0, 0, 0, 0);
        start(n, BRITANNIA, 1014, 4349, 0, WAIT, 0, true, 0, 0x100020);
        item(n, Slot.HAND.id, 602, 0, 0, 1, 0, 0, 0, 0); // two-handed sword
        daily(n, 0, LOITER, 661, 1870, 0);

        n = actor(roster, 253, "Doug", 806, 13, true, 0x4fd, null);
        stats(n, 16, 14, 14, 7, 16, 0, 0, 0, 0);
        start(n, BRITANNIA, 1012, 4343, 0, WAIT, 0, false, 0, 0);
        daily(n, 0, WAIT, 0, 0, 0);

        n = actor(roster, 254, "thug1", 720, 0, false, 0x4fe, null);
        stats(n, 27, 21, 17, 23, 27, 0, 0, 0, 0);
        start(n, BRITANNIA, 1017, 4347, 0, WAIT, 3, false, 0x10, 0x100);
        item(n, Slot.HAND.id, 603, 0, 0, 1, 0, 0, 2, 0); // halberd
        item(n, Slot.LEGS.id, 575, 0, 0, 1, 0, 0, 3, 0); // chain leggings
        item(n, Slot.TORSO.id, 666, 0, 0, 1, 0, 0, 0, 0); // magic armor
        daily(n, 0, IN_COMBAT, 2352, 2965, 0);

        n = actor(roster, 255, "Genericshrine", 229, 0, true, 0x4ff, null);
        stats(n, 0, 0, 0, 0, 0, 0, 0, 0, 0);
        start(n, BRITANNIA, 823, 1881, 0, WAIT, 0, false, 0, 0);
        daily(n, 0, SLEEP, 416, 488, 0);
        daily(n, 6, LOITER, 413, 497, 0);
    }

    private static void actors256To287(List<Npc> roster) {
        Npc n;
        ObjectEntry bag;

        n = actor(roster, 256, "Xorinia", 534, 16, false, 0x216, null);
        stats(n, 20, 19, 30, 8, 20, 0, 0, 0, 0);
        start(n, BRITANNIA, 1018, 4351, 0, WAIT, 0, true, 0, 0x100020);
        item(n, Slot.BELT.id, 807, 0, 8, 1, 0, 0, 0, 0); // lightning

        n = actor(roster, 257, "Doug", 806, 13, false, 0x326, null);
        stats(n, 1, 1, 1, 1, 1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1012, 4342, 0, WAIT, 0, false, 0, 0);
        item(n, Slot.HAND.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        daily(n, 6, TALK, 2051, 614, 0);

        n = actor(roster, 258, "Thug1", 720, 16, false, 0x2d0, null);
        stats(n, 27, 22, 23, 18, 27, 0, 0, 0, 0);
        start(n, BRITANNIA, 1023, 4345, 0, WAIT, 3, true, 0x10, 0x100000);

        n = actor(roster, 259, "Moryn", 720, 0, true, 0x2d0, null);
        stats(n, 20, 15, 15, 9, 20, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 2344, 2972, 0, WAIT, 0, false, 0x10, 0x100);
        bag = item(n, Slot.BACKPACK.id, 801, 0, 0, 1, 0, 0, 0, 0); // backpack
        item(bag, -1, 377, 15, 0, 1, 51, 13, 0, 0); // food item
        item(bag, -1, 377, 15, 0, 1, 58, 14, 1, 0); // food item
        item(bag, -1, 377, 15, 0, 1, 65, 14, 1, 0); // food item
        item(bag, -1, 377, 15, 0, 1, 54, 16, 0, 0); // food item
        item(bag, -1, 377, 15, 0, 1, 61, 16, 0, 0); // food item
        item(bag, -1, 377, 15, 0, 1, 58, 21, 0, 0); // food item
        item(bag, -1, 377, 0, 0, 1, 80, 10, 0, 0); // food item
        item(bag, -1, 616, 6, 0, 1, 80, 33, 0, 0); // bottle
        item(bag, -1, 595, 0, 0, 1, 28, 24, 0, 0); // torch
        item(bag, -1, 595, 0, 0, 1, 36, 25, 0, 0); // torch
        item(bag, -1, 644, 4, 0, 1, 38, 11, 0, 0); // gold coin
        item(bag, -1, 641, 25, 21, 1, 45, 25, 0, 0); // key
        item(n, Slot.HAND.id, 601, 0, 0, 1, 0, 0, 0, 0); // two handed axe 
        item(n, Slot.LEGS.id, 574, 0, 0, 1, 0, 0, 0, 0); // leather leggings
        item(n, Slot.FEET.id, 587, 0, 0, 1, 0, 0, 0, 0); // boots
        item(n, Slot.TORSO.id, 666, 0, 0, 1, 0, 0, 0, 0); // magic armor
        item(n, Slot.NECK.id, 843, 0, 0, 1, 0, 0, 0, 0); // magic gorget
        daily(n, 3, IN_COMBAT, 2355, 2966, 0);
        daily(n, 21, IN_COMBAT, 2389, 3001, 0);

        n = actor(roster, 260, "Kali", 504, 32, false, 0x1f8, null);
        stats(n, 30, 30, 30, 30, 30, 0, 0, 0, 0);
        start(n, BRITANNIA, 1020, 4346, 0, WAIT, 0, false, 0x10, 0);
        item(n, Slot.HEAD.id, 383, 0, 0, 1, 0, 0, 0, 0); // magic helm
        bag = item(n, Slot.HAND.id, 400, 29, 222, 1, 0, 0, 0, 0); // body
        bag.corpse = true;
        item(bag, -1, 955, 1, 0, 1, 176, 24, 0, 0); // amulet

        n = actor(roster, 261, "phantom", 337, 16, false, 0x151, null);
        stats(n, 28, 28, 25, 26, 28, 0, 0, 0, 0);
        start(n, BRITANNIA, 1013, 4348, 0, WAIT, 0, false, 0x10, 0);
        bag = item(n, Slot.BACKPACK.id, 802, 0, 0, 1, 0, 0, 0, 0); // bag
        item(bag, -1, 641, 1, 0, 1, 224, 24, 0, 0); // key

        n = actor(roster, 262, "no one", 467, 16, false, 0x506, null);
        stats(n, 12, 12, 12, 12, 12, 0, 0, 12, 12);
        start(n, BRITANNIA, 1013, 4342, 0, WAIT, 0, false, 0, 0);
        daily(n, 0, SLEEP, 990, 1149, 0);
        daily(n, 9, DANCE, 936, 1127, 0);
        daily(n, 12, SIT, 937, 1062, 3);
        daily(n, 15, LOITER, 936, 1072, 0);

        n = actor(roster, 263, "gargoyle_priest", 480, 16, true, 0x422, null);
        stats(n, 16, 15, 17, 5, 16, 0, 0, 12, 12);
        start(n, DUNGEONS_1, 1055, 156, 0, WAIT, 0, true, 0, 0x300000);
        item(n, Slot.HAND.id, 636, 0, 0, 1, 0, 0, 3, 0); // serpentine dagger
        daily(n, 0, SLEEP, 979, 1175, 0);
        daily(n, 6, WAITER, 977, 1112, 0);

        n = actor(roster, 264, "garg_thug", 883, 0, true, 0x373, null);
        stats(n, 12, 12, 12, 12, 12, 27, 1, 12, 12);
        start(n, DUNGEONS_1, 1030, 182, 0, WAIT, 0, true, 0, 0x100000);
        daily(n, 6, PATROL, 943, 1095, 2);
        daily(n, 9, STAND, 943, 1101, 0);
        daily(n, 18, EAT, 974, 1136, 0);

        n = actor(roster, 265, "garg_thug2", 883, 0, true, 0x373, null);
        stats(n, 30, 30, 30, 30, 30, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 1047, 182, 0, WAIT, 0, true, 0, 0x100000);
        item(n, Slot.HEAD.id, 539, 0, 0, 1, 0, 0, 0, 0); // chain coif
        item(n, Slot.FINGER.id, 580, 0, 0, 1, 0, 0, 0, 0); // gauntlets
        item(n, Slot.LEGS.id, 576, 0, 0, 1, 0, 0, 0, 0); // plate leggings
        item(n, Slot.TORSO.id, 573, 0, 0, 1, 0, 0, 0, 0); // plate armour

        n = actor(roster, 266, "garg_thug3", 883, 32, true, 0x373, null);
        stats(n, 25, 25, 25, 25, 25, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 1055, 166, 0, WAIT, 0, true, 0, 0x100000);
        item(n, Slot.FINGER.id, 579, 0, 0, 1, 0, 0, 0, 0); // leather gloves
        item(n, Slot.TORSO.id, 836, 0, 0, 1, 0, 0, 0, 0); // antique armor

        n = actor(roster, 267, "garg_thug4", 883, 0, true, 0x373, null);
        stats(n, 30, 30, 30, 30, 30, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 1040, 182, 0, WAIT, 0, true, 0x8, 0x300000);
        item(n, Slot.HAND.id, 590, 0, 0, 1, 0, 0, 0, 0); // club

        n = actor(roster, 268, "deadgarg1", 883, 48, true, 0x373, null);
        stats(n, 20, 20, 20, 20, 20, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 1025, 161, 0, SIT, 0, false, 0x10, 0);
        item(n, Slot.BACKPACK.id, 641, 22, 8, 1, 0, 0, 0, 0); // key
        item(n, Slot.BELT.id, 553, 0, 8, 1, 0, 0, 0, 0); // firedoom staff
        item(n, Slot.FINGER.id, 298, 0, 0, 1, 0, 0, 0, 0); // ring of regeneration
        item(n, Slot.TORSO.id, 666, 0, 0, 1, 0, 0, 0, 0); // magic armor
        item(n, Slot.NECK.id, 843, 0, 0, 1, 0, 0, 0, 0); // magic gorget

        n = actor(roster, 269, "Daniel", 274, 16, false, 0x112, null);
        stats(n, 25, 25, 25, 25, 25, 0, 0, 0, 0);
        start(n, BRITANNIA, 1012, 4350, 0, WAIT, 0, false, 0x10, 0);
        item(n, Slot.HAND.id, 603, 0, 0, 1, 0, 0, 5, 0); // halberd
        item(n, Slot.FINGER.id, 580, 0, 0, 1, 0, 0, 5, 0); // gauntlets
        item(n, Slot.TORSO.id, 573, 0, 0, 1, 0, 0, 5, 0); // plate armour

        n = actor(roster, 270, "thug3", 460, 48, true, 0x1cc, null);
        stats(n, 12, 21, 18, 14, 12, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 2332, 2967, 0, WAIT, 0, false, 0x10, 0x100);
        bag = item(n, Slot.BELT.id, 802, 1, 0, 1, 0, 0, 0, 8); // bag
        item(bag, -1, 377, 0, 0, 1, 28, 23, 0, 0); // food item
        item(bag, -1, 616, 6, 8, 1, 26, 14, 0, 0); // bottle
        item(bag, -1, 944, 0, 8, 1, 38, 14, 0, 0); // pot
        item(bag, -1, 377, 0, 0, 1, 40, 23, 0, 0); // food item
        item(bag, -1, 627, 3, 0, 1, 53, 16, 0, 0); // lockpick
        item(bag, -1, 599, 0, 0, 1, 9, 28, 0, 0); // sword
        item(bag, -1, 572, 0, 8, 1, 66, 39, 0, 0); // wooden shield
        item(n, Slot.HAND.id, 597, 0, 0, 1, 0, 0, 0, 0); // bow
        item(n, Slot.FINGER.id, 579, 0, 0, 1, 0, 0, 0, 0); // leather gloves
        item(n, Slot.LEGS.id, 574, 0, 0, 1, 0, 0, 1, 0); // leather leggings
        item(n, Slot.FEET.id, 588, 0, 0, 1, 0, 0, 0, 0); // swamp boots
        item(n, Slot.TORSO.id, 569, 0, 0, 1, 0, 0, 0, 0); // leather armour
        item(n, Slot.QUIVER.id, 722, 31, 0, 1, 0, 0, 0, 0); // arrow
        daily(n, 6, IN_COMBAT, 2292, 2952, 0);
        daily(n, 9, IN_COMBAT, 2328, 3004, 0);
        daily(n, 12, IN_COMBAT, 2390, 2954, 0);
        daily(n, 15, IN_COMBAT, 2394, 2999, 0);

        n = actor(roster, 271, "balloondog", 496, 16, true, 0x1f0, null);
        stats(n, 30, 30, 4, 10, 30, 0, 0, 0, 0);
        start(n, DUNGEONS_2, 2462, 2465, 0, HOUND, 0, false, 0, 0);
        daily(n, 0, HOUND, 2462, 2465, 0);

        n = actor(roster, 272, "Wrong", 227, 13, false, 0xe3, null);
        stats(n, 18, 1, 18, 0, 18, 0, 0, 0, 0);
        start(n, BRITANNIA, 1008, 4344, 0, WAIT, 0, false, 0x8, 0);

        n = actor(roster, 273, "BLANK", 506, 21, false, 0x1fa, null);
        stats(n, 18, 14, 14, 16, 18, 0, 0, 0, 0);
        start(n, BRITANNIA, 1011, 4346, 0, WAIT, 0, false, 0x10, 0);

        n = actor(roster, 274, "Clone_Forskis", 805, 6, false, 0x325, null);
        stats(n, 20, 18, 18, 15, 20, 0, 0, 0, 0);
        start(n, BRITANNIA, 1011, 4346, 0, WAIT, 0, false, 0x10, 0);

        n = actor(roster, 275, "Clone_Elizabeth", 881, 0, false, 0x371, null);
        stats(n, 18, 14, 18, 12, 18, 0, 0, 0, 0);
        start(n, BRITANNIA, 1017, 4345, 0, WAIT, 0, false, 0x10, 0);

        n = actor(roster, 276, "Clone_Abraham", 882, 16, false, 0x372, null);
        stats(n, 14, 14, 18, 12, 14, 0, 0, 0, 0);
        start(n, BRITANNIA, 1018, 4337, 0, WAIT, 0, false, 0x10, 0);

        n = actor(roster, 277, "Uuungh!", 528, 48, false, 0x210, null);
        stats(n, 25, 25, 25, 25, 25, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4348, 0, WAIT, 0, true, 0, 0x100000);
        item(n, Slot.HAND.id, 552, 0, 8, 1, 0, 0, 0, 0); // magic axe

        n = actor(roster, 278, "Davros Illomen", 259, 16, true, 0x103, null);
        stats(n, 20, 25, 18, 22, 20, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 1851, 1443, 0, DESK_WORK, 3, false, 0x18, 0);
        item(n, Slot.HEAD.id, 539, 0, 0, 1, 0, 0, 0, 0); // chain coif
        bag = item(n, Slot.BACKPACK.id, 801, 0, 0, 1, 0, 0, 0, 0); // backpack
        item(bag, -1, 644, 7, 0, 1, 2, 5, 0, 0); // gold coin
        item(bag, -1, 760, 10, 0, 1, 6, 7, 0, 0); // gem
        item(bag, -1, 645, 0, 0, 1, 2, 9, 0, 0); // gold nugget
        item(bag, -1, 545, 0, 0, 1, 97, 64, 0, 0); // curved heater
        item(bag, -1, 675, 15, 0, 1, 0, 0, 2, 0); // desk item
        item(bag, -1, 675, 6, 0, 1, 0, 0, 2, 0); // desk item
        item(bag, -1, 675, 6, 0, 1, 0, 0, 2, 0); // desk item
        item(bag, -1, 675, 6, 0, 1, 0, 0, 0, 0); // desk item
        item(bag, -1, 675, 2, 0, 1, 0, 0, 0, 0); // desk item
        item(bag, -1, 675, 7, 0, 1, 0, 0, 0, 0); // desk item
        item(bag, -1, 675, 15, 0, 1, 0, 0, 0, 0); // desk item
        item(bag, -1, 675, 0, 0, 1, 0, 0, 0, 0); // desk item
        item(bag, -1, 675, 4, 0, 1, 0, 0, 0, 0); // desk item
        item(n, Slot.BELT.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        item(n, Slot.FINGER.id, 580, 0, 0, 1, 0, 0, 0, 0); // gauntlets
        item(n, Slot.LEGS.id, 576, 0, 0, 1, 0, 0, 0, 0); // plate leggings
        item(n, Slot.FEET.id, 587, 0, 0, 1, 0, 0, 0, 0); // boots
        item(n, Slot.TORSO.id, 573, 0, 0, 1, 0, 0, 0, 0); // plate armour
        item(n, Slot.NECK.id, 586, 0, 0, 1, 0, 0, 0, 0); // gorget
        daily(n, 0, DESK_WORK, 1848, 1443, 0);

        n = actor(roster, 279, "fighter", 259, 0, false, 0x103, null);
        stats(n, 0, 0, 0, 0, 20, 0, 0, 0, 0);
        start(n, BRITANNIA, 1020, 4337, 6, WAIT, 0, false, 0, 0);

        n = actor(roster, 280, "One-eyed Marl", 401, 48, true, 0x191, null);
        stats(n, 17, 19, 15, 14, 17, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 2334, 2970, 0, WAIT, 1, true, 0x10, 0x100100);
        item(n, Slot.HEAD.id, 542, 0, 0, 1, 0, 0, 0, 0); // crested helm
        bag = item(n, Slot.BELT.id, 802, 0, 0, 1, 0, 0, 0, 8); // bag
        item(bag, -1, 644, 6, 0, 1, 11, 10, 0, 0); // gold coin
        item(bag, -1, 377, 15, 0, 1, 30, 20, 0, 0); // food item
        item(bag, -1, 377, 15, 0, 1, 35, 20, 1, 0); // food item
        item(bag, -1, 616, 6, 8, 1, 54, 15, 0, 0); // bottle
        item(bag, -1, 340, 1, 0, 1, 20, 19, 0, 0); // potion
        item(n, Slot.HAND.id, 564, 0, 0, 1, 0, 0, 0, 0); // poison dagger
        item(n, Slot.OTHER_HAND.id, 591, 0, 0, 1, 0, 0, 0, 0); // main gauche
        item(n, Slot.TORSO.id, 569, 0, 0, 1, 0, 0, 0, 0); // leather armour
        daily(n, 6, IN_COMBAT, 0, 0, 0);

        n = actor(roster, 281, "drake", 505, 6, true, 0x1f9, null);
        stats(n, 0, 0, 0, 0, 0, 0, 0, 0, 0);
        start(n, BRITANNIA, 1947, 1554, 0, IN_COMBAT, 0, true, 0, 0x100000);

        n = actor(roster, 282, "drake", 505, 7, true, 0x1f9, null);
        stats(n, 0, 0, 0, 0, 0, 0, 0, 0, 0);
        start(n, BRITANNIA, 1954, 1554, 0, IN_COMBAT, 0, true, 0, 0x100000);

        n = actor(roster, 283, "Mr. Ed", 505, 7, true, 0x1f9, null);
        stats(n, 25, 20, 7, 10, 25, 0, 0, 0, 0);
        start(n, BRITANNIA, 1105, 1666, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 284, "ant queen", 1174, 32, true, 0xfff, null);
        stats(n, 8, 12, 0, 1, 8, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 2538, 536, 1, WAIT, 0, false, 0, 0);
        daily(n, 0, WAIT, 2538, 536, 1);

        n = actor(roster, 285, "Aaargh!", 528, 28, true, 0x210, null);
        stats(n, 25, 25, 25, 25, 25, 0, 0, 23, 0);
        start(n, DUNGEONS_1, 2123, 2838, 1, WAIT, 0, false, 0x10, 0);
        item(n, Slot.HAND.id, 552, 0, 8, 1, 0, 0, 0, 0); // magic axe
        daily(n, 0, WAIT, 2122, 2838, 1);

        n = actor(roster, 286, "Wilbur", 528, 28, true, 0x210, null);
        stats(n, 25, 25, 25, 25, 25, 0, 0, 0, 0);
        start(n, DUNGEONS_2, 729, 2405, 0, WAIT, 3, false, 0x10, 0);
        item(n, Slot.HAND.id, 549, 0, 0, 1, 0, 0, 0, 0); // lightning whip
        item(n, Slot.FINGER.id, 298, 0, 0, 1, 0, 0, 0, 0); // ring of regeneration
        item(n, Slot.TORSO.id, 666, 0, 0, 1, 0, 0, 0, 0); // magic armor
        daily(n, 0, IN_COMBAT, 728, 2402, 0);

        n = actor(roster, 287, "PegJr", 498, 32, true, 0x11f, "PegJr");
        stats(n, 30, 30, 30, 30, 30, 0, 0, 0, 0);
        start(n, BRITANNIA, 1102, 1634, 0, HOUND, 3, true, 0, 0x100000);
        daily(n, 0, HOUND, 1101, 1665, 0);
    }

    private static void actors288To319(List<Npc> roster) {
        Npc n;
        ObjectEntry bag;

        n = actor(roster, 288, "Brax", 463, 48, true, 0x1cf, null);
        stats(n, 15, 18, 15, 14, 15, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 2334, 2964, 0, WAIT, 0, false, 0x10, 0x100);
        item(n, Slot.HEAD.id, 539, 0, 0, 1, 0, 0, 0, 0); // chain coif
        bag = item(n, Slot.BACKPACK.id, 801, 0, 0, 1, 0, 0, 6, 8); // backpack
        item(bag, -1, 782, 0, 8, 1, 11, 13, 0, 0); // flaming oil
        item(bag, -1, 377, 12, 0, 1, 15, 10, 0, 0); // food item
        item(bag, -1, 377, 11, 0, 1, 28, 11, 0, 0); // food item
        item(bag, -1, 595, 0, 8, 1, 45, 15, 0, 0); // torch
        item(bag, -1, 627, 2, 0, 1, 55, 5, 0, 0); // lockpick
        item(bag, -1, 644, 7, 0, 1, 66, 12, 0, 0); // gold coin
        item(bag, -1, 595, 0, 8, 1, 49, 26, 0, 0); // torch
        item(bag, -1, 340, 1, 0, 1, 62, 24, 0, 0); // potion
        item(n, Slot.BELT.id, 622, 0, 0, 1, 0, 0, 0, 0); // whip
        item(n, Slot.HAND.id, 592, 0, 136, 1, 0, 0, 0, 0); // spear
        item(n, Slot.LEGS.id, 353, 0, 0, 1, 0, 0, 0, 0); // greaves
        item(n, Slot.FEET.id, 587, 0, 0, 1, 0, 0, 0, 0); // boots
        item(n, Slot.OTHER_HAND.id, 543, 0, 0, 1, 0, 0, 0, 0); // buckler
        item(n, Slot.TORSO.id, 570, 0, 0, 1, 0, 0, 0, 0); // scale armour
        daily(n, 6, IN_COMBAT, 2329, 2967, 0);

        n = actor(roster, 289, "Corwin", 259, 32, true, 0x103, null);
        stats(n, 23, 21, 13, 8, 24, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 2356, 2973, 0, WAIT, 6, false, 0x10, 0x100);
        item(n, Slot.HEAD.id, 542, 0, 0, 1, 0, 0, 0, 0); // crested helm
        bag = item(n, Slot.BACKPACK.id, 801, 0, 0, 1, 0, 0, 6, 8); // backpack
        item(bag, -1, 377, 15, 0, 1, 80, 28, 0, 0); // food item
        item(bag, -1, 595, 0, 8, 1, 33, 21, 0, 0); // torch
        item(bag, -1, 644, 7, 0, 1, 45, 19, 0, 0); // gold coin
        item(bag, -1, 377, 15, 0, 1, 67, 26, 0, 0); // food item
        item(n, Slot.HAND.id, 596, 0, 0, 1, 0, 0, 0, 0); // morning star
        item(n, Slot.FINGER.id, 579, 0, 0, 1, 0, 0, 0, 0); // leather gloves
        item(n, Slot.LEGS.id, 575, 0, 0, 1, 0, 0, 0, 0); // chain leggings
        item(n, Slot.FEET.id, 587, 0, 0, 1, 0, 0, 0, 0); // boots
        item(n, Slot.OTHER_HAND.id, 578, 0, 0, 1, 0, 0, 0, 0); // spiked shield
        item(n, Slot.TORSO.id, 570, 0, 0, 1, 0, 0, 0, 0); // scale armour
        item(n, Slot.NECK.id, 582, 0, 0, 1, 0, 0, 0, 0); // leather collar
        daily(n, 6, IN_COMBAT, 2329, 2967, 0);

        n = actor(roster, 290, "Mary", 1031, 0, true, 0xfff, null);
        stats(n, 23, 28, 15, 27, 26, 0, 0, 0, 0);
        start(n, DUNGEONS_2, 2504, 2329, 0, DANCE, 0, true, 0x8, 0x100000);
        item(n, Slot.HEAD.id, 1004, 0, 0, 1, 0, 0, 0, 0); // leather helm
        bag = item(n, Slot.BACKPACK.id, 801, 0, 0, 1, 0, 0, 6, 8); // backpack
        item(bag, -1, 556, 30, 0, 1, 192, 28, 0, 0); // magic arrow
        item(bag, -1, 790, 0, 8, 1, 192, 28, 0, 0); // invisibility dust
        item(bag, -1, 644, 7, 0, 1, 192, 28, 0, 0); // gold coin
        item(bag, -1, 377, 27, 0, 1, 192, 28, 0, 0); // food item
        item(bag, -1, 377, 0, 0, 1, 192, 28, 0, 0); // food item
        item(bag, -1, 595, 0, 8, 1, 192, 28, 0, 0); // torch
        item(n, Slot.BELT.id, 606, 0, 0, 1, 0, 0, 0, 0); // magic bow
        item(n, Slot.FINGER.id, 579, 0, 0, 1, 0, 0, 0, 0); // leather gloves
        item(n, Slot.LEGS.id, 574, 0, 0, 1, 0, 0, 0, 0); // leather leggings
        item(n, Slot.FEET.id, 587, 0, 0, 1, 0, 0, 0, 0); // boots
        item(n, Slot.TORSO.id, 571, 0, 0, 1, 0, 0, 0, 0); // chain armour
        item(n, Slot.NECK.id, 582, 0, 0, 1, 0, 0, 0, 0); // leather collar
        item(n, Slot.QUIVER.id, 556, 31, 0, 1, 0, 0, 0, 0); // magic arrow
        daily(n, 0, DANCE, 2503, 2323, 0);

        n = actor(roster, 291, "Hook", 506, 0, false, 0x1fa, null);
        stats(n, 28, 26, 25, 25, 28, 0, 0, 0, 0);
        start(n, BRITANNIA, 1010, 4338, 0, WAIT, 0, false, 0x10, 0);
        item(n, Slot.HAND.id, 622, 0, 0, 1, 0, 0, 0, 0); // whip
        item(n, Slot.TORSO.id, 573, 0, 0, 1, 0, 0, 0, 0); // plate armour

        n = actor(roster, 292, "Korryn", 154, 32, true, 0x9a, null);
        stats(n, 9, 18, 27, 7, 9, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 2358, 2965, 0, WAIT, 0, false, 0x10, 0x100);
        bag = item(n, Slot.BELT.id, 802, 0, 0, 1, 0, 0, 0, 8); // bag
        item(bag, -1, 627, 0, 0, 1, 7, 5, 0, 0); // lockpick
        item(bag, -1, 340, 7, 0, 1, 18, 11, 0, 0); // potion
        item(bag, -1, 340, 7, 0, 1, 29, 11, 0, 0); // potion
        item(bag, -1, 340, 2, 0, 1, 40, 11, 0, 0); // potion
        item(bag, -1, 340, 2, 0, 1, 51, 11, 0, 0); // potion
        item(bag, -1, 377, 3, 0, 1, 61, 7, 0, 0); // food item
        item(bag, -1, 842, 5, 0, 1, 10, 18, 0, 0); // reagent
        item(bag, -1, 842, 4, 0, 1, 17, 16, 0, 0); // reagent
        item(bag, -1, 842, 0, 0, 1, 33, 13, 0, 0); // reagent
        item(bag, -1, 644, 7, 0, 1, 39, 32, 0, 0); // gold coin
        item(bag, -1, 842, 2, 0, 1, 20, 33, 0, 0); // reagent
        item(bag, -1, 842, 3, 0, 1, 51, 25, 0, 0); // reagent
        item(bag, -1, 842, 7, 0, 1, 27, 22, 0, 0); // reagent
        item(bag, -1, 842, 5, 0, 1, 37, 21, 0, 0); // reagent
        item(n, Slot.HAND.id, 630, 0, 8, 1, 0, 0, 0, 0); // fire wand
        item(n, Slot.FINGER.id, 296, 0, 0, 1, 0, 0, 0, 0); // ring of invisibility
        item(n, Slot.TORSO.id, 569, 0, 0, 1, 0, 0, 0, 0); // leather armour
        item(n, Slot.NECK.id, 285, 2, 0, 1, 0, 0, 0, 0); // cloak
        daily(n, 6, IN_COMBAT, 2329, 2967, 0);

        n = actor(roster, 293, "mage", 445, 12, true, 0x1bd, null);
        stats(n, 14, 15, 24, 7, 20, 0, 0, 0, 0);
        start(n, DUNGEONS_2, 728, 2411, 0, WAIT, 8, false, 0x10, 0);
        bag = item(n, Slot.BELT.id, 802, 0, 0, 1, 0, 0, 0, 8); // bag
        item(bag, -1, 842, 1, 12, 12, 11, 10, 0, 0); // reagent
        item(bag, -1, 842, 2, 14, 14, 32, 18, 0, 0); // reagent
        item(bag, -1, 842, 6, 11, 11, 53, 25, 0, 0); // reagent
        item(bag, -1, 842, 7, 17, 17, 66, 16, 0, 0); // reagent
        item(bag, -1, 842, 5, 9, 9, 18, 34, 0, 0); // reagent
        item(bag, -1, 842, 0, 8, 8, 34, 27, 0, 0); // reagent
        item(bag, -1, 842, 3, 8, 8, 57, 11, 0, 0); // reagent
        item(bag, -1, 842, 4, 17, 17, 60, 43, 0, 0); // reagent
        item(bag, -1, 641, 22, 8, 1, 11, 2, 0, 0); // key
        item(n, Slot.HAND.id, 630, 0, 45, 1, 0, 0, 0, 0); // fire wand
        item(n, Slot.LEGS.id, 574, 0, 0, 1, 0, 0, 0, 0); // leather leggings
        item(n, Slot.TORSO.id, 569, 0, 0, 1, 0, 0, 0, 0); // leather armour
        item(n, Slot.NECK.id, 285, 2, 0, 1, 0, 0, 0, 0); // cloak
        daily(n, 0, IN_COMBAT, 728, 2402, 0);

        n = actor(roster, 294, "mage", 154, 0, false, 0x9a, null);
        stats(n, 0, 0, 0, 0, 20, 0, 0, 0, 0);
        start(n, BRITANNIA, 1014, 4343, 6, WAIT, 0, false, 0, 0);

        n = actor(roster, 295, "mage", 154, 0, false, 0x9a, null);
        stats(n, 0, 0, 0, 0, 20, 0, 0, 0, 0);
        start(n, BRITANNIA, 1014, 4343, 6, WAIT, 0, false, 0, 0);

        n = actor(roster, 296, "mage", 154, 0, false, 0x9a, null);
        stats(n, 0, 0, 0, 0, 20, 0, 0, 0, 0);
        start(n, BRITANNIA, 1014, 4343, 6, WAIT, 0, false, 0, 0);

        n = actor(roster, 297, "mage", 154, 0, false, 0x9a, null);
        stats(n, 0, 0, 0, 0, 20, 0, 0, 0, 0);
        start(n, BRITANNIA, 1014, 4343, 6, WAIT, 0, false, 0, 0);

        n = actor(roster, 298, "Forskis", 805, 0, false, 0x325, null);
        stats(n, 27, 26, 24, 24, 27, 0, 0, 0, 0);
        start(n, BRITANNIA, 1022, 4338, 0, WAIT, 0, false, 0x10, 0);
        item(n, Slot.HAND.id, 599, 0, 0, 1, 0, 0, 0, 0); // sword
        item(n, Slot.OTHER_HAND.id, 545, 0, 0, 1, 0, 0, 0, 0); // curved heater

        n = actor(roster, 299, "gargbystander1", 274, 51, true, 0x112, null);
        stats(n, 24, 22, 28, 18, 24, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 1022, 173, 0, WAIT, 0, false, 0x10, 0);
        item(n, Slot.QUIVER.id, 723, 31, 0, 1, 0, 0, 0, 0); // bolt

        n = actor(roster, 300, "gargbystander2", 274, 48, true, 0x112, null);
        stats(n, 22, 26, 26, 20, 22, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 1021, 156, 0, WAIT, 0, false, 0x10, 0);
        item(n, Slot.OTHER_HAND.id, 545, 0, 0, 1, 0, 0, 0, 0); // curved heater

        n = actor(roster, 301, "Batlin_Monster", 883, 48, true, 0x373, null);
        stats(n, 28, 26, 30, 24, 28, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 1017, 167, 0, WAIT, 0, false, 0x10, 0);
        item(n, Slot.BELT.id, 856, 0, 8, 1, 0, 0, 0, 0); // fire bolt
        item(n, Slot.HAND.id, 281, 0, 8, 1, 0, 0, 0, 0); // curse
        item(n, Slot.OTHER_HAND.id, 807, 0, 8, 1, 0, 0, 0, 0); // lightning
        item(n, 255, 885, 0, 0, 1, 72, 30, 0, 0); // Fellowship Staff

        n = actor(roster, 302, "gargbystander4", 883, 16, true, 0x373, null);
        stats(n, 0, 0, 0, 0, 0, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 1058, 156, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 303, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 304, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 305, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 306, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 307, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 308, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 309, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 310, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 311, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 312, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 313, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 314, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 315, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 316, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 317, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 318, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 319, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);
    }

    private static void actors320To351(List<Npc> roster) {
        Npc n;

        n = actor(roster, 320, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 321, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 322, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 323, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 324, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 325, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 326, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 327, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 328, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 329, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 330, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 331, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 332, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 333, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 334, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 335, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 336, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 337, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 338, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 339, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 340, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 341, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 342, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 343, "garg grunt", 883, 44, true, 0x373, null);
        stats(n, 24, 25, 10, 12, -50, 0, 0, 0, 0);
        start(n, BRITANNIA, 1017, 4345, 0, WANDER, 4, false, 0x10, 0);
        daily(n, 6, PATROL, 406, 997, 0);

        n = actor(roster, 344, "Garg Warrior", 274, 28, true, 0x112, null);
        stats(n, 28, 23, 20, 17, -50, 0, 0, 3000, 15);
        start(n, BRITANNIA, 1021, 4343, 0, WANDER, 3, false, 0x10, 0);
        daily(n, 0, PATROL, 384, 988, 0);

        n = actor(roster, 345, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 346, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 347, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 348, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);

        n = actor(roster, 349, "garggrunt2", 883, 44, true, 0x373, null);
        stats(n, 18, 10, 7, 5, -50, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4345, 0, WANDER, 0, false, 0x10, 0);
        daily(n, 6, PATROL, 384, 988, 0);

        n = actor(roster, 350, "garggrunt5", 883, 44, true, 0x373, null);
        stats(n, 13, 13, 13, 13, -50, 0, 0, 0, 0);
        start(n, BRITANNIA, 1015, 4345, 0, WANDER, 6, false, 0x10, 0);
        daily(n, 0, PATROL, 385, 989, 0);

        n = actor(roster, 351, "Batlin", 403, 0, false, 0x193, null);
        stats(n, 0, 0, 0, 0, -1, 0, 0, 0, 0);
        start(n, BRITANNIA, 1016, 4340, 0, WAIT, 0, false, 0, 0);
    }

    private static void actors352To355(List<Npc> roster) {
        Npc n;

        n = actor(roster, 352, "garggrunt4", 883, 44, true, 0x373, null);
        stats(n, 19, 13, 10, 9, -50, 0, 0, 0, 0);
        start(n, BRITANNIA, 1019, 4346, 0, WANDER, 0, false, 0x10, 0);
        daily(n, 6, PATROL, 385, 989, 0);

        n = actor(roster, 353, "garggrunt3", 883, 44, true, 0x373, null);
        stats(n, 17, 27, 10, 11, -50, 0, 0, 0, 0);
        start(n, BRITANNIA, 1014, 4344, 2, WANDER, 2, false, 0x10, 0);
        daily(n, 0, PATROL, 395, 989, 0);

        n = actor(roster, 354, "guard", 720, 48, true, 0x2d0, null);
        stats(n, 28, 25, 20, 26, 28, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 2346, 1545, 0, PACE_HORIZONTAL, 3, false, 0x18, 0);
        item(n, Slot.HAND.id, 602, 0, 0, 1, 0, 0, 0, 0); // two-handed sword
        item(n, Slot.LEGS.id, 576, 0, 0, 1, 0, 0, 0, 0); // plate leggings
        item(n, Slot.TORSO.id, 573, 0, 0, 1, 0, 0, 0, 0); // plate armour
        item(n, Slot.NECK.id, 586, 0, 0, 1, 0, 0, 0, 0); // gorget
        daily(n, 0, PACE_HORIZONTAL, 2338, 1544, 0);

        n = actor(roster, 355, "prisoner", 471, 32, true, 0x1d7, null);
        stats(n, 8, 15, 8, 8, 8, 0, 0, 0, 0);
        start(n, DUNGEONS_1, 2285, 1430, 0, WANDER, 0, false, 0x18, 0);
        daily(n, 0, WANDER, 2281, 1429, 0);
    }
}
