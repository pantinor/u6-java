package ultima6;

import ultima6.NpcLoader.Npc;

final class LordBritish extends Usecode.Session {
    LordBritish(GameData game, Npc npc, int minute) {
        super(game, npc, minute);
        add("name", "job", "repeat", "heal", "bye");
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
        if (state.flag(UsecodeWorld.ASKED_NYSTUL_ABOUT_ORB)) add("orb");
        if (nearby(6) || game.npcs.get(6).met) add("Sherry");
        if (state.flag(1106)) add("Mr. Nose");
        if (state.flag(1316)) add("Chuckles");
        if (state.flag(1318) && !state.flag(1320)) add("tell Chuckles' secret");
    }

    @Override void greet() {
        if (!speaker.met) {
            super.greet();
            game.globalFlags[1000] = 0;
            game.inventory.giveCastleKey();
        }
    }

    @Override void respond(String option) {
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

            case "heal" -> {
                for (Npc member : game.members) {
                    if (member.hp <= 0) continue;
                    member.hp = member.strength;
                    member.scriptFlags.clear(7);
                    member.scriptFlags.clear(8);
                }
                say("Lord British waves his hand, and your whole party is healed!");
                add("thanks");
            }
            case "orb" -> {
                say("You show Lord British the black stone.");
                say("Hmmmm... I have such a stone, as thou may recall. I did not know that there were more such orbs.");
                say("'Twill serve thee well in thy travels if thou dost learn to master its powers.");
                say("To open a gate, use the stone, and carefully position it a few feet from thee.");
                say("Thou wilt discover that the placement is the key. In the proper positions, the stone canst conjure gates to take thee to numerous destinations.");
                state.setFlag(UsecodeWorld.ASKED_LB_ABOUT_ORB);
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
                if (book == null || state.flag(1193)) {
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
                    game.avatar.experience += 100;
                    state.setFlag(1193);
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
                    state.setFlag(1320);
                } else {
                    say("Well Avatar, where is it? Why are you wasting time with wild accusations while the gargoyles are running amok?");
                }
            }
        }
    }
}
