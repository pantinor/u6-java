# Nuvie object usecode compared with U6 Java

> Historical baseline. The counts and missing actions below predate the [object interactions and area peek implementation](object-interactions.md).

Audited 2027-01-01 against the Java working tree based on `2228386`, including the current uncommitted changes. This complements the [U6 conversion mod inventory](usecode.md). The two sources use different object numbers, maps and event models.

**Of 51 registered C++ handlers, 13 have their core interaction in Java, 14 have partial coverage and 24 have no equivalent action I could identify.** These are manual classifications of handler families. A multi-item handler such as food counts once, just like the fountain. The counts do not measure a percentage of the game completed.

| Rating | Handlers | Active registration rows | Meaning |
| --- | ---: | ---: | --- |
| Core | 13 | 72 | The main player outcome exists. Controls, balance, map rules or individual cases may differ. |
| Partial | 14 | 28 | A related path works, but an important mode, effect or event is absent. |
| Missing | 24 | 31 | No equivalent player action found. Names, art, generic pickup, statistics and unrelated uses do not qualify. |

## What to address first

1. **Fountain and potions.** The museum fountain at Britannia (853, 1288) is the only placed 1258 found. It fails the world interaction check. Potions have 82 direct placements plus 61 contained observations and all eight frames. The explicit inventory path falls through to inspection for accessible potions. These are good candidates for a reusable prompt and party-target selection.
2. **Check progression routes.** The packed balloon can be made but cannot be flown. The Cube can return the Codex but stops before the ending. Verify a playthrough without Go To, especially bridge controls, caves, ladders and sea crossings. Travel eggs may already replace some missing actions, so a missing handler alone does not prove a blocked route.
3. **Restore equipment and tool effects.** Prioritize lockpicks, invisibility rings, storm cloak, sextant, torch transfer, then digging and natural gates. Check save/load while an effect is active, after expiry, and after changing maps.
4. **Add environmental interactions.** Clocks, mirrors, bells, wells, hives, the rubber duck sound and instruments are mostly independent. Validate sprites and frames before introducing bucket recipes. Cannons and powder kegs also need combat, collision and delayed effects.

## How the comparison works

The input was `D:/work/nuvie/usecode/U6UseCode.cpp` with `U6ObjectTypes.h`. After excluding comments and the sentinel, the header has **131 registrations for 126 distinct object symbols**. Every registered function is listed below. Each C++ line is the start of its definition in this snapshot. The number in parentheses counts registrations. Events are the union across registrations, not a promise that every object or frame receives every event.

- Nuvie checks object, frame (255 is a wildcard) and event in `get_object_type`, then calls the handler through `uc_event`. In `use_obj` a Lua Use binding takes precedence. Input, animation and timed callbacks may re-enter the same handler. The commented egg Load flag is inactive.
- Java uses [GameScreen](../src/main/java/ultima6/GameScreen.java) for world double-clicks and inventory actions, [ItemInteraction](../src/main/java/ultima6/ItemInteraction.java) for dispatch, [UsecodeItems](../src/main/java/ultima6/UsecodeItems.java) for tools and quest items, [Inventory](../src/main/java/ultima6/Inventory.java) for transfers and [EggHatcher](../src/main/java/ultima6/EggHatcher.java) for triggers. [Usecode](../src/main/java/ultima6/Usecode.java), [Books](../src/main/java/ultima6/Books.java), [Movement](../src/main/java/ultima6/Movement.java) and [NpcSimulation](../src/main/java/ultima6/NpcSimulation.java) also carry effects.
- An item can be actionable only because it is movable. The world path may pick it up. In inventory, `SCRIPT` is the generic fallback and `GameScreen.activate` usually examines the item. `UNLOCK` can come from a locked ancestor. A flag declaration, sound mapping, item category or combat stat alone does not implement Use.
- Nuvie's helpers for locks, bridges, gate lookup, water, buckets and torch lifetime are evaluated with their callers. `cannot_unready` and `process_effects` are helpers outside the registration count. Java has specific amulet and torch checks and combat timers, but I found no general dispatch for Nuvie's contained effect objects.
- Two Lua Use bindings in `data/scripts/u6/usecode.lua` are outside these 51. Telescope viewing has no identified Java action for 744. The silver horn spawns three nearby snakes in Lua after a proximity check. Java 888 attempts one serpent near fixed coordinates. Kegs are counted because a C++ registration calls `init.lua`.

