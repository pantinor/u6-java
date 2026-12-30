package ultima6;

import java.util.ArrayList;
import java.util.List;
import ultima6.GameData.ObjectEntry;
import ultima6.Shapes.ShapeClass;
import ultima6.GameData.ShapeRecord;

final class Equipment {

    enum Slot {
        HEAD(0, "Head"),
        BACKPACK(1, "Backpack"),
        BELT(2, "Belt"),
        HAND(3, "Weapon hand"),
        FINGER(4, "Left finger"),
        LEGS(5, "Legs"),
        FEET(6, "Feet"),
        OTHER_FINGER(7, "Right finger"),
        OTHER_HAND(8, "Other hand"),
        TORSO(9, "Torso"),
        NECK(10, "Neck"),
        QUIVER(11, "Quiver"),
        BACK_WEAPON(12, "Back weapon"),
        BACK_SHIELD(13, "Back shield"),
        EARS(14, "Ears"),
        CLOAK(15, "Cloak"),
        GLOVES(16, "Gloves"),
        USECODE(17, "Special");

        final int id;
        final String label;

        Slot(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }

        static Slot of(int id) {
            for (Slot slot : values()) {
                if (slot.id == id) {
                    return slot;
                }
            }
            return null;
        }
    }

    private static final int BOTH_HANDS = 18, BOTH_FINGERS = 19, NECK_AND_CLOAK = 20, BELT_AND_BACK = 21, UNASSIGNED = 22;

    enum Damage {
        NORMAL(0), FIRE(1), MAGIC(2), LIGHTNING(3), ETHEREAL(4);

        final int id;

        Damage(int id) {
            this.id = id;
        }
    }

    enum Use {
        MELEE(0), THROWN(1), LONG_THROW(2), RANGED(3);

        final int id;

        Use(int id) {
            this.id = id;
        }
    }

    static final int SLEEP = 1, CHARM = 2, CURSE = 4, POISON = 8, PARALYSIS = 16, MAGEBANE = 32, DRAIN = 64, NO_DAMAGE = 128;
    static final int NO_AMMO = -1, CHARGES = -2, SELF = -3;
    private static final int LUCKY = 1, EXPLODES = 2, UNBLOCKABLE = 4, DELETE_DEPLETED = 8, AUTO_HIT = 16, RETURNS = 32;

    static int normalize(int type) {
        return switch (type) {
            case BOTH_HANDS ->
                Slot.HAND.id;
            case BOTH_FINGERS ->
                Slot.FINGER.id;
            case NECK_AND_CLOAK ->
                Slot.NECK.id;
            case BELT_AND_BACK ->
                Slot.BELT.id;
            default ->
                type;
        };
    }

    static void load(List<ShapeRecord> records) {
        readySlots(records);
        armor(records);
        ammunition(records);
        weapons(records);
    }

    private static void ready(List<ShapeRecord> records, int type, int... shapes) {
        for (int shape : shapes) {
            records.get(shape).readyType = type;
        }
    }

    private static void readySlots(List<ShapeRecord> records) {
        ready(records, Slot.HEAD.id,
                383, 444, 539, 541, 542, 638, 1004, 1236, 1264);
        ready(records, Slot.BACKPACK.id,
                68, 69, 70, 71, 72, 73, 74, 75, 76, 78, 79, 80, 81, 82,
                280, 281, 287, 339, 387, 399, 403, 408, 424, 443, 482, 527, 540, 566,
                621, 639, 807, 856, 857, 1122, 1134, 1174, 1176, 1187, 1242, 1266);
        ready(records, Slot.BELT.id, 1138);
        ready(records, Slot.HAND.id,
                336, 338, 543, 545, 547, 549, 550, 551, 552, 555, 559, 561, 564, 565,
                567, 572, 578, 590, 591, 592, 593, 594, 595, 596, 599, 604, 605, 608,
                609, 614, 615, 622, 623, 629, 630, 635, 636, 637, 650, 659, 663, 701,
                761, 771, 782, 792, 994, 1178);
        ready(records, Slot.FINGER.id, 295, 296, 297, 298, 640, 759);
        ready(records, Slot.LEGS.id, 353, 574, 575, 576, 686, 738, 822, 1173);
        ready(records, Slot.FEET.id, 585, 587, 588);
        ready(records, Slot.OTHER_HAND.id,
                1024, 1129, 1132, 1133, 1135, 1136, 1137, 1141, 1142, 1145, 1146, 1147, 1149, 1150,
                1151, 1153, 1154, 1155, 1156, 1157, 1158, 1159, 1160, 1161, 1162, 1165, 1166, 1167,
                1168, 1169, 1170, 1175, 1177, 1180, 1181, 1182, 1183, 1184, 1185, 1186, 1188, 1191,
                1192, 1194, 1195, 1196, 1197, 1198, 1199, 1202, 1203, 1204, 1205, 1206, 1207, 1208,
                1209, 1210, 1211, 1212, 1213, 1214, 1215, 1216, 1217, 1218, 1219, 1220, 1221, 1222,
                1223, 1224, 1225, 1227, 1229, 1230, 1231, 1233, 1240, 1241, 1243, 1244, 1245, 1246,
                1248, 1249, 1250, 1251, 1254, 1255, 1256, 1257, 1258, 1263, 1265, 1267);
        ready(records, Slot.TORSO.id,
                249, 285, 569, 570, 571, 573, 584, 666, 836, 838, 1172, 1237, 1259);
        ready(records, Slot.QUIVER.id,
                417, 554, 556, 558, 560, 568, 581, 722, 723);
        ready(records, Slot.CLOAK.id, 1247);
        ready(records, BOTH_HANDS,
                278, 329, 397, 398, 474, 548, 553, 557, 562, 563, 589, 597, 598, 600,
                601, 602, 603, 606, 618, 620, 624, 625, 626, 647, 662, 676, 692, 698,
                707, 731, 885, 888, 1163, 1164, 1260, 1261, 1262);
        ready(records, BOTH_FINGERS, 579, 580, 835);
        ready(records, NECK_AND_CLOAK, 582, 586, 843, 955, 1234);
        ready(records, UNASSIGNED, 948);
        for (int shape : new int[]{68, 69, 70, 71, 72, 73, 74, 75, 76, 78,
            79, 80, 81, 82, 280, 281, 287, 339, 397, 398,
            399, 408, 424, 443, 527, 540, 566, 621, 639, 676,
            731, 807, 856, 857}) {
            records.get(shape).readySpell = true;
        }
    }

