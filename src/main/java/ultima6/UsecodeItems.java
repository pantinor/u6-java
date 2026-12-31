package ultima6;

import java.util.List;
import ultima6.GameData.ObjectEntry;
import ultima6.GoToDialog.GoToDestination;
import static ultima6.GoToDialog.GoToDestination.*;
import static ultima6.Usecode.*;

/**
 * Scripted quest items. Frame numbers for runes, moonstones and altars use
 * different orders.
 */
final class UsecodeItems {

    static final int ALTAR = 1245, CODEX = 1102, CUBE = 1255, LENS_SHAPE = 726;
    private final GameData game;
    private ObjectEntry gate;
    private GoToDestination destination;

    UsecodeItems(GameData game) {
        this.game = game;
    }

    enum Virtue {
        Compassion(5, 1, 0, 255, "Mu", LEARNED_MANTRA_COMPASSION, COMPASSION_FREED, MEDITATE_COMPASSION, 0, 3, 0),
        Valor(4, 2, 1, 248, "Ra", LEARNED_MANTRA_VALOR, VALOR_FREED, MEDITATE_VALOR, 3, 0, 0),
        Honesty(7, 0, 2, 254, "Ahm", LEARNED_MANTRA_HONESTY, HONESTY_FREED, MEDITATE_HONESTY, 0, 0, 3),
        Justice(1, 3, 3, 251, "Beh", LEARNED_MANTRA_JUSTICE, JUSTICE_FREED, MEDITATE_JUSTICE, 0, 1, 1),
        Humility(2, 7, 4, 252, "Lum", LEARNED_MANTRA_HUMILITY, HUMILITY_FREED, MEDITATE_HUMILITY, 0, 0, 0),
        Sacrifice(0, 4, 5, 250, "Cah", LEARNED_MANTRA_SACRIFICE, SACRIFICE_FREED, MEDITATE_SACRIFICE, 1, 1, 0),
        Honor(6, 5, 6, 253, "Summ", LEARNED_MANTRA_HONOR, HONOR_FREED, MEDITATE_HONOR, 1, 0, 1),
        Spirituality(3, 6, 7, 249, "Om", LEARNED_MANTRA_SPIRITUALITY, SPIRITUALITY_FREED, MEDITATE_SPIRITUALITY, 1, 1, 1);

        final String title, mantra;
        final int rune, stone, altar, face, learned, freed, meditation, str, dex, intel;


        Virtue(int rune, int stone, int altar, int face, String mantra, int learned, int freed,
                int meditation, int str, int dex, int intel) {
            title = name();
            this.rune = rune;
            this.stone = stone;
            this.altar = altar;
            this.face = face;
            this.mantra = mantra;
            this.learned = learned;
            this.freed = freed;
            this.meditation = meditation;
            this.str = str;
            this.dex = dex;
            this.intel = intel;
        }

        static Virtue forRune(int frame) {
            for (var v : values()) {
                if (frame == v.rune) {
                    return v;
                }
            }
            return null;
        }

        boolean matches(GameData g, ObjectEntry object) {
            if (object.currentChunk == null || object.currentChunk != g.chunkAt(object.x, object.y)) {
                return false;
            }
            if (g.worldMap != (this == Spirituality ? WorldMap.DUNGEONS_1 : WorldMap.BRITANNIA)) {
                return false;
            }
            return object.currentChunk.objects.stream().anyMatch(o -> !o.hidden && o.shapeIndex == ALTAR
                    && o.frameIndex == altar && o.x == object.x && o.y == object.y);
        }
    }

    static final class Meditation extends Session {

        private final Virtue virtue;

