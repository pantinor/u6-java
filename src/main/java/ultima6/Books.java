package ultima6;

import java.util.List;
import ultima6.GameData.ObjectEntry;

/**
 * Literal pages indexed by the two book shapes and IREG quality.
 */
final class Books {

    private static final List<String> UNKNOWN = List.of("No readable text is available for this volume.");

    static List<String> read(GameData game, ObjectEntry item) {
        var state = game.usecode;
        if (item.shapeIndex == UsecodeItems.CODEX) {
            return state.items.codex();
        }
        if (item.shapeIndex == 797) {
            switch (item.quality) {
                case 53 ->
                    state.setFlag(Usecode.READ_LEAFLET);
                case 54 ->
                    state.setFlag(Usecode.READ_GARGISH_SCROLL);
                case 59 -> {
                    if (state.flag(Usecode.READ_BALLOON_PLANS) && !state.flag(Usecode.MADE_BALLOON)) {
                        return List.of(state.items.assembleBalloon());
                    }
                    state.setFlag(Usecode.READ_BALLOON_PLANS);
                }
                case 62 ->
                    state.setFlag(Usecode.READ_MICHAELS_SCROLL);
                case 73 ->
                    state.setFlag(Usecode.SOLVED_CHUCKLES_QUEST);
            }
        }
        if (item.shapeIndex == 642 && item.quality == 26 || item.shapeIndex == 1171 && item.quality == 8) {
            state.setFlag(Usecode.LEARNED_MANTRA_SPIRITUALITY);
        }
        if (item.shapeIndex == Inventory.BOOK_OF_PROPHECIES && state.flag(Usecode.MARIAH_READ_TABLET)) {
            return List.of("The Book of Prophecies", "Mariah's translation identifies the Avatar as the false prophet. "
                    + "The gargoyles fear that their world will be lost unless the Codex is restored.");
        }
        if (state.flag(Usecode.READ_GARGISH_SCROLL)) {
            if (item.shapeIndex == 1230) {
                return plaque(item.quality);
            }
            if (item.shapeIndex == 1251) {
                if (item.quality == 0) {
                    state.setFlag(Usecode.READ_BOOK_RITUAL);
                    state.setFlag(Usecode.TOLD_ABOUT_CUBE);
                }
                return gargish(item.quality);
            }
        }
        return pages(item);
    }

    static List<String> pages(ObjectEntry item) {
        return switch (item.shapeIndex) {
            case 1137, 1230, 1251 ->
                List.of("The text is written in Gargish. You need a translation.");
            case 1141 ->
                sign(item.quality);
            case 715 ->
                epitaph(item.quality);
            case 797 ->
                scroll(item.quality);
            case 642 ->
                original(item.quality);
            case 1171 ->
                volumes(item.quality);
            default ->
                UNKNOWN;
        };
    }

