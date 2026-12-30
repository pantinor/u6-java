package ultima6;

import ultima6.NpcLoader.Npc;

final class Chuckles extends Usecode.Session {
    Chuckles(GameData game, Npc npc, int minute) {
        super(game, npc, minute);
        say("A carefree fellow in a ludicrous costume.");
        say("Ho eyo he hum, I've got a clue! It's important, and just for you!");
        add("name", "job", "clue", "bye");
        if (state.flag(1311)) add("Drudgeworth");
        if (state.flag(1314) && !state.flag(1318) && !state.flag(1315)) add("Lucy");
        if (find(797, -1, 53) != null) add("leaflet");
    }

    @Override void respond(String option) {
        switch (option) {
            case "name" -> {
                say("Why, I'm Chuckles the jester, of course! You've heard of me haven't you? Sure you have!");
                add("heard");
            }
            case "heard" -> {
                say("You've heard a word? Why that's absurd!");
                add("absurd");
            }
            case "job" -> {
                say("To jape, to jeer, to prance, to frolic! To keep this place unmelancholic!");
                say("I practice tomfoolery for Lord British - or anyone else who passes too close.");
                add("jape", "tomfoolery", "Lord British");
            }
            case "jape" -> {
                say("And jeer!");
                add("jeer");
            }
            case "jeer" -> {
                say("And prance! To dance a Corybantic dance!");
                add("prance");
            }
            case "prance" -> {
                say("Jeer and prance! Prance and frolic!");
                add("frolic");
            }
            case "frolic" -> {
                say("I lurch 'round like an alcoholic!");
            }
            case "tomfoolery" -> {
                say("'Cause Dick and Harry both called in sick.");
            }
            case "Lord British" -> {
                say("Call him Mr. Nose... But don't tell him I said so!");
                add("Mr. Nose");
            }


            case "hint" -> {
                say("If hints were mints and mints were hints, think what a world it would be!");
            }
            case "quest" -> {
                say("A quest, a chest, oh what a jest!");
                add("jest");
            }

            case "teach" -> {
                say("To teach, to preach, what waste of speech!");
                add("speech");
            }
            case "speech" -> {
                say("I just said that!");
                add("that");
            }
            case "that" -> {
                say("You just said 'that!'");
                add("that");
            }
            case "Nystul" -> {
                say("Oh, he's no fun.");
                add("fun");
            }
            case "fun" -> {
                say("I'll show you fun before I'm done!");
                add("done");
            }
            case "done" -> {
                say("I just said that!");
                add("that");
            }
            case "absurd" -> {
                say("I just said that!");
                add("that");
            }
            case "Drudgeworth" -> {
                say("Who?");
            }
            case "leaflet" -> {
                say("You show Chuckles the leaflet from the remnants of the Royal Prison. He reads it and his facial expression changes to a concerned one. Before you can take it back, he shreds it into tiny pieces and shoves them in his mouth.");
                say("He swallows the pieces and his demeanor changes to a mischevious one once more. Didst thou enjoy the vanishing act?");
                add("about that leaflet..");
            }
            case "about that leaflet.." -> {
                say("What leaflet?");
            }
            case "Mr. Nose" -> {
                say("Shhh! Don't let him know I told you!");
                state.setFlag(1106);
            }
            case "clue" -> {
                say("Yes, it's crucial to your quest. Do you want to know what it is?");
                ask(yes -> {
                    if (yes) {
                        say("Perhaps I don't want to tell you!");
                        finish();
                    } else {
                        say("Perhaps I'll tell you anyway!  Do you think I will?");
                        ask(guess -> {
                            if (guess) {
                                say("How foolish of you to think so!");
                            } else {
                                say("Congratulations! You're exactly right!  I won't tell you the clue.....But I will give you this hint that may lead you to it...~Search the chest in Nystul's room.");
                                add("quest", "hint", "Nystul");
                            }
                        });
                    }
                });
            }
            case "jest" -> {
                say("Have you heard the one about the nun, the dragon, and the drunken penguin?");
                ask(yes -> {
                    if (yes) {
                        say("Good! Maybe you can teach it to me someday!");
                        add("teach");
                    } else {
                        say("That's too bad... Neither have I!");
                    }
                });
            }
            case "Lucy" -> {
                say("Chuckle's carefree demeanor changes to one of concern when you ask him of 'Lucy'.");
                say("Wh.. what about her?");
                say("You tell Chuckles that you know what happened to Lucy, and his association with Drudgeworth.");
                say("Chuckles falls to his knees, putting his face in his hands. I confess, Avatar! She was my only confidant during such troubling times...I don't know what happened to her.. she was fine one minute and then...");
                say("Chuckles chokes up for a moment. I didn't mean to kill her, Avatar, honest! I don't know what happened. I couldn't let this secret get out.");
                say("Drudgeworth offered to help me hide her body until I figured out a way to bring her to a healer. He meant to blackmail me!");
                say("I admit, I tried to cover it all up. Our liege still doesn't know, and I wouldst like to keep it that way. I am ashamed of my behavior..");
                say("Whilst thou keep mine secret?");
                ask(yes -> {
                    if (yes) {
                        say("Oh, I thank thee, Avatar! Perhaps as a reward I could tell thee some more jokes!");
                        state.setFlag(1318);
                    } else {
                        say("Chuckles throws himself at your feet. I beseech thee, what shall I do to convince you to not ruin mine life!?");
                        say("Be waiting at the Blue Boar tavern after midnight by the mirror and we shall discuss the details...");
                        state.setFlag(1315);
                    }
                    finish();
                });
            }
        }
    }
}