        Meditation(GameData game, Virtue virtue) {
            super(game, game.npcs.get(virtue.face), game.simulation.gameMinutes());
            this.virtue = virtue;
            int karma = game.npcs.get(246).experience;
            say(karma < 40 ? "Thou hast much to learn about " + virtue.title + "."
                    : karma < 80 ? "Thy deeds have shown admirable " + virtue.title + "." : "Thy deeds serve as an example to all.",
                    "Do you wish to meditate at this altar?");
            ask(yes -> {
                if (yes) {
                    say(virtue == Virtue.Humility
                            ? "Who will meditate? Humility grants a level without increasing attributes."
                            : "Who will meditate to gain a level?");
                    for (var member : game.members) {
                        if (member.hp > 0) {
                            add(member.name);
                        }
                    }
                    add("bye");
                } else {
                    say("Fare thee well.");
                }
            });
        }

        @Override
        String speakerName() {
            return "Shrine of " + virtue.title;
        }

        @Override
        void greet() {
        }

        @Override
        void respond(String name) {
            finish();
            var n = game.members.stream().filter(member -> member.name.equals(name)).findFirst().orElseThrow();
            if (n.level >= Progression.MAX_LEVEL) {
                say(name + " has already reached level " + Progression.MAX_LEVEL + ".");
                return;
            }
            if (!Progression.ready(n)) {
                say(name + " needs " + (Progression.nextLevelXp(n.level) - n.experience) + " more XP to advance.");
                return;
            }
            if (!Progression.advance(n, virtue)) {
                say(name + " cannot advance here. Choose another shrine to avoid exceeding 30 in an attribute.");
                return;
            }
            if (!state.flag(virtue.meditation)) {
                state.karma(10);
                state.setFlag(virtue.meditation);
            }
            say(virtue.mantra + "... " + virtue.mantra + "... " + virtue.mantra + "...",
                    name + " has reached level " + n.level + "."
                            + (Progression.ready(n) ? " Another level awaits at a shrine." : ""));
        }
    }

    private static final String[] PRINCIPLES = {"Control", "Passion", "Diligence"};
    private static final String[] TEACHERS = {"Mondain", "Minax", "Exodus"};
    private static final String[] SYLLABLES = {"Un", "Or", "Us"};
    private static final int[] PRINCIPLE_FLAGS = {LEARNED_MANTRA_CONTROL, LEARNED_MANTRA_PASSION, LEARNED_MANTRA_DILIGENCE};

    private static final class Statue extends Session {

        private final int index;

        Statue(GameData game, int index) {
            super(game, game.npcs.get(163 + index), game.simulation.gameMinutes());
            this.index = index;
            say("A stone figure of " + TEACHERS[index] + " speaks to thee.");
            add("name", "job", "bye");
        }

        @Override
        String speakerName() {
            return TEACHERS[index];
        }

        @Override
        void greet() {
            state.setFlag(MET_MONDAIN + index);
        }

        @Override
        void respond(String answer) {
            var principle = PRINCIPLES[index];
            if (answer.equals("name")) {
                say("I am " + TEACHERS[index] + ".");
            } else if (answer.equals("job")) {
                say("I guard the Shrine of " + principle + ".");
                add(principle);
            } else {
                String word = SYLLABLES[index];
                say("Repeat after me the Mantra of " + principle + ".", word + "... " + word + "... " + word + "...");
                state.learn(PRINCIPLE_FLAGS[index], 100);
            }
        }
    }

    private static final class Singularity extends Session {

        Singularity(GameData game) {
            super(game, game.npcs.get(247), game.simulation.gameMinutes());
            if (state.flag(FINAL_QUEST_GIVEN)) {
                say("Seek the Codex, and may nothing impede thy sacred quest!");
            } else if (state.flag(MET_ALTAR_SINGULARITY)) {
                say("Hast thou completed thy journey to the catacombs?");
                ask(yes -> {
                    if (yes && state.flag(LEARNED_MANTRA_CONTROL) && state.flag(LEARNED_MANTRA_PASSION)
                            && state.flag(LEARNED_MANTRA_DILIGENCE)) {
                        say("What is the Mantra of Singularity?");
                        add("un-us-or", "us-un-or", "un-or-us", "us-or-un", "or-us-un", "or-un-us");
                    } else {
                        say("Continue thy search for the three principles.");
                        add(PRINCIPLES);
                        add("bye");
                    }
                });
            } else if (game.npcs.get(246).experience < 40) {
                say("Thy deeds make thee unworthy of enlightenment.");
            } else {
                say("What do you seek, Avatar?");
                add("Codex", "bye");
            }
        }

