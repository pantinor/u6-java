package ultima6;

import java.util.HashMap;
import java.util.Map;
import ultima6.GameData.ObjectEntry;
import ultima6.NpcLoader.Npc;
import static ultima6.Usecode.*;
import static ultima6.UsecodeItems.Virtue.*;

/**
 * Shared conversation vocabulary and local leads. Quest effects run only on a
 * selected topic.
 */
final class Towns extends Usecode.Session {

    private record Town(String name, String news) {

    }
    private static final Map<Integer, Town> HOMES = new HashMap<>();

    private static void town(String name, String news, int... residents) {
        Town town = new Town(name, news);
        for (int id : residents) {
            if (HOMES.put(id, town) != null) {
                throw new IllegalStateException("Duplicate resident " + id);
            }
        }
    }

    static {
        town("Britain", "Ask Kenneth at the Conservatory about Compassion. Tholden can tell thee who keeps the rune.",
                17, 22, 23, 25, 26, 28, 29, 31, 32, 33, 34, 36, 38, 40, 41, 42, 46, 47, 51, 52, 62);
        town("Yew", "Lenora presides over the court. Seek the Rune of Justice in a place where even a judge must sit.",
                15, 16, 18, 19, 20, 21, 50, 102, 116, 245, 251);
        town("Jhelom", "Ask Culham or Zellivan about the rune. The smallest member of thy company may prove the bravest.",
                58, 59, 60, 61, 63, 65, 66, 67, 68, 69, 70);
        town("Minoc", "The artisans keep the Rune of Sacrifice. Selganor admits new members and Tara knows the mantra.",
                88, 89, 90, 91, 92, 93, 94, 95, 96, 97);
        town("Moonglow", "Aganar once kept the Rune of Honesty. Ask Penumbra what became of its keeper.",
                150, 151, 152, 153, 154, 155, 156, 157, 158, 159);
        town("Trinsic", "Lord Whitsaber knows the mantra. Look upon the pedestal in town for the Rune of Honor.",
                80, 81, 82, 83, 84, 85, 86);
        town("New Magincia", "Antonio has a question for any who seek Humility. Speak with the shepherds before answering.",
                130, 133, 134, 135, 136, 137);
        town("Skara Brae", "Seek the book of Spirituality among the books in town. Search the chest for the rune.",
                75, 76, 101, 140, 141, 142, 143, 144, 145, 146, 147);
        town("Cove", "Our wounded came from the Shrine of Compassion. Ask Gertan what happened there.",
                71, 72, 73, 74, 77, 79);
        town("Empath Abbey", "The monks tend the Flame of Love. The vines and hives here keep us busy through harvest.",
                11, 12, 13, 14, 106, 108, 112, 114);
        town("Paws", "Marissa can sew a balloon bag. Mortude supplies rope and Michelle in Minoc makes baskets.",
                115, 117, 118, 119, 120, 121, 122, 123, 124, 125, 126, 127);
        town("Serpent's Hold", "Ask Koranada about the Order of the Silver Serpent and Loubet about fencing.",
                233, 234, 235, 236, 237, 238, 239, 240, 241, 242);
        town("Buccaneer's Den", "Homer knows the old crew of Captain Hawkins. Even a torn piece of a chart has value here.",
                220, 222, 224, 225, 226, 227, 228, 229, 230);
        town("the gargoyle lands", "Seek Valkadesh before approaching Draxinusom. Naxatilor can explain the Codex.",
                180, 182, 183, 184, 185, 186, 187, 188, 189, 190, 192, 193, 197);
        town("the caravan", "Zoltan leads the caravan. Arturos may remember a pirate's map.", 44, 45, 49, 53, 54, 56);
        town("the party", "If a shrine is still sealed, use its rune on the field and speak the mantra.",
                1, 3, 4, 5, 7, 8, 9, 27, 87, 138, 191, 221, 223, 232);
        town("Britannia", "The shrines are sealed. Each town guards the secret of a different virtue.",
                64, 98, 99, 100, 103, 104, 105, 107, 109, 110, 111, 113, 128, 131, 149, 160, 161, 162, 181,
                208, 287, 354, 355);
    }

    private final Map<String, Runnable> answers = new HashMap<>();

    static Session speak(GameData game, Npc npc, int minute) {
        Town home = HOMES.get(npc.id);
        if (home == null || !npc.used || npc.hp <= 0) {
            return null;
        }
        return new Towns(game, npc, minute, home);
    }

    private Towns(GameData game, Npc npc, int minute, Town home) {
        super(game, npc, minute);
        if (npc.id == 146 && !state.flag(LEARNED_SEANCE)) {
            say("The ghost moves his lips. No sound reaches thee.");
            return;
        }
        if (npc.id == 190 && (!state.flag(READ_GARGISH_SCROLL) || !state.flag(SUBMITTED_TO_DRAXINUSOM))) {
            game.combat.provoke(npc);
            say("The weaponsmith raises his weapon and attacks!");
            return;
        }
        if ((npc.id == 187 && !state.flag(WEARING_AMULET_SUBMISSION)
                || npc.id == 189 && !state.flag(READ_GARGISH_SCROLL)) && !game.combat.peacefulGargoyles()) {
            for (var nearby : state.nearby(npc, 883, 30)) {
                if (nearby instanceof Npc worker) {
                    game.combat.provoke(worker);
                }
            }
            say("The farmer calls for help!");
            return;
        }
        if (npc.map == WorldMap.GARGOYLE.id && npc.id != 191 && npc.id != 197 && !state.flag(READ_GARGISH_SCROLL)) {
            say("The words are unfamiliar. Perhaps Captain Johne knows this tongue.");
            return;
        }
        say(npc.met ? "Welcome back, " + game.avatar.name + "." : "Good " + time + ", traveller.");
        topic("name", "I am " + speakerName() + ".");
        topic("job", job(npc.id, home));
        topic("news", home.news);
        if (game.simulation.eligible(npc)) {
            topic("join", () -> say(game.simulation.recruit(npc)));
        }
        if (game.members.contains(npc)) {
            topic("leave", () -> {
                game.simulation.dismiss(npc);
                say("Farewell, " + game.avatar.name + ".");
            });
        }
        quests(npc.id);
        services(npc.id);
        add("bye");
    }

