package ultima6;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Consumer;
import ultima6.GameData.ObjectEntry;
import ultima6.NpcLoader.Npc;

/**
 * One quest flag table per game, shared by all conversations and world
 * triggers.
 */
final class Usecode {

    static final int COMPASSION = 5; // Rune frame and force field quality
    // Ultima6v1.2 global_flags.uc
    static final int GOT_TRINSIC_PASSWORD = 61;
    static final int UNLOCKED_CHRISTOPHERS_CHEST = 62;
    static final int KNOWS_ABOUT_CHRISTOPERS_ARGUMENT = 63;
    static final int LEARNED_ABOUT_CROWN_JEWEL = 64;
    static final int NEEDS_TRINSIC_PASSWORD = 66;
    static final int LEARNED_ABOUT_HOOK = 67;
    static final int FINISHED_MURDER_INVESTIGATION = 68;
    static final int WAITING_FOR_INVESTIGATION_PAYMENT = 69;
    static final int REPORTED_CHRISTOPHERS_KEY = 72;
    static final int MET_FINNIGAN = 76;
    static final int REFUSED_MURDER_INVESTIGATION = 89;
    static final int EXPECTED_TO_LOOK_IN_STABLES = 90;
    static final int CAN_GIVE_MURDER_REPORT = 91;
    static final int STARTED_MURDER_REPORT = 93;
    static final int LEARNED_ABOUT_BLACKROCK = 101;
    static final int ASKED_LB_ABOUT_MAGIC = 102;
    static final int MET_LORD_BRITISH = 152;
    static final int MET_NYSTUL = 153;
    static final int MET_CHUCKLES = 154;
    static final int MET_CANDICE = 170;
    static final int MET_GORDON = 187;
    static final int WESTON_FREED = 204;
    static final int LEARNED_ABOUT_BRITAIN_MURDER = 209;
    static final int ASKED_LB_ABOUT_HEAL = 211;
    static final int ASKED_LB_ABOUT_GUARDIAN = 212;
    static final int ASKED_LB_ABOUT_ORB = 221;
    static final int OWENS_PLANS_ARE_UNSAFE = 253;
    static final int ASKED_JULIA_TO_LEAVE = 257;
    static final int JULIA_IN_PARTY = 264;
    static final int LEARNED_ABOUT_PLANS = 267;
    static final int MET_GLADSTONE = 272;
    static final int LEARNED_ABOUT_MINOC_MURDER = 287;
    static final int KATRINA_IN_PARTY = 289;
    static final int SEANCE_QUENTON = 442;
    static final int LB_REWARDED_FOR_FV = 781;
    static final int INTRO = 1000;
    static final int START_OF_GAME = 1001;
    static final int ASKED_NYSTUL_ABOUT_BOOK = 1002;
    static final int ASKED_NYSTUL_ABOUT_ORB = 1003;
    static final int LEARNED_MANTRA_VALOR = 1004;
    static final int LEARNED_MANTRA_SACRIFICE = 1005;
    static final int LEARNED_MANTRA_JUSTICE = 1006;
    static final int LEARNED_MANTRA_COMPASSION = 1007;
    static final int LEARNED_MANTRA_SPIRITUALITY = 1008;
    static final int LEARNED_MANTRA_HONESTY = 1009;
    static final int LEARNED_MANTRA_HUMILITY = 1010;
    static final int LEARNED_MANTRA_HONOR = 1011;
    static final int SACRIFICE_FREED = 1012;
    static final int COMPASSION_FREED = 1013;
    static final int VALOR_FREED = 1014;
    static final int JUSTICE_FREED = 1015;
    static final int SPIRITUALITY_FREED = 1016;
    static final int HONOR_FREED = 1017;
    static final int HUMILITY_FREED = 1018;
    static final int HONESTY_FREED = 1019;
    static final int MEDITATE_COMPASSION = 1020;
    static final int MEDITATE_VALOR = 1021;
    static final int MEDITATE_HONESTY = 1022;
    static final int MEDITATE_JUSTICE = 1023;
    static final int MEDITATE_HUMILITY = 1024;
    static final int MEDITATE_HONOR = 1025;
    static final int MEDITATE_SPIRITUALITY = 1026;
    static final int MEDITATE_SACRIFICE = 1027;
    static final int JOINED_THIEVES_GUILD = 1030;
    static final int READ_GARGISH_SCROLL = 1031;
    static final int WEARING_AMULET_SUBMISSION = 1032;
    static final int SUBMITTED_TO_DRAXINUSOM = 1033;
    static final int ASK_TO_SUBMIT = 1034;
    static final int PAPA_HAS_CUBE = 1035;
    static final int TOLD_ABOUT_CUBE = 1036;
    static final int LEARNED_MANTRA_CONTROL = 1037;
    static final int LEARNED_MANTRA_DILIGENCE = 1038;
    static final int LEARNED_MANTRA_PASSION = 1039;
    static final int START_CODEX_QUEST = 1040;
    static final int FINAL_QUEST_GIVEN = 1041;
    static final int MOONSTONE1 = 1050;
    static final int MOONSTONE2 = 1051;
    static final int MOONSTONE3 = 1052;
    static final int MOONSTONE4 = 1053;
    static final int MOONSTONE5 = 1054;
    static final int MOONSTONE6 = 1055;
    static final int MOONSTONE7 = 1056;
    static final int MOONSTONE8 = 1057;
    static final int VORTEX_CUBE_FULL = 1058;
    static final int HUMAN_LENS_PLACED = 1059;
    static final int GARG_LENS_PLACED = 1060;
    static final int LENORA_GAVE_LETTER = 1070;
    static final int ASKEDABOUTPERMISSION = 1071;
    static final int GOT_BOSKIN_CELL_KEY = 1072;
    static final int BOSKINCHILDREN = 1073;
    static final int BOSKINPISSED = 1074;
    static final int BOSKINLIES = 1075;
    static final int BEN_FRIEND = 1076;
    static final int FREEBOSKIN = 1077;
    static final int BOSKINDENIED = 1078;
    static final int LEARNED_ABOUT_NICODEMUS = 1079;
    static final int VIRTUE_STONES = 1100;
    static final int ASKEDABOUTFREITAG = 1101;
    static final int ASKEDARIANAABOUTRUNE = 1102;
    static final int ASKED_THOLDEN_ABOUT_RUNE = 1103;
    static final int ASKED_PARENTS_PERMISSION = 1104;
    static final int LEARNED_RUNE_COMPASSION = 1105;
    static final int MR_NOSE = 1106;
    static final int BOUGHTTRIPLEXBOW = 1107;
    static final int ASKEDABOUTTRIPLEXBOW = 1108;
    static final int GOT_DUCK = 1109;
    static final int ASKED_LAZEENA_ABOUT_ARTAGEL = 1110;
    static final int ARTAGEL_IS_ALIVE = 1111;
    static final int QUENTON_START = 1120;
    static final int ASKED_LENORA_ABOUT_MURDER = 1121;
    static final int LEARNED_ABOUT_QUENTON = 1122;
    static final int LEARNED_ABOUT_SEANCE = 1123;
    static final int LEARNED_SEANCE = 1124;
    static final int LEARNED_MICHAEL_NAME = 1125;
    static final int MICHAEL_PISSED = 1126;
    static final int MARNEY_SAVED = 1127;
    static final int FAILED_QUENTON_QUEST = 1128;
    static final int RINALDO_BACK = 1129;
    static final int STARTED_INVESTIGATION = 1130;
    static final int MARNEY_GONE = 1131;
    static final int MICHAEL_AT_DOCKS = 1132;
    static final int READ_MICHAELS_SCROLL = 1133;
    static final int QUENTON_MURDER_SOLVED = 1134;
    static final int MICHAEL_TO_SKARA = 1135;
    static final int RENTHAR_TELLS_RINALDO = 1136;
    static final int MICHAEL_CAPTURED = 1137;
    static final int MICHAEL_TIMER_SET = 1138;
    static final int MARNEY_PISSED = 1139;
    static final int RENTHAR_IN_PARTY = 1140;
    static final int STIVIUS_SAW_MICHAEL = 1141;
    static final int MICHAEL_SHIP_BUILT = 1142;
    static final int ASKED_SELGANOR_ABOUT_RUNE = 1150;
    static final int LEARNED_STONES = 1151;
    static final int JOINED_ARTISANS_GUILD = 1152;
    static final int SELGANOR_GAVE_RUNE = 1153;
    static final int LEARNED_ABOUT_BALLOONIST = 1154;
    static final int LEARNED_WHITSABERS_SECRET = 1170;
    static final int TALKEDTOHOMERABOUTMAP = 1171;
    static final int WHITSABER_MAD = 1172;
    static final int WHITSABER_KNOWS = 1173;
    static final int WHITSABER_GAVE_MAP = 1174;
    static final int KEEP_WHITSABERS_SECRET = 1175;
    static final int BOOKS_ARE_RANDOMIZED = 1190;
    static final int MANTRA_BOOK_PLACED = 1191;
    static final int OZ_SNILWITS_BOOKS_PLACED = 1192;
    static final int FOUND_OZ_BOOK = 1193;
    static final int LEARNED_ABOUT_TABLET = 1194;
    static final int ASK_ABOUT_BEYVIN = 1195;
    static final int ASKED_MARIAH_ABOUT_BOOK = 1196;
    static final int MARIAH_READ_TABLET = 1197;
    static final int ASKED_MARIAH_ABOUT_TABLET = 1198;
    static final int ASK_THARIAND_ABOUT_SHRINE = 1199;
    static final int GAVE_HOMER_STORMCLOAK = 1200;
    static final int FIND_STORMCLOAK = 1201;
    static final int LEARNED_ABOUT_GUILD = 1202;
    static final int RETIRE_PHOENIX = 1203;
    static final int BRAWLING = 1210;
    static final int AVATAR_IS_SHERRY = 1211;
    static final int LEARNED_ABOUT_SHERRY = 1212;
    static final int GOT_VALOR_RUNE = 1213;
    static final int ASK_NOMAAN_ABOUT_RUNE = 1214;
    static final int JOINED_OSS = 1220;
    static final int ASK_JOIN_OSS = 1221;
    static final int TRAINED_WITH_LOUBET = 1223;
    static final int MAKE_SERPENT_SHIELD = 1224;
    static final int GAVE_MOLE_SHOVEL = 1230;
    static final int GLENGRAPES = 1231;
    static final int GYPSY_TIMER_STARTED = 1300;
    static final int DAY_ONE = 1301;
    static final int DAY_TWO = 1302;
    static final int DAY_THREE = 1303;
    static final int DAY_FOUR = 1304;
    static final int DAY_FIVE = 1305;
    static final int DAY_SIX = 1306;
    static final int DAY_SEVEN = 1307;
    static final int CHAOS_SWORD_EQUIPPED = 1308;
    static final int ASK_ABOUT_DUCK = 1309;
    static final int KADOR_SAD = 1310;
    static final int READ_LEAFLET = 1311;
    static final int ASKED_PRIDGARM_ABOUT_DRUDGEY = 1312;
    static final int ASK_ANDREA_ABOUT_DRUDGEY = 1313;
    static final int HELP_DRUDGEWORTH = 1314;
    static final int CHUCKLES_WAITS = 1315;
    static final int CHUCKLES_CREMATED = 1316;
    static final int CHUCKLES_KILLED = 1317;
    static final int CHUCKLES_SECRET = 1318;
    static final int MET_DRUDGEWORTH = 1319;
    static final int TATTLED_ON_CHUCKLES = 1320;
    static final int MOONGLOW_HOUSE_CLEAN = 1321;
    static final int IOLO_HATES_HORSEFLESH = 1330;
    static final int SOLVED_CHUCKLES_QUEST = 1331;
    static final int INN_PEYTON = 1340;
    static final int INN_DORIS = 1341;
    static final int SWITCH_WRONG = 1350;
    static final int SWITCH_WRONG_2 = 1351;
    static final int SWITCH_CONTROL = 1352;
    static final int SWITCH_BASEMENT = 1353;
    static final int SWITCH_TOMBKINGS = 1354;
    static final int HALL_OF_KNOWLEDGE = 1370;
    static final int READ_BOOK_RITUAL = 1371;
    static final int SIXTH_MEMBER_LEAVES = 1372;
    static final int GET_HUMAN_LENS = 1373;
    static final int MET_MONDAIN = 1374;
    static final int MET_MINAX = 1375;
    static final int MET_EXODUS = 1376;
    static final int MET_ALTAR_SINGULARITY = 1377;
    static final int MADE_BALLOON = 1378;
    static final int BALLOON_IS_FLYING = 1379;
    static final int LEARNED_ABOUT_FLYING = 1380;
    static final int READ_BALLOON_PLANS = 1381;
    static final int LEARNED_ABOUT_CAPT_JOHNE = 1382;
    static final int LEARNED_ABOUT_HYTHLOTH = 1383;
    static final int GOT_ARMAGEDDON = 1384;
    static final int GET_WISP_INFO = 1385;
    static final int WISPS_GAVE_GOLD = 1386;
    static final int JAANA_IN_PARTY = 1387;
    static final int SHERRY_IN_PARTY = 1388;
    static final int IOLO_IN_PARTY = 1389;
    static final int ASK_KADOR_TRICKS = 1390;
    static final int LEARNEDGYPSYSSTOLEMAP = 1400;
    static final int REFUSED_WANDA_SEX = 1401;
    static final int ARTUROSIS = 1402;
    static final int WANDA_TIRED = 1403;
    static final int DURING_WANDA_CUTSCENE = 1404;
    static final int DURING_ANDREAS_CUTSCENE = 1405;
    static final int ASKED_ABOUT_SACRIFICE_MANTRA = 1406;
    static final int LENS = 1407;
    static final int MET_ELAD = 1408;
    static final int LEONNA_IN_PARTY = 1409;
    static final int LEODON_IN_PARTY = 1410;
    static final int FENTRISSA_SOLD_OUT = 1411;
    static final int MET_CAPTAIN_JOHNE = 1411;
    static final int SEGGALLION_IN_PARTY = 1412;
    static final int LEARNED_OF_CAPT_JOHNE = 1413;
    static final int FOUND_CONTROL = 1414;
    static final int FOUND_PASSION = 1415;
    static final int FOUND_DILIGENCE = 1416;
    static final int FOUND_SLAB = 1417;
    static final int MAP_IS_OVERWORLD = 2045;
    static final int PLAY_ORIGINAL_TRACKS = 2046;
    static final int DEBUG = 2047;

