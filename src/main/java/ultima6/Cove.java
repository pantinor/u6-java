package ultima6;

import ultima6.NpcLoader.Npc;

final class Cove {

    private Cove() {
    }

    static final class Gertan extends Usecode.Session {

        Gertan(GameData game, Npc npc, int minute) {
            super(game, npc, minute);
            say(npc.met ? "'Tis good to see thee again." : "I am called Gertan. My fellows and I are recovering from a fierce battle.");
            add("name", "job", "battle", "bye");
            if (state.flag(Usecode.ASKEDABOUTFREITAG)) {
                add("Freitag");
            }
        }

        @Override
        void respond(String option) {
            switch (option) {
                case "name" ->
                    say("Gertan, my friend.");
                case "job" -> {
                    say("I lead my men into battle whenever Geoffrey sends me.");
                    add("battle", "Geoffrey");
                }
                case "Geoffrey" ->
                    say("He is the captain of the guard.");
                case "battle" -> {
                    say("We sought to liberate the Shrine of Compassion.",
                            "My men fought valiantly, but the gargoyles were too much for us. They didst slay more than half our party.");
                    add("slay");
                }
                case "slay" -> {
                    say("Aye, I doubt not they were using foul magic of some kind.");
                    add("magic");
                }
                case "magic" -> {
                    say("A moonstone was upon the shrine, surrounded by a strange violet glow. I tried to get to it, but 'twas surrounded by some kind of force field.");
                    add("force field");
                }
                case "force field" ->
                    say("'Tis a matter beyond my comprehension.");
                case "Freitag" -> {
                    say("Hast thou heard, then, of the time I slew the great dragon Freitag? Ah, that was a long time ago.");
                    add("dragon");
                }
                case "dragon" ->
                    say("Those were the days...");
            }
        }
    }
}