    private void topic(String name, String response) {
        topic(name, () -> say(response));
    }

    private void topic(String name, Runnable response) {
        answers.put(name, response);
        add(name);
    }

    @Override
    void respond(String option) {
        answers.get(option).run();
    }

    private String job(int id, Town home) {
        return switch (id) {
            case 1 ->
                "I make bows and play the lute. Gwenno knows the old songs better than I.";
            case 3 ->
                "I scout the road ahead. In the woods keep an eye out for wisps.";
            case 4 ->
                "I guard our company. A knight should know his way around a tavern, too.";
            case 5, 42, 79, 86, 89, 108, 143, 155, 183 ->
                "I tend the sick and dress the wounds of travellers.";
            case 8 ->
                "I work with small tools. Bring me a board of yew and I can make panpipes.";
            case 9, 41, 135, 137, 187, 189 ->
                "I tend the land and the animals that feed our people.";
            case 17 ->
                "I train birds for the hunt. A falcon sees the world quite differently from a man.";
            case 18 ->
                "I hear cases and pass judgment in the court of Yew.";
            case 19 ->
                "I guard the prisoners. Only Lenora can authorize a visit.";
            case 21 ->
                "I was a provider once. Now a locked door stands between me and my children.";
            case 36, 68, 83, 85, 93, 190, 242 ->
                "I work metal for the fighters who defend us.";
            case 25, 61, 96, 126, 140, 220 ->
                "I keep rooms for weary travellers.";
            case 27, 44, 45, 49, 53, 54 ->
                "We take our trade and our stories from town to town.";
            case 29, 117, 119, 120, 133, 245 ->
                "Cloth is my trade, from the first thread to the final stitch.";
            case 31 ->
                "I count the hours and sound the bell.";
            case 32 ->
                "At the mint I weigh the gold before it becomes coin.";
            case 34 ->
                "I look after horses. Smith has rather a lot to say for one.";
            case 38, 103, 122, 130, 229 ->
                "I deal in provisions for travellers.";
            case 50 ->
                "I carry messages between the court and the crown.";
            case 52, 115, 121, 124, 125, 185, 241 ->
                "I keep the tables supplied with food.";
            case 56, 100, 150 ->
                "I read fortunes. What question troubles thee?";
            case 63, 72, 80, 127, 154 ->
                "I pour drinks and listen to the stories that follow.";
            case 66, 87, 104, 227, 234 ->
                "I collect songs. A tune can carry a tale farther than any horse.";
            case 69, 81, 134, 156 ->
                "The people of " + home.name + " have entrusted me with their affairs.";
            case 74, 102, 141, 153, 158, 159, 162 ->
                "I study the workings of magic and the knowledge preserved in books.";
            case 75 ->
                "I write verses. Since my father's death the words have come slowly.";
            case 76 ->
                "I take the census. I know most of the households in these parts.";
            case 88 ->
                "I oversee admission to the artisans' guild.";
            case 90 ->
                "I weave baskets, from small hampers to baskets big enough to carry a party.";
            case 91 ->
                "I run the sawmill. A good board begins with a straight log.";
            case 92, 151, 188 ->
                "I shape glass. A small flaw can spoil the finest lens.";
            case 95 ->
                "I make clocks. A steady pulse is the secret.";
            case 107, 111 ->
                "We care for a great treasure in our cellar.";
            case 110 ->
                "I learned the gargoyle tongue below Hythloth.";
            case 113 ->
                "I am a horse. I also give remarkably good advice, usually a little late.";
            case 116 ->
                "I cut yew logs for the sawmill.";
            case 118 ->
                "I twist rope strong enough to hold a balloon basket.";
            case 128 ->
                "I know what it takes to enter the thieves' guild.";
            case 146 ->
                "I am the restless spirit of Marney's father.";
            case 180 ->
                "I bear responsibility for the fate of my people.";
            case 182, 192, 197 ->
                "I preserve the knowledge of our people.";
            case 191 ->
                "I can guide thee to my father, Valkadesh.";
            case 222, 224, 226, 238, 251 ->
                "I sailed with men who knew Captain Hawkins.";
            case 235 ->
                "I lead the Order of the Silver Serpent.";
            case 236 ->
                "I teach the use of the foil.";
            case 7, 138, 237, 239 ->
                "I train for battle and keep my weapons close.";
            case 11 ->
                "I keep the beat for the other musicians at the abbey.";
            case 12 ->
                "A torn sleeve or a ripped hem? I can put my needle to either.";
            case 13 ->
                "I dig graves. Hard work, and never a shortage of it.";
            case 14 ->
                "I came here from Trinsic to serve at the abbey.";
            case 15 ->
                "I hear the prisoners' stories. Ask Pridgarm about Drudgeworth.";
            case 20 ->
                "I practise the discipline of the sword.";
            case 22 ->
                "I know the work of a bowyer. Iolo's bows are among the best.";
            case 23 ->
                "Anya and I run the Blue Boar. Our daughter studies at the Conservatory.";
            case 28 ->
                "I wait for news of Artegal. I fear the worst.";
            case 40 ->
                "The shipwright points towards the harbour.";
            case 46 ->
                "I know my way through the sewers. Mind the rats!";
            case 47 ->
                "When I should be working, I find myself dreaming of the castle.";
            case 59, 65, 67 ->
                "I keep company with the fighters of Jhelom at the Sword and Keg.";
            case 60, 221, 223, 232 ->
                "I make my living at sea. A good crew is worth more than gold.";
            case 70 ->
                "I once sailed with Hawkins. Ask Homer what became of his treasure.";
            case 71 ->
                "I am recovering from the fighting at the shrine.";
            case 77 ->
                "I tend the Temple of Virtue here in Cove.";
            case 84 ->
                "I put on a show for the people of Trinsic.";
            case 97 ->
                "I remember the story of the balloonist. Ask Michelle about his basket.";
            case 98 ->
                "The dog sits up and offers a paw.";
            case 101 ->
                "I carry news for Rinaldo. We need help with the death of Quenton.";
            case 109 ->
                "I know where Mama and Papa keep the cube.";
            case 114 ->
                "I keep bees among the vines.";
            case 123 ->
                "I help my family entertain the travellers who pass through Paws.";
            case 142 ->
                "I work with my hands for the people of Skara Brae.";
            case 144 ->
                "I tend a garden of roses.";
            case 147 ->
                "I watch the road after dark. I saw a visitor the night Quenton died.";
            case 157 ->
                "I work wood. Aaron in Minoc can saw a fine board for thee.";
            case 181 ->
                "I live apart from my people. There is much thou hast yet to learn of them.";
            case 184 ->
                "I guard the passage to a place of knowledge.";
            case 186 ->
                "I craft useful things for our people.";
            case 193 ->
                "I charm serpents with the sound of my horn.";
            case 354 ->
                "I keep watch. Trouble travels fast on these roads.";
            case 233 ->
                "I tend the Flame of Courage.";
            case 240 ->
                "Ask me of Seggallion, if thou hast seen him.";
            case 355 ->
                "I count the days until this cell opens.";
            default ->
                "I have news of " + home.name + " if thou hast time to listen.";
        };
    }