        @Override
        String speakerName() {
            return "Altar of Singularity";
        }

        @Override
        void greet() {
        }

        @Override
        void respond(String answer) {
            switch (answer) {
                case "Codex" -> {
                    finish();
                    say("For whom dost thou truly seek the Codex?");
                    add("humans", "gargoyles", "Lord British", "both races", "Draxinusom", "myself");
                }
                case "both races" -> {
                    finish();
                    say("Thy answer is wise. Visit the three catacombs and learn the principles of our people.");
                    state.setFlag(MET_ALTAR_SINGULARITY);
                    add(PRINCIPLES);
                    add("bye");
                }
                case "Control" ->
                    say("Seek the Catacombs of Control near the western coast.");
                case "Passion" ->
                    say("Seek the Catacombs of Passion near the eastern coast.");
                case "Diligence" ->
                    say("Seek the Catacombs of Diligence near the southern coast.");
                case "un-or-us" -> {
                    finish();
                    if (!state.flag(FINAL_QUEST_GIVEN)) {
                        state.karma(10);
                    }
                    state.setFlag(FINAL_QUEST_GIVEN);
                    say("Let control guide thy quest, passion drive it, and diligence maintain it. Seek the Codex!");
                }
                default -> {
                    finish();
                    say("Return when thou hast learned more.");
                }
            }
        }
    }

    static boolean shrine(int shape) {
        return shape == ALTAR || shape == 906 || shape == 1239;
    }

    Session meditate(ObjectEntry altar) {
        if (!game.inventory.reachable(altar)) {
            return null;
        }
        if (altar.shapeIndex == 1239) {
            return new Singularity(game);
        }
        // Each principle statue has a separately selectable pedestal one tile below it.
        if (altar.shapeIndex == 906 && altar.frameIndex == 3) {
            altar = game.usecode.nearby(altar, 906, 1).stream()
                    .filter(o -> o.frameIndex >= 0 && o.frameIndex < 3 && game.inventory.reachable(o))
                    .findFirst().orElse(altar);
        }
        if (altar.shapeIndex == 906 && altar.frameIndex >= 0 && altar.frameIndex < 3) {
            return new Statue(game, altar.frameIndex);
        }
        for (var v : Virtue.values()) {
            if (altar.shapeIndex == ALTAR && v.matches(game, altar) && game.usecode.flag(v.freed)) {
                return new Meditation(game, v);
            }
        }
        return null;
    }

    // Orb throw grid, north at the top. The centre and undiscovered Gargoyle sites are void.
    private static final GoToDestination[][] GRID = {
        {MOONGLOW, HONESTY, BRITAIN, GoToDestination.COMPASSION, JHELOM},
        {HUMILITY, CONTROL, CASTLE, PASSION, VALOR},
        {MAGINCIA, MAGINCIA, null, YEW, YEW},
        {SPIRITUALITY, SLAB, DILIGENCE, AVATAR, JUSTICE},
        {SKARA, HONOR, TRINSIC, SACRIFICE, MINOC}
    };

    private static int band(int delta) {
        return delta <= -8 ? 0 : delta <= -3 ? 1 : delta <= 2 ? 2 : delta <= 7 ? 3 : 4;
    }