    private static List<String> original(int quality) {
        return switch (quality) {
            case 1 ->
                List.of(
                "Captain's log - The Empire by Ventara",
                "Day 1- I, Ventara, now Captain of the Empire in the post-Hawkins era, set sail with a new crew in search of Hawkins' treasure without the aid of the complete map. The others have retired, and will ne'er expect that I'll keep looking! I'll keep it all to meself!",
                "Day 10 The crew be still in good spirits. My former shipmates proberly don't even know I slipped out o' the 'Den yet with the Empire, too drunk in celebration over Hawkins' demise. I be too calculating for them scumbags. The blood o' Hawkins didn't even dry on the timbers of the Empire before I plotted my next move!",
                "Day 14 Narrowly evaded the Royal Navy. The Empire still be a grand vessel, and with Ventara as Captain, we'll ne'er be caught. Will stop soon on a nearby island to patch a hole from the cannonball that grazed the ship. Blasted Lord British and his Navy!",
                "Day 23 After a few false leads, I am confident that this next island be the one that Hawkins buried his swag. We'll reach it by sundown. The crew eagerly awaits the treasure... the greedy bastards.",
                "Day 24 So I was wrong. No treasure here. Slight miscalculation, blasted sextant! Damn Hawkins' wretched soul!",
                "Day 30 They were eying me again today. Those rats don't think I know, but I know. 'Twas the same look we gave Hawkins before we gutted him. But they'll not get Captain Ventara, oh no. I knows their plots. The promise of treasure will only negate their bloodlust for so long, but I feel I am close to the treasure...",
                "Day 33 Sent me first mate to a watery grave as an example to anyone thinking any idears. I'll not share my treasure with these dogs. I will use them long enough to get to the location where the treasure is buried. I believe I can lose them along the way, I'll remember where our traps were set. I'll retire a very rich man.",
                "Day 45 Damn the storms.. visibility is low. The past several days the waters have been rough due to the earthquakes. The crew begs me to abandon the expedition. I'll have none o'that! They'll not keep me from the treasure! Through the storm, I can see the monolith that marks the spot! This is it!");
            case 2 ->
                List.of(
                "A CITY DWELLER GUIDE TO THE COUNTRYSIDE by LaFey",
                "Within this volume the author, an inhabitant of Britain, describes his countryside strolls with particular emphasis on the inns, taprooms and patrons therein. ...and when I reached Paws the light was already fading and a cold breeze was blowing from the east. The quaint village inn beckoned me inside invitingly. It was only a matter of wiping my dusty boots and before long I sat with the local",
                "folk, sipping from ceramic mugs and discussing threads, fabrics or local gossip. The ale was sufferable and the cost a trifle. After I had opened my pouch to buy a third round the conversation shifted from the affairs of weavers to the affairs of the court...");
            case 3 ->
                List.of(
                "DAEMON DREAM by Dom",
                "Once I spent some time far away in the north. A legendary country in which the ancient druids are said to have celebrated their secret rites. But these dark ages are long gone, as I thought. I stayed with some old friends of the family in a small town. At this time I didnA't feel too well. The world didnA't seem very attractive to me. In my sleep my dreams were troublesome and when I was awake I",
                "didnA't feel in tune with the flow of everyday life. At daytime I longed for a dreamful night and at night I dreaded the coming long cruel day. So I decided to take some time and as you will read the events proved me right. As I had nothing else to do I often went for long walks exploring the country. One day I strolled through the woods though I knew better as the villagers had repeatedly warned",
                "me against it. They claimed that the forest was haunted. Strange lights and noises have been seen and heard. Inhuman creatures were said to live there. The stories of inexplicable things happening were plenty. But I sneered at all this superstitious nonsense. We live in a modern age so why heed such foolish warnings. At least I thought them foolish. After hours of natureA's beauty I came upon an",
                "odd circular clearing where everything seemed peaceful and quiet. It was a nice day and I was a little exhausted so I decided to rest some time. I lay down in the opening and the afternoon sun. It didnA't take me long and my eyelids felt heavy and I couldnA't stay awake anymore. Before I was lost in a dreamless sleep it briefly struck me that the clearing lay in a perfect ring of odd-shaped stones",
                "and toadstools. But then my thoughts were already too confused to make anything of it... Hours later I woke up and it was already dark. I looked up at the sky. The moon was full. I began to feel uncomfortable as I had to think about the superstitious locals whoA'd told me repeatedly that strange things used to happen in these so-called mystical woods. Then I remembered that I was standing in a",
                "circle of stones and toadstools and isnA't there a story to those rings? I decided that it was high time to take a fast exit and get out of this forest. But as soon as I got near the edge of the circle the stones emitted a strange green light and I could hear a faint chanting. I had to slap myself to see if I was by chance still asleep and only dreaming, but the pain only stung and the light just",
                "shone brighter. Suddenly, there were small dark spots in the light which drew closer to me. I could make out that these were some kind of creatures which looked like faerA_es. FaerA_es??!! You know, very small naked people with wings who are often mentioned in old tales, songs and legends. I always thought they were just that - legends. Obviously they were real - or me just a nutcase. They flew",
                "gracefully around me and I overheard them speaking about me in their delicate thin voices. I was astonished and just stood there watching these beautiful entities. They then disappeared, all but one. She was obviously a female specimen and quite a beauty. She seemed slightly bigger as the others and she had an air about her that demanded unshared attention. She hovered on eye-level with me and",
                "began to speak : @Human fool! How dare you intrude our peaceful forest? ArenA't you satisfied destroying the world outside? Must you bring your human destructiveness even here? Are you willing to take this place as well?@ @I ... I didnA't mean to disturb you and I regret deeply what my people did to our home. In trying to escape and to find a little peace I came here. I humbly apologize my",
                "intruding. There was no ill intended.@ I replied. @Mortal, I know you very well and this was just a little test. To see if you changed in these past ages.@ @Now wait a minute! Do I have this right? You know me? Ages? May I ask you what you are talking about?@ @Listen! Know that IA'm the Queen of the faerA_es and thus knew a long time ago that you would eventually be lead to this place again. In",
                "ancient times it was decided to grant you a wish if you are able to answer a simple question.@ @Again?@ I questioned. @Never before in my life was I here. How do I deserve a wish? IA'm no one special, just a ...@ @You are far more. You always were. A friend of my people. In every life you helped us with your magic and now we are going to give you what your heart desires.@ @Magic? I know nothing of",
                "magic and I certainly donA't believe in reincarnation ... But I also donA't believe in faerA_es. and now IA'm standing here in green light, arguing with the very Queen of the faerA_es. ItA's more probable that I drank to much in the tavern and I just dream this.@ @A'Tis no dream and let me assure you in former life, you were quite a magician. But now enough of this foolish talk. I know you, rest",
                "assured. Never could I mistake your bright burning light for someone elseA's. Listen! IA'll ask you now a question that will change your life. Name the five elements ancient mages knew to master.@ I answered, @ThatA's easy. ItA's fire, water, earth. air and...@ A fifth element? I never before heard of another element. What the ... was she talking about anyway. Me a magician! Ha! Who was the crazy",
                "person here? What element...@ I thought. As I strenuously thought about magic and a fifth element something deep in me stirred. Ancient knowledge flooded my consciousness but it was gone before I could really grasp it. But I could then clearly see the truth in her words and most importantly, I knew the answer to her little quiz. @ItA's ether!@, I exclaimed. @Congratulations@ said the faerie. @I",
                "had my doubts you could remember these very old lessons but you did it. Now, think of your deepest desire. Name it and your wish shall be granted.@ @You know, I have this dream that haunts me. At first it was quite harmless but now itA's very disturbing and everybody I tell this dream thinks me mad. I will tell you the whole story. Years ago, in one of my dreams I came upon a big wall. The height",
                "of it you canA't even begin to imagine. I became curious what would lie behind this wall and I spent many a night looking for a way to the other side.@ @One night dreaming I found a big, wooden, ancient-looking door. I was happy but that lasted only for a moment as I found the door locked. Desperation overwhelmed me. I hammered against it but naturally it wouldnA't budge. A'T was far too massive.",
                "I tried looking through the keyhole but all I could see was darkness. After this failure I tried to forget about that wall. But often in my dreams I found myself standing before this door trying to open it. So eventually I started looking for a key. Years passed in real life and in my dreams I kept on looking for the key. I found many but none ever fitted.@ @Finally one day I discovered what I did",
                "wrong. I only searched in my dreams but wasnA't it possible that itA's actually a real, solid key? So I started to spend my waking hours searching as well. and at least I found it. Ironically it was in possession of my very family. My great-grandfather got it as an gift from a gypsy he saved from drowning. He passed it on to his son when he died and so did my grandfather. and when my father died I",
                "was the one to get it. The key was very old looking and solid gold and from the first moment I held it in my hand I knew it to be the very key. So the next night I went to bed with the key hanging around my neck. and in my dream I found myself still wearing it. What is there left to say. It did open the door. But after all these years I hesitated to step through it. Then with all my courage I did",
                "it. I took a deep breath and the last steps.@ @And what joy. I seemed to be standing in another reality. It was like waking up, though it wasnA't the world I knew. The air smelled fresh of nature, strong scents of blossoming flowers and everything was green. I know this sounds stupid but you of all people should be able to understand it.@ @There was no one in sight , at first. Then I saw a dark",
                "spot in the sky. It seemed to be moving and soon I recognized it to be a winged creature. But donA't think this being looked anything like you as when it drew nearer it frightenly looked more and more like a creature out of the Abyss. As big as me with black leathery wings. Her skin black as the night she looked as if she came straight from hell. Then she landed right before me and suddenly she",
                "didnA't frighten me anymore. Quite the opposite. She was gorgeous. This fallen angel. Love at first sight.@ @She was a dark-dweller no use denying it but her beauty enchanted me. With an inhuman grace she came very close to me. Her red hair was in beautiful contrast to her black wings. She looked me straight in the eyes. Impossible to describe this pair. Their colour was purple with golden spots",
                "but that is really an insufficient description of their fineness. Without saying one word this She-devil kissed and embraced me.@ @Our bodies unconsciously swayed to the shrill, faint piping of the oldest music, a rhythm of wind and water. A tune so very deep and intimate. I felt like I never felt before. I knew at once that with her IA'm whole, complete. No one but her...@ @And just as I thought",
                "this moment would last forever, the rooster crowed and I was forced through the ominous door and woke up. This is how it usually goes. In some dreams I canA't even find my way to the door but when I find it sooner or later meet her as well. I always have to wake up and the time with her always seems much too short, and thereA's my wish. Let me sleep here protected by the stones and toadstools and",
                "never ever let me wake up again. IA'd rather spend my life in this dream with my fair dark-dweller than here in this gray world in which everyday is just an endless struggle to survive.@ After I finished telling the faerie of my reoccuring dreams, she responded: @You spoke like I expected you to. Thy wish shall be granted. Protected in this magic circle youA'll sleep eternally A'till Armageddon",
                "wipes everything away.@ She motioned me to lie down and as I did she made some gestures and chanted words I never herd before. Almost at once I was standing in front of the door to the mysterious land. Without hesitation I stepped through into a new life...");
            case 6 ->
                List.of("The Wizard of Oz");
            case 8 ->
                List.of(
                "THE ARCHER???S LAMENT by Fenwick the bard",
                "Dear reader, sit and let me tell you a tale of a young ranger by the name of Larson, greatest hunter in a village long since forgotten by time. This man was betrothed to wed a young lass by the name of Sigourney and all was happy in his life??? until invaders from beyond the Sea of Sand came and burned his village. Though Larson fought bravely, Sigourney was kidnapped and taken to the distant city",
                "of Goratesh.",
                "Larson, being a brave sort, took up his bow and arrows and set out after his love. On his journey he saved Anisha, proud warrior princess of the Mesa Haran and sworn enemy of the men who came from the Sea of Sands. Through the great cities of the Hruntir Coast, down through the Belly of the Great Golem Aranoth and out past Gecko???s Marsh they adventured, saving village and town as they went",
                "until, finally, the Sea of Sand stretched before them. 'If I cannot choose, then I shall have my arrow choose for me, as it is my skill with a bow that has saved one and impressed another.' Larson finally decided. 'I shall blindfold myself shoot an arrow into yonder grove of palm trees. Should the arrow hit a tree, I will marry Sigourney. If it misses, Anisha shall be my bride.' With these words,",
                "both Sigourney and Anisha realized that the man they thought they loved was naught more than a woodsy dolt of a ranger and crept off while Larson was blindfolded. Both lived happy, fruitful lives while Larson went back to his village and grew old alone. And the moral of this story, dear reader? When given a choice, never leave it up to fate, lest you lose it all through indecision...");
            case 9 ->
                List.of(
                "LADY SILVERLEAVES by Keltias",
                "Oh fair Lady Silverleaves, Thy heart didst belong among thine trees, For ever and more thy spirit shall sing, Among sandy shores and mossy things. In misty land by southern sea, Of shrouded shadow, and mystery, Thy example shone, thy virtues bright, And banished back all forces of night.",
                "Oh fair Lady Silverleaves, Thy courage hath art, some few didst see, Thou wispered them, of nature's need, Thou shared thy secrets, and thy creed",
                "As mountains solid, erode to sand, Thy body rests, thy will yet stands For we remember, even as we grieve, We carry thy strength, fair Lady Silverleaves");
            case 10 ->
                List.of(
                "My research on Windemere by Brion the scribe",
                "The isle of Windemere was a stronghold for the Oppression, long since abandoned. Upon the return of our liege Lord British, and the banishment of Blackthorn, Windemere proved to be a stubborn holdout of the Oppression. The Royal Navy layed siege to the mountain stronghold for nearly a week, bombarding the place with cannon shot. Eventually the island stronghold fell and it's inhibants captured or",
                "slain. Rumors abound that Thrud and Elistaria hath sold their souls to Blackthorn and bound themselves to the stronghold and the Oppression. My research hath brought me here to live amongst the ruins in search of their restless spirits to prove or disprove them...");
            case 17 ->
                List.of(
                "The Empire by Captain Hawkins",
                "This book appears to be the log of a ship called 'The Empire.' The last entry speaks of the burying of a great treasure, and of the growing discontentment of the crew. There's a hastily scrawled note at the end, in different handwriting, that says 'Captain Hawkins won't be makin' no more log entries.'");
            case 18 ->
                List.of(
                "Gargopology Vol. 1 Study by Melinus",
                "Herein this tome are detailed sketches and diagrams of gargoyle skulls, both winged and wingless, and a compilation of what information was gleaned from them. '..I noticed that winged gargoyles and unwinged gargoyles are probably different species. My recent studies regarding some gargoyle skulls obtained from felled corpses on the battlefields suggest some interesting features about them. Winged",
                "gargoyle skulls are extremely dolicocephalic and somewhat thin compared to their smaller unwinged counterparts and while this could have served to enhance their aerodinamicity, it also widened their cranial vault and subsequently their brain size. Unwinged gargoyle skulls are a lot more brachicephalic and with a thicker skull. Their mandibles are also a bit bigger compared to those of winged",
                "gargoyles and they've got 24 teeth (4 more than their relatives). Their nasal cavities are also bigger and this could mean they're more capable of perceiving odors. I've got no evidence to prove that these are olfactive cavities though as they may be a strange sort of ear. Sadly, I still haven't got enough gargoyle samples to know more about these fascinating species, as they have proved to be an",
                "extremely difficult foe. A future study of their costumes may be the key to a faithful reconstruction of their prehistory...'.");
            case 24 ->
                List.of(
                "Snilwit's Big Book of Boardgame Strategy by Snilwit",
                "Chess: Try to control the middle of the board with your knights, bishops and pawns.",
                "Nine Men's Morris: Don't let any of your pieces get trapped in the corners.",
                "Draughts: Keep your pieces along the sides of the board, where they can't be captured.");
            case 26 ->
                List.of(
                "The Book of Spirituality",
                "In your travels through life, remember always that Spirituality embodies the sum of all virtues. Chant the mantra 'om' as you meditate on Spirituality, and all will become clear to you...");
            case 27 ->
                List.of(
                "Manifesto of Drudgeworth the Mad",
                "I awoke yesterday, lying face down in the sands upon a strange shore, feeling the waves lightly breaking over me up to my waist before gently receding. I surveyed my personal self... My head pounded and I appeared to be quite bloody and battered... Aye surveyed my immediate surroundings and suddenly came to the realization that not only did I have no idea where I was; but I had no memory of the",
                "events that unfolded. My ship 'The Barnacle', I painfully observed, had been run completely aground into a rocky crag, utterly wrecked beyond repair! Too exhausted to do much other than drag myself out of the surf and sleep this night..",
                "11/2/137 Aye rummaged through the wreck of the Barnacle today, I saw what became of me mates. We were barely two days sail out of Buccaneers Den, attempting to move along the northern coast of the mainland bearing due east.. On the eve of the second day we swiftly approached what looked to be an brightly lit unarmed merchant ship ripe for plundering. I gave the order to load the cannon's and",
                "approach 'er with all due caution... Instead we were taken quite by surprise as we were ambushed during the approach by no less than two well armed frigates! It was a ruse! We never got off even a shot as we were boarded by the second frigate. During the ensuing fight that raged onboard I was knocked nearly unconscious.. I remember being thrown overboard.. Mine ship was lit afire and ultimately",
                "ran aground. Me Mates, the pur bastards, all died in the inferno.. I should 'ave died with em!! By Mondain's Skull; I shall avenge their deaths! This aye swear! The only things I found salvageable from the wreck were a rusty cutlass, plenty of charcoal from among the charred deck planking, a half filled jug of fresh water, and much to my surprise, this empty journal. My captain's log is charred",
                "almost beyond recognition. This coal seems to work well enough though to scrawl in this book... I said a final farewell to me mates and left the ship for the last time. All the food stores were lost in the wreck. I'd give mine right arm for a bottle of rum and a simple bit of food!",
                "11/16/137 Been wanderin for days in the swamp, found meself back to the wreck of the Barnacle. The bloated bodies of me shipmates are still here... Gulls pecking at their eyeballs! A revolting sight to be sure. Sorry lads, I never thought it would come to this, but I had to have somethin to eat... 11/24/137 Headed west from the shipwreck, reached the midpoint of the plains today as near as I can",
                "tell. The plains be terrifying at night.. I saw a foul spectre that did wail at me as it floated by! I struck at it several times with mine cutlass, yet it did not fall! The full moon is high in the sky and I hear what sounds to be a thousand swordsmen all fighting some terrible battle all around me. Hideous guttural sounds of animals dying and the tortured screams of hundreds of men; the likes of",
                "which I've ne'er heard in all mine life. Yet peering through the thick haze I see absolutely nothing! The ground under mine feet is now literally running with blood.. this cannot be happening.. I must be going mad!! 12/20/137 Today I woke up in a bed, with no recollection of how I got here.. my journal on the stand with a fresh inkwell and quill, a blank page dated with today's date. My cutlass",
                "hath gone missing. Several other beds nearby with patients. I must have been rescued by someone or something in my sickness whilst in the swamps. I've been unconscious for the better part of a month if this date is to be believed! My strength is slowly coming back to me and my wounds are healing, I will have to leave here soon...",
                "12/24/137 Fortunately I recorded the disasters that happened to me during the midnight hours of the 23rd after leaving the confines of Minoc. My memory was still fresh of the events; I was gently shaken awake by a woman who identified herself as Regina the healer, and her assistant Sahra. Regina told me that they had found me wanderin around the swamps, starving, barely conscious and delierious",
                "from the effects of eating nightshade mushrooms, lucky to be found alive by Blackthorn's knights. I inquired of my effects, and she told me they were upstairs in a footlocker. Knights of Blackthorn? I spared them no detail of mine hatred for both him and Lord British's laws. Sahra seemed to be taken back by mine disdain for Blackthorn... As I was retrieving my effects from the footlocker, without",
                "warning a violent shudder suddenly passed through the core of my being, causing me to fall to mine knees for several minutes.. When I recovered; rage filled me beyond belief. I descended the ladder to find Regina and Sahra conspiring together. They approached me with an evil grin, and a foul smelling potion in hand. They demanded 500 crowns for my treatment right then and there, even though they",
                "said it twas free nary ten minutes ago! We scuffled, and I wrestled the potion out of Sahra's hands and forced it down her throat. She began to make gurgling noises and foaming at the mouth, and collapsed. Her body started turning a grey ashen color as she convulsed. As I made my escape, I noticed several of the patients dead with the same color and foaming at the mouth... As I exited and closed",
                "the door behind me my gaze fixed on an extremely ominous figure dressed in a black cloak. Blacker than the shadows of the night itself this apparition was.! A wave of utter fear ran down my spine as it stared in my direction.. This night, I ran to the gate and out of town terrified into the woods..",
                "1/25/138 Since my strange experience in Minoc, I have found some fortune at last. I met up with a lass by the name of Lucy at the poorhouse. I told 'er stories of mine travels, and told 'er I'd make her a rich woman if she comes with me. Her beauty will fetch a fair price..",
                "3/5/138 Arrived here in Britain weeks ago with Lucy, living a luxurious life. The gold be pouring in like wine, Lucy has caught the eye of many lusty nobleman.. even Lord British's jester. The stories Lucy tells me of that lunatic's depravity makes me shudder.. but he promises to pay extra crowns for her exclusivity...",
                "3/25/138 Chuckles is late on reconciling the 'tab' he has run up on Lucy. The bloody foole thinks that because his Liege is gone, he is above the morality of paying one's debts.. We'll see about that! 4/2/138 Aye put the plan in motion.. but something went wrong. The green concotion t'werent supposed to kill her..only put her into a deep sleep.. but Chuckles depravity sent her over the edge. The",
                "foole came to me in a panic, wantin me to help hide er body until his liege returned. Said he'd meet me at the Royal Mint tonight and arrange for the guards to be absent, to settle his debt and then some. Should be able to retire a very rich man after this is over, but I must no longer tarry in Britain after this day...");
            case 29 ->
                List.of("The Book of Forgotten Mantras");
            case 30 ->
                List.of(
                "-------------------------test",
                "000000000000000000000 test",
                "111111111111111111111111111111122");

            default ->
                UNKNOWN;
        };
    }