    private final GameData game;
    final UsecodeItems items;
    // Initial quest state. Unnamed flags retain the mod's numeric IDs.
    private static final int[] INITIAL_FLAGS = {
        2, 20, 30, 59, GOT_TRINSIC_PASSWORD, MET_FINNIGAN, 77, EXPECTED_TO_LOOK_IN_STABLES,
        92, 163, 184, 331, 393, 396, 397, 477, 484, 485, 486, 487, 488, 489, 490, 494,
        503, 505, 514, 549, 557, 558, 560, 582, 584, 585, 587, 617, 618, 699, 701, 722,
        PLAY_ORIGINAL_TRACKS
    };
    final boolean[] globalFlags = new boolean[2048];

    Usecode(GameData game) {
        this.game = game;
        for (int flag : INITIAL_FLAGS) {
            setFlag(flag);
        }
        items = new UsecodeItems(game);
    }

    boolean flag(int id) {
        return globalFlags[id];
    }

    void setFlag(int id) {
        globalFlags[id] = true;
    }

    void clearFlag(int id) {
        globalFlags[id] = false;
    }

    void learn(int id, int experience) {
        if (flag(id)) {
            return;
        }
        setFlag(id);
        game.progression.award(game.avatar, experience);
    }

    List<ObjectEntry> nearby(ObjectEntry source, int shape, int radius) {
        var items = new ArrayList<ObjectEntry>();
        for (int cy = Math.max(0, source.y - radius) / 16; cy <= Math.min(GameData.SIZE - 1, source.y + radius) / 16; cy++) {
            for (int cx = Math.max(0, source.x - radius) / 16; cx <= Math.min(GameData.SIZE - 1, source.x + radius) / 16; cx++) {
                for (var item : game.chunkAt(cx * 16, cy * 16).objects) {
                    if (item.shapeIndex != shape || item.hidden && item.egg == null) {
                        continue;
                    }
                    int distance = Math.max(Math.abs(item.x - source.x), Math.abs(item.y - source.y));
                    if (distance <= radius) {
                        items.add(item);
                    }
                }
            }
        }
        return items;
    }