    private static void armor(ShapeRecord info, int protection, int immunity, int flags) {
        info.armor = protection;
        info.armorImmunity = immunity;
        info.armorFlags = flags;
    }

    private static void armor(List<ShapeRecord> records) {
        armor(records.get(297), 2, 0, 0); // ring of protection
        armor(records.get(353), 2, 0, 0); // greaves
        armor(records.get(383), 5, 0, 0); // magic helm
        armor(records.get(539), 2, 0, 0); // chain coif
        armor(records.get(541), 4, 0, 0); // great helm
        armor(records.get(542), 3, 0, 0); // crested helm
        armor(records.get(543), 1, 0, 0); // buckler
        armor(records.get(545), 3, 0, 0); // curved heater
        armor(records.get(567), 3, 0, 0); // sword of defense
        armor(records.get(569), 1, 0, 0); // leather armour
        armor(records.get(570), 2, 0, 0); // scale armour
        armor(records.get(571), 2, 0, 0); // chain armour
        armor(records.get(572), 2, 0, 0); // wooden shield
        armor(records.get(573), 4, 0, 0); // plate armour
        armor(records.get(574), 1, 0, 0); // leather leggings
        armor(records.get(575), 2, 0, 0); // chain leggings
        armor(records.get(576), 3, 0, 0); // plate leggings
        armor(records.get(578), 3, 0, 0); // spiked shield
        armor(records.get(579), 1, 0, 0); // leather gloves
        armor(records.get(580), 2, 0, 0); // gauntlets
        armor(records.get(582), 1, 0, 0); // leather collar
        armor(records.get(586), 3, 0, 0); // gorget
        armor(records.get(587), 1, 0, 0); // boots
        armor(records.get(588), 1, 0, 0); // swamp boots
        armor(records.get(591), 1, 0, 0); // main gauche
        armor(records.get(609), 3, 0, 1); // kite shield
        armor(records.get(638), 3, 0x20, 0); // Caddellite Helmet
        armor(records.get(663), 4, 0, 0); // magic shield
        armor(records.get(666), 5, 0, 0); // magic armor
        armor(records.get(686), 4, 0, 0); // magic leggings
        armor(records.get(759), 0, 0x10, 0); // ethereal ring
        armor(records.get(835), 3, 0, 0); // magic gauntlets
        armor(records.get(836), 3, 0, 1); // antique armor
        armor(records.get(838), 25, 0x3e, 0); // Avatar Costume
        armor(records.get(843), 4, 0, 0); // magic gorget
        armor(records.get(1004), 1, 0, 0); // leather helm
        armor(records.get(1138), 1, 0, 0); // guild belt
        armor(records.get(1161), 1, 0, 0); // lamp
        armor(records.get(1172), 1, 0, 0); // cloth armour
        armor(records.get(1173), 1, 0, 0); // cloth leggings
        armor(records.get(1178), 3, 0, 0); // door shield
        armor(records.get(1236), 3, 0, 0); // gargish helm
        armor(records.get(1237), 3, 0, 0); // ringmail armor
        armor(records.get(1259), 8, 0x1e, 0); // mystic armor
        armor(records.get(1260), 1, 0, 0); // yew staff (fire bolt)
        armor(records.get(1264), 2, 0, 0); // winged helm
    }

    static final class Ammunition {

        final int family, sprite, damage, type, powers, drop;
        final boolean lucky, autoHit, returns, noBlocking, explodes, homing;

        Ammunition(int family, int sprite, int damage, Damage type, int powers, int drop, int traits) {
            this.family = family;
            this.sprite = sprite;
            this.damage = damage;
            this.type = type.id;
            this.powers = powers;
            this.drop = drop;
            homing = drop == 3;
            lucky = (traits & LUCKY) != 0;
            autoHit = (traits & AUTO_HIT) != 0;
            returns = (traits & RETURNS) != 0;
            noBlocking = (traits & UNBLOCKABLE) != 0;
            explodes = (traits & EXPLODES) != 0;
        }
    }

    private static void ammunition(List<ShapeRecord> records) {
        records.get(722).ammunition = new Ammunition(722, 722, 0, Damage.NORMAL, 0, 0, 0); // arrow
        records.get(552).ammunition = new Ammunition(552, 552, 0, Damage.NORMAL, 0, 2, 0); // magic axe
        records.get(723).ammunition = new Ammunition(723, 723, 0, Damage.NORMAL, 0, 1, 0); // bolt
        records.get(417).ammunition = new Ammunition(723, 417, 2, Damage.MAGIC, 0, 0, LUCKY); // magic bolt
        records.get(605).ammunition = new Ammunition(605, 605, 0, Damage.NORMAL, 0, 2, 0); // boomerang
        records.get(554).ammunition = new Ammunition(722, 554, 2, Damage.NORMAL, 0, 1, LUCKY | EXPLODES); // burst arrow
        records.get(702).ammunition = new Ammunition(702, 703, 0, Damage.NORMAL, 0, 1, 0); // cannon
        records.get(782).ammunition = new Ammunition(782, 782, 0, Damage.FIRE, 0, 1, 0); // flaming oil
        records.get(555).ammunition = new Ammunition(555, 555, 0, Damage.NORMAL, 0, 2, 0); // hawk
        records.get(557).ammunition = new Ammunition(557, 557, 0, Damage.NORMAL, 0, 2, 0); // juggernaut hammer
        records.get(560).ammunition = new Ammunition(722, 560, 0, Damage.MAGIC, CHARM, 1, 0); // love arrow
        records.get(558).ammunition = new Ammunition(722, 558, 1, Damage.NORMAL, 0, 1, AUTO_HIT); // lucky arrow
        records.get(639).ammunition = new Ammunition(639, 639, 0, Damage.NORMAL, 0, 3, 0); // death vortex
        records.get(399).ammunition = new Ammunition(399, 399, 0, Damage.NORMAL, 0, 3, 0); // energy mist
        records.get(566).ammunition = new Ammunition(566, 566, 0, Damage.NORMAL, 0, 3, 0); // glimmer
        records.get(556).ammunition = new Ammunition(722, 556, 4, Damage.MAGIC, 0, 0, LUCKY); // magic arrow
        records.get(550).ammunition = new Ammunition(550, 550, 0, Damage.NORMAL, 0, 2, 0); // magic boomerang
        records.get(565).ammunition = new Ammunition(565, 565, 0, Damage.NORMAL, 0, 1, 0); // starburst
        records.get(568).ammunition = new Ammunition(722, 568, 1, Damage.NORMAL, SLEEP, 0, 0); // Sleep Arrow
        records.get(74).ammunition = new Ammunition(74, 566, 0, Damage.NORMAL, 0, 3, 0); // light
        records.get(70).ammunition = new Ammunition(70, 566, 0, Damage.NORMAL, 0, 3, 0); // light
    }

