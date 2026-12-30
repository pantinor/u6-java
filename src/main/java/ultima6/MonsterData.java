package ultima6;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ultima6.GameData.ShapeRecord;
import static ultima6.Equipment.*;

final class MonsterData {

    static final int FLY = 1, SWIM = 2, WALK = 4, ETHEREAL = 8,
            NO_BODY = 16, GAZER = 32, START_INVISIBLE = 64, SEE_INVISIBLE = 128;
    private static final int SPLITS = 1, CANNOT_DIE = 2, POWER_SAFE = 4, DEATH_SAFE = 8,
            SILENT = 16, BLOODLESS = 32, EXTRA_TRAIT = 64, PATCH_MARKER = 128;

    final int strength, dexterity, intelligence, combat, alignment, movement;
    final int armor, damage, reach, vulnerable, immune, attackSound;
    final boolean splits, cannotDie, powerSafe, deathSafe, noBody, startsInvisible, silent, bloodless;
    final int category, traitScore, powerImmunity, equipment;
    final List<Loot> loot;
    // Keep the mod's unassigned bits separate from interpreted gameplay traits.
    final Flags flags;
    final boolean patchMarker, extraTrait;
    final int innateResistances;

    private record Stats(int strength, int dexterity, int intelligence, int combat, int alignment,
            int armor, int damage, int reach) {

    }

    record Flags(int flags7, int flags12, int flags13) {

    }

    private MonsterData(Stats stats, int movement, int traits, int resistances, int vulnerable,
            int immune, int category, int attackSound, int equipment, Flags flags) {
        strength = stats.strength;
        dexterity = stats.dexterity;
        intelligence = stats.intelligence;
        combat = stats.combat;
        alignment = stats.alignment;
        armor = stats.armor;
        damage = stats.damage;
        reach = stats.reach;
        this.movement = movement;
        this.vulnerable = vulnerable;
        this.immune = immune;
        this.category = category;
        this.attackSound = attackSound;
        this.equipment = equipment;
        loot = LOADOUTS.get(equipment);
        this.flags = flags;
        patchMarker = (traits & PATCH_MARKER) != 0;
        extraTrait = (traits & EXTRA_TRAIT) != 0;
        innateResistances = resistances;
        splits = (traits & SPLITS) != 0;
        cannotDie = (traits & CANNOT_DIE) != 0;
        powerSafe = (traits & POWER_SAFE) != 0;
        deathSafe = (traits & DEATH_SAFE) != 0;
        silent = (traits & SILENT) != 0;
        bloodless = (traits & BLOODLESS) != 0;
        noBody = (movement & NO_BODY) != 0;
        startsInvisible = (movement & START_INVISIBLE) != 0;

        // Power-safe excludes poison. Count innate resistances before applying the blanket protection.
        powerImmunity = resistances | (powerSafe ? SLEEP | CHARM | CURSE | PARALYSIS : 0);
        // The extra intelligence flag contributes to the score but grants no weapon immunity.
        traitScore = Integer.bitCount(innateResistances) + (extraTrait ? 1 : 0)
                + (deathSafe ? 1 : 0) + (powerSafe ? 8 : 0) + (splits ? 2 : 0)
                + Integer.bitCount(movement & (FLY | SWIM))
                + 2 * Integer.bitCount(movement & (ETHEREAL | GAZER | SEE_INVISIBLE))
                + (startsInvisible ? 8 : 0) + (reach > 5 ? 2 : reach > 3 ? 1 : 0);
    }