    ObjectEntry nearest(ObjectEntry source, int shape, int radius) {
        return nearby(source, shape, radius).stream().min(java.util.Comparator.comparingInt(
                item -> Math.max(Math.abs(item.x - source.x), Math.abs(item.y - source.y)))).orElse(null);
    }

    ObjectEntry partyItem(int shape, int frame, int quality) {
        for (Npc member : game.members) {
            var item = game.inventory.find(member, shape, frame, quality);
            if (item != null && !game.inventory.locked(item.owner)) {
                return item;
            }
        }
        return null;
    }

    void karma(int delta) {
        Npc meter = game.npcs.get(246);
        meter.experience = Math.max(0, Math.min(100, meter.experience + delta));
    }

    ObjectEntry create(int shape, int frame, int x, int y, int z) {
        if (!NavigationMap.inside(x, y) || z < 0 || z >= 28) {
            throw new IllegalArgumentException("Invalid location");
        }
        var item = new ObjectEntry(shape, frame);
        game.register(item);
        game.place(item, x, y, z);
        game.collision.index(item);
        return item;
    }

    void remove(ObjectEntry item) {
        if (item.hidden || item instanceof Npc || game.object(item.objectId) != item) {
            return;
        }
        if (item.currentChunk != null) {
            game.collision.remove(item);
            item.currentChunk.objects.remove(item);
            item.currentChunk = null;
        }
        if (item.owner != null) {
            item.owner.contents.remove(item);
            item.owner = null;
            item.inventorySlot = -1;
        }
        item.hidden = true;
    }

