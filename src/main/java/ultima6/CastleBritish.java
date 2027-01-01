package ultima6;

import ultima6.NpcLoader.Npc;
import static ultima6.Usecode.*;

/**
 * Castle British conversations share the current session and quest flags.
 */
final class CastleBritish {

    private CastleBritish() {
    }

    static final class LordBritish extends Usecode.Session {

        LordBritish(GameData game, Npc npc, int minute) {
            super(game, npc, minute);
            add("name", "job", "repeat", "heal", "bye");
            if (game.members.stream().anyMatch(member -> member.body != null)) {
                add("resurrect");
            }
            if (npc.met) {
                say("The noble ruler of Britannia.");
                say("Good " + time + ", Avatar. What wouldst thou speak of?");
            } else {
                say("The noble ruler of Britannia.");
                say("Avatar! 'Tis good to see thee again. Much hath happened since thou last departed our realm.");
                if (find(641, 28, 1) == null) {
                    say("Take this key. It will unlock the gatehouse by the southern entrance to the castle. Then you can use the lever inside to raise the portcullis, and the crank will lower the drawbridge.");
                    say("The same key will also let you into the sewers under the castle. Now let me tell thee what hath transpired since thy last visit.");
                }
                say("The vast underworld from which thou didst rescue me hath collapsed. Yet still there are forces of evil abroad in the land.");
                say("Britannia is under attack by gargoyles such as those thou just fought. They have been coming up through the dungeons.");
                say("Thus far they have mainly been attacking the shrines of the eight virtues.");
                say("When the Shrine of Compassion didst fall, Sir Geoffrey sent a party to free it. Do thou ask him of this mission. Perhaps thou canst prove of some assistance.");
                say("Whilst thou art here, I have a room in the castle set aside for thy personal use. 'Tis in the west wing of the castle, just south of mine own chambers. I have had my servants place some equipment there, in case thou shouldst have need of it.");
                say("Of course, thou mayst feel free to borrow anything in my castle, if thou shouldst need it.");
                say("Lastly, any time thou dost need healing, do thou but ask me. If thou doth wish me to repeat all this later thou need but ask.");
                add("Geoffrey", "shrines", "virtues", "Shrine of Compassion");
            }
            if (state.flag(ASKED_NYSTUL_ABOUT_ORB)) {
                add("orb");
            }
            if (nearby(6) || game.npcs.get(6).met) {
                add("Sherry");
            }
            if (state.flag(MR_NOSE)) {
                add("Mr. Nose");
            }
            if (state.flag(CHUCKLES_CREMATED)) {
                add("Chuckles");
            }
            if (state.flag(CHUCKLES_SECRET) && !state.flag(TATTLED_ON_CHUCKLES)) {
                add("tell Chuckles' secret");
            }
        }

        @Override
        void greet() {
            if (!speaker.met) {
                super.greet();
                state.clearFlag(INTRO);
                game.inventory.giveCastleKey();
            }
        }