    static void load(List<ShapeRecord> records) {
        // Strength, dexterity, intelligence, combat, alignment, armor, damage, reach.
        // Movement, traits, resisted powers, vulnerability, immunity, category, attack sound, loadout, remaining flags.
        records.get(154).monster = new MonsterData(new Stats(12, 15, 18, 12, 0, 0, 0, 3), // mage
                WALK, 0, 0,
                0, 0, 3, -1, 10, new Flags(6, 0, 8));
        records.get(160).monster = new MonsterData(new Stats(20, 5, 13, 10, 3, 6, 7, 5), // hydra
                SWIM | WALK | NO_BODY, SILENT | BLOODLESS, POISON,
                2, 0, 5, -1, 20, new Flags(0, 0, 0));
        records.get(230).monster = new MonsterData(new Stats(30, 30, 30, 30, 2, 15, 12, 5), // ethereal monster
                WALK | NO_BODY | SEE_INVISIBLE, DEATH_SAFE | SILENT | BLOODLESS, SLEEP | CHARM | CURSE | POISON | PARALYSIS,
                0, 1, 5, 3, 0, new Flags(1, 0, 8));
        records.get(247).monster = new MonsterData(new Stats(18, 18, 15, 20, 0, 0, 0, 3), // paladin
                WALK, 0, 0,
                0, 0, 3, -1, 11, new Flags(6, 0, 8));
        records.get(259).monster = new MonsterData(new Stats(20, 18, 12, 18, 0, 0, 0, 3), // fighter
                WALK, 0, 0,
                0, 0, 3, -1, 12, new Flags(7, 0, 8));
        records.get(299).monster = new MonsterData(new Stats(15, 15, 15, 15, 2, 0, 0, 3), // ghost
                WALK | NO_BODY, DEATH_SAFE | SILENT, SLEEP | CHARM | CURSE | POISON | PARALYSIS,
                0, 1, 3, -1, 0, new Flags(1, 0, 8));
        records.get(317).monster = new MonsterData(new Stats(15, 15, 15, 15, 2, 0, 0, 3), // ghost
                WALK | NO_BODY, DEATH_SAFE | SILENT, SLEEP | CHARM | CURSE | POISON | PARALYSIS,
                0, 1, 3, -1, 0, new Flags(0, 0, 8));
        records.get(337).monster = new MonsterData(new Stats(11, 14, 13, 11, 2, 3, 0, 3), // ghost
                FLY | ETHEREAL | NO_BODY, DEATH_SAFE | SILENT | BLOODLESS, SLEEP | CHARM | CURSE | POISON | PARALYSIS,
                0, 1, 5, -1, 0, new Flags(0, 0, 8));
        records.get(354).monster = new MonsterData(new Stats(15, 15, 20, 15, 2, 0, 0, 3), // liche
                WALK, POWER_SAFE | DEATH_SAFE | SILENT | BLOODLESS, SLEEP | CHARM | CURSE | POISON,
                0, 3, 5, -1, 9, new Flags(0, 0, 8));
        records.get(381).monster = new MonsterData(new Stats(25, 9, 15, 15, 2, 0, 5, 3), // three headed hydra
                SWIM | WALK, SILENT, 0,
                2, 0, 3, -1, 14, new Flags(0, 0, 8));
        records.get(382).monster = new MonsterData(new Stats(15, 15, 15, 15, 0, 0, 0, 3), // Kissme
                FLY | SEE_INVISIBLE, 0, SLEEP | CHARM,
                0, 0, 3, -1, 0, new Flags(6, 0, 8));
        records.get(394).monster = new MonsterData(new Stats(20, 20, 25, 20, 0, 0, 0, 3), // guard
                WALK, 0, 0,
                0, 0, 4, -1, 2, new Flags(6, 0, 8));
        records.get(401).monster = new MonsterData(new Stats(15, 19, 14, 19, 2, 0, 0, 3), // pirate
                WALK, 0, 0,
                0, 0, 4, -1, 13, new Flags(6, 0, 8));
        records.get(403).monster = new MonsterData(new Stats(15, 15, 15, 15, 2, 0, 0, 3), // man
                WALK, CANNOT_DIE | POWER_SAFE | DEATH_SAFE, SLEEP | CHARM | CURSE | POISON | PARALYSIS,
                0, 0, 2, -1, 0, new Flags(1, 0, 8));
        records.get(447).monster = new MonsterData(new Stats(0, 0, 0, 0, 0, 0, 0, 0), // wounded man
                0, PATCH_MARKER, 0,
                0, 0, 0, -1, 0, new Flags(0, 0, 0));
        records.get(466).monster = new MonsterData(new Stats(15, 15, 15, 15, 2, 0, 0, 3), // Lord British
                WALK | SEE_INVISIBLE, CANNOT_DIE, 0,
                0, 0, 3, -1, 0, new Flags(0, 0, 8));
        records.get(482).monster = new MonsterData(new Stats(0, 0, 0, 0, 0, 0, 0, 0), // man
                0, PATCH_MARKER, 0,
                0, 0, 0, -1, 0, new Flags(0, 0, 0));
        records.get(491).monster = new MonsterData(new Stats(15, 6, 3, 12, 3, 3, 5, 3), // acid slug
                WALK, SILENT | BLOODLESS, SLEEP,
                2, 0, 5, 2, 0, new Flags(6, 0, 16));
        records.get(492).monster = new MonsterData(new Stats(16, 9, 5, 13, 2, 4, 12, 3), // alligator
                SWIM | WALK, SILENT, POISON,
                0, 0, 3, 2, 0, new Flags(4, 0, 16));
        records.get(493).monster = new MonsterData(new Stats(2, 18, 3, 10, 3, 0, 3, 3), // bat
                FLY | NO_BODY, SILENT, 0,
                1, 0, 3, 0, 0, new Flags(4, 20, 24));
        records.get(494).monster = new MonsterData(new Stats(7, 25, 5, 18, 3, 4, 0, 3), // bee
                FLY | WALK, SILENT, SLEEP | POISON,
                0, 0, 4, -1, 30, new Flags(0, 0, 32));
        records.get(495).monster = new MonsterData(new Stats(3, 10, 5, 5, 0, 1, 1, 3), // cat
                WALK, SILENT, 0,
                0, 0, 2, 0, 0, new Flags(6, 16, 8));
        records.get(496).monster = new MonsterData(new Stats(6, 12, 5, 10, 0, 2, 1, 3), // dog
                WALK, SILENT, 0,
                0, 0, 2, 3, 0, new Flags(6, 0, 8));
        records.get(498).monster = new MonsterData(new Stats(3, 4, 4, 3, 0, 0, 2, 3), // chicken
                WALK, SILENT, 0,
                0, 0, 1, 0, 15, new Flags(0, 0, 8));
        records.get(499).monster = new MonsterData(new Stats(13, 2, 10, 10, 2, 4, 4, 4), // corpser
                WALK | NO_BODY, SILENT | BLOODLESS | EXTRA_TRAIT, SLEEP,
                2, 0, 3, -1, 0, new Flags(6, 0, 16));
        records.get(500).monster = new MonsterData(new Stats(16, 3, 5, 2, 0, 2, 1, 3), // cow
                WALK, SILENT, 0,
                0, 0, 1, 3, 16, new Flags(2, 8, 48));
        records.get(501).monster = new MonsterData(new Stats(27, 17, 6, 15, 3, 3, 8, 4), // cyclops
                WALK, 0, 0,
                0, 0, 3, 3, 23, new Flags(0, 0, 8));
        records.get(502).monster = new MonsterData(new Stats(9, 20, 5, 5, 0, 2, 3, 3), // deer
                WALK, SILENT, 0,
                0, 0, 1, 3, 100, new Flags(0, 0, 24));
        records.get(504).monster = new MonsterData(new Stats(40, 12, 20, 20, 2, 7, 10, 5), // dragon
                WALK | SEE_INVISIBLE, DEATH_SAFE | SILENT, CHARM,
                0, 2, 4, -1, 1, new Flags(7, 0, 8));
        records.get(505).monster = new MonsterData(new Stats(25, 13, 10, 17, 2, 5, 6, 4), // drake
                FLY | WALK | SEE_INVISIBLE, DEATH_SAFE | SILENT, 0,
                0, 2, 4, -1, 1, new Flags(7, 0, 8));
        records.get(506).monster = new MonsterData(new Stats(15, 15, 15, 15, 2, 0, 2, 3), // Hook
                WALK | GAZER, 0, 0,
                0, 0, 3, -1, 6, new Flags(7, 0, 8));
        records.get(509).monster = new MonsterData(new Stats(2, 13, 4, 3, 0, 1, 0, 3), // fish
                SWIM, SILENT | BLOODLESS, 0,
                0, 0, 1, 38, 0, new Flags(0, 0, 8));
        records.get(510).monster = new MonsterData(new Stats(4, 12, 5, 6, 0, 1, 2, 3), // fox
                WALK, SILENT, 0,
                0, 0, 2, 3, 0, new Flags(4, 0, 8));
        records.get(511).monster = new MonsterData(new Stats(7, 20, 14, 8, 2, 3, 0, 3), // gazer
                WALK | NO_BODY | GAZER, SILENT | BLOODLESS, SLEEP,
                0, 0, 3, 3, 10, new Flags(4, 0, 8));
        records.get(513).monster = new MonsterData(new Stats(6, 16, 12, 10, 2, 2, 2, 3), // gremlin
                WALK | NO_BODY, 0, 0,
                0, 0, 2, -1, 5, new Flags(0, 0, 8));
        records.get(514).monster = new MonsterData(new Stats(16, 12, 6, 15, 2, 3, 0, 3), // headless
                WALK, SILENT, 0,
                0, 0, 5, 3, 4, new Flags(6, 0, 8));
        records.get(517).monster = new MonsterData(new Stats(2, 16, 2, 2, 0, 1, 0, 3), // insects
                FLY | NO_BODY, SILENT | BLOODLESS, SLEEP,
                0, 0, 3, -1, 0, new Flags(0, 0, 8));
        records.get(519).monster = new MonsterData(new Stats(15, 15, 15, 15, 2, 0, 0, 3), // liche
                WALK, CANNOT_DIE | DEATH_SAFE | BLOODLESS, SLEEP | CHARM | CURSE | POISON,
                0, 3, 3, -1, 0, new Flags(0, 0, 8));
        records.get(521).monster = new MonsterData(new Stats(2, 15, 5, 2, 0, 0, 1, 3), // mouse
                WALK, SILENT, 0,
                0, 0, 1, -1, 0, new Flags(6, 0, 8));
        records.get(523).monster = new MonsterData(new Stats(9, 10, 5, 7, 3, 1, 2, 2), // rat
                WALK, SILENT, POISON,
                0, 64, 2, -1, 0, new Flags(4, 0, 8));
        records.get(524).monster = new MonsterData(new Stats(18, 15, 7, 15, 2, 3, 6, 3), // reaper
                0, SILENT | BLOODLESS, SLEEP,
                2, 0, 5, -1, 0, new Flags(0, 0, 8));
        records.get(525).monster = new MonsterData(new Stats(17, 6, 10, 15, 2, 5, 10, 5), // sea serpent
                SWIM | NO_BODY, SILENT | BLOODLESS, 0,
                0, 0, 3, 38, 0, new Flags(4, 0, 8));
        records.get(528).monster = new MonsterData(new Stats(14, 13, 4, 10, 2, 2, 2, 3), // skeleton
                WALK, DEATH_SAFE | SILENT | BLOODLESS, SLEEP | CHARM | CURSE | POISON | PARALYSIS,
                4, 2, 5, -1, 0, new Flags(1, 0, 8));
        records.get(529).monster = new MonsterData(new Stats(7, 2, 2, 10, 3, 2, 0, 3), // slime
                SWIM | WALK | NO_BODY, SPLITS | SILENT | BLOODLESS, SLEEP | CHARM | CURSE | POISON,
                2, 0, 5, -1, 0, new Flags(6, 0, 8));
        records.get(530).monster = new MonsterData(new Stats(6, 14, 5, 6, 0, 2, 2, 3), // snake
                WALK, SILENT, POISON,
                0, 0, 3, -1, 0, new Flags(4, 0, 8));
        records.get(532).monster = new MonsterData(new Stats(15, 15, 7, 15, 2, 1, 0, 3), // harpie
                FLY | WALK, 0, 0,
                0, 0, 2, 2, 6, new Flags(0, 0, 8));
        records.get(533).monster = new MonsterData(new Stats(16, 10, 6, 13, 2, 2, 6, 3), // troll
                WALK, 0, 0,
                0, 0, 5, 3, 7, new Flags(6, 0, 8));
        records.get(534).monster = new MonsterData(new Stats(10, 25, 25, 20, 2, 10, 0, 3), // wisp
                ETHEREAL | NO_BODY, CANNOT_DIE | DEATH_SAFE | SILENT | BLOODLESS, SLEEP,
                0, 4, 4, 65, 0, new Flags(0, 0, 8));
        records.get(536).monster = new MonsterData(new Stats(20, 15, 15, 15, 2, 0, 2, 5), // tentacles
                SWIM | NO_BODY, SILENT | BLOODLESS, 0,
                0, 0, 4, 38, 0, new Flags(4, 0, 8));
        records.get(537).monster = new MonsterData(new Stats(13, 15, 5, 14, 2, 2, 3, 3), // wolf
                WALK, SILENT, 0,
                0, 0, 2, 3, 0, new Flags(4, 0, 8));
        records.get(661).monster = new MonsterData(new Stats(11, 13, 8, 12, 3, 2, 3, 3), // mongbat
                FLY, SILENT, 0,
                0, 0, 5, 3, 17, new Flags(0, 0, 8));
        records.get(706).monster = new MonsterData(new Stats(12, 12, 5, 14, 2, 1, 0, 3), // scorpion
                WALK, SILENT, POISON,
                0, 0, 2, 3, 0, new Flags(4, 0, 8));
        records.get(716).monster = new MonsterData(new Stats(3, 12, 5, 5, 0, 0, 2, 3), // bird
                FLY | NO_BODY, SILENT, 0,
                0, 0, 1, 0, 0, new Flags(0, 0, 8));
        records.get(727).monster = new MonsterData(new Stats(16, 17, 5, 10, 0, 1, 2, 3), // horse
                WALK, SILENT, 0,
                0, 0, 1, 3, 15, new Flags(2, 0, 8));
        records.get(753).monster = new MonsterData(new Stats(23, 21, 12, 17, 2, 10, 15, 3), // stone harpie
                FLY | WALK, POWER_SAFE | DEATH_SAFE | SILENT | BLOODLESS, SLEEP | CHARM | CURSE | POISON | PARALYSIS,
                0, 6, 5, 3, 6, new Flags(0, 0, 8));
        records.get(784).monster = new MonsterData(new Stats(7, 15, 17, 0, 0, 0, 0, 3), // emp
                WALK, SILENT, 0,
                0, 0, 1, -1, 0, new Flags(0, 0, 8));
        records.get(805).monster = new MonsterData(new Stats(30, 20, 30, 24, 2, 15, 15, 5), // daemon
                FLY | WALK | SEE_INVISIBLE, CANNOT_DIE | DEATH_SAFE | SILENT, SLEEP | CHARM | CURSE | POISON | PARALYSIS,
                0, 2, 4, 3, 10, new Flags(0, 0, 0));
        records.get(806).monster = new MonsterData(new Stats(20, 17, 15, 20, 2, 0, 0, 3), // guard
                WALK, 0, 0,
                0, 0, 4, -1, 2, new Flags(7, 0, 8));
        records.get(811).monster = new MonsterData(new Stats(2, 12, 5, 4, 0, 0, 1, 3), // rabbit
                WALK, SILENT, 0,
                0, 0, 1, 3, 15, new Flags(2, 0, 8));
        records.get(865).monster = new MonsterData(new Stats(9, 18, 12, 10, 2, 3, 3, 2), // spider
                WALK, SILENT, POISON,
                0, 0, 2, -1, 0, new Flags(4, 0, 8));
        records.get(883).monster = new MonsterData(new Stats(0, 0, 0, 0, 0, 0, 0, 0), // wingless Gargoyle
                0, PATCH_MARKER, 0,
                0, 0, 0, -1, 0, new Flags(0, 0, 0));
        records.get(884).monster = new MonsterData(new Stats(15, 15, 15, 15, 2, 0, 1, 3), // swashbuckler
                WALK, 0, 0,
                0, 0, 4, -1, 36, new Flags(0, 0, 8));
        records.get(929).monster = new MonsterData(new Stats(15, 15, 15, 15, 2, 0, 0, 3), // pirate
                WALK, 0, 0,
                0, 0, 5, -1, 3, new Flags(7, 0, 8));
        records.get(946).monster = new MonsterData(new Stats(20, 20, 25, 20, 0, 6, 0, 3), // guard
                WALK, 0, 0,
                0, 0, 4, -1, 2, new Flags(0, 0, 8));
        records.get(952).monster = new MonsterData(new Stats(15, 15, 15, 15, 0, 0, 0, 3), // The Ferryman
                SWIM | WALK | SEE_INVISIBLE, CANNOT_DIE | POWER_SAFE | DEATH_SAFE, SLEEP | CHARM | CURSE | POISON | PARALYSIS,
                0, 0, 3, -1, 0, new Flags(1, 0, 8));
        records.get(970).monster = new MonsterData(new Stats(1, 3, 1, 1, 0, 0, 1, 3), // sheep
                WALK, SILENT, 0,
                0, 0, 1, 3, 15, new Flags(2, 0, 8));
        records.get(1015).monster = new MonsterData(new Stats(30, 20, 10, 20, 0, 7, 15, 3), // Golem
                WALK, SILENT | BLOODLESS | EXTRA_TRAIT, SLEEP | CHARM | CURSE | POISON | PARALYSIS,
                0, 59, 3, 2, 0, new Flags(5, 0, 8));
        records.get(1174).monster = new MonsterData(new Stats(16, 15, 2, 14, 2, 3, 8, 3), // giant ant
                WALK, SILENT | EXTRA_TRAIT, 0,
                0, 0, 2, 3, 0, new Flags(0, 0, 0));
        records.get(1176).monster = new MonsterData(new Stats(12, 23, 11, 15, 0, 2, 3, 3), // evil rabbit
                WALK, SILENT, 0,
                0, 0, 3, 3, 15, new Flags(0, 0, 0));
        records.get(1177).monster = new MonsterData(new Stats(1, 1, 1, 1, 0, 1, 1, 1), // volcano
                0, CANNOT_DIE | POWER_SAFE | DEATH_SAFE | SILENT | BLOODLESS, SLEEP | CHARM | CURSE | POISON | PARALYSIS,
                0, 255, 1, -1, 0, new Flags(0, 0, 0));
        records.get(1193).monster = new MonsterData(new Stats(30, 17, 5, 20, 0, 1, 10, 3), // Pushme-Pullyu
                WALK, SILENT, 0,
                0, 0, 1, 3, 15, new Flags(0, 0, 0));
        records.get(1194).monster = new MonsterData(new Stats(26, 9, 2, 10, 3, 2, 15, 4), // hydra
                SWIM, SILENT, SLEEP,
                0, 2, 2, -1, 26, new Flags(0, 0, 0));
        records.get(1197).monster = new MonsterData(new Stats(12, 12, 5, 14, 2, 1, 9, 3), // two-headed scorpion
                WALK, SILENT, POISON,
                0, 0, 2, 3, 0, new Flags(0, 0, 0));
        records.get(1226).monster = new MonsterData(new Stats(30, 10, 8, 18, 2, 15, 15, 3), // silver serpent
                WALK, SILENT, POISON,
                0, 0, 3, 26, 0, new Flags(0, 0, 0));
        records.get(1263).monster = new MonsterData(new Stats(8, 17, 15, 13, 2, 1, 7, 2), // parrot
                FLY | WALK, SILENT, 0,
                0, 0, 3, 85, 0, new Flags(0, 0, 0));
    }