    private record Missile(int ammo, int sprite, int rotation, int flags, int speedCode) {

        int speed() {
            if ((flags & 12) != 0) {
                return 4;
            }
            return speedCode == 0 ? 3 : speedCode < 3 ? 2 : 1;
        }
    }

    private record Attack(int meleeAnimation, int rangedAnimation, int sound, int hitSound, int usecode) {

    }

    private static void weapon(ShapeRecord info, int damage, Damage type, Use use, int range,
            int traits, int powers, Missile missile, Attack attack) {
        info.damage = damage;
        info.damageType = type.id;
        info.weaponUse = use.id;
        info.weaponRange = range;
        info.lucky = (traits & LUCKY) != 0;
        info.autoHit = (traits & AUTO_HIT) != 0;
        info.explodes = (traits & EXPLODES) != 0;
        info.noBlocking = (traits & UNBLOCKABLE) != 0;
        info.deleteDepleted = (traits & DELETE_DEPLETED) != 0;
        info.returns = (traits & RETURNS) != 0;
        info.weaponPowers = powers;
        info.noDamage = (powers & NO_DAMAGE) != 0;
        info.weaponBonus = Integer.bitCount(traits & (EXPLODES | UNBLOCKABLE)) + 2 * Integer.bitCount(powers);
        info.ammo = missile.ammo;
        info.projectile = missile.sprite;
        info.missileFlags = missile.flags;
        info.missileSpeedCode = missile.speedCode;
        info.missileSpeed = missile.speed();
        info.rotation = missile.rotation;
        info.attackAnimation = attack.meleeAnimation;
        info.rangedAnimation = attack.rangedAnimation;
        info.attackSound = attack.sound;
        info.hitSound = attack.hitSound;
        info.weaponUsecode = attack.usecode;
    }

