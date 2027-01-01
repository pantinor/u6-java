# U6 Usecode audit

See [Object interactions and area peek](object-interactions.md) for current controls and map adaptations, and the [Nuvie comparison](nuvie-usecode-audit.md) for the earlier baseline. The inventory below covers the U7 conversion mod.

The [source index](usecode-index.md) lists script files, function names, explicit bindings and dependencies. The [machine-readable inventory](usecode.json) records source locations, calls, identifiers and flag references. Both are development aids. The game runs Java handlers and has no dependency on the mod's source directory or the U7 project.

Regenerate both files from the repository root with Node.js.

```powershell
node tools/audit-usecode.cjs "D:\ultima-collection\ULTIMA7\mods\Ultima6v1.2\src\usecode"
```

## Scope

| Source group | Files | Function bodies |
| --- | ---: | ---: |
| Root | 1 | 0 |
| Headers | 22 | 65 |
| NPCs | 203 | 210 |
| Items | 53 | 131 |
| Utility | 41 | 79 |
| Cutscenes | 15 | 74 |
| Spells | 6 | 10 |
| Monsters | 5 | 8 |
| Total | 346 | 577 |

Only 117 files are reachable by following literal includes from usecode.uc. The supplied tree lacks npcs.uc and cutscenes/script_test.uc. The scanner found an unmatched brace in balloonHandling. Verify these against the mod's build process before inferring which functions shipped. The scanner does no preprocessing or bytecode analysis. Dynamic calls, engine intrinsics, conditional branches and duplicate names need manual review.

All 241 explicit global flag assignments are checked against Usecode.java. FENTRISSA_SOLD_OUT and MET_CAPTAIN_JOHNE share 1411 in the source. This preserves the alias and means setting one affects both. A matching constant says nothing about whether every writer or reader is ported.

## Java behavior

| Area | Implemented | Remaining verification or work |
| --- | --- | --- |
| Shared state | Game-scoped flags, one-time XP, karma, party inventory searches, nearby objects, creation and removal, delayed actions and map exit cleanup | Check individual script side effects and persistence through future save/load |
| Orb | Knowledge requirement, target offsets, destination restrictions, timed gate, entry and map travel | Compare every destination and blocked landing against the mod |
| Shrines | Eight rune acquisition paths, mantra lessons, Artisans' Guild, shrine fields, XP, stone collection, meditation and level advancement | Verify alternate paths and reachability on foot |
| Gargoyle quest | Principle statues, Singularity, stone insertion, lens repair and placement, Codex reading and confirmed return to the Void | Ending cinematic and credits |
| Text and tools | Scrolls, signs, tombstones, translations, quest reading, balloon assembly, fire, lamps, cutting, digging, fishing and cooking | Vehicle movement and remaining object-specific effects |
| Magic | Spellbooks, reagents, mana, spell vendors, 15 spells, hostile mages and liches | Remaining spells, scroll inscription and original spell ID parity |
| NPCs | Town conversations, recruitment, trade, inns, healing, training, weekly caravan, Quenton investigation and docks outcomes | Some NPCs have only basic topics. Dialogue, prices and side effects still need comparison with individual scripts |

## Playing phases 6.5–6.7

- **6.5 — Conversations.** Click an NPC and choose topics by mouse or number keys. Press J when the join topic is available. Shift-click a companion on the map to talk while they are in the party. A normal click usually opens inventory. On a fresh Britannia map, 200 NPC IDs opened a session, including restricted greetings. This counts entry points, not complete scripts.
- **6.6 — Quest progression.** Learn mantras from townspeople and collect the runes. The guild route involves buying a yew log, sawing boards, making panpipes and learning Stones. Sherry can fetch the nearby Rune of Valor without switching player control. For Quenton's investigation, follow the witness lead to Rinaldo, then ask Michael for evidence. The conversation supplies the letter because no matching placed letter was found in the packaged maps.
- **6.7 — Objects and events.** Equip a fishing rod, use it and click nearby water. Fishing can succeed without a fish sprite. At the Codex, place both lenses and the filled Vortex Cube, then double-click the placed cube. Declining leaves the Codex in place. Accepting removes it and prevents a repeat return.

## Scripted triggers

The JSON eggHandler field checks for a matching Java switch case in a candidate ID range. Some IDs are ordinary functions or cutscenes. A case may implement only part of a sequence. The following groups describe the current dispatch.