    GoToDestination destination(int dx, int dy) {
        var place = GRID[band(dy)][band(dx)];
        if (place == null) {
            return null;
        }
        int required = switch (place) {
            case CONTROL ->
                FOUND_CONTROL;
            case SLAB ->
                FOUND_SLAB;
            case DILIGENCE ->
                FOUND_DILIGENCE;
            case PASSION ->
                FOUND_PASSION;
            default ->
                -1;
        };
        return required < 0 || game.usecode.flag(required) ? place : null;
    }

    boolean carried(ObjectEntry o) {
        return o != null && game.members.contains(Inventory.root(o)) && game.inventory.reachable(o)
                && !game.inventory.locked(o.owner);
    }

    String openGate(ObjectEntry orb, int x, int y) {
        if (!carried(orb) || orb.shapeIndex != Inventory.ORB || !game.usecode.flag(ASKED_LB_ABOUT_ORB)) {
            return "Ask Lord British about the Orb of the Moons.";
        }
        var a = game.avatar;
        int dx = x - a.x, dy = y - a.y;
        var place = destination(dx, dy);
        if (place == null) {
            return "The orb leads only to the void.";
        }
        if (!NavigationMap.inside(x, y) || !game.collision.passable(x, y)) {
            return "Choose clear ground.";
        }
        closeGate();
        destination = place;
        int shape = Math.abs(dx) <= 2 ? 779 : Math.abs(dy) <= 2 ? 157 : dx * dy > 0 ? 1114 : 1113;
        gate = game.usecode.create(shape, 4, x, y, game.collision.lift(x, y, a.z));
        var opened = gate;
        game.usecode.after(15, () -> {
            if (gate == opened) {
                closeGate();
            }
        });
        return "Moongate to " + place.label + ". Walk into it or double-click to enter.";
    }

    boolean isGate(ObjectEntry item) {
        return item != null && item == gate;
    }

    void closeGate() {
        if (gate != null) {
            game.usecode.remove(gate);
        }
        gate = null;
        destination = null;
    }

    boolean enterGate() {
        var a = game.avatar;
        if (gate == null || Math.abs(gate.z - a.z) > 2 || Math.max(Math.abs(gate.x - a.x), Math.abs(gate.y - a.y)) > 1) {
            return false;
        }
        var dest = destination;
        if (!game.travelTo(WorldMap.fromId(dest.map), dest.x, dest.y, 0)) {
            return false;
        }
        closeGate();
        return true;
    }

    static boolean cube(ObjectEntry item) {
        return item != null && (item.shapeIndex == CUBE || item.shapeIndex == 786);
    }

    String insert(ObjectEntry stone, ObjectEntry target) {
        if (!cube(target) || !game.inventory.reachable(target) || game.inventory.locked(target.owner)) {
            return "Select the Vortex Cube within reach.";
        }
        if (!carried(stone) || stone.shapeIndex != Shapes.MOONSTONE || stone.frameIndex < 0 || stone.frameIndex > 7) {
            return "Carry a moonstone first.";
        }
        int flag = MOONSTONE1 + stone.frameIndex;
        if (game.usecode.flag(flag)) {
            return "That moonstone is already in the cube.";
        }
        game.inventory.consumeOne(stone);
        game.usecode.setFlag(flag);
        int count = stoneCount();
        if (count == 8) {
            game.usecode.setFlag(VORTEX_CUBE_FULL);
        }
        return "The Vortex Cube holds " + count + " of 8 moonstones.";
    }

    int stoneCount() {
        int count = 0;
        for (int flag = MOONSTONE1; flag <= MOONSTONE8; flag++) {
            if (game.usecode.flag(flag)) {
                count++;
            }
        }
        return count;
    }

    private boolean returned;

    String activateCube(ObjectEntry cube) {
        if (!game.inventory.reachable(cube)) {
            return "Move closer to the cube.";
        }
        String error = cubeError(cube);
        if (error != null) {
            return error;
        }
        game.usecode.pendingConversation = new ReturnCodex(game, cube);
        return "";
    }

    static final class ReturnCodex extends Session {

