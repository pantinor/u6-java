package ultima6;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import ultima6.GameData.ObjectEntry;
import ultima6.NpcLoader.Npc;
import static ultima6.Equipment.Damage.*;
import static ultima6.Magic.Reagent.*;
import static ultima6.Magic.Target.*;

final class Magic {

    enum Reagent {
        PEARL("Black pearl"), MOSS("Bloodmoss"), NIGHTSHADE("Nightshade"), ROOT("Mandrake root"),
        GARLIC("Garlic"), GINSENG("Ginseng"), SILK("Spider silk"), ASH("Sulfurous ash");

        final String label;

        Reagent(String label) {
            this.label = label;
        }
    }

    enum Target {
        ALLY, FOE, LOCK, SELF
    }

    enum Spell {
        HEAL(8, "Heal", ALLY, GARLIC, GINSENG),
        CREATE_FOOD(9, "Create Food", SELF, GARLIC, GINSENG, ROOT),
        AWAKEN(10, "Awaken", ALLY, GARLIC, GINSENG),
        MAGIC_ARROW(16, "Magic Arrow", FOE, ASH, PEARL),
        CURE(17, "Cure", ALLY, GARLIC, GINSENG),
        UNLOCK(18, "Unlock Magic", LOCK, ASH, MOSS),
        FIREBALL(24, "Fireball", FOE, ASH, PEARL, SILK),
        PROTECTION(25, "Protection", ALLY, GARLIC, GINSENG, ASH),
        LOCATE(26, "Locate", SELF, NIGHTSHADE),
        GREAT_HEAL(32, "Great Heal", ALLY, GARLIC, GINSENG, ROOT, SILK),
        DISPEL(33, "Dispel Magic", ALLY, GARLIC, GINSENG, ASH),
        LIGHTNING(40, "Lightning", FOE, PEARL, ROOT, ASH),
        MASS_CURE(48, "Mass Cure", SELF, GARLIC, GINSENG, ROOT),
        MASS_PROTECTION(56, "Mass Protection", SELF, GARLIC, GINSENG, ASH, ROOT),
        RESURRECT(64, "Resurrect", ALLY, GARLIC, GINSENG, ROOT, MOSS, SILK, ASH);

        final int id, circle;
        final String label;
        final Target target;
        final Reagent[] recipe;

        Spell(int id, String label, Target target, Reagent... recipe) {
            this.id = id;
            circle = id / 8;
            this.label = label;
            this.target = target;
            this.recipe = recipe;
        }

        int sound() {
            return switch (this) {
                case HEAL, GREAT_HEAL, CURE, AWAKEN, MASS_CURE, RESURRECT ->
                    64;
                case FIREBALL ->
                    12;
                case LIGHTNING ->
                    8;
                case MAGIC_ARROW ->
                    65;
                case PROTECTION, MASS_PROTECTION, DISPEL ->
                    66;
                case LOCATE, CREATE_FOOD, UNLOCK ->
                    68;
            };
        }

        String ingredients() {
            var names = new StringJoiner(", ");
            for (var reagent : recipe) {
                names.add(reagent.label);
            }
            return names.toString();
        }

        String description() {
            return switch (this) {
                case HEAL ->
                    "Restore up to 6 HP.";
                case CREATE_FOOD ->
                    "Place food at the caster's feet.";
                case AWAKEN ->
                    "Wake a sleeping companion.";
                case MAGIC_ARROW ->
                    "Strike an enemy with magic damage.";
                case CURE ->
                    "Remove poison from one ally.";
                case UNLOCK ->
                    "Remove a magical lock from a nearby door or chest.";
                case FIREBALL ->
                    "Burn one enemy with a bolt of fire.";
                case PROTECTION ->
                    "Improve combat skill and resist hostile effects for six seconds.";
                case LOCATE ->
                    "Show the caster's map and coordinates.";
                case GREAT_HEAL ->
                    "Restore one ally to full health.";
                case DISPEL ->
                    "Remove sleep, charm, curse and paralysis.";
                case LIGHTNING ->
                    "Strike one enemy through armor.";
                case MASS_CURE ->
                    "Cure poison in nearby allies.";
                case MASS_PROTECTION ->
                    "Protect nearby allies for six seconds.";
                case RESURRECT ->
                    "Revive a companion at half health. Carry the body or stand beside it.";
            };
        }
    }