| IDs | Behavior |
| --- | --- |
| 1589, 3004, 3005 | Baking, Moonglow house and flower placement |
| 3001, 3002, 3010, 3050, 3052 | Caravan, Trinsic (both TrinsicSched bindings), innkeepers and facing |
| 3012, 3013, 3016, 3023 | Michael and Marney, boat departure and NPC relocation |
| 3008, 3017–3021, 3024, 3026, 3028, 3041–3042, 3044, 3046 | Companion, castle, rune, book and quest events, some limited to notices or flag changes |
| 3030–3031, 3033–3035, 3037–3039, 3045 | Wrong, Sutek, Control, cube clue and Tomb of Kings puzzles |
| 3027 | Chuckles warns about the shortcut. The original punishment is omitted |
| 3006 | Timed, nonlethal brawls in Jhelom from 21:00 and Buccaneer's Den from midnight through 03:59 |
| 3007, 3029 | Wake nearby skeletons and Morgoth, or dragons |
| 3022 | Michael attacks after the docks outcome. Renthar can take him into custody |
| 3025, 3026 | Lord British attacks over his fork and resumes his schedule at the calm trigger |
| 0 with named function `createWinglessGargoyle` | One Gargoyle per trigger, including the three single-use throne room eggs |
| 3040 | Wingless Gargoyle group, with hostility determined by Beh Lem, the amulet and submission |
| 3043 | A nearby volcano can smoke or erupt. Fire damage falls with distance out to six tiles |
| 3047–3049, 3051 | Guardians, lenses and Vortex readiness |

### Open bindings

- Type 5 eggs also reference 1722, 1724, 3015, 3331 and 3334. A zero function number can refer to a name in a type 4 IREG special. Unrecognized names and unnamed zero bindings are ignored.
- The Introduction menu option plays the opening and rescue in one sequence. Dungeon eggs 3335 and 3336 have no direct dispatch. The gypsy sequence remains open.
- Ship creation (3009) remains open. The player initiates the Codex return through the cube instead of direct egg dispatch for 3059.

### Combat implementation

The castle start evaluates arrival eggs after placing the party and supplying the opening inventory. Each named Gargoyle egg supplies its own position. The screen waits for a target, movement or Space before advancing the simulation. The enemies use normal combat and loot rules. Defeating the last pursuer returns the player to conversation controls if no other threats remain. The menu preview loads the map without evaluating the encounter.

Type 1 eggs decode the Exult count, alignment, schedule and both shape encodings. They hatch before attack scripts on the same step. Spawned actors occupy map tiles separately from the numbered NPC roster. Type 5 function 3040 has a direct test because no matching trigger was found in the four packaged maps.

Combat runs every 200 ms. U7-style opposed rolls, strength and weapon rolls, equipment protection, damage immunities and status effects use the existing actor and shape data. Damage resolves when fired. Missile travel is visual. Companions choose targets according to their stats settings. The Avatar controls movement and can select a specific target. The killer earns XP and defeated opponents leave loot unless they had none. Bandages treat wounds. Dead companions require resurrection.

Combat also affects the horn, gavel, crystal ball, Chaos Sword, Amulet of Submission, Ybarra's chart negotiation and Gargoyle greetings. The Java handlers simplify script timing, dialogue, brawl choreography and special effects. Full spell usecode, special creature locomotion, arbitrary NPC faction battles and exact balance parity remain open. Recovery at the castle and five HP per bandage are port choices.

### Sound effects

Combat uses weapon and creature attack sounds, followed by hit or block sounds when a strike connects. Spells, moongates, eruptions, trap fields and type 3 sound triggers use the same AdLib bank. The ambient mixer scans nearby tiles and objects for water, gates, clocks, fields and other sources. It adjusts volume and stereo position with distance, stops loops on map changes and allows outdoor wildlife calls at night or when daytime music is silent.

### Phase 8 — Progression and loot

Progression handles all XP gains. Nuvie's U6 actor_hit routine awards the killing attacker one quarter of the sum of base strength, dexterity, intelligence, HP, damage and the monster's XP bonus, rounded down. Mapped species use the resulting U6 values. For creatures without a direct counterpart, the port substitutes strength for base HP and omits the bonus. The party does not split XP. Poison retains the original attacker. Environmental deaths, captures and attacking peaceful actors give no reward. Quest scripts retain their own reward amounts. The karma meter is separate.

Starting levels come from roster XP. After that, each character gains one level per successful meditation at a freed shrine. Levels 2 through 8 require 101, 201, 401, 801, 1,601, 3,201 and 6,401 total XP. XP is retained up to 999,999. Party Stats shows when a character is ready to advance. Level 8 is the maximum.

The selected shrine determines the attribute bonuses. Honor gives +1 strength and +1 intelligence. Justice gives +1 dexterity and +1 intelligence. Humility advances the level without changing attributes. If a bonus would exceed 30, the character keeps the pending level and can choose another shrine.

Health follows strength to preserve the port's combat scale. The Avatar starts with twice intelligence in mana capacity, Jaana with full intelligence and Iolo, Blaine and Gwenno with half. These roster assignments are port choices. Advancement preserves existing wounds and spent mana.