## Handler comparison

### World objects and movement

| C++ handler, line (rows) | Events | Coverage | Nuvie behavior | Java evidence and differences |
| --- | --- | --- | --- | --- |
| `use_door` L479 (4) | USE | Core | Open, shut, respect locks and obstruction. | ItemInteraction.swing handles paired 270/376 and 432/433, checks actors and reindexes collision. Other door shapes can report a special mechanism. |
| `use_key` L1936 (2) | USE, SEARCH, GET | Partial | Target doors or chests, lock and unlock, test dexterity and pick breakage. | ItemInteraction.key, unlockChest and swing find matching party keys automatically. Magic handles magical locks. No targeted relocking or lockpick 627 roll. |
| `use_secret_door` L726 (1) | USE, SEARCH | Missing | Discover by searching, then open or close. | No discovery state in ItemInteraction. An ordinary door or hidden wall trigger does not supply the search action. |
| `use_passthrough` L570 (2) | USE | Missing | Move a horizontal or vertical hatch one tile as its frame changes, subject to clearance. | ItemInteraction.swing swaps paired shapes in place. No corresponding sliding hatch action found. |
| `use_switch` L620 (2) | USE | Partial | Find the linked doorway by quality and toggle its portcullis or electric field. | ItemInteraction.toggle flips 787/788/1143 and writes selected flags. EggHatcher handles specific puzzles and barriers. No general linked-doorway resolver. |
| `use_crank` L1012 (1) | USE | Missing | Operate chains and rebuild a multi-tile drawbridge. | Winches 949/950 fail actionable. ItemInteraction.Action.WINCH is declared without an execution path. Verify actual bridge links before assuming passage is blocked. |
| `use_container` L750 (24) | SEARCH, USE, GET | Core | Search or open containers, furniture, bodies and special hiding places. | Inventory.container, InventoryDialog and ItemInteraction.unlockChest handle contents, locks and loot. UsecodeItems handles lion 1267 separately. Beds rest instead of a dedicated bed search. |
| `use_egg` L3088 (1) | USE | Partial | Explicitly use an egg for a spawn attempt. | EggHatcher and CombatSystem.hatch run proximity, arrival and probability triggers. No comparable player command to activate an egg. |
| `use_ladder` L527 (1) | USE | Partial | Use an up/down ladder to change floors, with surface coordinate conversion. | EggHatcher.teleport handles linked map travel. Rope ladder 705 has no direct Use path. Verify nearby triggers per location. |
| `enter_dungeon` L2863 (2) | PASS, USE | Core | Pass a cave or use/pass a hole to enter a dungeon. | EggHatcher types 7 and 11 and GameData.travelTo transfer the party using mod destinations. No equivalent dungeon-name announcement or full entrance survey. |
| `enter_moongate` L2934 (2) | PASS | Partial | Pass red Orb gates or natural moon-dependent gates, with party and Orb checks. | Movement and UsecodeItems.enterGate handle the current Orb gate. No natural gate cycle tied to buried stones found. |
| `use_moonstone` L1158 (1) | USE, GET | Missing | Bury a moonstone on suitable terrain and update gates on burial or retrieval. | GameScreen STONE points to UsecodeItems.insert for the Cube. Collecting 1139 and filling the Cube do not implement burial or retrieval. |
| `use_orb` L1198 (1) | USE | Core | Ask Lord British, select a relative position and create a red gate. | UsecodeItems.destination, openGate and enterGate use the mod grid, prerequisite flags and a 15-second timeout. SaveGameTest covers remaining lifetime. |
| `use_boat` L2024 (3) | USE, SEARCH, LOOK, GET | Missing | Board and leave ships, skiffs and rafts, including deed and landing checks. | GameData.land places party members. No controlled vessel, embarkation or deed flow found. Raft 1241 is present. |
| `use_horse` L2548 (2) | USE | Missing | Mount and dismount eligible actors, with companion restrictions. | GameScreen handles NPCs as conversation, inventory or combat targets. No riding state or mounted movement found. |
| `use_balloon_plans` L2207 (1) | USE, LOOK | Core | Check four parts, consume them and create a balloon. | Books.read uses scroll 797 quality 59, then UsecodeItems.assembleBalloon consumes basket, bag, cauldron and rope and gives packed 1232. Java also requires empty parts. |
| `use_balloon` L2270 (2) | USE | Missing | Inflate, board, land and pack a balloon. | Assembly stops at 1232. No deployment, steering, flight or landing path found. BALLOON_IS_FLYING is a constant. |
| `use_fan` L2621 (1) | USE | Missing | Change wind direction, including from calm. | No inventory wind command or vehicle wind simulation found. Depends on wind-aware travel. |