    enum Action {
        CLOSE_GATE, FIRE, BAKE, REMOVE, SHERRY, MESSAGE, CALLBACK, EXPLODE, RESET
    }

    record Delayed(WorldMap map, double due, Action action, ObjectEntry item, ObjectEntry source,
            int frame, String message, Runnable callback) {

    }

    final ArrayDeque<Delayed> pending = new ArrayDeque<>();
    double elapsed;

    void after(double seconds, Runnable task) {
        pending.add(new Delayed(game.worldMap, elapsed + seconds, Action.CALLBACK, null, null, 0, null, task));
    }

    void after(double seconds, Action action, ObjectEntry item, ObjectEntry source, int frame) {
        pending.add(new Delayed(game.worldMap, elapsed + seconds, action, item, source, frame, null, null));
    }

    void messageAfter(double seconds, String message) {
        pending.add(new Delayed(game.worldMap, elapsed + seconds, Action.MESSAGE, null, null, 0, message, null));
    }

    private void run(Delayed event) {
        var item = event.item;
        switch (event.action) {
            case EXPLODE ->
                game.objectUse.blast(item);
            case RESET ->
                item.frameIndex = event.frame;
            case CLOSE_GATE -> {
                if (items.isGate(item)) {
                    items.closeGate();
                }
            }
            case FIRE -> {
                if (!item.hidden && item.shapeIndex == 825) {
                    new ItemInteraction(game).change(item, event.frame == 0 ? 224 : 825, event.frame);
                }
            }
            case BAKE ->
                game.eggs.bake(item, event.source);
            case REMOVE ->
                remove(item);
            case SHERRY ->
                game.eggs.returnSherry(item);
            case MESSAGE ->
                game.eggs.notice = event.message;
            case CALLBACK ->
                event.callback.run();
        }
    }