    private void mantra(UsecodeItems.Virtue virtue, int xp) {
        topic("mantra", () -> {
            if (virtue == Honesty && !state.flag(virtue.learned)) {
                say("A reading costs five gold. Shall I seek the word of Honesty?");
                ask(yes -> {
                    if (!yes) {
                        say("Then I shall put away the cards.");
                    } else if (pay(5)) {
                        teach(virtue, xp);
                    }
                });
            } else {
                teach(virtue, xp);
            }
        });
    }

    private void teach(UsecodeItems.Virtue virtue, int xp) {
        state.learn(virtue.learned, xp);
        say("At the Shrine of " + virtue.title + ", speak the word " + virtue.mantra + ".");
    }

    private void quests(int id) {
        switch (id) {
            case 13 ->
                topic("shovel", () -> {
                    var shovel = find(625, -1, -1);
                    if (state.flag(GAVE_MOLE_SHOVEL)) {
                        say("My new shovel serves me well.");
                    } else if (shovel == null) {
                        say("I could use a shovel.");
                    } else {
                        say("May I have thy shovel?");
                        ask(yes -> {
                            if (!yes) {
                                say("I understand.");
                            } else {
                                game.inventory.consumeOne(shovel);
                                state.setFlag(GAVE_MOLE_SHOVEL);
                                state.karma(1);
                                say("Thank thee. Thou hast made my work easier.");
                            }
                        });
                    }
                });
            case 23 -> {
                if (state.flag(ASKEDARIANAABOUTRUNE)) {
                    topic("rune", () -> {
                        state.setFlag(ASKED_PARENTS_PERMISSION);
                        say("Ariana may lend thee the rune. Tell her she has my permission.");
                    });
                }
            }
            case 18 -> {
                mantra(Justice, 15);
                topic("rune", "Search the court's privy. Even the proud must sit there.");
                topic("Boskin", () -> {
                    if (state.flag(GOT_BOSKIN_CELL_KEY) || state.flag(LENORA_GAVE_LETTER)) {
                        say("I have already authorized thy visit.");
                    } else if (!state.flag(ASKEDABOUTPERMISSION)) {
                        say("Consult Pridgarm about the rules of the jail.");
                    } else if (give(797, 3, 52)) {
                        state.setFlag(LENORA_GAVE_LETTER);
                        say("Show this letter to Pridgarm.");
                    }
                });
                topic("Quenton", () -> {
                    state.setFlag(ASKED_LENORA_ABOUT_MURDER);
                    say("Take thy findings to Rinaldo.");
                });
            }
            case 19 ->
                topic("Boskin", () -> {
                    var letter = find(797, -1, 52);
                    if (state.flag(GOT_BOSKIN_CELL_KEY)) {
                        say("Thou hast the key already.");
                    } else if (letter == null) {
                        state.setFlag(ASKEDABOUTPERMISSION);
                        say("Bring written permission from Lenora.");
                    } else if (give(641, 18, 45)) {
                        game.inventory.consumeOne(letter);
                        state.setFlag(GOT_BOSKIN_CELL_KEY);
                        say("This key opens Boskin's cell.");
                    }
                });
            case 21 ->
                topic("family", () -> {
                    state.setFlag(BOSKINCHILDREN);
                    say("My children went hungry while I sat here. Tell Lenora.");
                });
            case 63, 69 -> {
                if (id == 63) {
                    mantra(Valor, 25);
                }
                topic("rune", () -> {
                    state.setFlag(ASK_NOMAAN_ABOUT_RUNE);
                    say("Nomaan heard something scratching behind the wall of the tavern.");
                });
            }
            case 68 ->
                topic("rune", () -> {
                    if (state.flag(ASK_NOMAAN_ABOUT_RUNE)) {
                        state.setFlag(LEARNED_ABOUT_SHERRY);
                        say("A rat dragged it into a hole. Bring Sherry from the castle and ask her here.");
                    } else {
                        say("Ask Culham what was lost at the tavern.");
                    }
                });
            case 81 -> {
                mantra(Honor, 15);
                if (state.flag(TALKEDTOHOMERABOUTMAP)) {
                    topic("pirate", () -> {
                        state.setFlag(LEARNED_WHITSABERS_SECRET);
                        say("Wilt thou keep my former life a secret?");
                        ask(yes -> {
                            if (!yes) {
                                say("Then we have nothing further to discuss.");
                            } else {
                                state.setFlag(KEEP_WHITSABERS_SECRET);
                                mapPiece(1, null, 0);
                                if (state.mapPiecesGiven.get(1)) {
                                    state.setFlag(WHITSABER_GAVE_MAP);
                                }
                            }
                        });
                    });
                }
                topic("rune", "Take the rune from the pedestal here in Trinsic. Use it at the Shrine of Honor.");
            }
            case 89 ->
                mantra(Sacrifice, 25);
            case 87 ->
                topic("Stones", () -> {
                    state.setFlag(LEARNED_STONES);
                    say("Gwenno teaches thee the tune the guild requires. Play it for Selganor on a set of panpipes.");
                });
            case 88 -> {
                topic("rune", () -> {
                    state.setFlag(ASKED_SELGANOR_ABOUT_RUNE);
                    say("Only a guild member may carry it. Bring panpipes and learn Stones from Gwenno.");
                });
                topic("guild", () -> {
                    if (state.flag(SELGANOR_GAVE_RUNE) || state.flag(Sacrifice.freed)) {
                        say("Welcome back, fellow artisan.");
                    } else if (find(1165, -1, -1) == null) {
                        say("Buy a log from Ben in Yew. Have Aaron saw it and Julia carve the pipes.");
                    } else if (!state.flag(LEARNED_STONES)) {
                        say("Ask Gwenno to teach thee Stones.");
                    } else {
                        say("Wilt thou play Stones to join our guild?");
                        ask(yes -> {
                            if (!yes) {
                                say("Return when thou art ready.");
                            } else if (find(1165, -1, -1) == null) {
                                say("Where are thy pipes?");
                            } else if (give(Shapes.RUNE, Sacrifice.rune, 8)) {
                                state.setFlag(JOINED_ARTISANS_GUILD);
                                state.learn(SELGANOR_GAVE_RUNE, 50);
                                say("The guild welcomes thee. Take the Rune of Sacrifice.");
                            }
                        });
                    }
                });
            }
            case 134 ->
                topic("rune", () -> {
                    if (state.humilityAwarded || state.flag(Humility.freed)) {
                        say("The rune is already in thy care.");
                        return;
                    }
                    finish();
                    say("Who among us best exemplifies Humility?");
                    topic("Antonio", "I fear my tricks have dazzled thee.");
                    topic("Aurendir", "Ask the shepherds about their neighbours and try again.");
                    topic("Conor", () -> {
                        if (give(Shapes.RUNE, Humility.rune, 8)) {
                            state.humilityAwarded = true;
                            say("Well judged. Take the Rune of Humility.");
                        }
                    });
                    add("bye");
                });
            case 135, 136 -> {
                mantra(Humility, id == 135 ? 10 : 15);
                topic("humility", id == 135 ? "Conor would never boast about his kindness." : "I am only a shepherd.");
            }
            case 156 ->
                topic("rune", () -> {
                    state.setFlag(ASK_ABOUT_BEYVIN);
                    say("I entrusted the rune to Beyvin. Ask Penumbra about him.");
                });
            case 150 -> {
                mantra(Honesty, 30);
                if (state.flag(ASK_ABOUT_BEYVIN)) {
                    topic("Beyvin", "Beyvin was buried with the rune. Seek his tomb below Moonglow.");
                }
            }
            case 159 ->
                topic("shrine", () -> {
                    state.setFlag(ASK_THARIAND_ABOUT_SHRINE);
                    say("Ask Thariand about the shrine.");
                });
            case 158 ->
                topic("shrine", () -> {
                    state.setFlag(LEARNED_ABOUT_NICODEMUS);
                    say("Nicodemus knows more of magic than anyone in Yew.");
                });
            case 28 ->
                topic("Artegal", () -> {
                    state.setFlag(ASKED_LAZEENA_ABOUT_ARTAGEL);
                    say(state.flag(ARTAGEL_IS_ALIVE) ? "Alive in Cove! I had given up hope." : "Please look among the wounded at Cove.");
                });
            case 71 ->
                topic("Lazeena", () -> {
                    state.learn(ARTAGEL_IS_ALIVE, 10);
                    say("Tell Lazeena I survived the battle.");
                });
            case 75, 76, 101, 140, 141, 143, 146, 147, 50 ->
                murder(id);
            case 107, 109, 110, 111, 151, 153, 180, 181, 182, 188, 191, 192, 197 ->
                codex(id);
            case 90, 97, 162 ->
                topic("balloon", () -> {
                    state.setFlag(LEARNED_ABOUT_BALLOONIST);
                    say("Search the catacombs beneath Sutek's castle for the balloonist's plans.");
                });
            case 226 ->
                topic("Captain Johne", () -> {
                    state.setFlag(LEARNED_OF_CAPT_JOHNE);
                    state.setFlag(LEARNED_ABOUT_HYTHLOTH);
                    say("Seek Captain Johne in Hythloth. He can help thee understand the gargoyles.");
                });
            case 222 -> {
                topic("map", () -> {
                    state.setFlag(TALKEDTOHOMERABOUTMAP);
                    if (!state.flag(GAVE_HOMER_STORMCLOAK)) {
                        say("Bring me a storm cloak, then show me the eight pieces of Hawkins' chart.");
                        return;
                    }
                    for (int i = 0; i < 8; i++) {
                        if (find(1144, i, -1) == null) {
                            say("Thou art missing piece " + (i + 1) + ".");
                            return;
                        }
                    }
                    mapPiece(8, null, 0);
                });
                topic("cloak", () -> {
                    var cloak = find(1247, -1, -1);
                    if (state.flag(GAVE_HOMER_STORMCLOAK)) {
                        say("The cloak serves me well.");
                    } else if (cloak == null) {
                        state.setFlag(FIND_STORMCLOAK);
                        say("Bring me a storm cloak.");
                    } else {
                        say("Give Homer the storm cloak?");
                        ask(yes -> {
                            if (!yes) {
                                say("Keep it then.");
                            } else {
                                game.inventory.consumeOne(cloak);
                                state.setFlag(GAVE_HOMER_STORMCLOAK);
                                say("Show me thy chart.");
                            }
                        });
                    }
                });
            }
            case 53 ->
                topic("map", () -> {
                    say("Buy my piece of the chart for 100 gold?");
                    ask(yes -> {
                        if (yes) {
                            mapPiece(2, null, 100);
                        } else {
                            say("Come back if thou changest thy mind.");
                        }
                    });
                });
            case 103, 238 ->
                topic("map", () -> {
                    var price = find(id == 103 ? Shapes.FOOD : 663, -1, -1);
                    if (price == null) {
                        say(id == 103 ? "Bring me food for my chart." : "Bring a magic shield in exchange.");
                    } else {
                        say(id == 103 ? "Trade food for the chart?" : "Trade the magic shield for the chart?");
                        ask(yes -> {
                            if (yes) {
                                mapPiece(id == 103 ? 4 : 5, price, 0);
                            } else if (id == 103) {
                                say("Please! Just a little food for the map?");
                                ask(again -> {
                                    if (again) {
                                        mapPiece(4, price, 0);
                                    } else {
                                        state.karma(-10);
                                        game.combat.provoke(speaker);
                                        say("Ybarra lunges at thee, screaming for food!");
                                        finish();
                                    }
                                });
                            } else {
                                say("No deal.");
                            }
                        });
                    }
                });
            case 235 ->
                topic("Order", () -> {
                    if (state.flag(JOINED_OSS)) {
                        say("Welcome, fellow member of the Order.");
                    } else if (find(663, 3, -1) == null) {
                        state.setFlag(ASK_JOIN_OSS);
                        state.setFlag(MAKE_SERPENT_SHIELD);
                        say("Present a serpent shield to enter the Order. Ask Gherick to forge one.");
                    } else {
                        state.setFlag(JOINED_OSS);
                        say("I welcome thee into the Order of the Silver Serpent.");
                    }
                });
            case 242 ->
                topic("shield", () -> {
                    if (!state.flag(MAKE_SERPENT_SHIELD)) {
                        say("Speak to Koranada first.");
                    } else if (state.flag(JOINED_OSS) || find(663, 3, -1) != null) {
                        say("Thy shield already bears our serpent.");
                    } else {
                        var shield = find(545, -1, -1);
                        var nugget = find(645, -1, -1);
                        var gem = find(760, -1, -1);
                        if (shield == null || nugget == null || gem == null) {
                            say("Bring a heater shield, a gold nugget and a gem.");
                        } else {
                            say("Forge thy heater shield with the gold and gem?");
                            ask(yes -> {
                                if (!yes) {
                                    say("Another day.");
                                } else {
                                    new ItemInteraction(game).change(shield, 663, 3);
                                    game.inventory.consumeOne(nugget);
                                    game.inventory.consumeOne(gem);
                                    say("Present the serpent shield to Koranada.");
                                }
                            });
                        }
                    }
                });
            case 236 ->
                topic("lesson", () -> {
                    if (state.flag(TRAINED_WITH_LOUBET)) {
                        say("Practise the lesson I taught thee.");
                    } else {
                        say("One lesson in fencing costs seventy gold. Shall we begin?");
                        ask(yes -> {
                            if (!yes) {
                                say("Until next time.");
                            } else if (pay(70)) {
                                if (game.avatar.dexterity < 30) {
                                    game.avatar.dexterity++;
                                }
                                if (game.avatar.combat < 30) {
                                    game.avatar.combat++;
                                }
                                state.setFlag(TRAINED_WITH_LOUBET);
                                say("A lighter step and a surer hand. Well done!");
                            }
                        });
                    }
                });
            case 113 ->
                topic("clue", "A sandalwood box would have been useful on thy last adventure.");
        }
    }

