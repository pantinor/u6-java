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
| Shrines | Eight rune and field pairings, mantra checks, XP, stone collection, meditation and training | Verify all NPC paths for learning mantras in normal play |
| Gargoyle quest | Principle statues, Singularity, stone insertion, lens placement and removal, Codex reading and Vortex readiness | Complete the final Codex return sequence and endgame |
| Text and tools | Scrolls, signs, tombstones, Gargish translations, quest reading, balloon assembly, fire, lamps, cutting, digging and selected other tools | Vehicle movement, fishing, magic and remaining object-specific effects |
| NPCs | Weekly caravan schedule, selected schedule changes, docks conversation with proof and failure branches | Full NPC dialogue parity and multi-stage quest playthroughs remain open |

## Scripted triggers

The JSON eggHandler field checks for a matching Java switch case in a candidate ID range. Some IDs are ordinary functions or cutscenes. A case may implement only part of a sequence. The following groups describe the current dispatch.

| IDs | Behavior |
| --- | --- |
| 1589, 3004, 3005 | Baking, Moonglow house and flower placement |
| 3001, 3002, 3010, 3050, 3052 | Caravan, Trinsic (both TrinsicSched bindings), innkeepers and facing |
| 3012, 3013, 3016, 3023 | Michael and Marney, boat departure and NPC relocation |
| 3008, 3017–3021, 3024, 3026, 3028, 3041–3042, 3044, 3046 | Companion, castle, rune, book and quest events, some limited to notices or flag changes |
| 3030–3031, 3033–3035, 3037–3039, 3045 | Wrong, Sutek, Control, cube clue and Tomb of Kings puzzles |
| 3043 | Volcano notices only. Damage and visual effects remain open |
| 3047–3049, 3051 | Guardians, lenses and Vortex readiness |

### Open bindings

- Type 5 eggs in the packaged maps also reference 0, 1722, 1724, 3015, 3331 and 3334. Identify their intended behavior before assigning handlers. Zero may be a placeholder.
- The intro runs separately. Dungeon eggs 3335 and 3336 have no direct dispatch. The 3027 anti-cheat script is also unbound.
- Review helper and cutscene calls 3009, 3040 and 3059 separately. They have no matching direct egg case. In particular, checking Vortex readiness does not send the Codex to the Void.
- Combat is deferred. This includes 3006, 3007, 3022, 3025 and 3029, plus creature spawning and damage.

## Verification

Run `mvn clean package`. UsecodeTest exercises actual map objects and also seeds quest prerequisites directly. It covers all eight shrines, Orb travel and expiry, placements and map changes, Singularity, item and reading effects, picking while dragging, baking, the weekly caravan and the docks evidence branch. These tests do not establish a complete start-to-finish playthrough.

For a desktop check, single-click a lamp and check its name and unchanged frame. Double-click it to change the frame. Drag a movable object over another and check the underlying target. Use a rune from inventory, select its shrine field, enter the learned mantra and accept the moonstone.
