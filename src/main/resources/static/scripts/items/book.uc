void showBook2 ()
{
	var SOUND_BOOK = 14;
    
	//Play book sound:
    UI_play_sound_effect2(SOUND_BOOK, item);
 
  
	//Start book mode for current item:
	book_mode();
 
}

/***************
	* The list of in game books: 
	
			Quality/Title/(Writer/note):
		0 - Morgan's Guide to Unifinished Novels (by Morgan) --- Unifinished is spelled like that in-game. - REPLACED W/ U6 BOOK
		1 - "How Death Affects Those Who Work Around It With Regularity" - REPLACED W/ U6 BOOK
		2 - My Notebook (by Alagner) - REPLACED W/ U6 BOOK 
		3 - Observations of Black Rock (by Rudyom The Mage) - REPLACED W/ U6 BOOK
		4 - Stranger in a Strange Land (by Robert Heinlein)
		5 - Chitty-Chitty-Bang-Bang (by Ian Fleming)
		6 - The Wizard of Oz (by Frank L. Baum)
		7 - Hubert's Hair-Raising Adventure (by Bill Peet)
		8 - Records of the High Court of Yew - REPLACED W/ U6 BOOK
		9 - Morfin of Paws, Ledger of Venom Sales - REPLACED W/ U6 BOOK
		10 - Ultima: The Avatar Adventures (by Rusel DeMaria and Caroline Spector) REPLACED W/ U6 BOOK
		11 - Everything An Avatar Should Know About Sex: --- Empty book, hahaha
		12 - Encyclopedia Britannia (Volume I. A - E.)
		13 - Encyclopedia Britannia (Volume II. F - L.)
		14 - Encyclopedia Britannia (Volume III. M - P.)
		15 - Encyclopedia Britannia (Volume IV. Q - U.)
		16 - Encyclopedia Britannia (Volume V. V - Z.)
		17 - Key to the Black Gate. --- Joke, supposedly a hint book  - REPLACED W/ U6 BOOK
		18 - Collected Plays (by Raymundo) - REPLACED W/ U6 BOOK
		19 - No Time to Dance (by B.A. Morler.)
		20 - The Silence of Chastity (by I.M. Munk.)
		21 - Murder by Mongbat (by J. Dial.)
		22 - Dolphin in the Dunes (by Pietre Hueman.)
		23 - Mandibles (by Peter Munchley.)
		24 - The Book of the Fellowship (by Batlin of Britain.) - REPLACED W/ U6 BOOK
		25 - Lord British - The biography of Britannia's longtime ruler (by K.Bennos)
		26 - Gargoyle Like Me (by Darok.) - REPLACED W/ U6 BOOK
		27 - To be or not to be (by Wislem.)
		28 - Book of Prophecy (by Naxatilor the Seer)
		29 - The Book of Forgotten Mantras.
		30 - Struck Commander (by Gilberto) //REPLACED W/U6 BOOK
		31 - Gone With The Wisp (by Margareta Mitchellino.)
		32 - Karenna's Workout (by Karenna.)
		33 - Karenna's Pregnancy Workout (by Karenna.)
		34 - Karenna's Total Body Workout (by Karenna.)
		35 - The Five Stages of Lawn Care (by A.P. Berk.)
		36 - And Then There Was Karen... (by B. MacDae)
		37 - The Intrinsic Complexities of Investigating a new Species of Flora in the Land of Britannia (by Perrin)
		38 - Ringworld (by Larry Niven)
		39 - The Apothecary's Desk Reference (by Fetoau)
		40 - Magic and the Art of Horse-and-Wagon Maintenance
		41 - Jesse's Book of Performance Art (by Jesse.)
		42 - The Write Stuff (by Perrin)
		43 - That Beer Needs a Head on It! (by Yongi)
		44 - The Provisioner's Guide to Useful Equipment (by Dell)
		45 - The Accedens of Armoury (by Legh)
		46 - The Bioparaphysics of the Healing Arts (by Lady Leigh)
		47 - What Color is Thy Blade? (by Menion)
		48 - The Blacksmith's Handbook (by Christopher)
		49 - Thirteen Months in a Year (by Euralyn)
		50 - The Day it Didn't Work (by R. Allen G.)
		51 - No One Leaves (by R. Allen G.)
		52 - A Complete Guide to Britannian Minerals, Precious, and Semi-Precious Stones (by B. Ledbetter)
		53 - Trees, and then Some! (by Ben)
		54 - Bloodied Blades and Buxom Beauties (A.G. Fishmor)
		55 - The Hundred and Eleven Year, Three-Month, Seven-Day War (by Perrin)
		56 - Black Moon, Red Day (by Euralyn)
		57 - Two in the Fold (by Morian)
		58 - The Forest of Yew (by Taylor)
		59 - This Olde Ship (by Owen of Minoc)
		60 - The Carver Chronicles (by Morfin)
		61 - Hero Fertilizer (by Werdron)
		62 - What could be left but the Ashes (by N. Flaims)
		63 - The Summer of my Satisfaction (by Plexes)
		64 - Hither Comes The Rain (by Perrin)
		65 - White Rain (by Perrin)
		66 - Milord Conduct (by Aleina)
		67 - To The Death! (by Zaksam)
		68 - Blade of the Gryphon Barony (by Pebrogdy)
		69 - The Winning Number (by A.P. Berk)
		70 - The Scent of Valor (by Wetterson)
		71 - How The West Was (by Yuclydia)
		72 - Thy Message Received! (by For-Lem. Translated by Jillian)
		73 - Ribald Encounters (by Madden)
		74 - The Knight and the Thief (by Hobbs)
		75 - The Trio (by Leepeartson)
		76 - The Black Compendium (Written by Mondain, with annotations by the enchantress Minax and magical formulae by the hellspawn Exodus.)
		77 - No Way to Jump (by Desmonth)
		78 - Stealing the Wind (by Brianna)
		79 - Brommer's Flora (by Brommer)
		80 - Brommer's Fauna (by Brommer)
		81 - Brommer's Britannia (by Brommer) --- Shows a world map upon use
		82 - Up is Out (by Goodefellow)
		83 - Weaving (by Carlyn)
		84 - Follow the Stars (by Laurnen)
		85 - How to Conquer the World in Three Easy Steps (by Maximillian the Amazingly Mean)
		86 - Tren I, II, III, IV, . . . XVII
		87 - Sir Kilroy (Anonymous)
		88 - My Cup Runneth Over (by Marseine)
		89 - Spring Planting, Autumn Harvest
		90 - Shoot the Moon (by Oswauld)
		91 - Outpost (by Gasreth)
		92 - Landships (by Equinestra)
		93 - Landships of War (by Equinestra)
		94 - Why Good Mages Like Black Magic (by Magus)
		95 - When Starts The Adventure (by Sabra)
		96 - What a Fool Believes (by P. Nolan)
		97 - The Complete History of the Lute (by Devonaillion, with foreword by the Master Bard, Iolo)
		98 - Birds of Britannia (by Brother Wayne)
		99 - I am not a Dragon (by Thomson)
		100 - The Dragon Compendium (by Perrin)
		101 - The Journal of Garret Moore --- Found on Ambrosia
		102 - The Transitive Vampire, by Karen Elizabeth Gordon
		103 - The Tome of the Dead (by Suvol Shadowface)
		104 - Artifacts of Darkness (by Mordra Morgaelin)
		105 - The Light Until Dawn (by Drennal)
		106 - Codavar (by Nexa)
		107 - Ritual Magic (by Nicodemus)
		108 - Pathways of Planar Travel (by Nicodemus)
		109 - Enchanting Items for Household Use (by Nicodemus)
		110 - Miscellaneous Cantrips (Anonymous)
		111 - Modern Necromancy (by Horance)
		112 - The Symbology of Runes (by Smidgeon the Green)
		113 - The Bunk and Stool (Register)
		114 - The Modest Damsel (Register)
		115 - The Checquered Cork (Register)
		116 - The Honorable Hound (Register)
		117 - The Out'N'Inn (Register)
		118 - The Wayfarerer's Inn (Register)
		119 - The Fallen Virgin (Register)
		120 - Britannian Mining Company --- Mining log
		121 - The Salty Dog (Register)
		122 - A Guide to Childcare for the Rich and Famous (by Lady M)
		123 - Alagner's Book of Marvelous and Astonishing Things (by Alagner)
		124 - Baths - Profits --- Ledger
		125 - The History of Stonegate (by Shazle)
		126 - The Way of the Swallow (by Foiles)
		127 - Vetrons Guide to Weapons and Armour (Their effectiveness and value)
		128 - Vargaz's Stories of Legend (Reasons why one should never build doors facing north or west. --- Hahahahaha
		129 - One Hundred and One Ways to Cheat at Nim (by Dr. Cat)
		130 - Play Directing: Analysis, Communication and Style (by Francis Hodge)
		131 - On Acting (by Laurence Olivier)
		132 - Thou Art What Thee Eats (by Fordras)
		133 - Man Versus Fish: The Ultimate Conflict (by Aquastyr)
		134 - Knight's Bridge in a Nutshell (by Nicodemus)
		135 - Mempto Rays (A qualitative study in metaparaphilosophical radiation - by Mempto)
		136 - The Book of Circles (Translated from Gargish to Britannian by Jillian)
		137 - Chicken Raising (by Daheness Gon)
		138 - The Art of Field Dressing (by Creston - Forward by Lady Leigh)
		139 - Water on the Cat (by Mowze)
		140 - A Short Treatise on Britannian Society (by Clayton)
		141 - A Baker's Handbook (by Settlar)
		142 - Logbook (Astelleron) --- Isle of Fire, test of love
		143 - Golems: From Clay to Stone (by Castadon)
		144 - The Stone of Castambre (by MacCuth)
		145 - --- second part of 144
		146 - The Dark Core of Exodus (by Erethian)
		147 - Ethical Hedonism (by R. Allen G.)
		148 - Converting Moongates to Thine Own Use (by Erethian)
	
	
	*/



 
  