    Session pendingConversation;
    boolean humilityAwarded, cellarKeyGiven, letterRecovered;
    final java.util.BitSet mapPiecesGiven = new java.util.BitSet(9);

    void leftMap() {
        pendingConversation = null;
        pending.clear();
        items.closeGate();
    }

    // Run callbacks on the game thread, never inside pathfinding workers.
    boolean update(float delta) {
        elapsed += delta;
        boolean changed = false;
        for (int i = pending.size(); i > 0; i--) {
            var event = pending.removeFirst();
            if (event.map != game.worldMap) {
                continue;
            }
            if (event.due > elapsed) {
                pending.addLast(event);
            } else {
                run(event);
                changed = true;
            }
        }
        return changed;
    }

    Session interact(Npc npc, int minute) {
        return switch (npc.id) {
            case 75 ->
                flag(MICHAEL_AT_DOCKS) && !flag(MARNEY_GONE) && !flag(MARNEY_SAVED)
                && npc.currentChunk != null && Math.abs(npc.x - 132) <= 8 && Math.abs(npc.y - 1468) <= 8
                ? new MarneyAtDocks(game) : Towns.speak(game, npc, minute);
            case 148 ->
                new CastleBritish.LordBritish(game, npc, minute);
            case 139 ->
                new CastleBritish.Nystul(game, npc, minute);
            case 35 ->
                new CastleBritish.Geoffrey(game, npc, minute);
            case 48 ->
                new CastleBritish.Maldric(game, npc, minute);
            case 55 ->
                new CastleBritish.Chuckles(game, npc, minute);
            case 6 ->
                new CastleBritish.Sherry(game, npc, minute);
            case 43 ->
                new Britain.Tholden(game, npc, minute);
            case 30, 39 ->
                new Britain.Bard(game, npc, minute);
            case Britain.ARIANA ->
                new Britain.Ariana(game, npc, minute);
            case 37 ->
                new Britain.Anya(game, npc, minute);
            case 78 ->
                new Cove.Gertan(game, npc, minute);
            default ->
                Towns.speak(game, npc, minute);
        };
    }