### Quest items and reading

| C++ handler, line (rows) | Events | Coverage | Nuvie behavior | Java evidence and differences |
| --- | --- | --- | --- | --- |
| `use_rune` L815 (8) | USE, MESSAGE | Core | Use the corresponding mantra near a shrine barrier. | Usecode.runeError and Shrine check carried rune 877, altar and field 1152. Java requires learned dialogue choices instead of accepting arbitrary typed input. |
| `pass_quest_barrier` L2716 (1) | PASS | Core | Deny passage until the sacred quest is active. | EggHatcher case 3047 checks FINAL_QUEST_GIVEN and teleports unauthorized entrants back. Nuvie vetoes the step. |
| `use_vortex_cube` L904 (1) | SEARCH, USE | Partial | Check physical stones, both lenses and the Codex, then play the ending. | UsecodeItems.insert records eight unique stone flags. cubeError and ReturnCodex validate the placed cube and lenses, ask for confirmation and remove the Codex. No ending playback or credits here. |
| `amulet_of_submission` L3386 (1) | READY, DROP, MOVE | Core | Prevent removal, dropping or moving the worn amulet. | Inventory.transfer, drop and boundAmulet protect the Avatar's neck slot after submission. Java also inflicts fire damage on an attempt. Verify alternate removal paths. |
| `gargish_vocabulary` L3397 (1) | USE | Core | Study the vocabulary scroll to learn Gargish. | Books.read sets READ_GARGISH_SCROLL on 797 quality 54. Books and Towns check it for translation and dialogue. |
| `look_sign` L2734 (9) | LOOK | Core | Read signs, books, scrolls, tombstones and translated inscriptions. | ItemInteraction.book and Books.read dispatch by shape and quality, including quest flags. No claim that every picture, cross or frame has text. |
| `holy_flame` L3409 (1) | LOOK | Missing | Name a holy brazier Truth, Love or Courage by quality on Look. | ItemInteraction.examine uses item names and stats. No matching quality-specific inspection found. Principle shrine dialogue is separate. |
| `look_clock` L2822 (2) | LOOK | Missing | Read a clock or read a sundial only from 05:00 through 19:59. | ConversationPanel displays time. AmbientSounds handles clocks, but inspecting 252, 695 or 284 does not return time. |
| `look_mirror` L2840 (1) | LOOK | Missing | Show the viewer's portrait when facing the mirror from the required position. | No positional portrait action in GameScreen or ItemInteraction.examine for 268 or 1266. |
| `use_sextant` L2641 (1) | USE | Missing | Display surface latitude and longitude relative to the castle. | GoToDialog.sextantCoordinates exists for the map UI. Item 650 has no such action. |

### Food, tools and scenery