        ReturnCodex(GameData game, ObjectEntry cube) {
            super(game, game.avatar, game.simulation.gameMinutes());
            say("The two beams meet above the Vortex Cube. Return the Codex to the Void?");
            ask(yes -> {
                if (!yes) {
                    say("The Codex remains on its pedestal.");
                    return;
                }
                var items = state.items;
                String error = items.cubeError(cube);
                if (error != null) {
                    say(error);
                    return;
                }
                state.remove(state.nearest(cube, CODEX, 4));
                state.clearFlag(HUMAN_LENS_PLACED);
                state.clearFlag(GARG_LENS_PLACED);
                items.returned = true;
                say("The Codex vanishes into the Void. Its wisdom is now within reach of both peoples.");
            });
        }

        @Override
        String speakerName() {
            return "Vortex Cube";
        }
    }

    String useCube(ObjectEntry cube) {
        String error = cubeError(cube);
        return error != null ? error : "The lenses focus their light upon the Codex. Use the cube to return it.";
    }

    private String cubeError(ObjectEntry cube) {
        if (returned) {
            return "The Codex has returned to the Void.";
        }
        if (stoneCount() != 8) {
            return "The Vortex Cube holds " + stoneCount() + " of 8 moonstones.";
        }
        if (!cube(cube) || cube.currentChunk == null || cube.currentChunk != game.chunkAt(cube.x, cube.y)
                || game.usecode.nearest(cube, CODEX, 4) == null) {
            return "Place the full Vortex Cube in front of the Codex.";
        }
        if (!game.usecode.flag(FINAL_QUEST_GIVEN)) {
            return "Thou art not on a sacred quest.";
        }
        if (!game.usecode.flag(HUMAN_LENS_PLACED) || !game.usecode.flag(GARG_LENS_PLACED)) {
            return "The lenses aren't in place.";
        }
        return null;
    }

    String assembleBalloon() {
        var parts = new java.util.ArrayList<ObjectEntry>();
        for (int shape : new int[]{1200, 1220, 995, 1134}) {
            var part = game.usecode.partyItem(shape, -1, -1);
            if (part == null || !part.contents.isEmpty()) {
                return "You need a basket, a balloon bag, an empty cauldron and rope.";
            }
            parts.add(part);
        }
        parts.forEach(game.inventory::consumeOne);
        game.inventory.giveOnce(game.avatar, 1232, 0, 0);
        game.usecode.setFlag(MADE_BALLOON);
        return "You assemble the balloon and pack it for travel.";
    }

    String fish(ObjectEntry rod, int x, int y) {
        if (rod == null || rod != game.avatar.equipped(Equipment.Slot.HAND) || rod.shapeIndex != 662) {
            return "Ready the fishing rod in thy weapon hand.";
        }
        if (!NavigationMap.inside(x, y) || Math.max(Math.abs(x - game.avatar.x), Math.abs(y - game.avatar.y)) > 15) {
            return "Cast closer to shore.";
        }
        var fish = game.usecode.nearby(game.avatar, 509, 15);
        if (!game.records.get(game.tileAt(x, y).shapeIndex).isWater()
                && fish.stream().noneMatch(f -> f.x == x && f.y == y)) {
            return "Cast into water.";
        }
        // Our maps have water tiles but no pre-spawned fish. Keep the base chance on open water.
        if (java.util.concurrent.ThreadLocalRandom.current().nextInt(100) >= 30 + fish.size() * 10) {
            return "Not even a bite.";
        }
        fish.stream().min(java.util.Comparator.comparingInt(f -> Math.abs(f.x - x) + Math.abs(f.y - y)))
                .ifPresent(game.usecode::remove);
        game.usecode.create(Shapes.FOOD, 31, game.avatar.x, game.avatar.y, game.avatar.z);
        return "A fresh fish lands at thy feet.";
    }