    String runeError(ObjectEntry rune, ObjectEntry field) {
        if (rune.shapeIndex != Shapes.RUNE || !game.members.contains(Inventory.root(rune))
                || !game.inventory.reachable(rune) || game.inventory.locked(rune.owner)) {
            return "Carry the rune first.";
        }
        if (field == null || field.shapeIndex != Shapes.FORCEFIELD || field.hidden) {
            return "Choose a shrine's force field.";
        }
        if (field.quality != rune.frameIndex) {
            return "This is the wrong rune.";
        }
        var virtue = UsecodeItems.Virtue.forRune(field.quality);
        if (virtue == null || !virtue.matches(game, field)) {
            return "This is not a consecrated shrine.";
        }
        if (flag(virtue.freed)) {
            return "The Shrine of " + virtue.title + " is already free.";
        }
        if (field.currentChunk != game.chunkAt(field.x, field.y) || !game.inventory.reachable(field)) {
            return "Move closer to the field.";
        }
        return null;
    }

    static final class MarneyAtDocks extends Session {

        MarneyAtDocks(GameData game) {
            super(game, game.npcs.get(75), game.simulation.gameMinutes());
            say("Oh! Avatar, what brings you here tonight? The truth is, I'm going with Michael on a trip to get away from it all.");
            add("goodbye", "wait!");
        }

        @Override
        void respond(String option) {
            if (option.equals("wait!")) {
                say("What is it? We're about to leave.");
                add("Michael killed Quenton");
                return;
            }
            finish();
            state.clearFlag(MICHAEL_AT_DOCKS);
            if (option.equals("goodbye")) {
                state.setFlag(MARNEY_GONE);
                state.setFlag(FAILED_QUENTON_QUEST);
                say("Michael and Marney depart.");
            } else if (find(797, -1, 62) == null) {
                state.setFlag(MARNEY_GONE);
                state.setFlag(FAILED_QUENTON_QUEST);
                say("You have no proof. Marney leaves with Michael.");
            } else {
                say("Marney reads the bloodstained letter and collapses. Michael flees.");
                speaker.scriptFlags.set(30);
                game.simulation.scriptedSchedule(75, speaker.x, speaker.y, speaker.z, NpcSimulation.SLEEP);
                state.learn(MARNEY_SAVED, 100);
            }
        }
    }

    static final class Shrine extends Session {

        private final ObjectEntry rune, field;
        private final UsecodeItems.Virtue virtue;

        Shrine(GameData game, ObjectEntry rune, ObjectEntry field) {
            this(game, rune, field, UsecodeItems.Virtue.forRune(field.quality));
        }