    private void mapPiece(int frame, ObjectEntry payment, int price) {
        if (state.mapPiecesGiven.get(frame) || find(1144, frame, -1) != null) {
            say("Thou hast already received that piece.");
            return;
        }
        var original = game.inventory.find(speaker, 1144, frame, -1);
        if (trade(payment, price, new ObjectEntry(1144, frame), 0)) {
            if (original != null) {
                state.remove(original);
            }
            state.mapPiecesGiven.set(frame);
            say("Take piece " + (frame + 1) + " of the chart.");
        }
    }

    private void murder(int id) {
        switch (id) {
            case 140 ->
                topic("ghost", () -> {
                    state.setFlag(LEARNED_ABOUT_QUENTON);
                    say("Quenton haunts Skara Brae. Dezana may know why.");
                });
            case 143 ->
                topic("Quenton", () -> {
                    state.setFlag(QUENTON_START);
                    state.setFlag(LEARNED_ABOUT_SEANCE);
                    say("Ask Horance how to speak with the dead. Marney deserves the truth about her father.");
                });
            case 141 ->
                topic("seance", () -> {
                    if (!state.flag(LEARNED_ABOUT_SEANCE)) {
                        say("Talk to Dezana about the spirit here.");
                    } else if (state.flag(LEARNED_SEANCE)) {
                        say("Seek Quenton's spirit.");
                    } else {
                        say("I can teach thee to address a spirit for 150 gold. Agreed?");
                        ask(yes -> {
                            if (!yes) {
                                say("Another time.");
                            } else if (pay(150)) {
                                state.setFlag(LEARNED_SEANCE);
                                say("Thou canst now speak to Quenton.");
                            }
                        });
                    }
                });
            case 146 ->
                topic("murder", () -> {
                    state.setFlag(SEANCE_QUENTON);
                    state.learn(LEARNED_MICHAEL_NAME, 25);
                    say("Michael came to collect my debt. Protect Marney from him!");
                });
            case 147 ->
                topic("ghost", () -> {
                    state.setFlag(STIVIUS_SAW_MICHAEL);
                    say("Michael was here the night Quenton died. Tell Rinaldo.");
                });
            case 50 ->
                topic("murder", () -> {
                    if (state.flag(MARNEY_SAVED)) {
                        state.learn(QUENTON_MURDER_SOLVED, 100);
                        say("Thy evidence cleared the innocent and saved Marney.");
                    } else if (state.flag(FAILED_QUENTON_QUEST) || state.flag(MARNEY_GONE)) {
                        say("The ship has sailed.");
                    } else if (state.flag(STIVIUS_SAW_MICHAEL) || state.flag(LEARNED_MICHAEL_NAME)) {
                        state.setFlag(STARTED_INVESTIGATION);
                        say("Find written proof of Michael's threat before he sails with Marney at nine tonight.");
                    } else {
                        say("I need a witness. Ask Stivius what he saw.");
                    }
                });
            case 76 ->
                topic("debt", () -> {
                    if (!state.flag(STARTED_INVESTIGATION) || state.flag(FAILED_QUENTON_QUEST) || state.flag(MARNEY_SAVED)) {
                        say("My accounts are private.");
                    } else {
                        state.setFlag(MICHAEL_PISSED);
                        say("Michael hurries away, leaving his papers behind.");
                        if (!state.letterRecovered && find(797, -1, 62) == null) {
                            state.letterRecovered = give(797, 0, 62);
                        }
                    }
                });
            case 75 ->
                topic("father", state.flag(MARNEY_SAVED) ? "Thank thee for saving me."
                        : "I could never believe Michael did it without seeing proof.");
            case 101 ->
                topic("Rinaldo", "Take any evidence of Quenton's murder to Rinaldo in Yew.");
        }
    }