    static boolean tool(int shape) {
        return switch (shape) {
            case 675, 827, 616, 1252, 594, 625, 698, 662, 1203, 1204, 1205, 1206, 1207, 1208, 1209, 1210 ->
                true;
            default ->
                false;
        };
    }

    String target(ObjectEntry tool, ObjectEntry target) {
        if (!carried(tool) || target == null || !game.inventory.reachable(target)
                || game.inventory.locked(target.owner)) {
            return "Choose a target within reach.";
        }
        var actions = new ItemInteraction(game);
        switch (tool.shapeIndex) {
            case 675:
                if (tool.frameIndex != 0 || target.shapeIndex != 675 || target.frameIndex != 10
                        || target.currentChunk == null) {
                    return "Choose a parrot on its perch.";
                }
                if (game.combat.spawn(target, 1263, 0, NpcSimulation.IN_COMBAT, true) == null) {
                    return "No room.";
                }
                actions.change(target, 675, 21);
                return "Squawk! The parrot attacks!";
            case 827:
                if (!(target instanceof NpcLoader.Npc patient) || !game.members.contains(patient)
                        || patient.hp < 0 || patient.hp >= patient.strength) {
                    return "Choose a wounded companion.";
                }
                patient.hp = Math.min(patient.strength, patient.hp + 5);
                game.inventory.consumeOne(tool);
                game.combat.partyChanged = true;
                return patient.name + " is bandaged.";
            case 1203, 1204, 1205, 1206, 1207, 1208, 1209, 1210:
                if (target.shapeIndex != 944 || target.currentChunk == null
                        || game.usecode.nearest(target, 825, 1) == null) {
                    return "Set the frying pan beside a campfire.";
                }
                int cooked = switch (tool.shapeIndex) {
                    case 1203 ->
                        9;
                    case 1204 ->
                        10;
                    case 1206 ->
                        23;
                    case 1207, 1209 ->
                        14;
                    case 1208 ->
                        8;
                    default ->
                        11;
                };
                if (tool.quantity > 1) {
                    var portion = new ObjectEntry(Shapes.FOOD, cooked);
                    game.register(portion);
                    tool.owner.contain(portion, -1);
                    game.inventory.consumeOne(tool);
                } else {
                    actions.change(tool, Shapes.FOOD, cooked);
                }
                return "The meat is cooked.";
            case 616, 1252:
                if (!(target instanceof NpcLoader.Npc n) || !game.members.contains(n)) {
                    return "Select a party member.";
                }
                if (tool.shapeIndex == 1252 && n.id == 1 && game.usecode.flag(IOLO_HATES_HORSEFLESH)) {
                    return "Iolo refuses the horseflesh.";
                }
                if (n.food >= 31) {
                    return "No thanks.";
                }
                n.food = Math.min(31, n.food + (tool.shapeIndex == 616 ? 1 : 16));
                game.inventory.consumeOne(tool);
                return n.name + (tool.shapeIndex == 616 ? " takes a drink." : " eats the meat.");
            case 698:
                if (target.shapeIndex != 851) {
                    return "Use the shears on cloth.";
                }
                actions.change(target, 827, java.util.concurrent.ThreadLocalRandom.current().nextInt(3));
                return "You cut the cloth into bandages.";
            case 625:
                if (target.shapeIndex == 1191) {
                    game.usecode.remove(target);
                    return "You dig away the loose dirt.";
                }
                if (target.shapeIndex != 1190) {
                    return "Try digging in soft ground.";
                }
                actions.change(target, 1188, target.quality == 0 ? 1 : target.quality <= 2 ? 2 : 0);
                return "You open the grave.";
            case 594:
                if (!java.util.Set.of(631, 670, 674, 683, 783, 453, 306).contains(target.shapeIndex)) {
                    return "Choose a tree to cut kindling.";
                }
                var wood = new ObjectEntry(1212, 0);
                if (game.inventory.weight(game.avatar) + game.inventory.weight(wood) > game.inventory.capacity(game.avatar)) {
                    return "Too heavy to carry.";
                }
                game.register(wood);
                game.avatar.contain(wood, -1);
                return "You cut some kindling.";
            default:
                return "Nothing happens.";
        }
    }