        private Shrine(GameData game, ObjectEntry rune, ObjectEntry field, UsecodeItems.Virtue virtue) {
            super(game, game.npcs.get(virtue.face), game.simulation.gameMinutes());
            this.virtue = virtue;
            this.rune = rune;
            this.field = field;
            say("You hear a voice ringing inside your head. Speak the mantra of " + virtue.title + ".");
            var words = new ArrayList<>(List.of("Mu", "Ahm", "Ree", "Ra", "Arr", "Summ", "Lum", "Meh",
                    "Mul", "Cah", "Beh", "Doh", "Err", "Om", "Uh"));
            words.remove(virtue.mantra);
            Collections.shuffle(words);
            if (state.flag(virtue.learned)) {
                words.set(java.util.concurrent.ThreadLocalRandom.current().nextInt(3), virtue.mantra);
            }
            add(words.get(0), words.get(1), words.get(2));
        }

        @Override
        String speakerName() {
            return "Shrine of " + virtue.title;
        }

        @Override
        void greet() {
        }

        @Override
        void respond(String option) {
            finish();
            String error = state.runeError(rune, field);
            if (error != null) {
                say(error);
            } else if (!option.equals(virtue.mantra) || !state.flag(virtue.learned)) {
                say("I don't think that was the correct mantra...");
            } else {
                var stone = field.currentChunk.objects.stream()
                        .filter(o -> game.inventory.protectingField(o) == field).findFirst().orElse(null);
                game.inventory.consumeOne(rune);
                state.remove(field);
                state.learn(virtue.freed, 100);
                if (stone == null) {
                    say("The Shrine of " + virtue.title + " is free!");
                    return;
                }
                // A party member can obscure the small stone after walking up to the altar.
                say("The Shrine of " + virtue.title + " is free! Take the moonstone?");
                ask(take -> {
                    if (!take) {
                        say("The moonstone remains on the shrine.");
                        return;
                    }
                    String result = game.inventory.transfer(stone, game.avatar, null);
                    say(result.isEmpty() ? "You take the Moonstone of " + virtue.title + "." : result);
                });
            }
        }
    }

    abstract static class Session {

        final GameData game;
        final Usecode state;
        final Npc speaker;
        final String time;
        private final ArrayDeque<String> lines = new ArrayDeque<>();
        private final LinkedHashSet<String> topics = new LinkedHashSet<>();
        private Consumer<Boolean> question;
        private boolean greeted;

        Session(GameData game, Npc speaker, int minute) {
            this.game = game;
            this.speaker = speaker;
            state = game.usecode;
            int hour = minute / 60 % 24;
            time = hour < 12 ? "morning" : hour < 18 ? "afternoon" : "evening";
        }

        void say(String... speech) {
            lines.addAll(List.of(speech));
        }

        void add(String... options) {
            topics.addAll(List.of(options));
        }

        void ask(Consumer<Boolean> answer) {
            question = answer;
        }

        void finish() {
            topics.clear();
        }

        void greet() {
            speaker.met = true;
        }

        void respond(String option) {
        }

        String text() {
            return lines.peek();
        }

        String speakerName() {
            return speaker.name.replace('_', ' ');
        }

        boolean nearby(int id) {
            var npc = game.npcs.get(id);
            return npc.currentChunk != null && npc.hp > 0 && !npc.hidden
                    && Math.max(Math.abs(npc.x - speaker.x), Math.abs(npc.y - speaker.y)) <= 16;
        }

        ObjectEntry find(int shape, int frame, int quality) {
            return state.partyItem(shape, frame, quality);
        }

        List<String> choices() {
            if (lines.size() > 1) {
                return List.of();
            }
            if (question != null) {
                return List.of("Yes", "No");
            }
            var result = new ArrayList<>(topics);
            if (result.remove("bye")) {
                result.add("bye");
            }
            return result;
        }

        private void commitGreeting() {
            if (!greeted) {
                greet();
                greeted = true;
            }
        }

        boolean advance() {
            if (!choices().isEmpty()) {
                return true;
            }
            lines.poll();
            if (lines.size() <= 1) {
                commitGreeting();
            }
            return !lines.isEmpty();
        }

        boolean choose(String option) {
            if (!choices().contains(option)) {
                return true;
            }
            commitGreeting();
            if (option.equals("bye")) {
                return false;
            }
            lines.clear();
            if (question != null) {
                var answer = question;
                question = null;
                answer.accept(option.equals("Yes"));
            } else {
                topics.remove(option);
                respond(option);
            }
            return !lines.isEmpty();
        }
    }
}