        @Override
        void respond(String option) {
            switch (option) {
                case "name" -> {
                    say("I am Lord British, as thou knowest well.");
                }
                case "job" -> {
                    say("Thanks to thee, I sit once more upon the throne of Britannia.");
                    say("Though 'tis a heavy burden in such troubled times as these.");
                    add("troubled times");
                }

                case "repeat" -> {
                    say("The vast underworld from which thou didst rescue me hath collapsed. Yet still there are forces of evil abroad in the land.");
                    say("Britannia is under attack by gargoyles such as those thou just fought. They have been coming up through the dungeons.");
                    say("Thus far they have mainly been attacking the shrines of the eight virtues.");
                    say("When the Shrine of Compassion didst fall, Sir Geoffrey sent a party to free it. Do thou ask him of this mission. Perhaps thou canst prove of some assistance.");
                    say("Whilst thou art here, I have a room in the castle set aside for thy personal use. 'Tis in the west wing of the castle, just south of mine own chambers. I have had my servants place some equipment there, in case thou shouldst have need of it.");
                    say("Of course, thou mayst feel free to borrow anything in my castle, if thou shouldst need it.");
                    say("Lastly, any time thou dost need healing, do thou but ask me. If thou doth wish me to repeat all this later thou need but ask.");
                    add("Geoffrey", "shrines", "virtues", "Shrine of Compassion");
                }
                case "troubled times" -> {
                    say("The gargoyles art indeed the greatest threat our realm has ever known.");
                    say("We are fortunate indeed that fate hath brought thee here in our hour of need.");
                    add("gargoyles");
                }
                case "gargoyles" -> {
                    say("Perhaps thou canst drive these vile creatures back into the bowels of the earth from whence they came.");
                    say("All our efforts thus far have availed us naught.");
                }
                case "shrines" -> {
                    say("By now the gargoyles may have captured them all.");
                    say("Thou must hurry if thou wouldst foil their evil schemes...");
                    add("runes");
                }
                case "virtues" -> {
                    say("Stay strong in thy commitment to the eight virtues.");
                    say("It is our belief in them that sets us apart from the cruel invaders who would destroy all that we hold dear.");
                }
                case "Geoffrey" -> {
                    say("He is the Captain of the Guard.");
                }

                case "runes" -> {
                    say("Ask the leaders of each town to tell thee of that.");
                }
                case "Shrine of Compassion" -> {
                    say("Do thou ask Tholden.");
                    add("Tholden");
                }
                case "Tholden" -> {
                    say("He is my chancellor.");
                    add("chancellor");
                }
                case "chancellor" -> {
                    say("Aye, Tholden is my chancellor.");
                }

                case "stories" -> {
                    say("My favorite story is 'Hubert the Lion.'");
                    add("Hubert the Lion");
                }
                case "Hubert the Lion" -> {
                    say("I've known it by heart, ever since I heard it as a child.");
                    say("Hubert the Lion was haughty and vain, and especially proud of his elegant mane.");
                    say("But conceit of this sort is not proper at all, and Hubert the Lion was due for a fall.");
                }
                case "Mr. Nose" -> {
                    say("Who told thee of that nickname!?");
                    say("Well, I'd rather thou didst not call me that.");
                }
                case "thanks" -> {
                    say("'Tis I who should thank thee, Avatar, for all thou hast done for Britannia.");
                }
                case "Chuckles" -> {
                    say("Chuckles? Hast thou seen him? I do hope nothing hath happened to him, he hasn't been around lately...");
                }

                case "resurrect" -> {
                    for (var member : game.members) {
                        if (member.body == null) {
                            continue;
                        }
                        String error = game.combat.resurrect(member, true);
                        say(error == null ? member.name + " lives again!" : error);
                    }
                }
                case "heal" -> {
                    for (Npc member : game.members) {
                        if (member.hp <= 0) {
                            continue;
                        }
                        member.hp = member.strength;
                        member.scriptFlags.clear(7);
                        member.scriptFlags.clear(8);
                    }
                    say(game.members.stream().anyMatch(member -> member.body != null)
                            ? "I have healed the living. Bring me thy fallen companions' bodies for resurrection."
                            : "Lord British waves his hand, and your whole party is healed!");
                    add("thanks");
                }
                case "orb" -> {
                    say("You show Lord British the black stone.");
                    say("Hmmmm... I have such a stone, as thou may recall. I did not know that there were more such orbs.");
                    say("'Twill serve thee well in thy travels if thou dost learn to master its powers.");
                    say("To open a gate, use the stone, and carefully position it a few feet from thee.");
                    say("Thou wilt discover that the placement is the key. In the proper positions, the stone canst conjure gates to take thee to numerous destinations.");
                    state.setFlag(ASKED_LB_ABOUT_ORB);
                }
                case "Sherry" -> {
                    if (game.members.contains(game.npcs.get(6))) {
                        say("Please take good care of my little friend.");
                    } else {
                        say("Ah, thou hast heard of my little friend? Her name is Sherry, and I'm quite proud of her.");
                        say("I'm certain she is the only talking mouse in all of Britannia. Thou art welcome to see her, if thou dost wish. Thou canst find her wandering throughout the castle.");
                        say("She comes by my room every night, so I can tell her stories.");
                        add("stories", "book");
                    }
                }
                case "book" -> {
                    say("I collect rare books. There's one in particular I've been hunting for many years.");
                    say("It's called 'The Wizard of Oz.' Ever heard of it?");
                    ask(yes -> {
                        if (yes) {
                            say("I hath promised a great reward to whosoever shalt bring me a copy. If thou dost run across it in thy travels, I would greatly appreciate if thou couldst bring it here.");
                        } else {
                            say("Well, I hath promised a great reward to whosoever shalt bring me a copy.");
                        }
                        add("Wizard of Oz");
                    });
                }
                case "Wizard of Oz" -> {
                    var book = find(642, -1, 6);
                    if (book == null || state.flag(FOUND_OZ_BOOK)) {
                        say("I collect rare books.");
                    } else if (game.inventory.weight(game.avatar) + 10 * game.records.get(760).weight > game.inventory.capacity(game.avatar)) {
                        say("Thou art carrying too much for me to reward thee properly...Bring the book back later, when thou art less burdened.");
                        add(option);
                    } else {
                        say("Thou hath found a copy!");
                        say("Long hath I anticipated this moment...");
                        say("Not since my childhood have I read this wondrous story.");
                        say("Gingerly, he takes the tome. Here is your reward. He gives you some glowing gems.");
                        game.inventory.consumeOne(book);
                        for (int i = 0; i < 10; i++) {
                            var gem = new GameData.ObjectEntry(760, java.util.concurrent.ThreadLocalRandom.current().nextInt(11));
                            game.register(gem);
                            game.avatar.contain(gem, -1);
                        }
                        state.learn(FOUND_OZ_BOOK, 100);
                    }
                }
                case "tell Chuckles' secret" -> {
                    say("You break your promise to Chuckles and explain to Lord British that Chuckles usurped his power during his absence, hid Lucy's death from him and hid his association with Drudgeworth.");
                    say("Lord British looks incredulous.  Avatar, those are pretty serious accusations. How dost thou know of this, is there proof?");
                    if (find(797, -1, 53) != null) {
                        say("I have the proof in this leaflet right here, milord.");
                        say("Lord British reads the leaflet and furrows his brow. This is definitely not my handwriting but it its my stationary. Conspiring to keep this secret from me for all those years...");
                        say("..and wenching! Such lewd behavior is inappropriate for members of my royal court. That poor girl.");
                        say("He sighs. I must have a talk with Chuckles over this. What else shall you have me do, after all these years? And why now, bring it to my attention when we have more pressing matters such as the gargoyle invasion?");
                        say("Avatar, I knowest Honesty is one of the virtues and all..");
                        say("but really Avatar...");
                        say("..thou musn't tattle.");
                        state.setFlag(TATTLED_ON_CHUCKLES);
                    } else {
                        say("Well Avatar, where is it? Why are you wasting time with wild accusations while the gargoyles are running amok?");
                    }
                }
            }
        }
    }