| C++ handler, line (rows) | Events | Coverage | Nuvie behavior | Java evidence and differences |
| --- | --- | --- | --- | --- |
| `use_fountain` L1548 (1) | USE, MESSAGE | Missing | Ask for a wish. Accept food, mutton, wine, fruit or mead ignoring case. A 1-in-4 success gives one meat portion if carryable. | 1258 fails ItemInteraction.actionable and has no UsecodeItems branch. ShapeInfo lists sound 48, but AmbientSounds.locate does not select it for 1258. |
| `use_shovel` L1394 (2) | USE | Partial | Use a readied shovel or pick on terrain. Discover connecting holes or occasionally gold or fountains. | UsecodeItems.target handles shovel 625 on soft dirt 1191 and graves 1190. Pick 624 lacks this path. No general mining or created fountain. |
| `use_fishing_pole` L1309 (1) | USE | Core | Fish beside water with a roll of 0–20 out of 0–99. Try inventory first, then land if overloaded. | UsecodeItems.fish requires equipped 662 and a target within 15 tiles. Java uses 30% plus 10 points per nearby fish and places food 377 frame 31 at the Avatar's feet. |
| `use_food` L1809 (18) | USE | Core | Consume one food or drink. Alcohol adds drunkenness. | Inventory.eat restores health and food. UsecodeItems.target handles bottles and horseflesh. No equivalent alcohol accumulation found. |
| `use_well` L2422 (1) | USE | Missing | Fill an empty bucket with water. | Wells 470/740 and bucket 810 are present. No fill action in UsecodeItems. Adjacent well parts can represent one fixture. |
| `use_cow` L2411 (1) | USE | Missing | Fill an empty bucket with milk. | No milking action or bucket conversion found. Confirm which actor represents a milkable cow on these maps. |
| `use_churn` L2471 (1) | USE | Missing | Turn a bucket of milk into butter and an empty bucket. | No corresponding recipe found in UsecodeItems. Requires a verified churn and milk representation. |
| `use_beehive` L2507 (1) | USE | Missing | Convert an empty honey jar into a full one. | Six 1185 placements in Britannia. No harvest action. Verify jar 681 and honey 772 before assigning equivalents. |
| `use_firedevice` L697 (6) | USE | Partial | Light or douse fireplaces, candles, candelabra, ordinary braziers and campfires. | UsecodeItems.use toggles lamps 1161/1162 and turns kindling 1212 into timed campfire 825. No general toggle for the registered fixtures. |
| `torch` L3128 (1) | USE, READY, GET, DROP | Partial | Handle light, hand slots, split stacks, get, drop, unready and burnout. | GameScreen TORCH, NpcSimulation and U7MapRenderer support equipping, light and expiry. Inventory.transfer/drop lack the corresponding automatic torch handling. |
| `use_bell` L980 (2) | USE | Missing | Ring and animate the bell directly or from a nearby pull chain. | Bell 1136 has three placements and none passes actionable. No chain lookup or ring action. |
| `use_rubber_ducky` L1629 (1) | USE | Partial | Display a squeak and play a sound. | UsecodeItems.use returns a squeak for 1135 without calling game.sound. |

### Magic, combat and instruments