    // Each entry is an independent roll. Keep duplicate rolls and the original slot order.
    record Loot(int shape, int chance, int quantity) {

    }

    static final List<List<Loot>> LOADOUTS = loadouts();

    private static List<List<Loot>> loadouts() {
        // ID zero means no equipment. Empty trailing slots are omitted.
        List<List<Loot>> sets = new ArrayList<>(Collections.nCopies(6090, null));
        sets.set(0, List.of());
        sets.set(1, List.of(
                new Loot(857, 100, 1), new Loot(760, 50, 4), new Loot(760, 50, 4),
                new Loot(0, 50, 1)));
        sets.set(2, List.of(
                new Loot(598, 35, 1), new Loot(602, 50, 1), new Loot(599, 100, 1),
                new Loot(571, 75, 1), new Loot(539, 50, 1), new Loot(575, 50, 1),
                new Loot(646, 5, 1), new Loot(646, 5, 1), new Loot(646, 5, 1),
                new Loot(646, 5, 1)));
        sets.set(3, List.of(
                new Loot(590, 50, 1), new Loot(644, 50, 41), new Loot(570, 40, 1),
                new Loot(572, 25, 1), new Loot(599, 50, 1), new Loot(569, 45, 0),
                new Loot(1004, 0, 0), new Loot(644, 70, 7)));
        sets.set(4, List.of(
                new Loot(572, 50, 1), new Loot(590, 50, 1), new Loot(645, 25, 1),
                new Loot(645, 50, 1), new Loot(592, 20, 5)));
        sets.set(5, List.of(
                new Loot(842, 50, 1), new Loot(842, 100, 1), new Loot(377, 50, 1),
                new Loot(0, 50, 1)));
        sets.set(6, List.of(new Loot(644, 50, 10), new Loot(645, 10, 1)));
        sets.set(7, List.of(
                new Loot(593, 75, 8), new Loot(592, 50, 5), new Loot(587, 50, 1),
                new Loot(644, 20, 15), new Loot(569, 50, 1), new Loot(377, 50, 1),
                new Loot(644, 50, 38), new Loot(522, 25, 1), new Loot(1004, 39, 1),
                new Loot(572, 60, 1)));
        sets.set(8, List.of(
                new Loot(951, 50, 23), new Loot(729, 100, 1), new Loot(603, 100, 1),
                new Loot(377, 50, 2), new Loot(539, 100, 1), new Loot(575, 50, 1),
                new Loot(571, 20, 1), new Loot(599, 50, 1), new Loot(0, 50, 1)));
        sets.set(9, List.of(
                new Loot(397, 100, 2), new Loot(676, 100, 99), new Loot(731, 100, 99),
                new Loot(398, 100, 99), new Loot(644, 25, 25), new Loot(731, 75, 3),
                new Loot(731, 75, 3), new Loot(0, 50, 3), new Loot(0, 50, 3),
                new Loot(0, 50, 3)));
        sets.set(10, List.of(
                new Loot(676, 75, 7), new Loot(398, 50, 99), new Loot(397, 50, 2),
                new Loot(731, 90, 3), new Loot(731, 50, 1), new Loot(281, 50, 1),
                new Loot(856, 75, 4), new Loot(408, 100, 1), new Loot(644, 80, 75),
                new Loot(645, 40, 2)));
        sets.set(11, List.of(
                new Loot(573, 50, 1), new Loot(571, 50, 1), new Loot(576, 50, 1),
                new Loot(575, 50, 1), new Loot(539, 100, 1), new Loot(598, 40, 1),
                new Loot(545, 50, 1), new Loot(599, 90, 1), new Loot(602, 50, 1),
                new Loot(644, 50, 36)));
        sets.set(12, List.of(
                new Loot(571, 90, 1), new Loot(539, 90, 1), new Loot(575, 90, 1),
                new Loot(340, 10, 1), new Loot(644, 90, 36), new Loot(545, 25, 1),
                new Loot(598, 50, 1), new Loot(723, 50, 12), new Loot(599, 50, 1),
                new Loot(599, 90, 1)));
        sets.set(13, List.of(
                new Loot(569, 100, 1), new Loot(587, 100, 1), new Loot(579, 100, 1),
                new Loot(1004, 100, 1), new Loot(574, 100, 1), new Loot(644, 100, 40),
                new Loot(645, 25, 2), new Loot(599, 100, 1), new Loot(564, 20, 1),
                new Loot(594, 100, 10)));
        sets.set(14, List.of(
                new Loot(676, 50, 12), new Loot(398, 1, 15), new Loot(397, 1, 1),
                new Loot(731, 50, 10), new Loot(857, 1, 1)));
        sets.set(15, List.of(new Loot(377, 100, 1)));
        sets.set(16, List.of(new Loot(377, 100, 5), new Loot(0, 50, 1), new Loot(0, 50, 1)));
        sets.set(17, List.of(
                new Loot(377, 30, 1), new Loot(594, 70, 7), new Loot(593, 60, 5),
                new Loot(590, 45, 1), new Loot(644, 70, 25), new Loot(644, 30, 29),
                new Loot(569, 50, 1)));
        sets.set(18, List.of(new Loot(857, 100, 10), new Loot(0, 50, 1), new Loot(0, 50, 1)));
        sets.set(19, List.of(
                new Loot(408, 100, 6), new Loot(676, 100, 6), new Loot(0, 50, 1),
                new Loot(0, 50, 1)));
        sets.set(20, List.of(new Loot(731, 70, 12), new Loot(0, 0, 1)));
        sets.set(21, List.of(
                new Loot(1004, 100, 1), new Loot(569, 50, 1), new Loot(587, 50, 1),
                new Loot(377, 50, 4), new Loot(592, 90, 6), new Loot(605, 50, 1),
                new Loot(563, 25, 1), new Loot(0, 50, 1)));
        sets.set(22, List.of(
                new Loot(597, 50, 1), new Loot(722, 50, 15), new Loot(693, 10, 1),
                new Loot(336, 50, 1), new Loot(569, 70, 1)));
        sets.set(23, List.of(
                new Loot(377, 60, 2), new Loot(600, 40, 1), new Loot(590, 60, 1),
                new Loot(474, 75, 1), new Loot(541, 20, 1), new Loot(522, 40, 1),
                new Loot(644, 50, 40), new Loot(644, 30, 23)));
        sets.set(24, List.of(
                new Loot(563, 50, 1), new Loot(597, 50, 1), new Loot(65535, 50, 2),
                new Loot(65535, 50, 2), new Loot(65535, 50, 1), new Loot(722, 50, 6),
                new Loot(0, 50, 1)));
        sets.set(25, List.of(
                new Loot(597, 100, 1), new Loot(722, 100, 12), new Loot(563, 50, 1),
                new Loot(377, 50, 2), new Loot(644, 50, 10), new Loot(0, 50, 1)));
        sets.set(26, List.of(
                new Loot(731, 50, 2), new Loot(731, 25, 5), new Loot(408, 50, 2),
                new Loot(408, 25, 7), new Loot(398, 25, 3), new Loot(0, 0, 1),
                new Loot(0, 0, 1)));
        sets.set(27, List.of(
                new Loot(676, 100, 50), new Loot(398, 100, 10), new Loot(856, 100, 20),
                new Loot(569, 100, 1), new Loot(587, 100, 1), new Loot(574, 100, 1),
                new Loot(637, 100, 1), new Loot(287, 100, 5), new Loot(424, 100, 10)));
        sets.set(28, List.of(
                new Loot(397, 100, 20), new Loot(397, 100, 10), new Loot(807, 100, 10),
                new Loot(807, 100, 30), new Loot(760, 100, 12), new Loot(644, 100, 85),
                new Loot(564, 100, 1)));
        sets.set(29, List.of(
                new Loot(594, 100, 1), new Loot(644, 100, 90), new Loot(937, 50, 2),
                new Loot(827, 100, 12), new Loot(0, 50, 1)));
        sets.set(30, List.of(new Loot(947, 40, 1)));
        sets.set(31, List.of(
                new Loot(573, 35, 1), new Loot(592, 75, 6), new Loot(597, 50, 1),
                new Loot(722, 50, 24), new Loot(937, 40, 2), new Loot(801, 30, 1),
                new Loot(644, 25, 2), new Loot(377, 40, 3)));
        sets.set(32, List.of(new Loot(857, 100, 80)));
        sets.set(33, List.of(
                new Loot(281, 100, 10), new Loot(399, 25, 3), new Loot(731, 80, 10),
                new Loot(676, 75, 5), new Loot(807, 50, 10), new Loot(408, 50, 10),
                new Loot(377, 50, 2), new Loot(760, 50, 8)));
        sets.set(36, List.of(
                new Loot(597, 50, 1), new Loot(645, 50, 3), new Loot(570, 30, 1),
                new Loot(572, 45, 1), new Loot(599, 50, 1), new Loot(722, 75, 24),
                new Loot(801, 80, 1), new Loot(340, 40, 2), new Loot(569, 75, 1)));
        sets.set(37, List.of(
                new Loot(572, 50, 1), new Loot(590, 70, 1), new Loot(645, 25, 1),
                new Loot(645, 50, 1), new Loot(592, 50, 5), new Loot(569, 45, 1),
                new Loot(594, 40, 10), new Loot(522, 40, 1), new Loot(644, 60, 37)));
        sets.set(40, List.of(
                new Loot(593, 75, 10), new Loot(623, 50, 1), new Loot(587, 50, 1),
                new Loot(579, 50, 1), new Loot(574, 50, 1), new Loot(760, 50, 4),
                new Loot(644, 50, 10), new Loot(0, 50, 1), new Loot(0, 50, 1),
                new Loot(0, 50, 1)));
        sets.set(45, List.of(
                new Loot(571, 90, 1), new Loot(539, 90, 1), new Loot(575, 90, 1),
                new Loot(563, 10, 1), new Loot(644, 90, 36), new Loot(591, 25, 1),
                new Loot(598, 50, 1), new Loot(723, 50, 12), new Loot(599, 50, 1),
                new Loot(599, 90, 1)));
        sets.set(47, List.of(
                new Loot(676, 50, 12), new Loot(398, 50, 15), new Loot(397, 50, 1),
                new Loot(731, 50, 10), new Loot(857, 100, 1)));
        sets.set(50, List.of(
                new Loot(377, 70, 1), new Loot(605, 60, 1), new Loot(590, 45, 1),
                new Loot(572, 55, 1), new Loot(569, 65, 1), new Loot(1004, 65, 1),
                new Loot(599, 40, 1), new Loot(802, 80, 1), new Loot(644, 40, 27),
                new Loot(937, 30, 2)));
        sets.set(53, List.of(new Loot(731, 100, 12), new Loot(0, 50, 1)));
        sets.set(56, List.of(
                new Loot(593, 70, 10), new Loot(522, 50, 1), new Loot(594, 70, 10),
                new Loot(1004, 40, 1), new Loot(572, 40, 1), new Loot(644, 58, 39),
                new Loot(644, 60, 23)));
        sets.set(57, List.of(
                new Loot(807, 50, 5), new Loot(597, 50, 1), new Loot(542, 70, 1),
                new Loot(573, 50, 1), new Loot(602, 50, 1), new Loot(722, 50, 12),
                new Loot(676, 40, 4), new Loot(603, 35, 1), new Loot(801, 70, 1),
                new Loot(646, 10, 1)));
        sets.set(59, List.of(
                new Loot(556, 100, 50), new Loot(597, 100, 1), new Loot(0, 50, 1),
                new Loot(0, 50, 1), new Loot(0, 50, 1), new Loot(0, 50, 1),
                new Loot(0, 50, 1)));
        sets.set(63, List.of(
                new Loot(571, 100, 1), new Loot(575, 100, 1), new Loot(539, 100, 1),
                new Loot(587, 100, 1), new Loot(637, 100, 1), new Loot(586, 100, 1)));
        sets.set(64, List.of(new Loot(573, 100, 1), new Loot(637, 100, 1), new Loot(686, 100, 1)));
        sets.set(68, List.of(
                new Loot(598, 35, 1), new Loot(602, 50, 1), new Loot(599, 100, 1),
                new Loot(571, 75, 1), new Loot(539, 50, 1), new Loot(575, 50, 1),
                new Loot(545, 50, 1), new Loot(644, 50, 12), new Loot(645, 10, 1),
                new Loot(646, 5, 1)));
        sets.set(69, List.of(
                new Loot(597, 40, 1), new Loot(602, 50, 1), new Loot(603, 35, 1),
                new Loot(573, 25, 1), new Loot(807, 50, 3), new Loot(570, 60, 1),
                new Loot(644, 40, 58), new Loot(541, 30, 1), new Loot(574, 40, 1),
                new Loot(722, 66, 24)));
        sets.set(70, List.of(
                new Loot(572, 25, 1), new Loot(590, 70, 1), new Loot(474, 20, 1),
                new Loot(645, 50, 2), new Loot(600, 10, 1)));
        sets.set(71, List.of(
                new Loot(377, 50, 1), new Loot(377, 50, 1), new Loot(377, 50, 1),
                new Loot(0, 50, 1)));
        sets.set(73, List.of(
                new Loot(474, 90, 1), new Loot(569, 50, 1), new Loot(587, 50, 1),
                new Loot(1004, 25, 1), new Loot(645, 10, 1), new Loot(644, 50, 8)));
        sets.set(74, List.of(new Loot(947, 75, 1)));
        sets.set(78, List.of(
                new Loot(571, 90, 1), new Loot(539, 90, 1), new Loot(575, 90, 1),
                new Loot(563, 10, 1), new Loot(644, 90, 36), new Loot(605, 25, 1),
                new Loot(543, 50, 1), new Loot(598, 20, 1), new Loot(603, 30, 1),
                new Loot(599, 90, 1)));
        sets.set(82, List.of(new Loot(377, 100, 5)));
        sets.set(83, List.of(
                new Loot(605, 45, 1), new Loot(590, 35, 1), new Loot(572, 20, 1),
                new Loot(569, 13, 0), new Loot(644, 10, 37), new Loot(802, 30, 1),
                new Loot(1004, 0, 0)));
        sets.set(86, List.of(
                new Loot(590, 30, 1), new Loot(645, 50, 3), new Loot(570, 40, 1),
                new Loot(572, 25, 1), new Loot(599, 15, 1)));
        sets.set(87, List.of(
                new Loot(572, 50, 1), new Loot(590, 70, 1), new Loot(645, 25, 1),
                new Loot(645, 50, 1), new Loot(0, 50, 1)));
        sets.set(89, List.of(
                new Loot(644, 50, 10), new Loot(645, 10, 1), new Loot(593, 50, 12),
                new Loot(594, 45, 10), new Loot(802, 75, 1)));
        sets.set(90, List.of(
                new Loot(622, 75, 1), new Loot(623, 50, 1), new Loot(587, 50, 1),
                new Loot(579, 50, 1), new Loot(574, 50, 1), new Loot(760, 50, 4),
                new Loot(644, 50, 10), new Loot(0, 50, 1), new Loot(0, 50, 1),
                new Loot(0, 50, 1)));
        sets.set(95, List.of(
                new Loot(571, 90, 1), new Loot(539, 90, 1), new Loot(575, 90, 1),
                new Loot(563, 10, 1), new Loot(644, 90, 36), new Loot(605, 25, 1),
                new Loot(598, 50, 1), new Loot(723, 50, 12), new Loot(599, 50, 1),
                new Loot(599, 90, 1)));
        sets.set(100, List.of(new Loot(377, 100, 1), new Loot(0, 50, 1)));
        sets.set(106, List.of(new Loot(377, 100, 2), new Loot(0, 50, 1), new Loot(0, 50, 1)));
        sets.set(119, List.of(
                new Loot(597, 20, 1), new Loot(602, 15, 1), new Loot(599, 50, 1),
                new Loot(573, 25, 1), new Loot(571, 50, 1), new Loot(569, 50, 1),
                new Loot(587, 100, 1), new Loot(1004, 30, 1), new Loot(574, 40, 1)));
        sets.set(140, List.of(
                new Loot(597, 75, 1), new Loot(599, 50, 1), new Loot(587, 50, 1),
                new Loot(579, 50, 1), new Loot(574, 50, 1), new Loot(644, 50, 27),
                new Loot(569, 75, 1), new Loot(722, 75, 25), new Loot(572, 50, 1),
                new Loot(802, 50, 1)));
        sets.set(184, List.of(
                new Loot(569, 75, 1), new Loot(597, 50, 1), new Loot(599, 50, 1),
                new Loot(574, 60, 1), new Loot(572, 40, 1), new Loot(722, 75, 25),
                new Loot(644, 55, 34), new Loot(587, 45, 1), new Loot(801, 60, 1),
                new Loot(444, 45, 1)));
        sets.set(220, List.of(
                new Loot(597, 50, 1), new Loot(645, 50, 3), new Loot(570, 40, 1),
                new Loot(572, 45, 1), new Loot(599, 50, 1), new Loot(722, 75, 24),
                new Loot(801, 80, 1), new Loot(340, 40, 1)));
        sets.set(234, List.of(
                new Loot(377, 100, 1), new Loot(605, 50, 1), new Loot(590, 70, 1),
                new Loot(572, 55, 1), new Loot(569, 70, 1), new Loot(1004, 65, 1),
                new Loot(599, 40, 1), new Loot(802, 80, 1), new Loot(644, 40, 27),
                new Loot(937, 30, 2)));
        sets.set(1509, List.of(
                new Loot(572, 25, 1), new Loot(590, 70, 1), new Loot(474, 20, 1),
                new Loot(645, 50, 2), new Loot(0, 50, 1)));
        sets.set(6087, List.of());
        sets.set(6088, List.of(new Loot(1207, 100, 5)));

        // Preserve the mod's original IDs, including repeated blocks of identical sets.
        copy(sets, 1, 34, 2);
        copy(sets, 5, 38, 2);
        copy(sets, 8, 41, 4);
        sets.set(46, sets.get(13));
        copy(sets, 15, 48, 2);
        copy(sets, 18, 51, 2);
        copy(sets, 21, 54, 2);
        sets.set(58, sets.get(25));
        copy(sets, 27, 60, 3);
        copy(sets, 32, 65, 3);
        sets.set(72, sets.get(6));
        copy(sets, 9, 75, 3);
        copy(sets, 46, 79, 3);
        copy(sets, 1, 84, 2);
        sets.set(88, sets.get(5));
        copy(sets, 8, 91, 4);
        copy(sets, 46, 96, 4);
        copy(sets, 51, 101, 5);
        copy(sets, 24, 107, 2);
        copy(sets, 59, 109, 10);
        copy(sets, 70, 120, 19);
        sets.set(139, sets.get(6));
        copy(sets, 91, 141, 43);
        copy(sets, 134, 185, 6);
        copy(sets, 90, 191, 28);
        sets.set(219, sets.get(2));
        copy(sets, 37, 221, 13);
        copy(sets, 51, 235, 18);
        copy(sets, 119, 253, 20);
        copy(sets, 89, 273, 499);
        copy(sets, 3, 772, 11);
        copy(sets, 47, 783, 3);
        copy(sets, 17, 786, 9);
        copy(sets, 210, 795, 10);
        copy(sets, 36, 805, 14);
        copy(sets, 234, 819, 19);
        copy(sets, 69, 838, 669);
        copy(sets, 118, 1507, 2);
        copy(sets, 71, 1510, 12);
        copy(sets, 770, 1522, 737);
        copy(sets, 738, 2259, 769);
        copy(sets, 738, 3028, 62);
        copy(sets, 31, 3090, 19);
        copy(sets, 1571, 3109, 1457);
        copy(sets, 1507, 4566, 1520);
        sets.set(6086, sets.get(100));
        sets.set(6089, sets.get(6087));
        return List.copyOf(sets);
    }

    // Copy forward so overlapping ranges repeat the preceding sequence.
    private static void copy(List<List<Loot>> sets, int source, int destination, int count) {
        for (int i = 0; i < count; i++) {
            sets.set(destination + i, sets.get(source + i));
        }
    }
}