    private static List<String> volumes(int quality) {
        return switch (quality) {
            case 0 ->
                List.of(
                "Captain's log - The Empire by Ventara Day 1- I, Ventara, now Captain of the Empire in the post-Hawkins era, set sail with a new crew in search of Hawkins' treasure without the aid of the complete map. The others have retired, and will ne'er expect that I'll keep looking! I'll keep it all to meself!",
                "Day 10 The crew be still in good spirits. My former shipmates proberly don't even know I slipped out o' the 'Den yet with the Empire, too drunk in celebration over Hawkins' demise. I be too calculating for them scumbags. The blood o' Hawkins didn't even dry on the timbers of the Empire before I plotted my next move!",
                "Day 14 Narrowly evaded the Royal Navy. The Empire still be a grand vessel, and with Ventara as Captain, we'll ne'er be caught. Will stop soon on a nearby island to patch a hole from the cannonball that grazed the ship. Blasted Lord British and his Navy!",
                "Day 23 After a few false leads, I am confident that this next island be the one that Hawkins buried his swag. We'll reach it by sundown. The crew eagerly awaits the treasure... the greedy bastards.",
                "Day 24 So I was wrong. No treasure here. Slight miscalculation, blasted sextant! Damn Hawkins' wretched soul!",
                "Day 30 They were eying me again today. Those rats don't think I know, but I know. 'Twas the same look we gave Hawkins before we gutted him. But they'll not get Captain Ventara, oh no. I knows their plots. The promise of treasure will only negate their bloodlust for so long, but I feel I am close to the treasure...",
                "Day 33 Sent me first mate to a watery grave as an example to anyone thinking any idears. I'll not share my treasure with these dogs. I will use them long enough to get to the location where the treasure is buried. I believe I can lose them along the way, I'll remember where our traps were set. I'll retire a very rich man.",
                "Day 45 Damn the storms.. visibility is low. The past several days the waters have been rough due to the earthquakes. The crew begs me to abandon the expedition. I'll have none o'that! They'll not keep me from the treasure! Through the storm, I can see the monolith that marks the spot! This is it!");
            case 1 ->
                List.of(
                "A CITY DWELLER GUIDE TO THE COUNTRYSIDE by LaFey",
                "Within this volume the author, an inhabitant of Britain, describes his countryside strolls with particular emphasis on the inns, taprooms and patrons therein. ...and when I reached Paws the light was already fading and a cold breeze was blowing from the east. The quaint village inn beckoned me inside invitingly. It was only a matter of wiping my dusty boots and before long I sat with the local",
                "folk, sipping from ceramic mugs and discussing threads, fabrics or local gossip. The ale was sufferable and the cost a trifle. After I had opened my pouch to buy a third round the conversation shifted from the affairs of weavers to the affairs of the court...");
            case 2 ->
                List.of(
                "DAEMON DREAM by Dom",
                "Once I spent some time far away in the north. A legendary country in which the ancient druids are said to have celebrated their secret rites. But these dark ages are long gone, as I thought. I stayed with some old friends of the family in a small town. At this time I didn't feel too well. The world didn't seem very attractive to me. In my sleep my dreams were troublesome and when I was awake I",
                "didn't feel in tune with the flow of everyday life. At daytime I longed for a dreamful night and at night I dreaded the coming long cruel day. So I decided to take some time and as you will read the events proved me right. As I had nothing else to do I often went for long walks exploring the country. One day I strolled through the woods though I knew better as the villagers had repeatedly warned",
                "me against it. They claimed that the forest was haunted. Strange lights and noises have been seen and heard. Inhuman creatures were said to live there. The stories of inexplicable things happening were plenty. But I sneered at all this superstitious nonsense. We live in a modern age so why heed such foolish warnings. At least I thought them foolish. After hours of nature's beauty I came upon an",
                "odd circular clearing where everything seemed peaceful and quiet. It was a nice day and I was a little exhausted so I decided to rest some time. I lay down in the opening and the afternoon sun. It didn't take me long and my eyelids felt heavy and I couldn't stay awake anymore. Before I was lost in a dreamless sleep it briefly struck me that the clearing lay in a perfect ring of odd-shaped stones",
                "and toadstools. But then my thoughts were already too confused to make anything of it... Hours later I woke up and it was already dark. I looked up at the sky. The moon was full. I began to feel uncomfortable as I had to think about the superstitious locals who'd told me repeatedly that strange things used to happen in these so-called mystical woods. Then I remembered that I was standing in a",
                "circle of stones and toadstools and isn't there a story to those rings? I decided that it was high time to take a fast exit and get out of this forest. But as soon as I got near the edge of the circle the stones emitted a strange green light and I could hear a faint chanting. I had to slap myself to see if I was by chance still asleep and only dreaming, but the pain only stung and the light just",
                "shone brighter. Suddenly, there were small dark spots in the light which drew closer to me. I could make out that these were some kind of creatures which looked like faer?es. Faer?es??!! You know, very small naked people with wings who are often mentioned in old tales, songs and legends. I always thought they were just that - legends. Obviously they were real - or me just a nutcase. They flew",
                "gracefully around me and I overheard them speaking about me in their delicate thin voices. I was astonished and just stood there watching these beautiful entities. They then disappeared, all but one. She was obviously a female specimen and quite a beauty. She seemed slightly bigger as the others and she had an air about her that demanded unshared attention. She hovered on eye-level with me and",
                "began to speak : @Human fool! How dare you intrude our peaceful forest? Aren't you satisfied destroying the world outside? Must you bring your human destructiveness even here? Are you willing to take this place as well?@ @I ... I didn't mean to disturb you and I regret deeply what my people did to our home. In trying to escape and to find a little peace I came here. I humbly apologize my",
                "intruding. There was no ill intended.@ I replied. @Mortal, I know you very well and this was just a little test. To see if you changed in these past ages.@ @Now wait a minute! Do I have this right? You know me? Ages? May I ask you what you are talking about?@ @Listen! Know that I'm the Queen of the faer?es and thus knew a long time ago that you would eventually be lead to this place again. In",
                "ancient times it was decided to grant you a wish if you are able to answer a simple question.@ @Again?@ I questioned. @Never before in my life was I here. How do I deserve a wish? I'm no one special, just a ...@ @You are far more. You always were. A friend of my people. In every life you helped us with your magic and now we are going to give you what your heart desires.@ @Magic? I know nothing of",
                "magic and I certainly don't believe in reincarnation ... But I also don't believe in faer?es. and now I'm standing here in green light, arguing with the very Queen of the faer?es. It's more probable that I drank to much in the tavern and I just dream this.@ @'Tis no dream and let me assure you in former life, you were quite a magician. But now enough of this foolish talk. I know you, rest assured.",
                "Never could I mistake your bright burning light for someone else's. Listen! I'll ask you now a question that will change your life. Name the five elements ancient mages knew to master.@ I answered, @That's easy. It's fire, water, earth. air and...@ A fifth element? I never before heard of another element. What the ... was she talking about anyway. Me a magician! Ha! Who was the crazy person here?",
                "What element...@ I thought. As I strenuously thought about magic and a fifth element something deep in me stirred. Ancient knowledge flooded my consciousness but it was gone before I could really grasp it. But I could then clearly see the truth in her words and most importantly, I knew the answer to her little quiz. @It's ether!@, I exclaimed. @Congratulations@ said the faerie. @I had my doubts",
                "you could remember these very old lessons but you did it. Now, think of your deepest desire. Name it and your wish shall be granted.@ @You know, I have this dream that haunts me. At first it was quite harmless but now it's very disturbing and everybody I tell this dream thinks me mad. I will tell you the whole story. Years ago, in one of my dreams I came upon a big wall. The height of it you can't",
                "even begin to imagine. I became curious what would lie behind this wall and I spent many a night looking for a way to the other side.@ @One night dreaming I found a big, wooden, ancient-looking door. I was happy but that lasted only for a moment as I found the door locked. Desperation overwhelmed me. I hammered against it but naturally it wouldn't budge. 'T was far too massive. I tried looking",
                "through the keyhole but all I could see was darkness. After this failure I tried to forget about that wall. But often in my dreams I found myself standing before this door trying to open it. So eventually I started looking for a key. Years passed in real life and in my dreams I kept on looking for the key. I found many but none ever fitted.@ @Finally one day I discovered what I did wrong. I only",
                "searched in my dreams but wasn't it possible that it's actually a real, solid key? So I started to spend my waking hours searching as well. and at least I found it. Ironically it was in possession of my very family. My great-grandfather got it as an gift from a gypsy he saved from drowning. He passed it on to his son when he died and so did my grandfather. and when my father died I was the one to",
                "get it. The key was very old looking and solid gold and from the first moment I held it in my hand I knew it to be the very key. So the next night I went to bed with the key hanging around my neck. and in my dream I found myself still wearing it. What is there left to say. It did open the door. But after all these years I hesitated to step through it. Then with all my courage I did it. I took a",
                "deep breath and the last steps.@ @And what joy. I seemed to be standing in another reality. It was like waking up, though it wasn't the world I knew. The air smelled fresh of nature, strong scents of blossoming flowers and everything was green. I know this sounds stupid but you of all people should be able to understand it.@ @There was no one in sight , at first. Then I saw a dark spot in the sky.",
                "It seemed to be moving and soon I recognized it to be a winged creature. But don't think this being looked anything like you as when it drew nearer it frightenly looked more and more like a creature out of the Abyss. As big as me with black leathery wings. Her skin black as the night she looked as if she came straight from hell. Then she landed right before me and suddenly she didn't frighten me",
                "anymore. Quite the opposite. She was gorgeous. This fallen angel. Love at first sight.@ @She was a dark-dweller no use denying it but her beauty enchanted me. With an inhuman grace she came very close to me. Her red hair was in beautiful contrast to her black wings. She looked me straight in the eyes. Impossible to describe this pair. Their colour was purple with golden spots but that is really an",
                "insufficient description of their fineness. Without saying one word this She-devil kissed and embraced me.@ @Our bodies unconsciously swayed to the shrill, faint piping of the oldest music, a rhythm of wind and water. A tune so very deep and intimate. I felt like I never felt before. I knew at once that with her I'm whole, complete. No one but her...@ @And just as I thought this moment would last",
                "forever, the rooster crowed and I was forced through the ominous door and woke up. This is how it usually goes. In some dreams I can't even find my way to the door but when I find it sooner or later meet her as well. I always have to wake up and the time with her always seems much too short, and there's my wish. Let me sleep here protected by the stones and toadstools and never ever let me wake up",
                "again. I'd rather spend my life in this dream with my fair dark-dweller than here in this gray world in which everyday is just an endless struggle to survive.@ After I finished telling the faerie of my reoccuring dreams, she responded: @You spoke like I expected you to. Thy wish shall be granted. Protected in this magic circle you'll sleep eternally 'till Armageddon wipes everything away.@ She",
                "motioned me to lie down and as I did she made some gestures and chanted words I never herd before. Almost at once I was standing in front of the door to the mysterious land. Without hesitation I stepped through into a new life...");
            case 3 ->
                List.of(
                "THE ARCHER?S LAMENT by Fenwick the bard",
                "Dear reader, sit and let me tell you a tale of a young ranger by the name of Larson, greatest hunter in a village long since forgotten by time. This man was betrothed to wed a young lass by the name of Sigourney and all was happy in his life? until invaders from beyond the Sea of Sand came and burned his village. Though Larson fought bravely, Sigourney was kidnapped and taken to the distant city",
                "of Goratesh.",
                "Larson, being a brave sort, took up his bow and arrows and set out after his love. On his journey he saved Anisha, proud warrior princess of the Mesa Haran and sworn enemy of the men who came from the Sea of Sands. Through the great cities of the Hruntir Coast, down through the Belly of the Great Golem Aranoth and out past Gecko?s Marsh they adventured, saving village and town as they went until,",
                "finally, the Sea of Sand stretched before them. 'If I cannot choose, then I shall have my arrow choose for me, as it is my skill with a bow that has saved one and impressed another.' Larson finally decided. 'I shall blindfold myself shoot an arrow into yonder grove of palm trees. Should the arrow hit a tree, I will marry Sigourney. If it misses, Anisha shall be my bride.' With these words, both",
                "Sigourney and Anisha realized that the man they thought they loved was naught more than a woodsy dolt of a ranger and crept off while Larson was blindfolded. Both lived happy, fruitful lives while Larson went back to his village and grew old alone. And the moral of this story, dear reader? When given a choice, never leave it up to fate, lest you lose it all through indecision...");
            case 4 ->
                List.of(
                "LADY SILVERLEAVES by Keltias",
                "Oh fair Lady Silverleaves, Thy heart didst belong among thine trees, For ever and more thy spirit shall sing, Among sandy shores and mossy things. In misty land by southern sea, Of shrouded shadow, and mystery, Thy example shone, thy virtues bright, And banished back all forces of night.",
                "Oh fair Lady Silverleaves, Thy courage hath art, some few didst see, Thou wispered them, of nature's need, Thou shared thy secrets, and thy creed",
                "As mountains solid, erode to sand, Thy body rests, thy will yet stands For we remember, even as we grieve, We carry thy strength, fair Lady Silverleaves");
            case 5 ->
                List.of(
                "The Empire by Captain Hawkins",
                "This book appears to be the log of a ship called 'The Empire.' The last entry speaks of the burying of a great treasure, and of the growing discontentment of the crew. There's a hastily scrawled note at the end, in different handwriting, that says 'Captain Hawkins won't be makin' no more log entries.'");
            case 6 ->
                List.of(
                "Gargopology Vol. 1 Study by Melinus",
                "Herein this tome are detailed sketches and diagrams of gargoyle skulls, both winged and wingless, and a compilation of what information was gleaned from them. '..I noticed that winged gargoyles and unwinged gargoyles are probably different species. My recent studies regarding some gargoyle skulls obtained from felled corpses on the battlefields suggest some interesting features about them. Winged",
                "gargoyle skulls are extremely dolicocephalic and somewhat thin compared to their smaller unwinged counterparts and while this could have served to enhance their aerodinamicity, it also widened their cranial vault and subsequently their brain size. Unwinged gargoyle skulls are a lot more brachicephalic and with a thicker skull. Their mandibles are also a bit bigger compared to those of winged",
                "gargoyles and they've got 24 teeth (4 more than their relatives). Their nasal cavities are also bigger and this could mean they're more capable of perceiving odors. I've got no evidence to prove that these are olfactive cavities though as they may be a strange sort of ear. Sadly, I still haven't got enough gargoyle samples to know more about these fascinating species, as they have proved to be an",
                "extremely difficult foe. A future study of their costumes may be the key to a faithful reconstruction of their prehistory...'.");
            case 7 ->
                List.of(
                "Snilwit's Big Book of Boardgame Strategy by Snilwit",
                "Chess: Try to control the middle of the board with your knights, bishops and pawns.",
                "Nine Men's Morris: Don't let any of your pieces get trapped in the corners.",
                "Draughts: Keep your pieces along the sides of the board, where they can't be captured.");
            case 8 ->
                List.of(
                "The Book of Spirituality",
                "In your travels through life, remember always that Spirituality embodies the sum of all virtues. Chant the mantra 'om' as you meditate on Spirituality, and all will become clear to you...");
            default ->
                UNKNOWN;
        };
    }