    static final class Geoffrey extends Usecode.Session {

        Geoffrey(GameData game, Npc npc, int minute) {
            super(game, npc, minute);
            if (!game.npcs.get(148).met) {
                say("You see a tall, handsome man.");
                say("Thou hadst best speak to Lord British before aught else.");
            } else if (!npc.met) {
                say("You see a tall, handsome man.");
                say("I'm glad to see thee, Avatar. Perhaps thou canst prevail where others could not. I sent a party of ten to recapture the Shrine of Compassion from the gargoyles. Alas, they failed dismally.");
                say("The survivors are recuperating in the town of Cove. Thou wouldst do well to speak with them first. Mayhap they learned something which might aid thee.");
                say("I must confess I fear the worst. The gargoyles are such powerful foes, and they are spreading so fast...");
                say("Perhaps the end of the realm is nigh. Good luck, and my prayers go with thee.");
            } else {
                say("Best not waste time talking...");
                say("Who knows what acts of villainy the gargoyles are comitting even as we speak? I hope you've had a chance to visit Cove and speak with Gertan.");
            }
        }

        @Override
        void greet() {
            if (game.npcs.get(148).met) {
                super.greet();
            }
        }
    }

    static final class Nystul extends Usecode.Session {

        Nystul(GameData game, Npc npc, int minute) {
            super(game, npc, minute);
            if (state.flag(ASKED_NYSTUL_ABOUT_ORB)) {
                say("Hast thou gone to the Lycaeum and shown Mariah the book? 'Tis most important.");
                say("There is naught else I can help thee with at this time.");
                return;
            }
            say("You see a concerned looking mage.");
            say("Hail to thee Avatar, and well met. 'Twas I who learned of thy peril through my mystic arts, so that aid might be sent unto thee.");
            boolean iolo = nearby(1);
            if (iolo) {
                say("Iolo, I saw that thou didst find a book. Might I examine it?");
            } else {
                say("Avatar, I saw that Iolo didst find a book. Might I examine it?");
            }
            boolean book = find(Inventory.BOOK_OF_PROPHECIES, -1, -1) != null;
            if (book) {
                if (iolo) {
                    say("Certainly, milord. Perhaps thou canst make better sense of it than I. says Iolo.");
                }
                say("Strange... This has a picture on its cover of a gargoyle standing with one foot on the chest of a slain human. This is interesting. It's written in a language I know not.");
                say("Take it to Mariah at the Lycaeum, the finest scribe on the great Council of Wizards.  She has studied many languages, and perhaps she can decipher this book for thee.");
            } else if (iolo) {
                say("I no longer have the book, milord. replies Iolo");
                say("That is too bad. I had hoped thou might take it to Mariah and have her translate it.");
            } else {
                say("I no longer have the book, milord.");
                say("That is too bad. I had hoped thou might take it to Mariah and have her translate it.");
            }
            say("One more thing, Avatar... I noticed that thou didst arrive through a red gateway. Dost thou have the stone that opened the gate?");
            ask(yes -> {
                if (yes) {
                    say("From whence could it have come? The gargoyles, perhaps?");
                    say("Best ask Lord British about it. I believe he has some knowledge of such items.");
                } else {
                    say("Such items are quite rare. Indeed, the only one I have ever seen is that which Lord British himself possesses.");
                }
                if (book) {
                    state.setFlag(ASKED_NYSTUL_ABOUT_BOOK);
                }
                state.setFlag(ASKED_NYSTUL_ABOUT_ORB);
            });
        }
    }