    static boolean usable(int shape) {
        return switch (shape) {
            case 888, 1161, 1162, 1267, 1212, 1135, 760, 1165, 1256, 729 ->
                true;
            default ->
                false;
        };
    }

    String use(ObjectEntry item) {
        var actions = new ItemInteraction(game);
        switch (item.shapeIndex) {
            case 1161, 1162:
                actions.change(item, item.shapeIndex == 1161 ? 1162 : 1161, item.frameIndex);
                return item.shapeIndex == 1162 ? "You light the lamp." : "You extinguish the lamp.";
            case 1267:
                if (item.frameIndex != 1 || game.worldMap != WorldMap.BRITANNIA) {
                    return "A stone lion.";
                }
                actions.change(item, 1267, 0);
                game.usecode.create(797, 0, 923, 1115, 0).quality = 73;
                return "A scroll falls from the lion.";
            case 1212:
                if (item.owner != null) {
                    return "Place the kindling on the ground first.";
                }
                actions.change(item, 825, 0);
                for (int i = 1; i <= 4; i++) {
                    int frame = i;
                    game.usecode.after(.6 * i, () -> {
                        if (!item.hidden && item.shapeIndex == 825) {
                            actions.change(item, 825, frame);
                        }
                    });
                }
                game.usecode.after(204, () -> {
                    if (!item.hidden && item.shapeIndex == 825) {
                        actions.change(item, 224, 0);
                    }
                });
                return "You light a campfire.";
            case 1256:
                return game.eggs.randomizeBooks(game.avatar) ? "Two unusual books appear among the shelves." : "The quill is still.";
            case 888:
                if (game.combat.random.nextInt(10) >= 8) {
                    return "The horn sounds. Nothing stirs.";
                }
                var origin = new ObjectEntry(888, 0);
                origin.x = 1462 + game.combat.random.nextInt(21);
                origin.y = 1636 + game.combat.random.nextInt(21);
                var serpent = game.combat.spawn(origin, 1226, 0, NpcSimulation.IN_COMBAT, true);
                if (serpent == null) {
                    return "The horn sounds. Nothing stirs.";
                }
                serpent.temporary = true;
                return "A silver serpent answers the horn!";
            case 729:
                if (item.frameIndex != 1) {
                    return "A cloudy crystal ball.";
                }
                if (game.combat.random.nextInt(5) == 2) {
                    game.combat.resolver.damage(null, game.avatar, 1, Equipment.Damage.MAGIC.id);
                    return "The crystal shocks thee!";
                }
                for (Virtue v : Virtue.values()) {
                    if (!game.usecode.flag(v.freed)) {
                        return "In the crystal a field surrounds the Shrine of " + v.title + ".";
                    }
                }
                return "The crystal reveals the Codex.";
            case 1165:
                return game.usecode.flag(LEARNED_STONES) ? "You play Stones on the panpipes." : "Ask Gwenno for a lesson.";
            case 1135:
                return "Squeak!";
            case 760:
                return "Those gems would fetch a high price at the glassblower in Minoc.";
            default:
                return actions.examine(item);
        }
    }

    List<String> codex() {
        if (!game.usecode.flag(FINAL_QUEST_GIVEN)) {
            return List.of("The Codex of Ultimate Wisdom", "Thou art not on a sacred quest.");
        }
        return List.of("The Codex of Ultimate Wisdom",
                "Place a convex lens midway between the Codex and the Flame of Singularity. Place a concave lens between the Codex and the Flame of Infinity.",
                "Place the eight moonstones within the Vortex Cube. Set it before the Codex and use it to return the Codex to the Vortex.");
    }
}
