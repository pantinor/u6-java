package ultima6;

import ultima6.NpcLoader.Npc;
import static ultima6.Usecode.*;

/**
 * Britain conversations for the Rune of Compassion.
 */
final class Britain {

    private Britain() {
    }

    // The mod reuses SI_ZOMBIE and PETRA on Ariana.
    private static final int CAN_ASK_RUNE = 30, LENT_RUNE = 35;
    static final int ARIANA = 24;

    static final class Tholden extends Session {

        Tholden(GameData game, Npc npc, int minute) {
            super(game, npc, minute);
            say("Good " + time + ". How may I serve thee?");
            add("name", "job", "bye");
            if (state.flag(ASKED_THOLDEN_ABOUT_RUNE)) {
                add("rune");
            }
        }

        @Override
        void respond(String option) {
            switch (option) {
                case "name" -> {
                    say("I am Tholden, once known as Werecat.");
                    add("Werecat", "rune");
                }
                case "job" -> {
                    say("I am chancellor to Lord British.");
                    add("rune");
                }
                case "Werecat" ->
                    say("I could tell you stories... But there's no time for that now.");
                case "rune" -> {
                    state.learn(ASKED_THOLDEN_ABOUT_RUNE, 15);
                    game.npcs.get(ARIANA).scriptFlags.set(CAN_ASK_RUNE);
                    say("The rune and mantra of Compassion are in the keeping of the bards at the Conservatory. I entrusted them with the rune due to their compassionate nature.",
                            "The other runes have been scattered throughout the land. Each was sent to a town near its shrine when the Codex was recovered.");
                    add("Codex", "Conservatory");
                }
                case "Codex" ->
                    say("'Tis the greatest treasure in all the realm.");
                case "Conservatory" ->
                    say("'Twas founded by Lord British. Seek Lady Nan or Kenneth there.");
            }
        }
    }

    static final class Bard extends Session {

        private final boolean kenneth;

        Bard(GameData game, Npc npc, int minute) {
            super(game, npc, minute);
            kenneth = npc.id == 39;
            say(kenneth ? "Welcome! I am Sir Kenneth, and I'd gladly play a song for thee."
                    : "Welcome to the Conservatory. Do watch thy step. The spiders are lurking everywhere!");
            add("name", "job", "bye");
            if (state.flag(ASKED_THOLDEN_ABOUT_RUNE)) {
                add("compassion");
            }
        }

        @Override
        void respond(String option) {
            switch (option) {
                case "name" ->
                    say(kenneth ? "Kenneth's my name - don't wear it out." : "I am Lady Nan.");
                case "job" ->
                    say(kenneth ? "I am a bard here at the Conservatory." : "I teach the young bards of Britain.");
                case "compassion" -> {
                    say("Yes, I know of the Rune and Mantra of Compassion.");
                    if (kenneth) {
                        state.learn(LEARNED_RUNE_COMPASSION, 15);
                    }
                    add("rune", "mantra");
                }
                case "rune" -> {
                    say(kenneth ? "Ariana has the rune, and they could hardly have found a sweeter child to give it to."
                            : "'Twas given to our most promising student, young Ariana.");
                    game.npcs.get(ARIANA).scriptFlags.set(CAN_ASK_RUNE);
                    add("Ariana");
                }
                case "Ariana" ->
                    say("She's very talented. Look for her here at the Conservatory.");
                case "mantra" -> {
                    say(kenneth ? "I've been trying to work the Mantra of Compassion into a song - but I don't know what 'mu' means."
                            : "The Mantra of Compassion is 'mu.' Is that a spider on your shoulder? No, 'tis just a trick of the light.");
                    state.learn(LEARNED_MANTRA_COMPASSION, kenneth ? 10 : 0);
                }
            }
        }
    }

    static final class Ariana extends Session {

        Ariana(GameData game, Npc npc, int minute) {
            super(game, npc, minute);
            add("name", "job", "bye");
            if (npc.scriptFlags.get(CAN_ASK_RUNE)) {
                add("rune", "mantra");
            }
            if (state.flag(ASKEDARIANAABOUTRUNE) && !npc.scriptFlags.get(LENT_RUNE)) {
                say("Hi! Did you get permission from my parents to borrow the rune?");
                ask(this::lend);
            } else {
                say(npc.met ? "Oh, hello again." : "You see a young girl studying music.");
            }
        }

        private void lend(boolean yes) {
            if (!yes) {
                say("Well, if you get their permission later, let me know.");
                return;
            }
            for (var member : game.members) {
                if (game.inventory.weight(member) + game.records.get(Shapes.RUNE).weight > game.inventory.capacity(member)) {
                    continue;
                }
                game.inventory.giveOnce(member, Shapes.RUNE, COMPASSION, 0);
                if (!state.flag(ASKED_PARENTS_PERMISSION)) {
                    // Ariana accepts the Avatar's word. The mod stores karma as NPC 246's experience.
                    state.karma(-10);
                }
                speaker.scriptFlags.set(LENT_RUNE);
                state.clearFlag(ASKED_PARENTS_PERMISSION);
                say("Then here you are. She hands you the rune. I wish you the best of luck on your quest.");
                finish();
                return;
            }
            say("Oh, you're carrying too much right now. You'd better come back for it later.");
        }

        @Override
        void respond(String option) {
            switch (option) {
                case "name" ->
                    say("I'm Ariana.");
                case "job" ->
                    say("I'm learning to be a bard at the Conservatory.");
                case "mantra" ->
                    say("Maybe it was 'om'... Or 'mu,' or 'um'... It was something like that.");
                case "rune" -> {
                    if (speaker.scriptFlags.get(LENT_RUNE)) {
                        say("I hope you found out how to use it.");
                        return;
                    }
                    say("I have the Rune of Compassion. Isn't it pretty? Do you need it for something?");
                    ask(needed -> {
                        if (!needed) {
                            say("Then I'll keep it safe.");
                            return;
                        }
                        say("Are you on an important quest?");
                        ask(quest -> {
                            if (quest) {
                                say("My parents run the Blue Boar Tavern. Go ask them if you can borrow the rune. If they say 'tis okay, I'll give it to you.");
                                state.setFlag(ASKEDARIANAABOUTRUNE);
                            } else {
                                say("I'm not supposed to let anyone else have it.");
                            }
                        });
                    });
                }
            }
        }
    }

    static final class Anya extends Session {

        Anya(GameData game, Npc npc, int minute) {
            super(game, npc, minute);
            say("Welcome to the Blue Boar!");
            add("name", "job", "family", "bye");
            if (state.flag(ASKEDARIANAABOUTRUNE) && !game.npcs.get(ARIANA).scriptFlags.get(LENT_RUNE)) {
                add("rune");
            }
        }

        @Override
        void respond(String option) {
            switch (option) {
                case "name" ->
                    say("My name is Anya.");
                case "job" ->
                    say("My husband Matt and I run the Blue Boar Tavern.");
                case "family" ->
                    say("Ariana is the light of my life. She studies now with the bards at the Conservatory.");
                case "rune" -> {
                    if (state.flag(ASKED_PARENTS_PERMISSION)) {
                        say("I already gave thee my permission to borrow the rune!");
                    } else {
                        say("Thou dost wish to borrow the Rune of Compassion from my daughter? She pauses a while in thought. Very well, thou dost have an honest face. I grant thee my permission.");
                        state.setFlag(ASKED_PARENTS_PERMISSION);
                    }
                    add("mantra");
                }
                case "mantra" ->
                    say("Thou shouldst ask my daughter of that. Methinks the bards have taught her of it.");
            }
        }
    }
}