    static final class Chuckles extends Usecode.Session {

        Chuckles(GameData game, Npc npc, int minute) {
            super(game, npc, minute);
            say("A carefree fellow in a ludicrous costume.");
            say("Ho eyo he hum, I've got a clue! It's important, and just for you!");
            add("name", "job", "clue", "bye");
            if (state.flag(READ_LEAFLET)) {
                add("Drudgeworth");
            }
            if (state.flag(HELP_DRUDGEWORTH) && !state.flag(CHUCKLES_SECRET) && !state.flag(CHUCKLES_WAITS)) {
                add("Lucy");
            }
            if (find(797, -1, 53) != null) {
                add("leaflet");
            }
        }

        @Override
        void respond(String option) {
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
                    state.setFlag(MR_NOSE);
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
                            state.setFlag(CHUCKLES_SECRET);
                        } else {
                            say("Chuckles throws himself at your feet. I beseech thee, what shall I do to convince you to not ruin mine life!?");
                            say("Be waiting at the Blue Boar tavern after midnight by the mirror and we shall discuss the details...");
                            state.setFlag(CHUCKLES_WAITS);
                        }
                        finish();
                    });
                }
            }
        }
    }

    static final class Sherry extends Usecode.Session {

        Sherry(GameData game, Npc npc, int minute) {
            super(game, npc, minute);
            say("A cute little mouse. Squeak, squeak, squeak!");
            if (game.members.contains(npc)) {
                if (state.flag(ASK_NOMAAN_ABOUT_RUNE) && !state.flag(GOT_VALOR_RUNE)) {
                    add("rune");
                }
                say("Travelling with you is fun! I hope we find some more cheese soon.");
                add("leave");
            } else if (nearby(4)) {
                say("Talking to a mouse? says Dupre. Methinks you're starting to imagine things...");
            } else {
                say("Squeak, squeak, squeak!");
            }
            add("name", "job", "bye", "squeak");
            if (!game.members.contains(npc)) {
                add("help");
            }
        }

        @Override
        void respond(String option) {
            switch (option) {
                case "name" -> {
                    say("I am Lord British's friend, Sherry.");
                    add("Lord British", "Sherry");
                }
                case "rune" -> {
                    var rune = state.nearby(game.avatar, Shapes.RUNE, 16).stream()
                            .filter(o -> o.frameIndex == 4 && !o.fixed).findFirst().orElse(null);
                    if (rune == null || game.worldMap != WorldMap.BRITANNIA) {
                        say("Take me near the mouse hole in Jhelom.");
                    } else {
                        game.collision.remove(rune);
                        game.place(rune, game.avatar.x, game.avatar.y, game.avatar.z);
                        game.collision.index(rune);
                        state.learn(GOT_VALOR_RUNE, 25);
                        say("Sherry lays the Rune of Valor at thy feet.");
                    }
                }
                case "squeak" -> {
                    say("Squeak squirk?");
                    add("squirk");
                }
                case "squirk" -> {
                    say("Squeeeeek!");
                    add("meow");
                }

                case "stories" -> {
                    say("He knows the one about Hubert the Lion by Heart!");
                    add("Hubert the Lion");
                }
                case "Hubert the Lion" -> {
                    say("That's my favorite story.");
                }
                case "Sherry" -> {
                    say("Pleased to meet you!");
                }

                case "kerchew" -> {
                    say("I wish people would clean up under their beds and cabinets...~");
                    say("Dust mice are no friends of mine!");
                }
                case "meow" -> {
                    say("Eeeeek!");
                    finish();
                }
                case "Lord British" -> {
                    if (game.members.contains(speaker)) {
                        say("He used to read me bedtime stories every night.");
                    } else {
                        say("He reads me bedtime stories every night.");
                    }
                    add("stories");
                }
                case "job" -> {
                    if (game.members.contains(speaker)) {
                        say("Kerchew!!");
                    } else {
                        say("I can slip through openings that are too small for you to fit through!");
                    }
                    add("kerchew");
                }
                case "help" -> {
                    say("Give me some cheese and ask me again.");
                    add("cheese");
                }
                case "cheese" -> {
                    say("Do you have any cheese?");
                    ask(this::offerCheese);
                }
                case "join" -> {
                    say("I can help you! Do you want me to come with you?");
                    ask(yes -> {
                        if (!yes) {
                            say("Ok.");
                        } else if (game.members.size() >= 8) {
                            say("With that many people I'd get trampled!");
                            add("join");
                        } else {
                            say(game.simulation.recruit(speaker));
                            finish();
                        }
                    });
                }
                case "leave" -> {
                    say("Oh, does this mean you want me to go home now?");
                    ask(yes -> {
                        if (yes) {
                            game.simulation.dismiss(speaker);
                            say("All right. Now I can hear my bedtime stories again! I'll leave my stuff with you in case you need it.");
                            finish();
                        } else {
                            say("Okay.");
                        }
                    });
                }
            }
        }

        private void offerCheese(boolean yes) {
            if (!yes) {
                say("Oh, that's too bad.");
                return;
            }
            for (int frame : new int[]{27, 26, 28}) {
                var cheese = find(Shapes.FOOD, frame, -1);
                if (cheese == null) {
                    continue;
                }
                say("Can I have some?");
                ask(give -> {
                    if (give) {
                        game.inventory.consumeOne(cheese);
                        say("Thank you very much!");
                        add("join");
                    } else {
                        say("Well, you're no fun.");
                    }
                });
                return;
            }
            say("I don't smell any cheese!");
        }
    }

    static final class Maldric extends Usecode.Session {

        Maldric(GameData game, Npc npc, int minute) {
            super(game, npc, minute);
            if (npc.met) {
                say("Hey, my old buddy Avatar! Good to see you again.");
            } else {
                say("A bare chested, muscular man, his body gleaming with sweat.");
                say("He pulls a napkin from his belt and mops at his brow. Now, what were you saying?");
                say("Wait a minute, he interrupts, I recognize you...You're the Avatar! I've always wanted to meet you.");
                say("You're the greatest hero in all the land.");
                add("Avatar");
            }
            add("name", "job", "bye");
        }

        @Override
        void respond(String option) {
            switch (option) {
                case "name" -> {
                    say("Maldric, I am. Once Maldric the boar hunter, now Maldric the cook.");
                    add("boar");
                }
                case "boar" -> {
                    say("Aye, I used to live in the forest and hunt wild boars.");
                    say("But one day I presented a roast boar as a gift to his majesty, and he liked it so much he hired me as his cook.");
                    add("forest", "majesty", "cook", "roast");
                }
                case "forest" -> {
                    say("Those were good times. But I'm happy here.");
                }
                case "job" -> {
                    say("I cook for all those who live in the castle, and for any guests who dine with Lord British as well.");
                    say("'Tis sastisfying work, yet at times I wish I could travel with one such as you...");
                    add("cook", "castle", "guests", "travel");
                }
                case "majesty" -> {
                    say("Yes, Lord British himself.");
                    add("Lord British");
                }
                case "roast" -> {
                    say("The secret is in the spices. It's an old family recipe.");
                    add("recipe");
                }

                case "cook" -> {
                    say("I like having a job where I can make people happy.");
                }

                case "guests" -> {
                    say("Lord British has many friends.");
                }
                case "travel" -> {
                    say("I shouldn't even speak of such things.");
                    say("After all, you are the Avatar, and I but a lowly cook. Please forgive me.");
                }
                case "fireplace" -> {
                    say("There's fire enough in my kitchen, but 'tis no place for romance. I shouldn't even speak of such things.");
                    say("After all, you are the Avatar, and I but a lowly cook. Please forgive me.");
                }
                case "Lord British" -> {
                    say("He's a good man. Likes plenty of pepper in his stew.");
                    add("pepper");
                }
                case "pepper" -> {
                    say("Spice puts some variety in life, is what I always say.");
                    add("spice");
                }

                case "Avatar" -> {
                    say("I've heard about all of your adventures. I wish I were a warrior too, and not just a cook!");
                }

                case "recipe" -> {
                    say("I'll never tell.");
                }
                case "castle" -> {
                    say("A fancier home than any of my family ever lived in. Yet I still miss my simple hut in the forest.");
                }
                case "spice" -> {
                    say("Yes indeed.");
                }
            }
        }
    }
}
