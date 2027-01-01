package ultima6;

import java.util.Map;
import java.util.Set;
import static java.util.Map.entry;

/**
 * Ultima 6 mod shape overrides (Exult format version 7).
 */
final class ShapeInfo {

    private ShapeInfo() {
    }

    private static final int ANY = -1;
    private static final int REMOVED = -255;

    record Explosion(int sprite, int sound) {

    }

    record Sound(int id, int chancePercent, int range, boolean random, int extra) {

    }

    enum Mode {
        SYNCHRONIZED, HOURLY, NON_LOOPING, LOOP, RANDOM
    }

    record Animation(Mode mode, int frameCount, int frameDelay, int soundDelay,
            int advancePercent, int recycleFrames) {

    }

    record ActorFlags(boolean coldImmune, boolean doesNotEat, boolean teleports, boolean summons,
            boolean turnsInvisible, boolean armageddonSafe, boolean quakeWalk, boolean goblin) {

    }

    record AlternateSlots(int first, int second) {

        static final int UNUSED = 255;

        boolean contains(int slot) {
            return slot != UNUSED && (first == slot || second == slot);
        }
    }

    record Usecode(boolean named, String function) {

    }

    private record Variant(int shape, int frame, int quality) {

    }

    private record Content(int container, int item) {

    }

    private static final Map<Integer, Explosion> EXPLOSIONS = Map.of(1177, new Explosion(4, 9));
    private static final Map<Integer, Sound> SOUNDS = Map.ofEntries(
            entry(334, new Sound(54, 50, 5, true, -1)),
            entry(335, new Sound(54, 50, 5, true, -1)),
            entry(517, new Sound(113, 100, 1, false, -1)),
            entry(768, new Sound(11, 1, 1, false, -1)),
            entry(900, new Sound(52, 40, 1, false, -1)),
            entry(902, new Sound(52, 40, 1, false, -1)),
            entry(1010, new Sound(REMOVED, 0, 0, false, -1)),
            entry(1113, new Sound(77, 100, 1, false, -1)),
            entry(1114, new Sound(77, 100, 1, false, -1)),
            entry(1121, new Sound(50, 100, 1, false, -1)),
            entry(1152, new Sound(104, 100, 1, true, -1)),
            entry(1185, new Sound(113, 100, 20, false, 0)),
            entry(1258, new Sound(48, 100, 1, false, -1)),
            entry(1265, new Sound(50, 100, 1, false, -1)));

    // U7 STATIC/TFA.DAT, animation type 5. The conversion's expanded shape
    // records replace the original packed animation table at offset 3072.
    private static final Animation WATER_LOOP = new Animation(Mode.LOOP, -1, 1, -1, 20, 0);

    // Negative frame counts use the full sprite. Delays are measured in animation ticks.
    private static final Map<Integer, Animation> ANIMATIONS = Map.ofEntries(
            entry(160, new Animation(Mode.LOOP, -1, 1, -1, 20, 0)),
            entry(334, WATER_LOOP), entry(335, WATER_LOOP), entry(384, WATER_LOOP),
            entry(780, WATER_LOOP), entry(985, WATER_LOOP),
            entry(1008, WATER_LOOP), entry(1009, WATER_LOOP),
            entry(447, new Animation(Mode.LOOP, -1, 1, -1, 20, 0)),
            entry(768, new Animation(Mode.NON_LOOPING, -1, 1, 0, 100, 0)),
            entry(862, new Animation(Mode.LOOP, -1, 1, 1, 0, 1)),
            entry(880, new Animation(Mode.LOOP, -1, 1, 1, 0, 1)),
            entry(895, new Animation(Mode.LOOP, -1, 1, 1, 100, 8)),
            entry(900, new Animation(Mode.LOOP, -1, 1, 1, 100, 6)),
            entry(902, new Animation(Mode.LOOP, -1, 1, 1, 100, 8)),
            entry(1117, new Animation(Mode.SYNCHRONIZED, -1, 1, 1, 100, 0)),
            entry(1160, new Animation(Mode.LOOP, -1, 3, 1, 100, 0)),
            entry(1222, new Animation(Mode.SYNCHRONIZED, -1, 4, 1, 100, 0)),
            entry(1223, new Animation(Mode.SYNCHRONIZED, -1, 1, 1, 100, 0)),
            entry(1224, new Animation(Mode.SYNCHRONIZED, -1, 4, -1, 100, 0)),
            entry(1235, new Animation(Mode.SYNCHRONIZED, 4, 3, 1, 100, 0)),
            entry(1242, new Animation(Mode.LOOP, -1, 1, 1, 100, 8)),
            entry(1253, new Animation(Mode.SYNCHRONIZED, -1, 2, 1, 100, 0)));