| C++ handler, line (rows) | Events | Coverage | Nuvie behavior | Java evidence and differences |
| --- | --- | --- | --- | --- |
| `use_potion` L1833 (1) | USE, MESSAGE | Missing | Choose a party member and apply one of eight effects by frame, consuming the potion after completion. | InventoryDialog categorizes 340 as Magic. ItemInteraction and GameScreen provide no drink action. All eight numeric frames occur. Verify color mapping before assigning effects. |
| `magic_ring` L3341 (3) | READY | Partial | On ready/unready, maintain invisibility while another invisibility ring is still worn. | Equipment assigns finger slots and protection armor. No invisibility lifecycle found for 296. This C++ handler does not implement regeneration or protection ticks. |
| `storm_cloak` L3361 (1) | READY | Missing | Fade and start or clear the storm timer on equipment changes. | Towns checks 1247 in Homer's quest. No ready/unready storm timer found in Inventory or NpcSimulation. |
| `use_staff` L2689 (1) | USE | Partial | A readied staff consumes a contained spell charge and casts that spell. | Equipment defines ranged staff attacks for 553, 1164 and 1260–1262. No charge-object lookup and direct cast as in Nuvie. |
| `use_spellbook` L3100 (1) | USE, LOOK | Core | Enter casting mode. The C++ Look and book UI branches have unfinished work. | GameScreen.openSpellbook, SpellMenu and Magic support spell selection, mana, reagents and targets. This entry rates opening the book, not spell completeness. |
| `use_peer_gem` L3317 (1) | USE, MESSAGE | Missing | Show a local overhead view, then consume one gem on completion. | UsecodeItems.use for 760 gives a selling hint. GoToDialog is a separate map tool. |
| `use_crystal_ball` L1682 (1) | USE, MESSAGE | Partial | Roll against intelligence for backlash, accept coordinates and show a remote view. | UsecodeItems.use for 729 frame 1 has a fixed 1-in-5 shock for one damage or a shrine/Codex hint. No coordinate input or remote camera. |
| `use_powder_keg` L3026 (1) | USE, MESSAGE | Missing | Delegate ignition to Lua, which limits active fuses and starts a timer. | No use or fuse on 704 in Java. Other combat explosions do not implement a placed keg. |
| `use_cannon` L3040 (1) | USE, MOVE, MESSAGE | Missing | Rotate on Move, launch a cannonball on Use and wait for completion. | Equipment defines 702/703 combat data. GameScreen has no world cannon aim/fire path. All 34 placed cannons pass the generic action check. |
| `play_instrument` L1758 (4) | USE | Partial | Enter instrument input mode. Nuvie's numeric-key modulation is itself marked unfinished. | UsecodeItems.use gives learned-song feedback for panpipes 1165. No general keyboard mode for harp 745, lute 692 or xylophone 690. |
| `use_harpsichord` L3434 (1) | SEARCH, USE | Missing | Search as a container or enter the instrument mode. | No special search or playing action for 689. All 21 placed instances fail actionable. |

## Acceptance checks for the first changes

**Museum fountain.** Start at Britannia (853, 1288), approach within reach and double-click. The current Java branch returns the generic immovable-object message. A Nuvie-compatible implementation should offer yes/no, accept free text on yes, and let the player try again. No answer should consume gold. Test cancel, an unknown word, a recognized wish that fails the roll, an overloaded recipient and success. The C++ branches use “Failed” for unknown text and “No effect” for a failed roll. Food, mutton, wine, fruit and mead all produce the same reward. Java's candidate for meat is food shape 377 frame 14, from `ItemNames` offset 11 and `Shapes.MISC_NAMES` entry 25. Verify the art. Test ambient sound separately from the wish.

**Potions.** Confirm the conversion's colors visually before mapping frames. Nuvie's own frame numbers are shown below. Test both Avatar and companion targets, rejection of non-party targets, canceled targeting, consumption of only one item, and the end of a temporary effect. Nuvie waits for the white potion's effect completion before deleting it.

| Nuvie frame | Color | Effect |
| ---: | --- | --- |
| 0 | Blue | Wake |
| 1 | Red | Cure poison |
| 2 | Yellow | Heal |
| 3 | Green | Poison |
| 4 | Orange | Sleep |
| 5 | Purple | Protect |
| 6 | Black | Invisibility |
| 7 | White | X-ray vision |

**Travel and locks.** Check the Dungeons I rope ladder at (367, 1534) for an adjacent teleport egg and test the return journey. Check the Britannia winch at (924, 1196) and drawbridge at (939, 1204) for linked changes in passability. These are samples, not verified links. Test keyed locks and quality-zero locks separately. Preserve the mod's switch and field puzzles.

## Fresh map observations

The [read-only probe](../tools/AuditObjectActions.java) loads each map independently through `GameDataLoader.load`. The four map columns count non-hidden, non-NPC objects directly in chunks. Contained counts items whose outermost owner is placed, across all loads. The same starting gear can appear in multiple independent loads. Counts are registry observations, not unique loot, complete structures or guaranteed reachable items. Terrain-only art, unspawned NPCs, later rewards and generated loot are outside this sample.