Monster equipment rolls once at spawn. Defeat transfers the original items to a body or the ground, omitting weightless innate attacks. Body art and food use the Black Gate defaults with U6 overrides. The inventory search includes unlocked bags on the body. Bulk transfers check weight, reach and current ownership again before moving each item.

### Phase 9 - Magic

Press **M** to open the first accessible party spellbook, or use a particular book in inventory. The carrier casts the spell. Select a circle, review the spell and its ingredients, then choose **Cast**. Select an enemy, a party member on the map or party panel, or a magical lock as requested. Self and group spells take effect immediately. Escape or right-click cancels targeting. Successful casts bookmark the spell.

The castle start supplies a book with circles 1–3 and five measures of each reagent. Rudyom, Nicodemus, Horance and Xiao offer **spells** and **reagents**. A replacement primer costs 50 gold, the next missing circle costs 20 gold per circle number, and a bag of five of each reagent costs 40 gold.

| Circle | Spells |
| --- | --- |
| 1 | Heal, Create Food, Awaken |
| 2 | Magic Arrow, Cure, Unlock Magic |
| 3 | Fireball, Protection, Locate |
| 4 | Great Heal, Dispel Magic |
| 5 | Lightning |
| 6 | Mass Cure |
| 7 | Mass Protection |
| 8 | Resurrect |

The caster must attain the circle's level through shrine advancement. A spell costs its circle in mana and one measure of each listed reagent from accessible party inventory. Mana recovers by one point every ten game minutes for living party members. Party casts have a one-second cooldown. Attacks require a hostile target within ten tiles and a clear shot. Magical locks can be dispelled at close range. Ordinary locks still require keys.

Hostile mages and liches draw on finite innate mana. They heal at low health, cast ranged damage spells when they have a clear shot, and can fall back to ordinary combat. Spell attacks use the existing damage, immunity, loot and XP rules.

The spell slots, circle assignments, recipes, prices, timing and balance are port choices. The spellbook uses the existing nine-byte mask with circle zero reserved. Original scroll conversion and the full Exult spell catalog remain open.

### Phase 10 - Death and resurrection

A companion killed in combat stays on the roster as **Dead**. The body and its equipment stay on the map where the companion fell. Click the party portrait to check the location or carrier. Double-click a nearby body to search it and choose **Carry body** to move it to the selected living member. The body weighs 40 inventory units plus its contents. If it is too heavy, distribute some equipment first.

Bring the body within reach of the Avatar or carry it in an unlocked inventory. Resurrection returns the original companion beside the Avatar with the same experience, level and remaining equipment. Loot taken from the body stays with its new owner. The body is consumed only on success.

| Method | Cost | Health restored |
| --- | --- | --- |
| Lord British, **resurrect** | Free for all available fallen companions | Full |
| Town healer, **resurrect**, then choose a companion | Twice the normal healing fee | Full |
| Circle 8 **Resurrect**, then click the body or portrait | 8 mana and the listed reagents | Half, at least 1 HP |

If the Avatar falls, press **Enter** to return to the castle. Living companions recover with the Avatar. Uncollected bodies remain behind. Recovery prices, body weight and restored health are port choices.

## Verification

ResurrectionTest checks identity, equipment and XP retention, looting, travel, repeated deaths, paid and free services, insufficient funds, spell costs and Avatar recovery. For a desktop check, carry a companion's body across a map transition, ask Lord British to resurrect the companion and check the party panel and equipped items.

MagicTest covers spell menu selection, shared and locked inventories, interrupted or invalid casts, healing, protection, resurrection, unlocking, magical damage, immunities, merchant lessons and enemy casting. For a desktop check, open the book with **M** during the castle encounter, select Fireball, and target a hostile Gargoyle. Check mana and reagents, then reopen the book to verify the bookmark.

CombatTest covers an encounter from the first dungeon archive, type 1 hatching, simulation ticks, equipment, walls, missiles, status expiry, loot, scripted hostility, capture, brawls, volcano damage and recovery. For a desktop check, ready a weapon, enter combat, click a hostile creature and verify its HP on hover. Move behind a wall to interrupt ranged fire. Loot a body with a double-click, then turn combat off before talking to a townsperson.

Run `mvn clean package`. UsecodeTest earns the eight runes and mantras through conversations and map objects, frees the shrines, obtains the lenses and checks both Codex decisions. It invokes sessions directly and moves the party between locations. This leaves travel, timing and manual discovery to playtesting. Focused tests also use seeded prerequisites to isolate inventory, trading, crafting, scheduling and quest outcomes.

For a desktop check, single-click a lamp and check its name and unchanged frame. Double-click it to change the frame. Drag a movable object over another and check the underlying target. Use a rune from inventory, select its shrine field, enter the learned mantra and accept the moonstone.