    private static List<String> sign(int quality) {
        return switch (quality) {
            case 0 ->
                List.of("beware of the beast");
            case 1 ->
                List.of("The Spiritual Path");
            case 2 ->
                List.of("The Kings Way");
            case 3 ->
                List.of("Kafiristan Pass");
            case 4 ->
                List.of("For Sale");
            case 5 ->
                List.of("The crypt of Cantrell");
            case 6 ->
                List.of("The crypt of Spector");
            case 7 ->
                List.of("The crypt of Beyvin");
            case 8 ->
                List.of("The crypt of Malone");
            case 9 ->
                List.of("The crypt of Bourbonnais");
            case 10 ->
                List.of("The crypt of Jannati");
            case 11 ->
                List.of("The crypt of Romero");
            case 12 ->
                List.of("The crypt of Dwyer");
            case 13 ->
                List.of("The crypt of Gabriella");
            case 14 ->
                List.of("The Blue Bottle");
            case 15 ->
                List.of("Fool's Pair o' Dice");
            case 16 ->
                List.of("Avatar Lane");
            case 17 ->
                List.of("Bellringer Lane");
            case 18 ->
                List.of("Serpents Loop");
            case 19 ->
                List.of("Keep Out!");
            case 20 ->
                List.of("This way");
            case 21 ->
                List.of("That way");
            case 22 ->
                List.of("Drop to your death!");
            case 23 ->
                List.of("This way");
            case 24 ->
                List.of("That way");
            case 25 ->
                List.of("The Maze Of death!");
            case 26 ->
                List.of("Off Limits!");
            case 27 ->
                List.of("Celestial Garden");
            case 28 ->
                List.of("Please leave your weapons on the table");
            case 29 ->
                List.of("The Well of Humility");
            default ->
                UNKNOWN;
        };
    }