    private static void weapons(List<ShapeRecord> records) {
        weapon(records.get(3), 6, Damage.LIGHTNING, Use.RANGED, 12, LUCKY, 0, // lightning
                new Missile(NO_AMMO, 807, 0, 4, 0), new Attack(0, 0, 8, -1, 0));
        weapon(records.get(6), 6, Damage.NORMAL, Use.RANGED, 12, 0, 0, // arrow
                new Missile(NO_AMMO, 722, 0, 0, 0), new Attack(0, 0, 0, 1, 0));
        weapon(records.get(9), 12, Damage.FIRE, Use.RANGED, 12, LUCKY | EXPLODES, 0, // fireball
                new Missile(NO_AMMO, 856, 3, 0, 1), new Attack(0, 0, 12, 7, 0));
        weapon(records.get(11), 10, Damage.ETHEREAL, Use.RANGED, 10, UNBLOCKABLE | AUTO_HIT, 0, // ether
                new Missile(NO_AMMO, 807, 0, 4, 0), new Attack(0, 0, 65, 7, 0));
        weapon(records.get(68), 0, Damage.NORMAL, Use.RANGED, 12, UNBLOCKABLE | AUTO_HIT, 0, // enchant missiles
                new Missile(NO_AMMO, 540, 0, 4, 0), new Attack(0, 0, 66, -1, 1617));
        weapon(records.get(69), 0, Damage.NORMAL, Use.RANGED, 18, UNBLOCKABLE | AUTO_HIT, 0, // heal
                new Missile(NO_AMMO, 540, 0, 4, 0), new Attack(3, 1, 64, -1, 1625));
        weapon(records.get(70), 0, Damage.NORMAL, Use.RANGED, 10, 0, 0, // light
                new Missile(NO_AMMO, 566, 0, 0, 0), new Attack(0, 0, 68, -1, 0));
        weapon(records.get(71), 0, Damage.NORMAL, Use.RANGED, 16, 0, 0, // destroy trap
                new Missile(NO_AMMO, 339, 0, 4, 0), new Attack(0, 0, 68, -1, 0));
        weapon(records.get(72), 0, Damage.MAGIC, Use.RANGED, 24, AUTO_HIT, SLEEP, // sleep
                new Missile(NO_AMMO, 540, 0, 4, 0), new Attack(0, 0, 65, -1, 0));
        weapon(records.get(73), 0, Damage.NORMAL, Use.RANGED, 12, 0, 0, // unlock magic
                new Missile(NO_AMMO, 540, 0, 4, 0), new Attack(3, 1, 68, -1, 1639));
        weapon(records.get(74), 0, Damage.NORMAL, Use.RANGED, 31, 0, 0, // light
                new Missile(NO_AMMO, 566, 0, 2, 0), new Attack(3, 1, 68, -1, 0));
        weapon(records.get(75), 0, Damage.NORMAL, Use.RANGED, 16, 0, 0, // dispel field
                new Missile(NO_AMMO, 339, 0, 4, 0), new Attack(0, 0, 66, -1, 1643));
        weapon(records.get(76), 0, Damage.NORMAL, Use.RANGED, 24, UNBLOCKABLE | AUTO_HIT, 0, // heal
                new Missile(NO_AMMO, 566, 0, 4, 0), new Attack(3, 1, 64, -1, 1645));
        weapon(records.get(78), 16, Damage.FIRE, Use.RANGED, 16, EXPLODES, 0, // explosion
                new Missile(NO_AMMO, 856, 13, 4, 0), new Attack(0, 0, 12, -1, 0));
        weapon(records.get(79), 0, Damage.NORMAL, Use.RANGED, 8, EXPLODES | AUTO_HIT, 0, // reveal
                new Missile(NO_AMMO, 540, 0, 4, 0), new Attack(3, 1, 68, -1, 1638));
        weapon(records.get(80), 0, Damage.NORMAL, Use.RANGED, 31, UNBLOCKABLE | AUTO_HIT, CHARM, // charm
                new Missile(NO_AMMO, 540, 0, 4, 0), new Attack(3, 1, 65, -1, 0));
        weapon(records.get(81), 0, Damage.NORMAL, Use.MELEE, 0, EXPLODES | AUTO_HIT, 0, // flamestrike
                new Missile(NO_AMMO, -1, 0, 4, 0), new Attack(3, 1, 67, -1, 1650));
        weapon(records.get(82), 0, Damage.NORMAL, Use.RANGED, 18, AUTO_HIT, 0, // delayed explosion
                new Missile(NO_AMMO, 621, 0, 4, 0), new Attack(3, 1, 67, -1, 1658));
        weapon(records.get(278), 9, Damage.NORMAL, Use.RANGED, 28, 0, 0, // musket
                new Missile(581, 581, 0, 4, 0), new Attack(0, 0, 107, 1, 0));
        weapon(records.get(280), 0, Damage.NORMAL, Use.RANGED, 30, UNBLOCKABLE | AUTO_HIT, 0, // ignite
                new Missile(NO_AMMO, 280, 0, 4, 0), new Attack(0, 0, 68, -1, 1606));
        weapon(records.get(281), 0, Damage.NORMAL, Use.RANGED, 31, 0, CURSE, // curse
                new Missile(NO_AMMO, 281, 15, 4, 0), new Attack(3, 1, 65, -1, 0));
        weapon(records.get(287), 35, Damage.NORMAL, Use.RANGED, 30, LUCKY | EXPLODES, 0, // swordstrike
                new Missile(NO_AMMO, 287, 1, 4, 0), new Attack(3, 0, 65, -1, 0));
        weapon(records.get(299), 6, Damage.MAGIC, Use.MELEE, 3, 0, PARALYSIS | MAGEBANE, // ghost
                new Missile(NO_AMMO, 299, 0, 4, 0), new Attack(3, 1, 65, -1, 0));
        weapon(records.get(317), 6, Damage.MAGIC, Use.MELEE, 3, 0, PARALYSIS | MAGEBANE, // ghost
                new Missile(NO_AMMO, 317, 0, 4, 0), new Attack(3, 1, 65, -1, 0));
        weapon(records.get(337), 4, Damage.MAGIC, Use.MELEE, 3, 0, PARALYSIS | MAGEBANE, // ghost
                new Missile(NO_AMMO, 337, 0, 4, 0), new Attack(3, 1, 65, -1, 0));
        weapon(records.get(339), 0, Damage.NORMAL, Use.RANGED, 30, UNBLOCKABLE | AUTO_HIT, 0, // dispel magic
                new Missile(NO_AMMO, 339, 0, 4, 0), new Attack(3, 0, 68, -1, 1610));
        weapon(records.get(397), 0, Damage.MAGIC, Use.RANGED, 15, DELETE_DEPLETED | AUTO_HIT, 0,
                new Missile(CHARGES, 527, 0, 4, 0), new Attack(0, 3, 67, -1, 1673));
        weapon(records.get(398), 1, Damage.LIGHTNING, Use.RANGED, 16, DELETE_DEPLETED | AUTO_HIT, SLEEP | CURSE | POISON | PARALYSIS,
                new Missile(CHARGES, 398, 0, 4, 0), new Attack(0, 3, 65, -1, 0));
        weapon(records.get(399), 10, Damage.MAGIC, Use.RANGED, 30, EXPLODES | AUTO_HIT, 0, // energy mist
                new Missile(NO_AMMO, 399, 0, 2, 2), new Attack(3, 0, 67, -1, 0));
        weapon(records.get(408), 0, Damage.NORMAL, Use.RANGED, 30, LUCKY | UNBLOCKABLE, PARALYSIS, // paralyze
                new Missile(NO_AMMO, 408, 0, 4, 0), new Attack(3, 0, 65, -1, 0));
        weapon(records.get(424), 0, Damage.NORMAL, Use.RANGED, 30, UNBLOCKABLE | AUTO_HIT, POISON, // poison
                new Missile(NO_AMMO, 424, 0, 4, 0), new Attack(3, 0, 65, -1, 0));
        weapon(records.get(443), 0, Damage.NORMAL, Use.RANGED, 30, UNBLOCKABLE | AUTO_HIT, 0, // telekinesis
                new Missile(NO_AMMO, 443, 0, 4, 0), new Attack(3, 0, 68, -1, 1622));
        weapon(records.get(474), 3, Damage.NORMAL, Use.RANGED, 16, 0, 0, // sling
                new Missile(NO_AMMO, 581, 0, 4, 0), new Attack(3, 1, 54, 1, 0));
        weapon(records.get(494), 3, Damage.NORMAL, Use.MELEE, 3, 0, SLEEP | POISON, // bee
                new Missile(SELF, 494, 0, 4, 0), new Attack(3, 1, 0, 0, 0));
        weapon(records.get(499), 7, Damage.NORMAL, Use.MELEE, 5, LUCKY, PARALYSIS, // corpser
                new Missile(NO_AMMO, 499, 0, 4, 0), new Attack(3, 1, 3, -1, 0));
        weapon(records.get(511), 0, Damage.MAGIC, Use.RANGED, 8, AUTO_HIT, PARALYSIS, // gazer
                new Missile(NO_AMMO, 408, 0, 4, 0), new Attack(0, 3, 65, -1, 0));
        weapon(records.get(513), 2, Damage.NORMAL, Use.MELEE, 3, 0, 0, // gremlin
                new Missile(NO_AMMO, 513, 0, 4, 0), new Attack(3, 1, 66, -1, 1575));
        weapon(records.get(517), 0, Damage.NORMAL, Use.MELEE, 3, UNBLOCKABLE, DRAIN, // insects
                new Missile(NO_AMMO, 517, 0, 4, 0), new Attack(3, 1, 61, 0, 0));
        weapon(records.get(523), 3, Damage.NORMAL, Use.MELEE, 3, 0, POISON, // rat
                new Missile(NO_AMMO, 523, 0, 4, 0), new Attack(3, 1, 2, -1, 0));
        weapon(records.get(524), 8, Damage.NORMAL, Use.RANGED, 12, LUCKY, 0, // reaper
                new Missile(NO_AMMO, 807, 0, 4, 0), new Attack(0, 1, 7, -1, 0));
        weapon(records.get(525), 10, Damage.FIRE, Use.RANGED, 7, LUCKY, 0, // sea serpent
                new Missile(NO_AMMO, 856, 1, 4, 0), new Attack(0, 3, 65, -1, 0));
        weapon(records.get(527), 0, Damage.NORMAL, Use.RANGED, 30, UNBLOCKABLE | AUTO_HIT, 0, // death bolt
                new Missile(NO_AMMO, 527, 0, 4, 0), new Attack(3, 0, 67, -1, 1657));
        weapon(records.get(529), 6, Damage.NORMAL, Use.RANGED, 3, 0, POISON, // slime
                new Missile(NO_AMMO, 288, 0, 4, 0), new Attack(0, 0, -1, -1, 0));
        weapon(records.get(530), 4, Damage.NORMAL, Use.MELEE, 3, 0, POISON, // snake
                new Missile(NO_AMMO, 530, 0, 4, 0), new Attack(3, 1, 0, 0, 0));
        weapon(records.get(540), 0, Damage.NORMAL, Use.RANGED, 30, UNBLOCKABLE | AUTO_HIT, 0, // douse
                new Missile(NO_AMMO, 540, 0, 4, 0), new Attack(3, 0, 68, -1, 1602));
        weapon(records.get(547), 7, Damage.MAGIC, Use.MELEE, 4, LUCKY, 0, // magic sword
                new Missile(NO_AMMO, 547, 0, 4, 0), new Attack(3, 1, 2, 4, 0));
        weapon(records.get(548), 20, Damage.MAGIC, Use.MELEE, 5, LUCKY, 0, // Hoe of Destruction
                new Missile(NO_AMMO, 548, 0, 4, 0), new Attack(3, 1, 65, 4, 0));
        weapon(records.get(549), 10, Damage.MAGIC, Use.MELEE, 5, 0, 0, // lightning whip
                new Missile(NO_AMMO, 549, 0, 4, 0), new Attack(3, 1, 11, 11, 0));
        weapon(records.get(550), 2, Damage.MAGIC, Use.RANGED, 31, UNBLOCKABLE | AUTO_HIT | RETURNS, 0, // magic boomerang
                new Missile(SELF, 550, 15, 4, 0), new Attack(3, 3, 6, -1, 0));
        weapon(records.get(551), 8, Damage.FIRE, Use.MELEE, 3, 0, 0, // fire sword
                new Missile(NO_AMMO, 551, 0, 4, 0), new Attack(3, 1, 12, 4, 0));
        weapon(records.get(552), 8, Damage.MAGIC, Use.RANGED, 16, LUCKY | RETURNS, 0, // magic axe
                new Missile(SELF, 552, 5, 4, 0), new Attack(3, 1, 2, 4, 0));
        weapon(records.get(553), 20, Damage.FIRE, Use.RANGED, 20, EXPLODES, 0, // firedoom staff
                new Missile(CHARGES, 856, 0, 2, 3), new Attack(0, 1, 12, 0, 0));
        weapon(records.get(555), 5, Damage.NORMAL, Use.RANGED, 17, AUTO_HIT | RETURNS, 0, // hawk
                new Missile(SELF, 555, 0, 2, 0), new Attack(0, 1, 3, -1, 0));
        weapon(records.get(557), 25, Damage.MAGIC, Use.RANGED, 31, LUCKY | RETURNS, 0, // juggernaut hammer
                new Missile(SELF, 557, 0, 0, 0), new Attack(0, 3, 65, 4, 0));
        weapon(records.get(559), 7, Damage.MAGIC, Use.MELEE, 3, 0, MAGEBANE, // Magebane
                new Missile(NO_AMMO, 559, 0, 4, 0), new Attack(3, 1, 2, 71, 0));
        weapon(records.get(561), 8, Damage.MAGIC, Use.MELEE, 4, 0, POISON, // Drudgeworth's rusty cutlass
                new Missile(NO_AMMO, 561, 0, 4, 0), new Attack(3, 1, 66, 4, 0));
        weapon(records.get(562), 50, Damage.MAGIC, Use.MELEE, 4, AUTO_HIT, CURSE | MAGEBANE, // The Death Scythe
                new Missile(NO_AMMO, 562, 0, 4, 0), new Attack(3, 1, 2, 67, 0));
        weapon(records.get(563), 1, Damage.NORMAL, Use.RANGED, 12, 0, SLEEP | POISON, // blowgun
                new Missile(NO_AMMO, 723, 0, 4, 0), new Attack(3, 1, 6, 1, 0));
        weapon(records.get(564), 1, Damage.NORMAL, Use.MELEE, 3, DELETE_DEPLETED, POISON, // poison dagger
                new Missile(NO_AMMO, 564, 0, 4, 0), new Attack(0, 1, 2, 65, 0));
        weapon(records.get(565), 6, Damage.NORMAL, Use.LONG_THROW, 0, EXPLODES, 0, // starburst
                new Missile(SELF, 565, 0, 4, 0), new Attack(0, 3, 2, -1, 0));
        weapon(records.get(566), 0, Damage.MAGIC, Use.RANGED, 6, 0, 0, // glimmer
                new Missile(NO_AMMO, 566, 0, 0, 0), new Attack(0, 0, 68, -1, 0));
        weapon(records.get(567), 6, Damage.MAGIC, Use.MELEE, 3, 0, 0, // sword of defense
                new Missile(NO_AMMO, 567, 0, 4, 0), new Attack(3, 1, 2, 4, 0));
        weapon(records.get(578), 2, Damage.NORMAL, Use.MELEE, 3, 0, 0, // spiked shield
                new Missile(NO_AMMO, 578, 0, 4, 0), new Attack(3, 1, 86, -1, 0));
        weapon(records.get(589), 2, Damage.NORMAL, Use.MELEE, 4, 0, 0, // pitchfork
                new Missile(NO_AMMO, 589, 0, 4, 0), new Attack(3, 1, 2, 4, 0));
        weapon(records.get(590), 2, Damage.NORMAL, Use.MELEE, 3, 0, 0, // club
                new Missile(SELF, 590, 0, 4, 0), new Attack(3, 1, 3, -1, 0));
        weapon(records.get(591), 2, Damage.NORMAL, Use.MELEE, 3, 0, 0, // main gauche
                new Missile(NO_AMMO, 591, 0, 4, 0), new Attack(3, 1, 2, 4, 0));
        weapon(records.get(592), 6, Damage.NORMAL, Use.LONG_THROW, 4, 0, 0, // spear
                new Missile(SELF, 592, 0, 4, 0), new Attack(3, 1, 2, 4, 0));
        weapon(records.get(593), 4, Damage.NORMAL, Use.LONG_THROW, 3, 0, 0, // throwing axe
                new Missile(SELF, 593, 3, 4, 0), new Attack(3, 3, 2, 4, 0));
        weapon(records.get(594), 1, Damage.NORMAL, Use.THROWN, 3, 0, 0, // dagger
                new Missile(SELF, 594, 1, 4, 0), new Attack(3, 1, 2, 4, 0));
        weapon(records.get(595), 3, Damage.NORMAL, Use.MELEE, 3, 0, 0, // torch
                new Missile(SELF, 595, 0, 4, 0), new Attack(3, 1, 3, 4, 0));
        weapon(records.get(596), 5, Damage.NORMAL, Use.MELEE, 4, 0, 0, // morning star
                new Missile(NO_AMMO, 596, 0, 4, 0), new Attack(3, 1, 3, 4, 0));
        weapon(records.get(597), 8, Damage.NORMAL, Use.RANGED, 20, 0, 0, // bow
                new Missile(722, 722, 0, 4, 0), new Attack(0, 1, 0, 1, 0));
        weapon(records.get(598), 10, Damage.NORMAL, Use.RANGED, 25, 0, 0, // crossbow
                new Missile(723, 723, 0, 4, 0), new Attack(3, 0, 0, 1, 0));
        weapon(records.get(599), 6, Damage.NORMAL, Use.MELEE, 3, 0, 0, // sword
                new Missile(SELF, -3, 0, 4, 0), new Attack(3, 1, 2, 4, 0));
        weapon(records.get(600), 9, Damage.NORMAL, Use.MELEE, 5, 0, 0, // two-handed hammer
                new Missile(NO_AMMO, 600, 0, 4, 0), new Attack(3, 1, 3, 4, 0));
        weapon(records.get(601), 10, Damage.NORMAL, Use.MELEE, 4, 0, 0, // two handed axe
                new Missile(NO_AMMO, 601, 0, 4, 0), new Attack(3, 1, 2, 4, 0));
        weapon(records.get(602), 11, Damage.NORMAL, Use.MELEE, 4, 0, 0, // two-handed sword
                new Missile(NO_AMMO, 602, 0, 4, 0), new Attack(3, 1, 2, 4, 0));
        weapon(records.get(603), 10, Damage.NORMAL, Use.MELEE, 5, 0, 0, // halberd
                new Missile(NO_AMMO, 603, 0, 4, 0), new Attack(3, 1, 2, 4, 0));
        weapon(records.get(604), 127, Damage.LIGHTNING, Use.MELEE, 3, DELETE_DEPLETED | AUTO_HIT, 0, // Glass Sword
                new Missile(CHARGES, 604, 0, 4, 0), new Attack(3, 1, 2, 36, 0));
        weapon(records.get(605), 1, Damage.NORMAL, Use.RANGED, 16, RETURNS, 0, // boomerang
                new Missile(SELF, 605, 4, 4, 0), new Attack(0, 3, 6, 1, 0));
        weapon(records.get(606), 12, Damage.NORMAL, Use.RANGED, 31, LUCKY, 0, // magic bow
                new Missile(722, 722, 0, 4, 0), new Attack(3, 0, 0, 1, 0));
        weapon(records.get(608), 4, Damage.NORMAL, Use.MELEE, 3, 0, 0, // decorative sword
                new Missile(NO_AMMO, 608, 0, 4, 0), new Attack(3, 1, 2, 4, 0));
        weapon(records.get(614), 2, Damage.NORMAL, Use.MELEE, 3, 0, 0, // cleaver
                new Missile(NO_AMMO, 614, 0, 4, 0), new Attack(3, 1, 2, -1, 0));
        weapon(records.get(615), 2, Damage.NORMAL, Use.THROWN, 3, 0, 0, // kni
                new Missile(SELF, 615, 0, 4, 0), new Attack(3, 1, 2, 4, 0));
        weapon(records.get(618), 7, Damage.NORMAL, Use.MELEE, 4, 0, 0, // scythe
                new Missile(NO_AMMO, 618, 0, 4, 0), new Attack(3, 1, 2, 4, 0));
        weapon(records.get(620), 2, Damage.NORMAL, Use.MELEE, 4, 0, 0, // rake
                new Missile(NO_AMMO, 620, 0, 4, 0), new Attack(3, 1, 2, 4, 0));
        weapon(records.get(621), 30, Damage.FIRE, Use.MELEE, 31, EXPLODES | UNBLOCKABLE, 0, // delayed explosion
                new Missile(NO_AMMO, 621, 0, 4, 0), new Attack(3, 0, 65, -1, 0));
        weapon(records.get(622), 4, Damage.NORMAL, Use.MELEE, 5, 0, 0, // whip
                new Missile(NO_AMMO, 622, 0, 4, 0), new Attack(3, 1, 10, 4, 0));
        weapon(records.get(623), 4, Damage.NORMAL, Use.THROWN, 3, 0, 0, // hammer
                new Missile(SELF, 623, 15, 4, 0), new Attack(3, 1, 3, 4, 0));
        weapon(records.get(624), 4, Damage.NORMAL, Use.MELEE, 4, 0, 0, // pick
                new Missile(NO_AMMO, 624, 0, 4, 0), new Attack(3, 1, 3, 4, 0));
        weapon(records.get(625), 6, Damage.NORMAL, Use.MELEE, 4, 0, 0, // shovel
                new Missile(NO_AMMO, 625, 0, 4, 0), new Attack(3, 1, 3, 4, 0));
        weapon(records.get(626), 2, Damage.NORMAL, Use.MELEE, 5, 0, 0, // hoe
                new Missile(NO_AMMO, 626, 0, 4, 0), new Attack(3, 1, 2, 4, 0));
        weapon(records.get(629), 8, Damage.LIGHTNING, Use.RANGED, 16, 0, PARALYSIS, // lightning wand
                new Missile(CHARGES, 807, 0, 4, 0), new Attack(0, 1, 8, -1, 0));
        weapon(records.get(630), 10, Damage.FIRE, Use.RANGED, 16, 0, 0, // fire wand
                new Missile(CHARGES, 856, 0, 4, 0), new Attack(0, 1, 12, 12, 0));
        weapon(records.get(635), 6, Damage.NORMAL, Use.MELEE, 3, LUCKY, 0, // custom sword
                new Missile(NO_AMMO, 635, 0, 4, 0), new Attack(3, 1, 2, 4, 0));
        weapon(records.get(636), 1, Damage.NORMAL, Use.MELEE, 3, 0, 0, // serpentine dagger
                new Missile(NO_AMMO, 636, 0, 4, 0), new Attack(3, 1, 2, 4, 0));
        weapon(records.get(637), 9, Damage.NORMAL, Use.MELEE, 3, 0, 0, // Chaos sword
                new Missile(NO_AMMO, 637, 0, 4, 0), new Attack(2, 1, 2, 4, 0));
        weapon(records.get(639), 12, Damage.LIGHTNING, Use.RANGED, 30, EXPLODES, 0, // death vortex
                new Missile(NO_AMMO, 639, 0, 2, 3), new Attack(0, 0, 67, 11, 0));
        weapon(records.get(647), 28, Damage.NORMAL, Use.RANGED, 24, LUCKY, 0, // triple crossbow
                new Missile(723, 948, 0, 4, 0), new Attack(0, 0, 0, 1, 0));
        weapon(records.get(659), 5, Damage.NORMAL, Use.MELEE, 3, 0, 0, // mace
                new Missile(NO_AMMO, 659, 0, 4, 0), new Attack(3, 1, 3, 4, 0));
        weapon(records.get(676), 8, Damage.FIRE, Use.RANGED, 15, LUCKY | EXPLODES | DELETE_DEPLETED, 0,
                new Missile(CHARGES, 856, 0, 4, 0), new Attack(0, 3, 12, -1, 0));
        weapon(records.get(698), 6, Damage.NORMAL, Use.MELEE, 3, 0, 0, // shears
                new Missile(NO_AMMO, 698, 0, 4, 0), new Attack(0, 1, 2, 16, 0));
        weapon(records.get(701), 6, Damage.FIRE, Use.MELEE, 3, 0, 0, // lit torch
                new Missile(NO_AMMO, 701, 0, 4, 0), new Attack(3, 1, 3, 46, 0));
        weapon(records.get(702), 90, Damage.NORMAL, Use.RANGED, 16, EXPLODES, 0, // cannon
                new Missile(NO_AMMO, 703, 0, 0, 0), new Attack(3, 1, 8, -1, 702));
        weapon(records.get(704), 40, Damage.FIRE, Use.MELEE, 31, EXPLODES, 0, // powder keg
                new Missile(NO_AMMO, 704, 0, 4, 0), new Attack(0, 1, -1, -1, 0));
        weapon(records.get(706), 6, Damage.NORMAL, Use.MELEE, 3, 0, POISON, // scorpion
                new Missile(NO_AMMO, 706, 0, 4, 0), new Attack(3, 1, 3, -1, 0));
        weapon(records.get(707), 25, Damage.MAGIC, Use.MELEE, 4, AUTO_HIT, 0, // The Black Sword
                new Missile(NO_AMMO, 707, 0, 4, 0), new Attack(3, 1, 2, 4, 0));
        weapon(records.get(731), 7, Damage.LIGHTNING, Use.RANGED, 12, LUCKY | DELETE_DEPLETED, 0,
                new Missile(CHARGES, 807, 0, 4, 0), new Attack(0, 3, 7, -1, 0));
        weapon(records.get(782), 0, Damage.FIRE, Use.THROWN, 0, 0, 0, // flaming oil
                new Missile(SELF, 782, 0, 4, 0), new Attack(0, 3, 3, -1, 782));
        weapon(records.get(792), 8, Damage.MAGIC, Use.RANGED, 20, LUCKY, 0, // Magician's Wand
                new Missile(NO_AMMO, 280, 0, 4, 0), new Attack(0, 1, 65, -1, 0));
        weapon(records.get(807), 8, Damage.LIGHTNING, Use.RANGED, 30, LUCKY | EXPLODES, 0, // lightning
                new Missile(NO_AMMO, 807, 0, 4, 0), new Attack(3, 0, 8, -1, 0));
        weapon(records.get(856), 10, Damage.FIRE, Use.RANGED, 24, 0, 0, // fire bolt
                new Missile(NO_AMMO, 856, 15, 4, 0), new Attack(0, 0, 12, -1, 0));
        weapon(records.get(857), 14, Damage.FIRE, Use.RANGED, 12, AUTO_HIT, 0, // dragon breath
                new Missile(NO_AMMO, 857, 0, 4, 0), new Attack(0, 3, 12, -1, 0));
        weapon(records.get(865), 3, Damage.NORMAL, Use.MELEE, 3, 0, POISON, // spider
                new Missile(NO_AMMO, 865, 0, 4, 0), new Attack(3, 1, 2, -1, 0));
        weapon(records.get(885), 6, Damage.NORMAL, Use.MELEE, 4, 0, 0, // Fellowship Staff
                new Missile(NO_AMMO, 885, 0, 4, 0), new Attack(3, 1, 3, -1, 0));
        weapon(records.get(1163), 6, Damage.NORMAL, Use.MELEE, 5, LUCKY, 0, // yew staff
                new Missile(NO_AMMO, 1163, 0, 4, 0), new Attack(3, 1, 3, 0, 0));
        weapon(records.get(1164), 6, Damage.LIGHTNING, Use.RANGED, 17, 0, PARALYSIS, // yew staff (lightning)
                new Missile(CHARGES, 807, 0, 4, 0), new Attack(3, 1, 69, 40, 0));
        weapon(records.get(1174), 6, Damage.NORMAL, Use.MELEE, 3, 0, 0, // giant ant
                new Missile(NO_AMMO, 1174, 0, 4, 0), new Attack(3, 1, 3, 0, 0));
        weapon(records.get(1176), 4, Damage.NORMAL, Use.MELEE, 3, 0, POISON, // evil rabbit
                new Missile(NO_AMMO, 0, 0, 4, 0), new Attack(3, 1, 0, 0, 0));
        weapon(records.get(1177), 40, Damage.FIRE, Use.MELEE, 31, EXPLODES, 0, // volcano
                new Missile(NO_AMMO, 0, 0, 4, 0), new Attack(0, 1, 0, 0, 0));
        weapon(records.get(1197), 9, Damage.NORMAL, Use.MELEE, 3, 0, POISON, // two-headed scorpion
                new Missile(NO_AMMO, 0, 0, 4, 0), new Attack(3, 1, 3, 0, 0));
        weapon(records.get(1226), 15, Damage.NORMAL, Use.MELEE, 3, 0, POISON, // silver serpent
                new Missile(NO_AMMO, 1226, 0, 4, 0), new Attack(3, 1, 26, 0, 0));
        weapon(records.get(1260), 8, Damage.FIRE, Use.RANGED, 30, LUCKY, 0, // yew staff (fire bolt)
                new Missile(CHARGES, 856, 15, 4, 0), new Attack(3, 0, 12, 0, 0));
        weapon(records.get(1261), 0, Damage.MAGIC, Use.RANGED, 30, UNBLOCKABLE | AUTO_HIT, 0, // yew staff (death bolt)
                new Missile(CHARGES, 527, 0, 4, 0), new Attack(3, 0, 67, 0, 1657));
        weapon(records.get(1262), 8, Damage.MAGIC, Use.RANGED, 30, LUCKY | UNBLOCKABLE, 0, // yew staff (poison)
                new Missile(CHARGES, 424, 0, 4, 0), new Attack(3, 0, 65, 0, 0));
    }