    private static final Set<Integer> USECODE_EVENTS = Set.of(637, 1164, 1177, 1234, 1247, 1260, 1261, 1262);
    private static final Set<Integer> MOUNTAIN_TOPS = Set.of(1170);
    private static final Map<Integer, Integer> MONSTER_FOOD = Map.of(
            498, 10, 500, 9, 502, 14, 509, 12, 727, 23, 811, 9, 970, 8, 1176, 9, 1193, 23);
    private static final ActorFlags NO_FLAGS = new ActorFlags(false, false, false, false, false, false, false, false);
    private static final ActorFlags INVISIBLE = new ActorFlags(false, false, false, false, true, false, false, false);
    private static final Map<Integer, ActorFlags> ACTORS = Map.ofEntries(
            entry(805, new ActorFlags(false, false, true, false, true, false, false, false)),
            entry(1174, new ActorFlags(false, false, false, true, false, false, false, false)),
            entry(1177, INVISIBLE),
            entry(1193, INVISIBLE),
            entry(1194, INVISIBLE),
            entry(1197, INVISIBLE),
            entry(1226, INVISIBLE));

    private static final Set<Integer> LOCKED_CONTAINERS = Set.of(1187);
    private static final Map<Content, Boolean> CONTENT_RULES = Map.of(
            new Content(786, 1139), true, new Content(1255, 1139), true);

    // Type 0 selects a miscellaneous name. Removed rules fall back to the shape name.
    private static final Map<Variant, Integer> FRAME_NAMES = Map.ofEntries(
            entry(new Variant(377, 31, ANY), 99),
            entry(new Variant(675, 21, ANY), 97),
            entry(new Variant(1142, 0, ANY), 87),
            entry(new Variant(1142, 1, ANY), 88),
            entry(new Variant(1143, 1, 0), REMOVED),
            entry(new Variant(1143, 2, 0), REMOVED),
            entry(new Variant(1143, 4, 0), REMOVED),
            entry(new Variant(1143, 6, 0), REMOVED),
            entry(new Variant(1143, 8, 0), REMOVED),
            entry(new Variant(1144, 0, ANY), 78),
            entry(new Variant(1144, 1, ANY), 79),
            entry(new Variant(1144, 2, ANY), 80),
            entry(new Variant(1144, 3, ANY), 81),
            entry(new Variant(1144, 4, ANY), 82),
            entry(new Variant(1144, 5, ANY), 83),
            entry(new Variant(1144, 6, ANY), 84),
            entry(new Variant(1144, 7, ANY), 85),
            entry(new Variant(1144, 8, ANY), 86),
            entry(new Variant(1240, 1, ANY), 98),
            entry(new Variant(1245, 0, ANY), 89),
            entry(new Variant(1245, 1, ANY), 90),
            entry(new Variant(1245, 2, ANY), 91),
            entry(new Variant(1245, 3, ANY), 92),
            entry(new Variant(1245, 4, ANY), 93),
            entry(new Variant(1245, 5, ANY), 94),
            entry(new Variant(1245, 6, ANY), 95),
            entry(new Variant(1245, 7, ANY), 96));

    private static final Map<Integer, AlternateSlots> ALTERNATES = Map.ofEntries(
            entry(517, new AlternateSlots(255, 255)),
            entry(883, new AlternateSlots(255, 255)),
            entry(1146, new AlternateSlots(21, 255)),
            entry(1163, new AlternateSlots(21, 255)),
            entry(1164, new AlternateSlots(21, 255)),
            entry(1178, new AlternateSlots(8, 13)),
            entry(1234, new AlternateSlots(255, 255)),
            entry(1260, new AlternateSlots(21, 255)),
            entry(1261, new AlternateSlots(21, 255)),
            entry(1262, new AlternateSlots(21, 255)));