    private void codex(int id) {
        switch (id) {
            case 110 ->
                topic("Gargish", () -> {
                    if (!state.flag(READ_GARGISH_SCROLL) && find(797, -1, 54) == null && !give(797, 1, 54)) {
                        return;
                    }
                    state.setFlag(MET_CAPTAIN_JOHNE);
                    say("Read the scroll to learn Gargish. Seek Beh Lem across the passage.");
                });
            case 191, 181 ->
                topic("Valkadesh", "Speak to Valkadesh about submission. Captain Johne can teach thee our language.");
            case 197 ->
                topic("submission", () -> {
                    if (!state.flag(READ_GARGISH_SCROLL)) {
                        say("Learn our language from Captain Johne first.");
                    } else {
                        state.setFlag(ASK_TO_SUBMIT);
                        say("Offer thy submission to Draxinusom. He will give thee the amulet.");
                    }
                });
            case 180 ->
                topic("submit", () -> {
                    if (!state.flag(ASK_TO_SUBMIT)) {
                        say("Speak with Valkadesh first.");
                    } else if (state.flag(SUBMITTED_TO_DRAXINUSOM)) {
                        say("Go in peace to Naxatilor.");
                    } else {
                        say("Wilt thou wear the amulet and accept the judgment of our people?");
                        ask(yes -> {
                            if (!yes) {
                                say("Then we have no agreement.");
                            } else if (give(1234, 0, 0)) {
                                state.setFlag(SUBMITTED_TO_DRAXINUSOM);
                                say("Wear the amulet and seek Naxatilor.");
                            }
                        });
                    }
                });
            case 182 ->
                topic("Codex", () -> {
                    if (!state.flag(SUBMITTED_TO_DRAXINUSOM)) {
                        say("Speak with our leader before seeking the Codex.");
                    } else if (!state.flag(WEARING_AMULET_SUBMISSION)) {
                        say("Wear the amulet of submission first.");
                    } else {
                        state.setFlag(START_CODEX_QUEST);
                        state.setFlag(TOLD_ABOUT_CUBE);
                        say("Consult the Altar of Singularity. Look for the Vortex Cube and ask our lensmaker about the two lenses.");
                    }
                });
            case 192 ->
                topic("Hall", () -> {
                    state.setFlag(HALL_OF_KNOWLEDGE);
                    say("Seek the damaged lens in the Hall of Knowledge.");
                });
            case 188 ->
                topic("lens", () -> {
                    var broken = find(726, 34, -1);
                    if (broken == null) {
                        broken = find(726, 2, -1);
                    }
                    if (broken == null) {
                        say("Bring me the broken lens from the Hall of Knowledge.");
                    } else {
                        new ItemInteraction(game).change(broken, 726, 1);
                        state.setFlag(LENS);
                        say("The concave lens is whole again. Show it to a human glassworker.");
                    }
                });
            case 151 -> {
                topic("lens", () -> {
                    if (state.flag(GET_HUMAN_LENS)) {
                        say("The lenses belong on opposite sides of the Codex.");
                    } else if (find(726, 1, -1) == null) {
                        say("Bring me a working gargoyle lens to study.");
                    } else if (give(726, 0, 0)) {
                        state.setFlag(GET_HUMAN_LENS);
                        say("Here is the matching convex lens. Keep both safe.");
                    }
                });
                topic("flight", () -> {
                    state.setFlag(LEARNED_ABOUT_FLYING);
                    say("Ask the artisans of Minoc about the balloonist.");
                });
            }
            case 153 -> {
                topic("book", () -> {
                    if (find(Inventory.BOOK_OF_PROPHECIES, -1, -1) == null) {
                        say("Show me the book taken from the altar.");
                    } else {
                        state.setFlag(ASKED_MARIAH_ABOUT_BOOK);
                        state.setFlag(LEARNED_ABOUT_TABLET);
                        say("The silver tablet is the key to these symbols. Bring both halves.");
                    }
                });
                topic("tablet", () -> {
                    state.setFlag(ASKED_MARIAH_ABOUT_TABLET);
                    if (find(1142, 0, -1) == null || find(1142, 1, -1) == null) {
                        say("One half was taken by pirates. Seek their chart.");
                    } else if (find(Inventory.BOOK_OF_PROPHECIES, -1, -1) == null) {
                        say("Bring the book for translation.");
                    } else {
                        state.learn(MARIAH_READ_TABLET, 50);
                        say("The prophecy names the Avatar as the danger to their world. Ask Sin Vraal about the gargoyles.");
                    }
                });
            }
            case 107 -> {
                topic("cube", this::papaCellarKey);
                if (!state.cellarKeyGiven) {
                    topic("fish", this::papaCellarKey);
                }
            }
            case 109, 111 ->
                topic("cube", () -> {
                    state.setFlag(TOLD_ABOUT_CUBE);
                    say("Papa keeps the key to the cellar. He is fond of fresh fish.");
                });
        }
    }