Actionable counts direct placements accepted by `ItemInteraction.actionable`. Explicit inventory dispatch evaluates `action(inventory, item, false, true)` as a diagnostic even for scenery. It neither moves items nor simulates a click. Frames show raw frame number and occurrence count, including contained objects. First placement is registry order, in decimal tile coordinates.

| Shape | Britannia | D1 | D2 | Gargoyle | Contained | Actionable | First placement | Explicit inventory dispatch | Frames |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | --- | --- | --- |
| 252 | 3 | 0 | 0 | 0 | 0 | 0 | Britannia 1779,282 | [SCRIPT] | {0=2, 2=1} |
| 268 | 1 | 0 | 0 | 0 | 0 | 0 | Britannia 1617,939 | [SCRIPT] | {2=1} |
| 284 | 4 | 0 | 0 | 0 | 0 | 0 | Britannia 1784,311 | [SCRIPT] | {11=1, 13=2, 14=1} |
| 296 | 3 | 2 | 1 | 0 | 15 | 6 | Britannia 1002,648 | [UNLOCK, SCRIPT] | {0=21} |
| 297 | 0 | 3 | 2 | 0 | 8 | 5 | Dungeons I 807,422 | [UNLOCK, SCRIPT] | {0=13} |
| 298 | 0 | 2 | 0 | 0 | 10 | 2 | Dungeons I 389,1158 | [UNLOCK, SCRIPT] | {0=12} |
| 340 | 55 | 15 | 6 | 6 | 61 | 82 | Britannia 371,593 | [UNLOCK, SCRIPT] | {0=18, 1=34, 2=16, 3=32, 4=6, 5=11, 6=10, 7=16} |
| 442 | 43 | 0 | 0 | 0 | 0 | 0 | Britannia 1789,209 | [SCRIPT] | {0=19, 32=22, 33=2} |
| 470 | 7 | 2 | 1 | 1 | 0 | 0 | Britannia 478,466 | [SCRIPT] | {0=11} |
| 515 | 4 | 0 | 0 | 0 | 0 | 0 | Britannia 939,1204 | [SCRIPT] | {0=4} |
| 624 | 3 | 10 | 1 | 0 | 7 | 14 | Britannia 459,475 | [SCRIPT] | {0=21} |
| 625 | 1 | 6 | 1 | 2 | 6 | 10 | Britannia 1096,1251 | [TOOL] | {0=16} |
| 627 | 3 | 5 | 1 | 0 | 8 | 9 | Britannia 1105,1253 | [UNLOCK, SCRIPT] | {0=7, 2=2, 3=5, 5=2, 6=1} |
| 650 | 5 | 1 | 1 | 0 | 5 | 7 | Britannia 890,1336 | [UNLOCK, SCRIPT] | {0=3, 1=9} |
| 662 | 7 | 0 | 0 | 2 | 0 | 9 | Britannia 737,222 | [TOOL] | {0=9} |
| 689 | 20 | 1 | 0 | 0 | 0 | 0 | Britannia 1772,218 | [SCRIPT] | {0=19, 1=1, 33=1} |
| 695 | 27 | 1 | 0 | 0 | 0 | 0 | Britannia 1806,204 | [SCRIPT] | {0=9, 1=9, 2=10} |
| 702 | 34 | 0 | 0 | 0 | 0 | 34 | Britannia 969,227 | [SCRIPT] | {0=9, 1=7, 2=12, 3=6} |
| 704 | 103 | 34 | 7 | 0 | 12 | 144 | Britannia 2034,307 | [SCRIPT] | {0=156} |
| 705 | 0 | 40 | 5 | 0 | 0 | 0 | Dungeons I 367,1534 | [SCRIPT] | {0=45} |
| 729 | 7 | 0 | 0 | 1 | 0 | 8 | Britannia 1806,242 | [USE] | {0=7, 1=1} |
| 740 | 7 | 2 | 1 | 1 | 0 | 0 | Britannia 479,465 | [SCRIPT] | {0=11} |
| 744 | 1 | 0 | 0 | 1 | 0 | 0 | Britannia 2952,1223 | [SCRIPT] | {0=2} |
| 760 | 9 | 40 | 27 | 2 | 72 | 78 | Britannia 2139,797 | [USE] | {0=14, 1=9, 2=18, 3=9, 4=16, 5=7, 6=9, 7=12, 8=13, 9=11, 10=26, 11=6} |
| 810 | 27 | 14 | 3 | 1 | 0 | 45 | Britannia 735,492 | [SCRIPT] | {0=19, 1=18, 2=2, 7=6} |
| 949 | 2 | 0 | 1 | 0 | 0 | 0 | Britannia 2426,2979 | [SCRIPT] | {0=3} |
| 950 | 4 | 0 | 0 | 0 | 0 | 0 | Britannia 924,1196 | [SCRIPT] | {0=1, 2=1, 33=2} |
| 1135 | 0 | 0 | 1 | 0 | 0 | 1 | Dungeons II 2416,2464 | [USE] | {0=1} |
| 1136 | 1 | 0 | 0 | 2 | 0 | 0 | Britannia 1130,1241 | [SCRIPT] | {8=3} |
| 1185 | 6 | 0 | 0 | 0 | 0 | 0 | Britannia 1754,284 | [SCRIPT] | {0=6} |
| 1232 | 0 | 1 | 0 | 2 | 0 | 3 | Dungeons I 917,266 | [SCRIPT] | {1=1, 32=1, 33=1} |
| 1241 | 3 | 0 | 1 | 1 | 0 | 0 | Britannia 547,1203 | [SCRIPT] | {0=4, 2=1} |
| 1247 | 0 | 1 | 2 | 0 | 0 | 3 | Dungeons I 905,266 | [SCRIPT] | {0=3} |
| 1258 | 1 | 0 | 0 | 0 | 0 | 0 | Britannia 853,1288 | [SCRIPT] | {0=1} |
| 1266 | 1 | 0 | 0 | 0 | 0 | 0 | Britannia 1252,481 | [SCRIPT] | {0=1} |