    private static final Set<Integer> MIRRORS = Set.of(1266);
    private static final Map<Integer, Boolean> ON_FIRE = Map.of(1229, true, 1234, false, 1242, true);
    private static final Map<Integer, Integer> FIELD_TYPES = Map.of(1221, -1, 1222, 0, 1242, 0);

    // The mod marks "1592" as a function name even though it contains only digits.
    private static final Map<Variant, Usecode> USECODE = Map.ofEntries(
            entry(new Variant(637, ANY, 0), new Usecode(true, "chaosSword")),
            entry(new Variant(1171, ANY, 0), new Usecode(true, "1592")),
            entry(new Variant(1171, ANY, 100), new Usecode(true, "1592")),
            entry(new Variant(1234, ANY, ANY), new Usecode(true, "amuletOfSubmission")));

    // All six light overrides apply to every frame.
    private static final Map<Variant, Integer> LIGHTS = Map.ofEntries(
            entry(new Variant(157, ANY, ANY), 4),
            entry(new Variant(776, ANY, ANY), 4),
            entry(new Variant(777, ANY, ANY), 4),
            entry(new Variant(779, ANY, ANY), 4),
            entry(new Variant(1113, ANY, ANY), 4),
            entry(new Variant(1114, ANY, ANY), 4));

    private static <T> T lookup(Map<Variant, T> rules, int id, int frame, int quality) {
        if (frame != ANY) {
            int pose = frame & 31;
            if (quality != ANY) {
                T exact = rules.get(new Variant(id, pose, quality));
                if (exact != null) {
                    return exact;
                }
            }
            T byFrame = rules.get(new Variant(id, pose, ANY));
            if (byFrame != null) {
                return byFrame;
            }
        }
        if (quality != ANY) {
            T byQuality = rules.get(new Variant(id, ANY, quality));
            if (byQuality != null) {
                return byQuality;
            }
        }
        return rules.get(new Variant(id, ANY, ANY));
    }

    static Explosion getExplosion(int id) {
        return EXPLOSIONS.get(id);
    }

    static Sound getSound(int id) {
        Sound sound = SOUNDS.get(id);
        return sound != null && sound.id() == REMOVED ? null : sound;
    }

    static Animation getAnimation(int id) {
        return ANIMATIONS.get(id);
    }

    static boolean hasUsecodeEvents(int id) {
        return USECODE_EVENTS.contains(id);
    }

    static boolean isMountainTop(int id) {
        return MOUNTAIN_TOPS.contains(id);
    }

    static int getMonsterFood(int id) {
        return MONSTER_FOOD.getOrDefault(id, -1);
    }

    static ActorFlags getActorFlags(int id) {
        return ACTORS.getOrDefault(id, NO_FLAGS);
    }

    static boolean isLockedContainer(int id) {
        return LOCKED_CONTAINERS.contains(id);
    }

    // Null means the container has no override for this item.
    static Boolean getContentRule(int container, int item) {
        return CONTENT_RULES.get(new Content(container, item));
    }

    static String getFrameName(int id, int frame, int quality) {
        Integer name = lookup(FRAME_NAMES, id, frame, quality);
        return name == null || name == REMOVED ? null : Shapes.MISC_NAMES.get(name);
    }

    static AlternateSlots getAlternateSlots(int id) {
        return ALTERNATES.get(id);
    }

    static boolean isMirror(int id) {
        return MIRRORS.contains(id);
    }

    static boolean isOnFire(int id) {
        return ON_FIRE.getOrDefault(id, false);
    }

    static int getFieldType(int id) {
        return FIELD_TYPES.getOrDefault(id, -1);
    }

    static Usecode getUsecode(int id, int frame, int quality) {
        return lookup(USECODE, id, frame, quality);
    }

    static int getLightIntensity(int id, int frame) {
        Integer intensity = lookup(LIGHTS, id, frame, ANY);
        return intensity == null ? 0 : intensity;
    }
}
