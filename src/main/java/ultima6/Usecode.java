package ultima6;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Consumer;
import ultima6.GameData.ObjectEntry;
import ultima6.NpcLoader.Npc;

/** One quest flag table per game, shared by all conversations and world triggers. */
final class Usecode {
    static final int COMPASSION = 5; // Rune frame and force field quality
    // Ultima6v1.2 global_flags.uc
    static final int ASKED_LB_ABOUT_ORB = 0xdd;
    static final int INTRO = 1000;
    static final int ASKED_NYSTUL_ABOUT_BOOK = 1002;
    static final int ASKED_NYSTUL_ABOUT_ORB = 1003;
    static final int LEARNED_MANTRA_COMPASSION = 1007;
    static final int LEARNED_MANTRA_SPIRITUALITY = 1008;
    static final int COMPASSION_FREED = 1013;
    static final int TOLD_ABOUT_CUBE = 1036;
    static final int ASKEDABOUTFREITAG = 1101;
    static final int ASKEDARIANAABOUTRUNE = 1102;
    static final int ASKED_THOLDEN_ABOUT_RUNE = 1103;
    static final int ASKED_PARENTS_PERMISSION = 1104;
    static final int LEARNED_RUNE_COMPASSION = 1105;
    static final int MR_NOSE = 1106;
    static final int BOOKS_ARE_RANDOMIZED = 1190;
    static final int FOUND_OZ_BOOK = 1193;
    static final int READ_LEAFLET = 1311;
    static final int HELP_DRUDGEWORTH = 1314;
    static final int CHUCKLES_WAITS = 1315;
    static final int CHUCKLES_CREMATED = 1316;
    static final int CHUCKLES_SECRET = 1318;
    static final int TATTLED_ON_CHUCKLES = 1320;
    static final int SWITCH_WRONG = 1350;
    static final int SWITCH_WRONG_2 = 1351;
    static final int SWITCH_CONTROL = 1352;
    static final int SWITCH_BASEMENT = 1353;
    static final int SWITCH_TOMBKINGS = 1354;
    static final int SHERRY_IN_PARTY = 1388;
    static final int FOUND_CONTROL = 1414;
    static final int FOUND_PASSION = 1415;
    static final int FOUND_DILIGENCE = 1416;
    static final int FOUND_SLAB = 1417;

    private final GameData game;
    private final byte[] globalFlags;

    Usecode(GameData game, byte[] globalFlags) {
        this.game = game;
        this.globalFlags = globalFlags;
    }

    boolean flag(int id) {
        return globalFlags[id] != 0;
    }

    void setFlag(int id) {
        globalFlags[id] = 1;
    }

    void clearFlag(int id) {
        globalFlags[id] = 0;
    }

    void learn(int id, int experience) {
        if (flag(id)) return;
        setFlag(id);
        game.avatar.experience += experience;
    }

    Session interact(Npc npc, int minute) {
        return switch (npc.id) {
            case 148 -> new CastleBritish.LordBritish(game, npc, minute);
            case 139 -> new CastleBritish.Nystul(game, npc, minute);
            case 35 -> new CastleBritish.Geoffrey(game, npc, minute);
            case 48 -> new CastleBritish.Maldric(game, npc, minute);
            case 55 -> new CastleBritish.Chuckles(game, npc, minute);
            case 6 -> new CastleBritish.Sherry(game, npc, minute);
            case 43 -> new Britain.Tholden(game, npc, minute);
            case 30, 39 -> new Britain.Bard(game, npc, minute);
            case Britain.ARIANA -> new Britain.Ariana(game, npc, minute);
            case 37 -> new Britain.Anya(game, npc, minute);
            case 78 -> new Cove.Gertan(game, npc, minute);
            default -> null;
        };
    }