    static int preferred(ObjectEntry item, ShapeRecord info) {
        if (info == null || info.weight <= 0 || info.isNpc() || info.getShapeClass() == ShapeClass.HATCHABLE) {
            return -1;
        }
        if (item.shapeIndex == Shapes.BACKPACK) {
            return Slot.BACKPACK.id;
        }
        if (item.shapeIndex == 802 || item.shapeIndex == 584) {
            return Slot.BELT.id;
        }
        if (item.shapeIndex == 285) {
            return Slot.CLOAK.id;
        }
        if (item.shapeIndex == 822) {
            return Slot.LEGS.id;
        }
        if (isShield(item.shapeIndex)) {
            return Slot.OTHER_HAND.id;
        }
        return normalize(info.readyType < 0 ? Slot.HAND.id : info.readyType);
    }

    static List<Slot> slots(ObjectEntry item, ShapeRecord info) {
        List<Slot> result = new ArrayList<>();
        Slot primary = Slot.of(preferred(item, info));
        if (primary == null) {
            return result;
        }
        result.add(primary);
        if (primary == Slot.FINGER && info.readyType != BOTH_FINGERS) {
            result.add(Slot.OTHER_FINGER);
        } else if (primary == Slot.HAND && info.readyType != BOTH_HANDS) {
            result.add(Slot.OTHER_HAND);
        } else if (primary == Slot.OTHER_HAND) {
            result.add(Slot.HAND);
        }
        if (info.readyType == BOTH_HANDS) {
            result.add(Slot.BACK_WEAPON);
        }
        if (info.readySpell && !result.contains(Slot.BELT)) {
            result.add(Slot.BELT);
        }
        var alternates = ShapeInfo.getAlternateSlots(item.shapeIndex);
        if (alternates != null) {
            for (int type : new int[]{alternates.first(), alternates.second()}) {
                Slot slot = Slot.of(normalize(type));
                if (slot != null && !result.contains(slot)) {
                    result.add(slot);
                }
            }
        }
        return result;
    }