    static ObjectEntry primer() {
        var item = new ObjectEntry(Spellbook.SHAPE, 0);
        item.spellbook = new Spellbook();
        for (Spell spell : Spell.values()) {
            if (spell.circle <= 3) {
                item.spellbook.learn(spell.id);
            }
        }
        return item;
    }

    static ObjectEntry supplies() {
        var bag = new ObjectEntry(802, 0);
        for (Reagent r : Reagent.values()) {
            var item = new ObjectEntry(Shapes.REAGENTS, r.ordinal());
            item.quantity = item.quality = 5;
            bag.contain(item, -1);
        }
        return bag;
    }

    static ObjectEntry book(GameData game) {
        for (Npc member : game.members) {
            for (var item : game.inventory.visible(member)) {
                if (item.spellbook != null) {
                    return item;
                }
            }
        }
        return null;
    }

    record Cast(Npc caster, ObjectEntry book, Spell spell) {

        String check(GameData game, List<ObjectEntry> costs) {
            if (game.objectUse.storm()) {
                return "The storm cloak suppresses magic.";
            }
            if (!game.members.contains(caster) || !game.combat.present(caster)
                    || game.combat.disabled(caster) || caster.scriptFlags.get(2)) {
                return "This caster cannot act.";
            }
            if (Inventory.root(book) != caster || game.inventory.locked(book.owner)
                    || book.spellbook == null || !book.spellbook.knows(spell.id)) {
                return "Carry a spellbook containing this spell.";
            }
            if (caster.level < spell.circle) {
                return "Requires level " + spell.circle + ".";
            }
            if (caster.mana < spell.circle) {
                return "Not enough mana.";
            }
            if (caster.castDelay > 0) {
                return "Close the book and let a moment pass before casting again.";
            }
            var available = new ObjectEntry[Reagent.values().length];
            for (var member : game.members) {
                for (var item : game.inventory.visible(member)) {
                    int frame = item.frameIndex;
                    if (item.shapeIndex == Shapes.REAGENTS && item.quantity > 0
                            && frame >= 0 && frame < available.length && available[frame] == null) {
                        available[frame] = item;
                    }
                }
            }
            for (var reagent : spell.recipe) {
                var item = available[reagent.ordinal()];
                if (item == null) {
                    return "Missing " + reagent.label + ".";
                }
                costs.add(item);
            }
            return null;
        }

        String cast(GameData game, ObjectEntry target) {
            var costs = new ArrayList<ObjectEntry>();
            String error = check(game, costs);
            if (error != null) {
                return error;
            }
            if (spell.target == SELF) {
                target = caster;
            }
            if (spell == Spell.RESURRECT) {
                var patient = target instanceof Npc n ? n : game.combat.fallen(target);
                String failure = game.combat.resurrect(patient, false);
                if (failure != null) {
                    return failure;
                }
            } else if (spell.target == LOCK) {
                if (target == null || target.currentChunk == null || !game.inventory.reachable(target)
                        || CombatSystem.distance(caster, target) > 3
                        || !(ShapeInfo.isLockedContainer(target.shapeIndex)
                        || ItemInteraction.pairedDoor(target.shapeIndex) >= 0 && (target.frameIndex & 3) == 3)) {
                    return "Choose a nearby magically locked door or chest.";
                }
            } else {
                if (!(target instanceof Npc n) || !inRange(game, caster, n)) {
                    return "Choose a visible target within ten tiles.";
                }
                if (spell.target == FOE) {
                    if (!game.combat.hostile(n) || !game.combat.present(n)) {
                        return "Choose a hostile creature.";
                    }
                } else if (!game.members.contains(n) || n.hp <= 0) {
                    return "Choose a living party member.";
                }
                if (!useful(game, n)) {
                    return "That spell would have no effect.";
                }
            }
            for (var item : costs) {
                game.inventory.consumeOne(item);
            }
            caster.mana -= spell.circle;
            game.sound.accept(spell.sound());
            caster.castDelay = 5;
            book.spellbook.bookmark = spell.id;
            game.combat.partyChanged = true;
            if (spell == Spell.RESURRECT) {
                return caster.name + " casts Resurrect. Thy companion lives again.";
            }
            if (spell.target == LOCK) {
                var actions = new ItemInteraction(game);
                if (ShapeInfo.isLockedContainer(target.shapeIndex)) {
                    actions.change(target, 800, 0);
                } else {
                    actions.change(target, target.shapeIndex, target.frameIndex & ~3);
                }
                return "The magical lock opens.";
            }
            var n = (Npc) target;
            switch (spell) {
                case MAGIC_ARROW, FIREBALL, LIGHTNING ->
                    strike(game, caster, n, spell);
                case HEAL ->
                    n.hp = Math.min(n.strength, n.hp + 6);
                case GREAT_HEAL ->
                    n.hp = n.strength;
                case CURE ->
                    n.scriptFlags.clear(8);
                case AWAKEN ->
                    n.scriptFlags.clear(1);
                case PROTECTION ->
                    game.combat.resolver.afflict(n, 9, caster);
                case DISPEL -> {
                    for (int flag : new int[]{1, 2, 3, 7}) {
                        n.scriptFlags.clear(flag);
                    }
                }
                case MASS_CURE, MASS_PROTECTION -> {
                    for (var ally : game.members) {
                        if (!game.combat.present(ally) || !inRange(game, caster, ally)) {
                            continue;
                        }
                        if (spell == Spell.MASS_CURE) {
                            ally.scriptFlags.clear(8);
                        } else {
                            game.combat.resolver.afflict(ally, 9, caster);
                        }
                    }
                }
                case CREATE_FOOD ->
                    game.usecode.create(Shapes.FOOD, 0, caster.x, caster.y, caster.z);
                case LOCATE -> {
                    return game.worldMap.label + "  " + caster.x + ", " + caster.y
                            + (game.worldMap == WorldMap.BRITANNIA ? "  " + GoToDialog.sextantCoordinates(caster.x, caster.y) : "");
                }
            }
            return caster.name + " casts " + spell.label + ".";
        }