void original_book shape#(642) ()
{
	var player_name = getAvatarName();
	var qual = UI_get_item_quality(item);
    var msg;
	var sound;
	
	// using * is new page.
	// using ~ is a line break.
	// 31/32 chars each line?
    
	if (event == DOUBLECLICK)
    {
	 
	// * denotes page break
	// ~ equals 'enter' for new line
	// 18 lines per page
	
		if (qual == 1)
        {
		   showBook();
                    
			say("~~ ~~Captain's log - The Empire~~");
 
			say("~~by Ventara~~*");
 
			  say("~~Day 1-~~ 	   I, Ventara, now Captain of the Empire in the post-Hawkins era, set sail with a new crew in search of Hawkins' treasure without the aid of the complete map. The others have retired, and will ne'er expect that I'll keep looking! I'll keep it all to meself!*");
			
			  say("~~Day 10 ~~	   The crew be still in good spirits. My former shipmates proberly don't even know I slipped out o' the 'Den yet with the Empire, too drunk in celebration over Hawkins' demise. I be too calculating for them scumbags. The blood o' Hawkins didn't even dry on the timbers of the Empire before I plotted my next move!*");

			  say("~~Day 14 ~~	   Narrowly evaded the Royal Navy. The Empire still be a grand vessel, and with Ventara as Captain, we'll ne'er be caught. Will stop soon on a nearby island to patch a hole from the cannonball that grazed the ship. Blasted Lord British and his Navy!*");

			  say("~~Day 23 ~~	   After a few false leads, I am confident that this next island be the one that Hawkins buried his swag. We'll reach it by sundown. The crew eagerly awaits the treasure... the greedy bastards.*");

			  say("~~Day 24 ~~	   So I was wrong. No treasure here. Slight miscalculation, blasted sextant! Damn Hawkins' wretched soul!*");
			
			  say("~~Day 30 ~~	   They were eying me again today. Those rats don't think I know, but I know. 'Twas the same look we gave Hawkins before we gutted him. But they'll not get Captain Ventara, oh no. I knows their plots. The promise of treasure will only negate their bloodlust for so long, but I feel I am close to the treasure...*");

			  say("~~Day 33 ~~	   Sent me first mate to a watery grave as an example to anyone thinking any idears. I'll not share my treasure with these dogs. I will use them long enough to get to the location where the treasure is buried. I believe I can lose them along the way, I'll remember where our traps were set. I'll retire a very rich man.*");

			  say("~~Day 45 ~~	   Damn the storms.. visibility is low. The past several days the waters have been rough due to the earthquakes. The crew begs me to abandon the expedition. I'll have none o'that! They'll not keep me from the treasure! Through the storm, I can see the monolith that marks the spot! This is it!*");
 
		}
	
		else if (qual == 2)
		{
 
			showBook();
                        
			say("~~ A CITY DWELLER GUIDE TO THE COUNTRYSIDE ~~ ",
 
				 "~~by LaFey~~~~*");
 
			say("~~    Within this volume the author, an inhabitant of Britain, describes his countryside strolls with particular emphasis on the inns, taprooms and patrons therein.~~~");
		
			say("...and when I reached Paws the light was already fading and a cold breeze was blowing from the east. The quaint village inn beckoned me inside invitingly. It was only a matter of wiping my dusty boots and before long I sat with the local folk, sipping from ceramic mugs and discussing threads, fabrics or local gossip. The ale was sufferable and the cost a trifle. After I had opened my pouch to buy a third round the conversation shifted from the affairs of weavers to the affairs of the court...");

		}
	
		else if (qual == 3)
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
		else if (qual == 8)
		{
	 
			showBook();
	 
							
			say("~~THE ARCHER’S LAMENT ~~ ",
	 
					 "~~by Fenwick the bard~~~~*");
	 
			say("~    Dear reader, sit and let me tell you a tale of a young ranger by the name of Larson, greatest hunter in a village long since forgotten by time. This man was betrothed to wed a young lass by the name of Sigourney and all was happy in his life… until invaders from beyond the Sea of Sand came and burned his village. Though Larson fought bravely, Sigourney was kidnapped and taken to the distant city of Goratesh.~*");
			
			say("   Larson, being a brave sort, took up his bow and arrows and set out after his love. On his journey he saved Anisha, proud warrior princess of the Mesa Haran and sworn enemy of the men who came from the Sea of Sands. Through the great cities of the Hruntir Coast, down through the Belly of the Great Golem Aranoth and out past Gecko’s Marsh they adventured, saving village and town as they went until, finally, the Sea of Sand stretched before them.~~");

			say("    'If I cannot choose, then I shall have my arrow choose for me, as it is my skill with a bow that has saved one and impressed another.' Larson finally decided. 'I shall blindfold myself shoot an arrow into yonder grove of palm trees. Should the arrow hit a tree, I will marry Sigourney. If it misses, Anisha shall be my bride.'~~");

			say("    With these words, both Sigourney and Anisha realized that the man they thought they loved was naught more than a woodsy dolt of a ranger and crept off while Larson was blindfolded. Both lived happy, fruitful lives while Larson went back to his village and grew old alone.~~");

			say("    And the moral of this story, dear reader? When given a choice, never leave it up to fate, lest you lose it all through indecision...");
		}

		else if (qual == 9)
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
		
		else if (qual == 10)
		{
			showBook();
				  
			say("~~My research on Windemere~~ ",
	 
			   "~~by Brion the scribe~~~~*");
	 
			say("~    The isle of Windemere was a stronghold for the Oppression, long since abandoned. Upon the return of our liege Lord British, and the banishment of Blackthorn, Windemere proved to be a stubborn holdout of the Oppression.~~");
			say("~    The Royal Navy layed siege to the mountain stronghold for nearly a week, bombarding the place with cannon shot. Eventually the island stronghold fell and it's inhibants captured or slain. Rumors abound that Thrud and Elistaria hath sold their souls to Blackthorn and bound themselves to the stronghold and the Oppression.~~");
			say("~    My research hath brought me here to live amongst the ruins in search of their restless spirits to prove or disprove them...~");	
			

		}
		
	 

		else if (qual == 17)
		{
			showBook();
				  
			say("~~The Empire ~~ ",
	 
			   "~~by Captain Hawkins~~~~*");
	 
			say("~This book appears to be the log of a ship called 'The Empire.' The last entry speaks of the burying of a great treasure, and of the growing discontentment of the crew. There's a hastily scrawled note at the end, in different handwriting, that says 'Captain Hawkins won't be makin' no more log entries.'");

		}
	 

		else if (qual == 18)
		{
	 
			showBook();

							
			say("~~Gargopology Vol. 1 ~~ ",
	 
			   "~~Study by Melinus~~~~*");

			say("~Herein this tome are detailed sketches and diagrams of gargoyle skulls, both winged and wingless, and a compilation of what information was gleaned from them.");

			say("~'..I noticed that winged gargoyles and unwinged gargoyles are probably different species.	My recent studies regarding some gargoyle skulls obtained from felled corpses on the battlefields suggest some interesting features about them.~

				    Winged gargoyle skulls are extremely dolicocephalic and somewhat thin compared to their smaller unwinged counterparts and while this could have served to enhance their aerodinamicity, it also widened their cranial vault and subsequently their brain size.~

				    Unwinged gargoyle skulls are a lot more brachicephalic and with a thicker skull. Their mandibles are also a bit bigger compared to those of winged gargoyles and they've got 24 teeth (4 more than their relatives). Their nasal cavities are also bigger and this could mean they're more capable of perceiving odors. I've got no evidence to prove that these are olfactive cavities though as they may be a strange sort of ear.~

				    Sadly, I still haven't got enough gargoyle samples to know more about these fascinating species, as they have proved to be an extremely difficult foe. A future study of their costumes may be the key to a faithful reconstruction of their prehistory...'.");


		}

		else if (qual == 24)
		{
			showBook();
	 
			say("~~Snilwit's Big Book of Boardgame Strategy ~~ ",
		 
		   "~~ by Snilwit~~~~*");
					 
			say("~~Chess: Try to control the middle of the board with your knights, bishops and pawns.  ~~* ");
					
			say("~~Nine Men's Morris: Don't let any of your pieces get trapped in the corners. ~~*");
					
			say("~~Draughts:  Keep your pieces along the sides of the board, where they can't be captured.");
					
		}
				
		else if (qual == 26)
		{
			if (!gflags[LEARNED_MANTRA_SPIRITUALITY])
			{
				gflags[LEARNED_MANTRA_SPIRITUALITY] = true;
			}
			showBook();
			say("~~The Book of Spirituality~~*");

			say("~~In your travels through life, remember always that Spirituality embodies the sum of all virtues. Chant the mantra 'om' as you meditate on Spirituality, and all will become clear to you...~~");
		}
		
		
		else if (qual == 27) //Drudgeworth's manifesto
		{
			
			showBook();
			say("~~Manifesto of Drudgeworth the Mad~~*");

			say("~~  I awoke yesterday, lying face down in the sands upon a strange shore, feeling the waves lightly breaking over me up to my waist before gently receding. ~");
			say("~   I surveyed my personal self... My head pounded and I appeared to be quite bloody and battered...  Aye surveyed my immediate surroundings and suddenly came to the realization that not only did I have no idea where I was; but I had no memory of the events that unfolded. My ship 'The Barnacle', I painfully observed, had been run completely aground into a rocky crag, utterly wrecked beyond repair! Too exhausted to do much other than drag myself out of the surf and sleep this night..*~");
			say("11/2/137 ~~ Aye rummaged through the wreck of the Barnacle today, I saw what became of me mates. We were barely two days sail out of Buccaneers Den, attempting to move along the northern coast of the mainland bearing due east.. On the eve of the second day we swiftly approached what looked to be an brightly lit unarmed merchant ship ripe for plundering. I gave the order to load the cannon's and approach 'er with all due caution... Instead we were taken quite by surprise as we were ambushed during the approach by no less than two well armed frigates! It was a ruse!~~"); 
			say("We never got off even a shot as we were boarded by the second frigate. During the ensuing fight that raged onboard I was knocked nearly unconscious.. I remember being thrown overboard.. Mine ship was lit afire and ultimately ran aground. Me Mates, the pur bastards, all died in the inferno.. I should 'ave died with em!! By Mondain's Skull; I shall avenge their deaths! This aye swear!~");
			say("The only things I found salvageable from the wreck were a rusty cutlass, plenty of charcoal from among the charred deck planking, a half filled jug of fresh water, and much to my surprise, this empty journal. My captain's log is charred almost beyond recognition. This coal seems to work well enough though to scrawl in this book... I said a final farewell to me mates and left the ship for the last time. All the food stores were lost in the wreck. I'd give mine right arm for a bottle of rum and a simple bit of food!*");
			say("11/16/137~~ Been wanderin for days in the swamp, found meself back to the wreck of the Barnacle. The bloated bodies of me shipmates are still here... Gulls pecking at their eyeballs! A revolting sight to be sure. Sorry lads, I never thought it would come to this, but I had to have somethin to eat...");
			say("11/24/137~~ Headed west from the shipwreck, reached the midpoint of the plains today as near as I can tell. The plains be terrifying at night.. I saw a foul spectre that did wail at me as it floated by! I struck at it several times with mine cutlass, yet it did not fall!~ The full moon is high in the sky and I hear what sounds to be a thousand swordsmen all fighting some terrible battle all around me. Hideous guttural sounds of animals dying and the tortured screams of hundreds of men; the likes of which I've ne'er heard in all mine life. Yet peering through the thick haze I see absolutely nothing! The ground under mine feet is now literally running with blood.. this cannot be happening.. I must be going mad!!");
			say("12/20/137~~ Today I woke up in a bed, with no recollection of how I got here.. my journal on the stand with a fresh inkwell and quill, a blank page dated with today's date. My cutlass hath gone missing. Several other beds nearby with patients. I must have been rescued by someone or something in my sickness whilst in the swamps. I've been unconscious for the better part of a month if this date is to be believed! My strength is slowly coming back to me and my wounds are healing, I will have to leave here soon...*"); 
			say("12/24/137~~Fortunately I recorded the disasters that happened to me during the midnight hours of the 23rd after leaving the confines of Minoc. My memory was still fresh of the events; ~I was gently shaken awake by a woman who identified herself as Regina the healer, and her assistant Sahra. Regina told me that they had found me wanderin around the swamps, starving, barely conscious and delierious from the effects of eating nightshade mushrooms, lucky to be found alive by Blackthorn's knights. I inquired of my effects, and she told me they were upstairs in a footlocker.");
			say("Knights of Blackthorn? I spared them no detail of mine hatred for both him and Lord British's laws. Sahra seemed to be taken back by mine disdain for Blackthorn...~");
			say("As I was retrieving my effects from the footlocker, without warning a violent shudder suddenly passed through the core of my being, causing me to fall to mine knees for several minutes.. When I recovered; rage filled me beyond belief. I descended the ladder to find Regina and Sahra conspiring together. They approached me with an evil grin, and a foul smelling potion in hand. They demanded 500 crowns for my treatment right then and there, even though they said it twas free nary ten minutes ago! We scuffled, and I wrestled the potion out of Sahra's hands and forced it down her throat. She began to make gurgling noises and foaming at the mouth, and collapsed. Her body started turning a grey ashen color as she convulsed. As I made my escape, I noticed several of the patients dead with the same color and foaming at the mouth...~");
			say("~As I exited and closed the door behind me my gaze fixed on an extremely ominous figure dressed in a black cloak. Blacker than the shadows of the night itself this apparition was.! A wave of utter fear ran down my spine as it stared in my direction.. This night, I ran to the gate and out of town terrified into the woods..*");
			say("1/25/138~~ Since my strange experience in Minoc, I have found some fortune at last. I met up with a lass by the name of Lucy at the poorhouse. I told 'er stories of mine travels, and told 'er I'd make her a rich woman if she comes with me. Her beauty will fetch a fair price..*");
			say("3/5/138 ~~ Arrived here in Britain weeks ago with Lucy, living a luxurious life. The gold be pouring in like wine, Lucy has caught the eye of many lusty nobleman.. even Lord British's jester. The stories Lucy tells me of that lunatic's depravity makes me shudder.. but he promises to pay extra crowns for her exclusivity...*");
			say("3/25/138 ~~ Chuckles is late on reconciling the 'tab' he has run up on Lucy. The bloody foole thinks that because his Liege is gone, he is above the morality of paying one's debts.. We'll see about that!");
			say("4/2/138 ~~ Aye put the plan in motion.. but something went wrong. The green concotion t'werent supposed to kill her..only put her into a deep sleep.. but Chuckles depravity sent her over the edge. The foole came to me in a panic, wantin me to help hide er body until his liege returned. Said he'd meet me at the Royal Mint tonight and arrange for the guards to be absent, to settle his debt and then some. Should be able to retire a very rich man after this is over, but I must no longer tarry in Britain after this day...");

			
			if (!gflags[MET_DRUDGEWORTH] && UI_find_nearby_avatar(1266)) //drudgeworth mirror
				delayedBark(AVATAR, "I saw a figure standing in that mirror!", 3);
			
		}
		else if (qual == 30)
		{
			showBook();
			say("-------------------------test*");
		
			say("000000000000000000000 ~ test*");
			say("111111111111111111111111111111122");
		}
		
		
		else if (qual == 32)
		{
			showBook();
			
			say("~~~~TITLE"); //should be line 5
			say("~~~~by AUTHOR*"); //line 9 and includes page break.
			
			
		
		
		}
		
		else if (qual == 33)
		{
			showBook();
			
		
		
		}	

		else if (qual == 34)
		{
			showBook();
			
		
		
		}		
		
		else
			original_book.original();
	 
		
				 
	 
	}
  	

 
}