    private static List<String> epitaph(int quality) {
        return switch (quality) {
            case 0 ->
                List.of("seeking a present");
            case 1 ->
                List.of("to give a druid");
            case 2 ->
                List.of("try a bottle of our");
            case 3 ->
                List.of("embalming fluid");
            case 4 ->
                List.of("burma grave");
            case 5 ->
                List.of("as you are now so once was i as i am you shall soon be prepare for death when this you see");
            case 6 ->
                List.of("as i am you shall soon be");
            case 7 ->
                List.of("The crypt of Beyvin");
            case 8 ->
                List.of("The crypt of Malone");
            case 9 ->
                List.of("The crypt of Bourbonnais");
            case 10 ->
                List.of("The crypt of Jannati");
            case 11 ->
                List.of("The crypt of Romero");
            case 12 ->
                List.of("The crypt of Dwyer");
            case 13 ->
                List.of("The crypt of Gabriella");
            case 14 ->
                List.of("Husband the first Sir Cedric burned with fire bold",
                "till his life was quenched with a dagger cold");
            case 15 ->
                List.of("Husband the second Roderic passed with an awful wail",
                "when someone served him poisoned ale");
            case 16 ->
                List.of("Husband the third Walter passed on in his sleep",
                "his thoughts a secret that death will keep");
            case 17 ->
                List.of("Husband the fourth Rogers manner was formal",
                "and stiff till one day he fell off a cliff",
                "but now his bodys a cordial host",
                "to worms and maggots for he's a ghost");
            case 18 ->
                List.of("Husband the fifth Martin left this world of toil",
                "when he fell in a vat of boiling oil");
            case 19 ->
                List.of("Though she outlasted husbands five",
                "now Beth too is no more alive",
                "but as she drew her final breath",
                "she smiled a smile to scoff at death");
            case 20 ->
                List.of("Here lies a man twas known as Ed",
                "So Loud alive so quiet dead");
            case 21 ->
                List.of("Hinges Rusty on your loved ones coffin",
                "tis not a box that youll open often burma grave");
            case 22 ->
                List.of("Golden Lads and Lasses Must",
                "Like Chimney sweepers come to dust");
            case 23 ->
                List.of("This great Musician is not just dozing",
                "Here he lies now decomposing");
            case 24 ->
                List.of("Here Lies Johns body we lost his head",
                "but he doesnt need it because hes dead");
            case 25 ->
                List.of("as you are now so once was I",
                "as I am now you soon shall be",
                "Prepare for death when this you see");
            case 26 ->
                List.of("On his wifes birthday Ralph Was Clever",
                "A Tombstones the gift that lasts forever burma grave");
            case 27 ->
                List.of("here lies the wretched remains of the archmage flain",
                "buried where he was slain");
            case 28 ->
                List.of("here lies captain hawkins he died a hard death",
                "and he deserved it");
            case 29 ->
                List.of("here lies Quenton Beloved Father and friend");
            case 30 ->
                List.of("here lies Gwen Gone too soon");
            case 31 ->
                List.of("here lies Kindor killed by a Shadowlord");
            case 32 ->
                List.of("here lies heywood 1-1-136");
            case 33 ->
                List.of("here lies Slim 1-1-136");
            case 34 ->
                List.of("here lies Banter 1-1-136");
            case 35 ->
                List.of("here lies Demitry 1-1-136");
            case 36 ->
                List.of("here lies Bulbous 1-1-136");
            case 37 ->
                List.of("here lies Rushin 1-1-136");
            case 38 ->
                List.of("here lies Rogi");
            case 39 ->
                List.of("here lies Isaac");
            case 40 ->
                List.of("Here lies S.J.",
                "He came he saw he raged");
            case 41 ->
                List.of("Here lies Alex C.",
                "His treasure Confiscated");
            case 42 ->
                List.of("Here lies Odkin",
                "His work Unfinished");
            case 43 ->
                List.of("Anten Nom",
                "To have lacked a name");
            case 44 ->
                List.of("kahmanizende manchar",
                "Sacrificial remains");
            case 46 ->
                List.of("Here lies Phil",
                "Grifting aint easy");
            case 47 ->
                List.of("In memory of Kate",
                "Vanished without a trace");
            default ->
                UNKNOWN;
        };
    }