    String runeError(ObjectEntry rune, ObjectEntry field) {
        if (rune.shapeIndex != Shapes.RUNE || !game.members.contains(Inventory.root(rune))
                || !game.inventory.reachable(rune) || game.inventory.locked(rune.owner)) return "Carry the rune first.";
        if (field == null || field.shapeIndex != Shapes.FORCEFIELD || field.hidden) return "Choose a shrine's force field.";
        if (field.quality != rune.frameIndex) return "This is the wrong rune.";
        if (field.quality != COMPASSION) return "This shrine is not yet available.";
        if (flag(COMPASSION_FREED)) return "The Shrine of Compassion is already free.";
        if (field.currentChunk != game.chunkAt(field.x, field.y) || !game.inventory.reachable(field)) return "Move closer to the field.";
        return null;
    }

    static final class Shrine extends Session {
        private final ObjectEntry rune, field;

        Shrine(GameData game, ObjectEntry rune, ObjectEntry field) {
            super(game, game.npcs.get(255), game.simulation.gameMinutes());
            this.rune = rune;
            this.field = field;
            say("You hear a voice ringing inside your head. Speak the mantra of Compassion.");
            var words = new ArrayList<>(List.of("Ahm", "Ree", "Ra", "Arr", "Summ", "Lum", "Meh",
                    "Mul", "Cah", "Beh", "Doh", "Err", "Om", "Uh"));
            Collections.shuffle(words);
            if (state.flag(LEARNED_MANTRA_COMPASSION)) {
                words.set(java.util.concurrent.ThreadLocalRandom.current().nextInt(3), "Mu");
            }
            add(words.get(0), words.get(1), words.get(2));
        }

        @Override String speakerName() { return "Shrine of Compassion"; }
        @Override void greet() {}

        @Override void respond(String option) {
            finish();
            String error = state.runeError(rune, field);
            if (error != null) say(error);
            else if (!option.equals("Mu") || !state.flag(LEARNED_MANTRA_COMPASSION)) {
                say("I don't think that was the correct mantra...");
            } else {
                var stone = field.currentChunk.objects.stream()
                        .filter(o -> game.inventory.protectingField(o) == field).findFirst().orElse(null);
                game.inventory.consumeOne(rune);
                game.collision.remove(field);
                field.hidden = true;
                state.learn(COMPASSION_FREED, 100);
                if (stone == null) {
                    say("The Shrine of Compassion is free!");
                    return;
                }
                // A party member can obscure the small stone after walking up to the altar.
                say("The Shrine of Compassion is free! Take the moonstone?");
                ask(take -> {
                    if (!take) {
                        say("The moonstone remains on the shrine.");
                        return;
                    }
                    String result = game.inventory.transfer(stone, game.avatar, null);
                    say(result.isEmpty() ? "You take the Moonstone of Compassion." : result);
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

        void say(String... speech) { lines.addAll(List.of(speech)); }
        void add(String... options) { topics.addAll(List.of(options)); }
        void ask(Consumer<Boolean> answer) { question = answer; }
        void finish() { topics.clear(); }
        void greet() { speaker.met = true; }
        void respond(String option) {}
        String text() { return lines.peek(); }
        String speakerName() { return speaker.name.replace('_', ' '); }

        boolean nearby(int id) {
            var npc = game.npcs.get(id);
            return npc.currentChunk != null && npc.hp > 0 && !npc.hidden
                    && Math.max(Math.abs(npc.x - speaker.x), Math.abs(npc.y - speaker.y)) <= 16;
        }

        ObjectEntry find(int shape, int frame, int quality) {
            for (Npc member : game.members) {
                var item = game.inventory.find(member, shape, frame, quality);
                if (item != null && !game.inventory.locked(item.owner)) return item;
            }
            return null;
        }

        List<String> choices() {
            if (lines.size() > 1) return List.of();
            if (question != null) return List.of("Yes", "No");
            var result = new ArrayList<>(topics);
            if (result.remove("bye")) result.add("bye");
            return result;
        }

        private void commitGreeting() {
            if (!greeted) {
                greet();
                greeted = true;
            }
        }

        boolean advance() {
            if (!choices().isEmpty()) return true;
            lines.poll();
            if (lines.size() <= 1) commitGreeting();
            return !lines.isEmpty();
        }

        boolean choose(String option) {
            if (!choices().contains(option)) return true;
            commitGreeting();
            if (option.equals("bye")) return false;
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