### Reproduce the map scan

Run from the repository root in PowerShell after a full Maven test run. Use the same JDK as the project. The report supplies the dependency classpath, and the probe compiles under the ignored target directory.

```powershell
mvn -o -q test
$report = [xml](Get-Content target/surefire-reports/TEST-TestSuite.xml -Raw)
$cp = ($report.testsuite.properties.property | Where-Object name -eq 'java.class.path').value
javac -proc:none -cp "$cp" -d target/audit tools/AuditObjectActions.java
if ($LASTEXITCODE -ne 0) { throw "Audit compilation failed" }
java -cp "target/audit;$cp" ultima6.AuditObjectActions 252 268 284 296 297 298 340 442 470 515 624 625 627 650 662 689 695 702 704 705 729 740 744 760 810 949 950 1135 1136 1185 1232 1241 1247 1258 1266
```

## Verification and limits

The existing TestNG suite passed with **110 tests, 0 failures, 0 errors and 0 skipped**. Relevant examples include `InteractionTest.keyDoorsAndSwitches`, `UsecodeTest.fishingCookingAndToolTargets`, `UsecodeTest.balloonManufactureAndGuildShield`, `UsecodeTest.orbRequiresKnowledgeAndTimesOut`, `WorldSystemsTest.compassionQuestFromCoveToMoonstone` and `SaveGameTest.inactiveMapCorpseAndGateTimer`. These test Java behavior. This audit did not run a side-by-side original DOS session or manually play every encounter. Nuvie is a reference implementation with its own approximations.

Source fingerprints (SHA-256) for checking future changes

- `U6UseCode.cpp` — `CB1EFB4A3536D363A5B60034A3BDAC9851A49A43DAE752ACF0A9C723764827A0`
- `U6ObjectTypes.h` — `097C403D897A42CA9574C8303B9700CC93C383809C0AF768A2E950E19473F886`