    private static List<String> scroll(int quality) {
        return switch (quality) {
            case 52 ->
                List.of("The bearer of this letter is granted permission to visit the solitary confinement cells in the Yew city jail. This permission is given by my hand this day. -- Lenora.");
            case 53 ->
                List.of("From the desk of Lord British Honourable jailer, As decreed by Lord British, the completion of the sewer systems beneath the city will proceed. Construction of the sewers will require demolition of the Royal Prison. Upon our liege's orders I have arranged for the transport of the remaining prisoners, Drudgeworth and Saduj, to the prison in Yew. Pridgarm, jailer of Yew, hath",
                "been instructed to put these dangerous criminals in solitary confinement. The transport carriage will be waiting outside the castle gates at midnight in two days, as to not disturb the townsfolk with their mad ravings. Thou wilt accompany the prisoner transport to Yew, and a hefty purse of gold and a promotion is waiting for thee once the transport hath been completed. Contact",
                "me personally if thou hast any questions, our liege is much too busy as of late. Chuckles, on behalf of Lord British");
            case 54 ->
                List.of("This scroll contains Captain Johne's notes on the gargoyle language. After studying it for a while, you are now able to understand them!");
            case 55 ->
                List.of("Michael I beseech thee.. give me more time to repay my debt to you. Our nets have been empty as of late, so income is sparse. I promise that the money will come up, I just need more time. Marney means everything to me and she's all I have left. If not for me, grant the time for Marney's sake. Please consider mine request, and I will give thee the money owed. Quenton");
            case 56 ->
                List.of("With love, from cousin Manrel.");
            case 57 ->
                List.of("Ship deed to the Lady o' the Sea, commissioned by Fentrissa of Bucaneer's Den.");
            case 58 ->
                List.of("Sir Garen, I have received word from Sir Geoffrey that the Shrine of Honor hath also fallen prey to the gargoyles. Since thou'rt already in Trinsic on thy last assignment, I need thine assistance. Thy new assignment is to scout out the Shrine of Honor and gauge the size of the occupying force. Reinforcements are scarce and must be routed to areas where there are the most",
                "gargoyle activity. Respond quickly, and may the virtues be with thee. In honor -Sir Aiden");
            case 59 ->
                List.of("Plans for the construction of a hot air balloon First you must have a wicker balloon basket made, large enough to carry several passengers. Then you'll need a big iron cauldron, to hold a fire to generate the hot air. Next you must have a huge bag sewn out of silk, to hold the hot air in. Lastly, get enough rope to tie the balloon securely to the basket. Once you've gathered",
                "all of these together, use these plans to assemble them. When flying your balloon, you'll find that a ship's anchor makes the best ballast, and is also useful for stopping the balloon where and when you wish.");
            case 60 ->
                List.of("By proclamation of Lord British this is an official document denoting ownership of the heretofore mentioned sailing vessel. Forgery of this title is prohibited under law no. 1989832.A5, section 809. DEED SHIP NAME: Golden Hinde COMPLETION DATE: 7-08-0160 INSPECTION DATE: 7-12-0160 SHIPWRIGHT: Peer of Jhelom");
            case 61 ->
                List.of("UOR Resume");
            case 62 ->
                List.of("Strange.. this letter is stained with blood.. Quenton- My patience with you has run out after our last meeting, as I have come back empty without payment. I don't run a charity, and you've had plenty of time to repay thy loan. The next time I come into town, you better have my money ready. If you have nothing but more excuses for me, I might be inclined to take some",
                "collateral... I'm sure Marney wouldn't mind.. You have until tomorrow eve. I'll return in the night, at our pre-arranged meeting place. Don't be late, and don't come empty handed. -Michael");
            case 63 ->
                List.of("Dearest Michael- I count down the hours until we meet again. You are a lone beacon of light in my darkness since my father was killed by the gargoyles. I have decided to come with you on the voyage you mentioned to me in your last visit to town. I look forward to the voyage with you and seeing the world, since I've never seen much beyond mine home. Yorl has forbidden me from",
                "seeing you, so we will need to meet up in secret. I will be waiting for you at the docks before midnight in three days. Yorl will be asleep by then and I can leave him a letter that he will find on the docks once we have left. Until next we meet, I shall be thinking of thee. -Marney");
            case 64 ->
                List.of("If you're looking for the clue, there's something for you under a plant in Serpent's Hold.");
            case 65 ->
                List.of("This scroll is filled with Lord British's notes on his astronomical observations.");
            case 66 ->
                List.of("Ship deed to the Majestic Seahorse, commissioned by Peer of Jhelom.");
            case 67 ->
                List.of("Ship deed to the Beckoning Siren, commissioned by Trebor of Minoc.");
            case 68 ->
                List.of("Your next hint is under a beehive in Minoc.");
            case 69 ->
                List.of("You're doing well! Next you should search the harpsichord in the Blue Bottle Tavern.");
            case 70 ->
                List.of("Well done! Now go search the beds in the jail in Yew.");
            case 71 ->
                List.of("Most people would have given up by now... But since you haven't, you can find the next hint under a cauldron in New Magincia.");
            case 72 ->
                List.of("You're almost there! Search the stone lions in Lord British's castle.");
            case 73 ->
                List.of("Ho eyo he hum! You've won, you've won! Go to Iolo's hut and ask Smith the horse to tell you the clue!");
            case 74 ->
                List.of("This scroll is filled with Lord British's notes on his astronomical observations.");
            case 75 ->
                List.of("I look to the moon and stars, Somewhere underneath of them she's there..");
            default ->
                UNKNOWN;
        };
    }