    private void papaCellarKey() {
        state.setFlag(TOLD_ABOUT_CUBE);
        if (state.cellarKeyGiven) {
            say("Look in the cellar.");
            return;
        }
        // Prefer a rod catch, then trout or flounder. Prepared meals don't count.
        for (int frame : new int[]{31, 12, 13}) {
            var fish = find(Shapes.FOOD, frame, -1);
            if (fish != null) {
                if (trade(fish, 0, new ObjectEntry(641, 15), 11)) {
                    state.cellarKeyGiven = true;
                    say("The key to the cellar is thine.");
                }
                return;
            }
        }
        say("Bring a fresh fish for my supper and I will lend thee the key. Trout or flounder will do.");
    }

    private void teachMagic() {
        var item = Magic.book(game);
        if (item == null) {
            say("A spellbook with the first three circles costs 50 gold. Shall I sell thee one?");
            ask(yes -> {
                if (!yes) {
                    say("Another time, then.");
                } else if (trade(null, 50, Magic.primer(), 0)) {
                    say("Keep thy spellbook safe.");
                }
            });
            return;
        }
        for (var spell : Magic.Spell.values()) {
            if (item.spellbook.knows(spell.id)) {
                continue;
            }
            int circle = spell.circle;
            int price = 20 * circle;
            say("I can inscribe circle " + circle + " in " + ItemNames.name(Inventory.root(item))
                    + "'s spellbook for " + price + " gold. Shall I?");
            ask(yes -> {
                if (!yes) {
                    say("Another time, then.");
                } else if (pay(price)) {
                    for (var lesson : Magic.Spell.values()) {
                        if (lesson.circle == circle) {
                            item.spellbook.learn(lesson.id);
                        }
                    }
                    say("The spells are written. Thou must reach level " + circle + " to cast them.");
                    add("spells");
                }
            });
            return;
        }
        say("Thy book holds every spell I teach.");
    }

