void showBook1 ()
 
{
 var SOUND_BOOK = 14;
         //Play book sound:
 
         UI_play_sound_effect2(SOUND_BOOK, item);
 
  
         //Start book mode for current item:
 
         book_mode();
 
}
 
  
void book shape#(1171) ()
{
	var player_name = getAvatarName();
	var qual = UI_get_item_quality(item);
    var msg;
	var sound;
    if (event == DOUBLECLICK)
    {
	 
// * denotes page break
// ~ equals 'enter' for space
		if (qual == 0)
        {
		   showBook();

                        
			say("~~ ~~Captain's log - The Empire~~",
 
                                 "~~by Ventara~~",
 
		  "~~Day 1- I, Ventara, now Captain of the Empire in the post-Hawkins era, set sail with a new crew in search of Hawkins' treasure without the aid of the complete map. The others have retired, and will ne'er expect that I'll keep looking! I'll keep it all to meself!*");
		
		  say("~~Day 10 ~~The crew be still in good spirits. My former shipmates proberly don't even know I slipped out o' the 'Den yet with the Empire, too drunk in celebration over Hawkins' demise. I be too calculating for them scumbags. The blood o' Hawkins didn't even dry on the timbers of the Empire before I plotted my next move!*");

		  say("~~Day 14 ~~Narrowly evaded the Royal Navy. The Empire still be a grand vessel, and with Ventara as Captain, we'll ne'er be caught. Will stop soon on a nearby island to patch a hole from the cannonball that grazed the ship. Blasted Lord British and his Navy!*");

		  say("~~Day 23 ~~After a few false leads, I am confident that this next island be the one that Hawkins buried his swag. We'll reach it by sundown. The crew eagerly awaits the treasure... the greedy bastards.*");

		  say("~~Day 24 ~~So I was wrong. No treasure here. Slight miscalculation, blasted sextant! Damn Hawkins' wretched soul!*");
		
		  say("~~Day 30 ~~They were eying me again today. Those rats don't think I know, but I know. 'Twas the same look we gave Hawkins before we gutted him. But they'll not get Captain Ventara, oh no. I knows their plots. The promise of treasure will only negate their bloodlust for so long, but I feel I am close to the treasure...*");

		  say("~~Day 33 ~~Sent me first mate to a watery grave as an example to anyone thinking any idears. I'll not share my treasure with these dogs. I will use them long enough to get to the location where the treasure is buried. I believe I can lose them along the way, I'll remember where our traps were set. I'll retire a very rich man.*");

		  say("~~Day 45 ~~Damn the storms.. visibility is low. The past several days the waters have been rough due to the earthquakes. The crew begs me to abandon the expedition. I'll have none o'that! They'll not keep me from the treasure! Through the storm, I can see the monolith that marks the spot! This is it!*");
 

 
                 }
	
		else if (qual == 1)
		{
 
			showBook();
                        
			say("~~ A CITY DWELLER GUIDE TO THE COUNTRYSIDE ~~ ",
 
                                 "~~by LaFey~~~~*");
 
			say("~~Within this volume the author, an inhabitant of Britain, describes his countryside strolls with particular emphasis on the inns, taprooms and patrons therein.~~~");
		
			say("...and when I reached Paws the light was already fading and a cold breeze was blowing from the east. The quaint village inn beckoned me inside invitingly. It was only a matter of wiping my dusty boots and before long I sat with the local folk, sipping from ceramic mugs and discussing threads, fabrics or local gossip. The ale was sufferable and the cost a trifle. After I had opened my pouch to buy a third round the conversation shifted from the affairs of weavers to the affairs of the court...");




		}
	
	else if (qual == 2)
	{
 
		showBook();
 
                        
		say("~~ DAEMON DREAM  ~~ ",

								 "~~by Dom~~~~*");

		say("~~Once I spent some time far away in the north. A legendary country in which the ancient druids are said to have celebrated their secret rites. But these dark ages are long gone, as I thought. I stayed with some old friends of the family in a small town. At this time I didn´t feel too well. The world didn´t seem very attractive to me. In my sleep my dreams were troublesome and when I was awake I didn´t feel in tune with the flow of everyday life. At daytime I longed for a dreamful night and at night I dreaded the coming long cruel day. So I decided to take some time and as you will read the events proved me right.~");
		
		say("As I had nothing else to do I often went for long walks exploring the country. One day I strolled through the woods though I knew better as the villagers had repeatedly warned me against it. They claimed that the forest was haunted. Strange lights and noises have been seen and heard. Inhuman creatures were said to live there. The stories of inexplicable things happening were plenty. But I sneered at all this superstitious nonsense. We live in a modern age so why heed such foolish warnings. At least I thought them foolish.~~");

		say("After hours of nature´s beauty I came upon an odd circular clearing where everything seemed peaceful and quiet. It was a nice day and I was a little exhausted so I decided to rest some time. I lay down in the opening and the afternoon sun. It didn´t take me long and my eyelids felt heavy and I couldn´t stay awake anymore. Before I was lost in a dreamless sleep it briefly struck me that the clearing lay in a perfect ring of odd-shaped stones and toadstools. But then my thoughts were already too confused to make anything of it...~~");

		say("Hours later I woke up and it was already dark. I looked up at the sky. The moon was full. I began to feel uncomfortable as I had to think about the superstitious locals who´d told me repeatedly that strange things used to happen in these so-called mystical woods. Then I remembered that I was standing in a circle of stones and toadstools and isn´t there a story to those rings? I decided that it was high time to take a fast exit and get out of this forest. But as soon as I got near the edge of the circle the stones emitted a strange green light and I could hear a faint chanting. I had to slap myself to see if I was by chance still asleep and only dreaming, but the pain only stung and the light just shone brighter.~~");

		say("Suddenly, there were small dark spots in the light which drew closer to me. I could make out that these were some kind of creatures which looked like faerïes. Faerïes??!! You know, very small naked people with wings who are often mentioned in old tales, songs and legends. I always thought they were just that - legends. Obviously they were real - or me just a nutcase. They flew gracefully around me and I overheard them speaking about me in their delicate thin voices. I was astonished and just stood there watching these beautiful entities.~~");

		say("They then disappeared, all but one. She was obviously a female specimen and quite a beauty. She seemed slightly bigger as the others and she had an air about her that demanded unshared attention. She hovered on eye-level with me and began to speak :~~");
		
		say("@Human fool! How dare you intrude our peaceful forest? Aren´t you satisfied destroying the world outside? Must you bring your human destructiveness even here? Are you willing to take this place as well?@~~");
				
		say("@I ... I didn´t mean to disturb you and I regret deeply what my people did to our home. In trying to escape and to find a little peace I came here. I humbly apologize my intruding. There was no ill intended.@ I replied.~~");

		say("@Mortal, I know you very well and this was just a little test. To see if you changed in these past ages.@~~");

		say("@Now wait a minute! Do I have this right? You know me? Ages? May I ask you what you are talking about?@~~");

		say("@Listen! Know that I´m the Queen of the faerïes and thus knew a long time ago that you would eventually be lead to this place again. In ancient times it was decided to grant you a wish if you are able to answer a simple question.@~~");
		
		say("@Again?@ I questioned. @Never before in my life was I here. How do I deserve a wish? I´m no one special, just a ...@~~");

		say("@You are far more. You always were. A friend of my people. In every life you helped us with your magic and now we are going to give you what your heart desires.@~~");

		say("@Magic? I know nothing of magic and I certainly don´t believe in reincarnation ... But I also don´t believe in faerïes. and now I´m standing here in green light, arguing with the very Queen of the faerïes. It´s more probable that I drank to much in the tavern and I just dream this.@~~");	

		say("@´Tis no dream and let me assure you in former life, you were quite a magician. But now enough of this foolish talk. I know you, rest assured. Never could I mistake your bright burning light for someone else´s. Listen! I´ll ask you now a question that will change your life. Name the five elements ancient mages knew to master.@~~");

		say("I answered, @That´s easy. It´s fire, water, earth. air and...@ A fifth element? I never before heard of another element. What the ... was she talking about anyway. Me a magician! Ha! Who was the crazy person here? What element...@ I thought.");

		say("As I strenuously thought about magic and a fifth element something deep in me stirred. Ancient knowledge flooded my consciousness but it was gone before I could really grasp it. But I could then clearly see the truth in her words and most importantly, I knew the answer to her little quiz.~~");

		say("@It´s ether!@, I exclaimed.~~");

		say("@Congratulations@ said the faerie. @I had my doubts you could remember these very old lessons but you did it. Now, think of your deepest desire. Name it and your wish shall be granted.@~~");

		say("@You know, I have this dream that haunts me. At first it was quite harmless but now it´s very disturbing and everybody I tell this dream thinks me mad. I will tell you the whole story. Years ago, in one of my dreams I came upon a big wall. The height of it you can´t even begin to imagine. I became curious what would lie behind this wall and I spent many a night looking for a way to the other side.@");

		say("@One night dreaming I found a big, wooden, ancient-looking door. I was happy but that lasted only for a moment as I found the door locked. Desperation overwhelmed me. I hammered against it but naturally it wouldn´t budge. ´T was far too massive. I tried looking through the keyhole but all I could see was darkness. After this failure I tried to forget about that wall. But often in my dreams I found myself standing before this door trying to open it. So eventually I started looking for a key. Years passed in real life and in my dreams I kept on looking for the key. I found many but none ever fitted.@");

		say("@Finally one day I discovered what I did wrong. I only searched in my dreams but wasn´t it possible that it´s actually a real, solid key? So I started to spend my waking hours searching as well. and at least I found it. Ironically it was in possession of my very family. My great-grandfather got it as an gift from a gypsy he saved from drowning. He passed it on to his son when he died and so did my grandfather. and when my father died I was the one to get it. The key was very old looking and solid gold and from the first moment I held it in my hand I knew it to be the very key. So the next night I went to bed with the key hanging around my neck. and in my dream I found myself still wearing it. What is there left to say. It did open the door. But after all these years I hesitated to step through it. Then with all my courage I did it. I took a deep breath and the last steps.@");
		
		say("@And what joy. I seemed to be standing in another reality. It was like waking up, though it wasn´t the world I knew. The air smelled fresh of nature, strong scents of blossoming flowers and everything was green. I know this sounds stupid but you of all people should be able to understand it.@");

		say("@There was no one in sight , at first. Then I saw a dark spot in the sky. It seemed to be moving and soon I recognized it to be a winged creature. But don´t think this being looked anything like you as when it drew nearer it frightenly looked more and more like a creature out of the Abyss. As big as me with black leathery wings. Her skin black as the night she looked as if she came straight from hell. Then she landed right before me and suddenly she didn´t frighten me anymore. Quite the opposite. She was gorgeous. This fallen angel. Love at first sight.@~~");

		say("@She was a dark-dweller no use denying it but her beauty enchanted me. With an inhuman grace she came very close to me. Her red hair was in beautiful contrast to her black wings. She looked me straight in the eyes. Impossible to describe this pair. Their colour was purple with golden spots but that is really an insufficient description of their fineness. Without saying one word this She-devil kissed and embraced me.@");

		say("@Our bodies unconsciously swayed to the shrill, faint piping of the oldest music, a rhythm of wind and water. A tune so very deep and intimate. I felt like I never felt before. I knew at once that with her I´m whole, complete. No one but her...@");

		say("@And just as I thought this moment would last forever, the rooster crowed and I was forced through the ominous door and woke up. This is how it usually goes. In some dreams I can´t even find my way to the door but when I find it sooner or later meet her as well. I always have to wake up and the time with her always seems much too short, and there´s my wish. Let me sleep here protected by the stones and toadstools and never ever let me wake up again. I´d rather spend my life in this dream with my fair dark-dweller than here in this gray world in which everyday is just an endless struggle to survive.@~~");

		say("After I finished telling the faerie of my reoccuring dreams, she responded:~~");

		say("@You spoke like I expected you to. Thy wish shall be granted. Protected in this magic circle you´ll sleep eternally ´till Armageddon wipes everything away.@ She motioned me to lie down and as I did she made some gestures and chanted words I never herd before. Almost at once I was standing in front of the door to the mysterious land. Without hesitation I stepped through into a new life...");

	}
	else if (qual == 3)
	{
 
		showBook();
 
                        
			say("~~THE ARCHER’S LAMENT ~~ ",
 
                                 "~~by Fenwick the bard~~~~*");
 
		  say("~Dear reader, sit and let me tell you a tale of a young ranger by the name of Larson, greatest hunter in a village long since forgotten by time. This man was betrothed to wed a young lass by the name of Sigourney and all was happy in his life… until invaders from beyond the Sea of Sand came and burned his village. Though Larson fought bravely, Sigourney was kidnapped and taken to the distant city of Goratesh.~*");
		
		  say("Larson, being a brave sort, took up his bow and arrows and set out after his love. On his journey he saved Anisha, proud warrior princess of the Mesa Haran and sworn enemy of the men who came from the Sea of Sands. Through the great cities of the Hruntir Coast, down through the Belly of the Great Golem Aranoth and out past Gecko’s Marsh they adventured, saving village and town as they went until, finally, the Sea of Sand stretched before them.~~");

		  say("'If I cannot choose, then I shall have my arrow choose for me, as it is my skill with a bow that has saved one and impressed another.' Larson finally decided. 'I shall blindfold myself shoot an arrow into yonder grove of palm trees. Should the arrow hit a tree, I will marry Sigourney. If it misses, Anisha shall be my bride.'~~");

		  say("With these words, both Sigourney and Anisha realized that the man they thought they loved was naught more than a woodsy dolt of a ranger and crept off while Larson was blindfolded. Both lived happy, fruitful lives while Larson went back to his village and grew old alone.~~");

		  say("And the moral of this story, dear reader? When given a choice, never leave it up to fate, lest you lose it all through indecision...");
    }

	else if (qual == 4)
	{
		showBook();
 
                        
			say("~~LADY SILVERLEAVES ~~ ",
 
                              "~~by Keltias~~~~*");
 
		  say("~Oh fair Lady Silverleaves,");
		  say("Thy heart didst belong among thine trees,");
		  say("For ever and more thy spirit shall sing,");
		  say("Among sandy shores and mossy things.~~");

		  say("In misty land by southern sea,");
		  say("Of shrouded shadow, and mystery,");
		  say("Thy example shone, thy virtues bright,");
		  say("And banished back all forces of night.~~*");

		  say("Oh fair Lady Silverleaves,");
		  say("Thy courage hath art, some few didst see,");
		  say("Thou wispered them, of nature's need,");
		  say("Thou shared thy secrets, and thy creed~~*");

		  say("As mountains solid, erode to sand,");
		  say("Thy body rests, thy will yet stands");
		  say("For we remember, even as we grieve,");
		  say("We carry thy strength, fair Lady Silverleaves~");
	

	}
 

	else if (qual == 5)
	{
		showBook();
              
		say("~~The Empire ~~ ",
 
		   "~~by Captain Hawkins~~~~*");
 
		say("~This book appears to be the log of a ship called 'The Empire.' The last entry speaks of the burying of a great treasure, and of the growing discontentment of the crew. There's a hastily scrawled note at the end, in different handwriting, that says 'Captain Hawkins won't be makin' no more log entries.'");

	}
 

	else if (qual == 6)
	{
 
		showBook();

                        
		say("~~Gargopology Vol. 1 ~~ ",
 
			   "~~Study by Melinus~~~~*");
 
		  say("~Herein this tome are detailed sketches and diagrams of gargoyle skulls, both winged and wingless, and a compilation of what information was gleaned from them.");

		  say("~'..I noticed that winged gargoyles and unwinged gargoyles are probably different species.
		My recent studies regarding some gargoyle skulls obtained from felled corpses on the battlefields suggest some interesting features about them.~

		Winged gargoyle skulls are extremely dolicocephalic and somewhat thin compared to their smaller unwinged counterparts and while this could have served to enhance their aerodinamicity, it also widened their cranial vault and subsequently their brain size.~

		Unwinged gargoyle skulls are a lot more brachicephalic and with a thicker skull. Their mandibles are also a bit bigger compared to those of winged gargoyles and they've got 24 teeth (4 more than their relatives). Their nasal cavities are also bigger and this could mean they're more capable of perceiving odors. I've got no evidence to prove that these are olfactive cavities though as they may be a strange sort of ear.~

		Sadly, I still haven't got enough gargoyle samples to know more about these fascinating species, as they have proved to be an extremely difficult foe. A future study of their costumes may be the key to a faithful reconstruction of their prehistory...'.");


	}

	else if (qual == 7)
	{
		showBook();
 
		say("~~Snilwit's Big Book of Boardgame Strategy ~~ ",
	 
	   "~~ by Snilwit~~~~*");
				 
		say("~~Chess: Try to control the middle of the board with your knights, bishops and pawns.  ~~* ");
				
		say("~~Nine Men's Morris: Don't let any of your pieces get trapped in the corners. ~~*");
				
		say("~~Draughts:  Keep your pieces along the sides of the board, where they can't be captured.");
                
	}
	else if (qual == 8)
	{
		if (!gflags[LEARNED_MANTRA_SPIRITUALITY])
		{
			gflags[LEARNED_MANTRA_SPIRITUALITY] = true;
		}
		showBook();
		say("~~The Book of Spirituality~~*");

		say("~~In your travels through life, remember always that Spirituality embodies the sum of all virtues. Chant the mantra 'om' as you meditate on Spirituality, and all will become clear to you...~~");
	}
/*
	else if (qual == 9)
	{
//		if (gflags[READ_GARGISH_SCROLL])
//		{
			showBook();
			say("~~The Book of Ritual~~");
			say("~~by Naxatilor the Seer~~");
			say("~~Heed well as I, Naxatilor, write of how I brought the Codex to our land and  thereby ushered in the time of prosperity:*
			With the help of the Lensmaker I crafted the Vortex Lens, by which I could  see the Codex where it originally rested.*
			I created the Vortex Cube to focus the power of the Moonstones and draw  the Vortex down to the world.*
			Then I used the lens to form an image of the Codex upon the cube.*
			The Vortex touched our plane, the image became solid, and the Codex was  brought down to be used properly by our race!");
			if (!READ_BOOK_RITUAL)
				gflags[READ_BOOK_RITUAL] = true;
//		}
//		else
//		{
//			showBook();
//			say("~~Kodeks rit~~*");
			
//			say("~~vervid ben kua i, naksatilor, skri kuo i porle kodeks uide terreg ew estade kalle ante tim benommani: ku auks lorrelinlem i beninle vorteks lorrel, o kua i le vid kodeks kuater lem terinit anporle. i inle vorteks kuad re inbet grav ok orblap ew trakpor vorteks destrak termur. estatim i perle lorrel re inuislor kodeks ad kuad. vorteks tanle uide terailem, uislor inle ailemde, ew kodeks porle des re perle bende pa uide zenmur.~~");
			
//		}
	
	}
*/

	else
	{
 
		showBook();
		say("This is not a valid scroll QUAL attribute!  Stop cheating!");
 
	}
				 
				 
				 
				 
				 
				 
				 
 
         
 
  }

 
}
 
 
 