    private static List<String> gargish(int quality) {
        return switch (quality) {
            case 0 ->
                List.of("The Book of Ritual by Naxatilor the Seer",
                "Heed well as I, Naxatilor, write of how I brought the Codex to our land and thereby ushered in the time of prosperity: With the help of the Lensmaker I crafted the Vortex Lens, by which I could see the Codex where it originally rested. I created the Vortex Cube to focus the power of the Moonstones and draw the Vortex down to the world. Then I used the lens to form an image of",
                "the Codex upon the cube. The Vortex touched our plane, the image became solid, and the Codex was brought down to be used properly by our race!");
            case 1 ->
                List.of("The Book of Administration",
                "For countless ages, we winged ones have led the wingless ones. This is right and proper. But we must always remember that they are no less valuable than we.",
                "A body with no head cannot move. But neither can a body with no legs. All must function in unity if anything is to be achieved. So guide the wingless ones, and keep them from paths of error. But guide them with respect..");
            case 2 ->
                List.of("The Book of The Underworld",
                "Deep below the land there is another land. In that land live many strange creatures. The most interesting of these creatures look something like our wingless ones. These daemons, however, are pale and soft. Some say that these daemons from the underworld can speak. And, to be sure, they make sounds that are similar to our language.",
                "But as everyone knows, no creature without wings is truly intelligent. Fables of talking daemons must be discredited...");
            case 3 ->
                List.of("The Book of Prosperity",
                "Long ago, the great seer Naxatilor summoned the Codex into the world. Thus began the great time of prosperity. The Codex was placed within the Temple of Singularity, there to be viewed by those requiring its knowledge. The seers of the land, led by Naxatilor, protected the Codex with a forcefield. Only those upon sacred quests for wisdom are allowed to reach and read the Codex.",
                "Within the Codex is written the one right and true answer to any problem. One has but to reach the Codex, read it, and interpret its advice properly. With perfect wisdom and infallible knowledge, all that remains is to have the control, passion and diligence required to follow the proper course. These are the underpinnings of our society, and so our race is able to use the",
                "Codex wisely and well. This is the reason why the Codex exists: to lead the gargoyle race to ultimate prosperity...");
            case 4 ->
                List.of("The Book of Family",
                "When a child hatches from his egg, he is born without wings. But even from birth one can tell whether a child will grow up to be a winged or a wingless one. The wingless ones cannot speak, and lack the intelligence of the winged ones. They must be guided. The winged ones are few, but they are entrusted with the intelligence and wisdom of the race. They must guide. Both winged",
                "and wingless ones spring from the same eggs, and both belong to the same family. All function as a single whole, to better maintain the struggle for survival in our world.");
            default ->
                UNKNOWN;
        };
    }

