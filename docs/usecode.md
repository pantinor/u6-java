# U6 Usecode audit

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
| Shrines | Eight rune acquisition paths, mantra lessons, Artisans' Guild, shrine fields, XP, stone collection, meditation and training | Verify alternate paths and reachability on foot |
| Gargoyle quest | Principle statues, Singularity, stone insertion, lens repair and placement, Codex reading and confirmed return to the Void | Ending cinematic and credits |
| Text and tools | Scrolls, signs, tombstones, translations, quest reading, balloon assembly, fire, lamps, cutting, digging, fishing and cooking | Vehicle movement, magic and remaining object-specific effects |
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

Combat runs every 200 ms. U7-style opposed rolls, strength and weapon rolls, equipment protection, damage immunities and status effects use the existing actor and shape data. Damage resolves when fired. Missile travel is visual. Companions choose targets according to their stats settings. The Avatar controls movement and can select a specific target. The killer earns XP and defeated opponents leave loot unless they had none. Downed party members remain available for bandaging.

Combat also affects the horn, gavel, crystal ball, Chaos Sword, Amulet of Submission, Ybarra's chart negotiation and Gargoyle greetings. The Java handlers simplify script timing, dialogue, brawl choreography and special effects. Full spell usecode, special creature locomotion, arbitrary NPC faction battles, audio and exact balance parity remain open. Recovery at the castle and five HP per bandage are port choices.

### Phase 8 — Progression and loot

Progression handles all XP gains. Nuvie's U6 actor_hit routine awards the killing attacker one quarter of the sum of base strength, dexterity, intelligence, HP, damage and the monster's XP bonus, rounded down. Mapped species use the resulting U6 values. For creatures without a direct counterpart, the port substitutes strength for base HP and omits the bonus. The party does not split XP. Poison retains the original attacker. Environmental deaths, captures and attacking peaceful actors give no reward. Quest scripts retain their own reward amounts. The karma meter is separate.

The mod uses Exult's level curve and training system. Levels start at 1 with thresholds of 100, 200, 400, 800 and so on. XP caps at 999,999 and training at 255. Each newly crossed threshold grants three points. Starting roster XP grants no retroactive points. Shrine training respects the 30-point attribute cap. Health follows strength to preserve the port's combat scale. The Avatar starts with twice intelligence in mana capacity, Jaana with full intelligence and Iolo, Blaine and Gwenno with half. These roster assignments are port choices. Training preserves existing wounds and spent mana.

Monster equipment rolls once at spawn. Defeat transfers the original items to a body or the ground, omitting weightless innate attacks. Body art and food use the Black Gate defaults with U6 overrides. The inventory search includes unlocked bags on the body. Bulk transfers check weight, reach and current ownership again before moving each item.

## Verification

CombatTest covers an encounter from the first dungeon archive, type 1 hatching, simulation ticks, equipment, walls, missiles, status expiry, loot, scripted hostility, capture, brawls, volcano damage and recovery. For a desktop check, ready a weapon, enter combat, click a hostile creature and verify its HP on hover. Move behind a wall to interrupt ranged fire. Loot a body with a double-click, then turn combat off before talking to a townsperson.

Run `mvn clean package`. UsecodeTest earns the eight runes and mantras through conversations and map objects, frees the shrines, obtains the lenses and checks both Codex decisions. It invokes sessions directly and moves the party between locations. This leaves travel, timing and manual discovery to playtesting. Focused tests also use seeded prerequisites to isolate inventory, trading, crafting, scheduling and quest outcomes.

For a desktop check, single-click a lamp and check its name and unchanged frame. Double-click it to change the frame. Drag a movable object over another and check the underlying target. Use a rune from inventory, select its shrine field, enter the learned mantra and accept the moonstone.