    static int occupied(ObjectEntry item, ShapeRecord info) {
        return mask(item.inventorySlot, info);
    }

    static int mask(int slot, ShapeRecord info) {
        if (slot < 0) {
            return 0;
        }
        int mask = 1 << slot;
        if (info != null) {
            if (info.readyType == BOTH_HANDS && slot == Slot.HAND.id) {
                mask |= 1 << Slot.OTHER_HAND.id;
            }
            if (info.readyType == BOTH_FINGERS && slot == Slot.FINGER.id) {
                mask |= 1 << Slot.OTHER_FINGER.id | 1 << Slot.GLOVES.id;
            }
            if (info.readyType == NECK_AND_CLOAK && slot == Slot.NECK.id) {
                mask |= 1 << Slot.CLOAK.id;
            }
            var alternates = ShapeInfo.getAlternateSlots(info.num);
            if (slot == Slot.BELT.id && (info.readyType == BELT_AND_BACK || alternates != null && alternates.contains(BELT_AND_BACK))) {
                mask |= 1 << Slot.BACK_WEAPON.id | 1 << Slot.BACK_SHIELD.id;
            }
        }
        return mask;
    }

    private static boolean isShield(int shape) {
        return shape == 543 || shape == 545 || shape == 572 || shape == 578 || shape == 609 || shape == 663;
    }
}