    private static List<String> plaque(int quality) {
        return switch (quality) {
            case 0 ->
                List.of("librum chamber");
            case 1 ->
                List.of("Codex of Ultimate Wisdom");
            case 2 ->
                List.of("Vortex Chamber No Admittance");
            case 3 ->
                List.of("Human Chamber");
            case 4 ->
                List.of("Naxatilor the seer");
            case 5 ->
                List.of("Lord Draxinusom");
            case 6 ->
                List.of("Healer");
            case 7 ->
                List.of("Goodscrafter");
            case 8 ->
                List.of("Foodmaker");
            case 9 ->
                List.of("Weaponsmith");
            case 10 ->
                List.of("The Hall Of Knowledge");
            case 11 ->
                List.of("The Sacrificial Slab");
            case 12 ->
                List.of("Here lie the honored remains of those who have been sacrificed");
            case 13 ->
                List.of("Within this chamber rests the bones of kings.");
            case 14 ->
                List.of("Here lie those that had no names");
            case 15 ->
                List.of("The Vortex Lens");
            case 16 ->
                List.of("The Vortex Cube");
            case 17 ->
                List.of("The Altar Of Singularity");
            case 18 ->
                List.of("The Book Of Circles");
            case 19 ->
                List.of("The Book of Prophesies");
            default ->
                UNKNOWN;
        };
    }
}