    private void services(int id) {
        if (id == 74 || id == 102 || id == 141 || id == 159) {
            topic("spells", this::teachMagic);
            topic("reagents", () -> {
                say("Five measures of each of the eight reagents for 40 gold. Agreed?");
                ask(yes -> {
                    if (!yes) {
                        say("Another time, then.");
                    } else if (trade(null, 40, Magic.supplies(), 0)) {
                        say("Here are thy reagents.");
                        add("reagents");
                    }
                });
            });
        }
        switch (id) {
            case 79 ->
                healer(40);
            case 108 ->
                healer(25);
            case 86, 143 ->
                healer(30);
            case 25 ->
                inn(8, 3, 1);
            case 61 ->
                inn(5, 23, 7);
            case 96 ->
                inn(5, 10, 1);
            case 126 ->
                inn(5, 22, 3);
            case 140 ->
                inn(4, 24, 7);
            case 220 ->
                inn(6, 11, 0);
            case 8 ->
                craft("panpipes", 1169, "a yew board", 0, 1165, 0);
            case 91 ->
                craft("boards", 1168, "a yew log", 5, 1169, 0);
            case 116 ->
                craft("yew log", 0, "", 5, 1168, 0);
            case 120 ->
                topic("silk thread", () -> {
                    say("I can spin forty measures of spider silk for twenty gold. Agreed?");
                    ask(yes -> {
                        if (!yes) {
                            say("Perhaps later.");
                            return;
                        }
                        var silk = game.members.stream().flatMap(n -> game.inventory.visible(n).stream())
                                .filter(o -> o.shapeIndex == Shapes.REAGENTS && o.frameIndex == 6).toList();
                        if (silk.stream().mapToInt(o -> o.quantity).sum() < 40) {
                            say("Bring forty measures of spider silk.");
                        } else if (trade(null, 20, new ObjectEntry(1218, 0), 0)) {
                            consume(silk, 40);
                            say("Take this thread to Charlotte in New Magincia.");
                        }
                    });
                });
            case 118 ->
                craft("rope", 0, "", 5, 1134, 0);
            case 121 ->
                craft("flour", 0, "", 4, 863, 14);
            case 125 ->
                craft("cheese", 0, "", 5, Shapes.FOOD, 26);
            case 133 ->
                craft("silk cloth", 1218, "silk thread", 10, 1219, 0);
            case 119 ->
                craft("balloon bag", 1219, "silk cloth", 75, 1220, 0);
            case 90 ->
                craft("basket", 0, "", 300, 1200, 0);
            case 92 ->
                topic("sell gem", () -> {
                    var gem = find(760, -1, -1);
                    if (gem == null) {
                        say("I pay thirty gold for each gem.");
                    } else {
                        say("Sell one gem for thirty gold?");
                        ask(yes -> {
                            if (!yes) {
                                say("Keep it, then.");
                            } else if (find(760, -1, -1) != gem) {
                                say("I cannot see the gem.");
                            } else {
                                var gold = new ObjectEntry(Shapes.GOLD, 0);
                                gold.quantity = 30;
                                if (deliver(gold)) {
                                    game.inventory.consumeOne(gem);
                                    say("Thirty gold, as agreed.");
                                }
                            }
                        });
                    }
                });
            case 156 ->
                topic("house", () -> {
                    if (state.flag(MOONGLOW_HOUSE_CLEAN)) {
                        say("The house is already thine.");
                    } else {
                        say("Buy the house for 300 gold?");
                        ask(yes -> {
                            if (!yes) {
                                say("I shall keep it on the market.");
                            } else if (trade(null, 300, new ObjectEntry(641, 11), 8)) {
                                state.setFlag(MOONGLOW_HOUSE_CLEAN);
                                say("Take the key to thy new home.");
                            }
                        });
                    }
                });
        }
    }