        private boolean useful(GameData game, Npc n) {
            return switch (spell) {
                case HEAL, GREAT_HEAL ->
                    n.hp < n.strength;
                case CURE ->
                    n.scriptFlags.get(8);
                case AWAKEN ->
                    n.scriptFlags.get(1);
                case DISPEL ->
                    n.scriptFlags.get(1) || n.scriptFlags.get(2) || n.scriptFlags.get(3) || n.scriptFlags.get(7);
                case MASS_CURE ->
                    game.members.stream().anyMatch(a -> a.scriptFlags.get(8)
                    && game.combat.present(a) && inRange(game, caster, a));
                default ->
                    true;
            };
        }
    }

    private static boolean inRange(GameData game, Npc caster, Npc n) {
        return caster == n || n.currentChunk != null && !n.hidden && n.map == game.worldMap.id
                && CombatSystem.distance(caster, n) <= 10 && Math.abs(caster.z - n.z) <= 5
                && game.collision.clearShot(caster, n);
    }

    private static void strike(GameData game, Npc caster, Npc target, Spell spell) {
        int sprite = spell == Spell.LIGHTNING ? 179 : spell == Spell.FIREBALL ? 856 : 556;
        var damage = spell == Spell.LIGHTNING ? LIGHTNING : spell == Spell.FIREBALL ? FIRE : MAGIC;
        game.renderer.launch(caster, target, sprite, 3);
        game.combat.resolver.damage(caster, target, 3 * spell.circle + caster.intelligence / 4, damage.id);
    }

    static boolean enemyCaster(Npc n) {
        return switch (n.shapeIndex) {
            case 154, 354, 445, 446, 519 ->
                true;
            default ->
                false;
        };
    }

    static boolean enemyTurn(GameData game, Npc caster, Npc target) {
        if (game.objectUse.storm()) {
            return false;
        }
        if (!enemyCaster(caster) || caster.mana < 1) {
            return false;
        }
        Spell spell;
        if (caster.hp * 3 <= caster.strength) {
            spell = Spell.HEAL;
            caster.hp = Math.min(caster.strength, caster.hp + 6);
        } else {
            if (caster.mana < 2 || !inRange(game, caster, target)) {
                return false;
            }
            spell = caster.mana >= 3 ? Spell.FIREBALL : Spell.MAGIC_ARROW;
            strike(game, caster, target, spell);
        }
        caster.mana -= spell.circle;
        game.sound.accept(spell.sound());
        if (target.hp > 0) {
            game.combat.notice = caster.name + " casts " + spell.label + ".";
        }
        return true;
    }
}
