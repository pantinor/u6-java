package ultima6;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Consumer;
import ultima6.GameData.ObjectEntry;
import ultima6.NpcLoader.Npc;

/** A session owns its topic menu and pending question. Quest state belongs to the world. */
final class Usecode {
    abstract static class Session {
        final GameData game;
        final UsecodeWorld state;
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