    private void healer(int price) {
        if (game.members.stream().anyMatch(n -> n.body != null)) {
            topic("resurrect", () -> {
                finish();
                answers.clear();
                int fee = 2 * price;
                for (var patient : game.members) {
                    if (patient.body == null) {
                        continue;
                    }
                    topic(patient.name, () -> {
                        say("Restore " + patient.name + " to life for " + fee + " gold?");
                        ask(yes -> {
                            if (!yes) {
                                say("As thou wishest.");
                            } else if (funded(fee)) {
                                String error = game.combat.resurrect(patient, true);
                                if (error == null) {
                                    debit(fee);
                                }
                                say(error == null ? patient.name + " lives again!" : error);
                            }
                        });
                    });
                }
                say("Whom shall I restore? I must have the body here.");
                add("bye");
            });
        }
        topic("heal", () -> {
            finish();
            answers.clear();
            for (var patient : game.members) {
                if (patient.hp <= 0 || patient.hp >= patient.strength) {
                    continue;
                }
                topic(patient == game.avatar ? "Avatar" : patient.name, () -> {
                    say("Treat " + patient.name + " for " + price + " gold?");
                    ask(yes -> {
                        if (!yes) {
                            say("As thou wishest.");
                        } else if (pay(price)) {
                            patient.hp = patient.strength;
                            say(patient.name + " is well again.");
                        }
                    });
                });
            }
            say(answers.isEmpty() ? "No one needs treatment." : "Whose wounds should I tend?");
            add("bye");
        });
    }

    private void inn(int rate, int quality, int frame) {
        int flag = speaker.id == 61 ? 30 : 35;
        if (speaker.scriptFlags.get(flag)) {
            topic("return key", () -> {
                var key = find(641, frame, quality);
                if (key == null) {
                    say("Please bring back the key.");
                } else {
                    game.inventory.consumeOne(key);
                    speaker.scriptFlags.clear(flag);
                    say("Thank thee. Safe travels.");
                }
            });
        } else {
            int price = rate * game.members.size();
            topic("room", () -> {
                say("Lodging for thy party comes to " + price + " gold. Take a room?");
                ask(yes -> {
                    if (!yes) {
                        say("Another night, perhaps.");
                    } else if (trade(null, price, new ObjectEntry(641, frame), quality)) {
                        speaker.scriptFlags.set(flag);
                        say("Here is the key. Return it to me when thou leavest.");
                    }
                });
            });
        }
    }

    private void craft(String product, int ingredient, String material, int price, int shape, int frame) {
        topic(product, () -> {
            if ((shape == 1200 || shape == 1220) && find(797, -1, 59) == null) {
                say("I must see the balloon plans first.");
                return;
            }
            var part = ingredient == 0 ? null : find(ingredient, -1, -1);
            if (ingredient != 0 && part == null) {
                say("Bring me " + material + ".");
                return;
            }
            say("Shall I make " + product + (part == null ? "" : " from " + material)
                    + (price == 0 ? " at no charge?" : " for " + price + " gold?"));
            ask(yes -> {
                if (!yes) {
                    say("Another time, then.");
                } else if (part != null && find(ingredient, -1, -1) != part) {
                    say("I need " + material + ".");
                } else if (trade(part, price, new ObjectEntry(shape, frame), 0)) {
                    say("Here are thy goods.");
                }
            });
        });
    }

    private boolean give(int shape, int frame, int quality) {
        return trade(null, 0, new ObjectEntry(shape, frame), quality);
    }

    // Validate inventory and total funds before debiting any stack.
    private boolean trade(ObjectEntry material, int price, ObjectEntry result, int quality) {
        result.quality = quality;
        if (!funded(price) || !deliver(result)) {
            return false;
        }
        if (material != null) {
            game.inventory.consumeOne(material);
        }
        debit(price);
        return true;
    }

    private boolean deliver(ObjectEntry item) {
        for (Npc member : game.members) {
            if (member.body != null) {
                continue;
            }
            if (game.inventory.weight(member) + game.inventory.weight(item) <= game.inventory.capacity(member)) {
                game.register(item);
                ObjectEntry bag = member.equipped(Equipment.Slot.BACKPACK);
                (bag == null ? member : bag).contain(item, -1);
                return true;
            }
        }
        say("Thy party cannot carry this. Make some room first.");
        return false;
    }

    private boolean funded(int price) {
        if (price == 0 || game.members.stream().mapToInt(game.inventory::gold).sum() >= price) {
            return true;
        }
        say("Thou hast insufficient gold.");
        return false;
    }

    private boolean pay(int price) {
        if (!funded(price)) {
            return false;
        }
        debit(price);
        return true;
    }

    private void debit(int price) {
        if (price == 0) {
            return;
        }
        var stacks = game.members.stream().flatMap(n -> game.inventory.visible(n).stream())
                .filter(o -> o.shapeIndex == Shapes.GOLD).toList();
        consume(stacks, price);
    }

    private void consume(java.util.List<ObjectEntry> stacks, int count) {
        for (var item : stacks) {
            int n = Math.min(count, item.quantity);
            if (item.quantity == n) {
                state.remove(item);
            } else {
                item.quantity -= n;
            }
            count -= n;
            if (count == 0) {
                break;
            }
        }
    }
}
