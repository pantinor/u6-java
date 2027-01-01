package ultima6;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import ultima6.GameData.ObjectEntry;
import ultima6.GameData.ShapeRecord;
import ultima6.NpcLoader.Npc;
import static ultima6.Equipment.*;

final class CombatResolver {

    private final GameData game;
    private final CombatSystem combat;

    private record Effect(Npc actor, int flag) {

    }

    private record TimedEffect(Npc source, int ticks) {

    }
    private final Map<Effect, TimedEffect> durations = new HashMap<>();

    void saveState(WorldSave save) throws java.io.IOException {
        int count = save.count(durations.size(), 65536);
        if (save.reading) {
            for (int i = 0; i < count; i++) {
                var actor = save.npc(null);
                WorldSave.check(actor != null);
                durations.put(new Effect(actor, save.count(0, 65535)),
                        new TimedEffect(save.npc(null), save.number(0)));
            }
        } else {
            for (var entry : durations.entrySet()) {
                save.npc(entry.getKey().actor);
                save.number(entry.getKey().flag);
                save.npc(entry.getValue().source);
                save.number(entry.getValue().ticks);
            }
        }
    }

    CombatResolver(GameData game, CombatSystem combat) {
        this.game = game;
        this.combat = combat;
    }

    private int die(int sides) {
        return sides <= 0 ? 0 : 1 + combat.random.nextInt(sides);
    }

    private ShapeRecord info(ObjectEntry item) {
        return game.records.get(item.shapeIndex);
    }

    static boolean wins(int roll, int attack, int defense) {
        return roll == 29 || roll != 0 && roll + attack - defense >= 14;
    }

    private ObjectEntry ammunition(ObjectEntry owner, int family) {
        for (var item : owner.contents) {
            var ammo = info(item).ammunition;
            if (ammo != null && ammo.family == family && item.quantity > 0) {
                return item;
            }
            var child = ammunition(item, family);
            if (child != null) {
                return child;
            }
        }
        return null;
    }

    private int skill(Npc actor) {
        if (combat.disabled(actor)) {
            return 1;
        }
        return actor.combat - (actor.scriptFlags.get(3) ? 3 : 0) + (actor.scriptFlags.get(9) ? 3 : 0);
    }

    boolean attack(Npc actor, Npc target) {
        if (!combat.present(actor) || !combat.present(target) || combat.disabled(actor) || actor == target) {
            return false;
        }
        var weapon = actor.equipped(Slot.HAND);
        if (weapon == null || info(weapon).damage < 0) {
            weapon = actor.equipped(Slot.OTHER_HAND);
        }
        if (weapon != null && info(weapon).damage < 0) {
            weapon = null;
        }
        var natural = info(actor).monster;
        ShapeRecord w = weapon == null ? info(actor) : info(weapon);
        int distance = CombatSystem.distance(actor, target);
        boolean innate = weapon == null;
        int reach = innate ? natural == null ? 1 : Math.max(1, natural.reach) : w.weaponRange;
        boolean throwing = !innate && (w.weaponUse == Use.THROWN.id || w.weaponUse == Use.LONG_THROW.id)
                && distance > reach;
        if (throwing) {
            reach = Math.max(reach, actor.strength / (w.weaponUse == Use.THROWN.id ? 2 : 1));
        }
        if (distance > reach || Math.abs(actor.z - target.z) > 5) {
            return false;
        }
        ObjectEntry projectile = null;
        if (!innate && w.ammo >= 0) {
            projectile = actor.equipped(Slot.QUIVER);
            if (projectile == null || info(projectile).ammunition == null
                    || info(projectile).ammunition.family != w.ammo) {
                projectile = ammunition(actor, w.ammo);
            }
        }
        if (!innate && (w.ammo >= 0 && projectile == null || w.ammo == CHARGES && weapon.quality <= 0)) {
            if (actor == game.avatar) {
                combat.notice = "Out of ammunition. Ready another weapon.";
            }
            return false;
        }
        var ammo = projectile == null ? null : info(projectile).ammunition;
        if (!w.noBlocking && (ammo == null || !ammo.noBlocking) && !game.collision.clearShot(actor, target)) {
            return false;
        }
        int swing = !innate && w.attackSound >= 0 ? w.attackSound
                : natural != null && natural.attackSound >= 0 ? natural.attackSound : EffectBank.SWING;
        game.sound.accept(swing);
        if (!innate && (throwing || w.weaponUse == Use.RANGED.id)) {
            game.renderer.launch(actor, target, ammo == null ? w.projectile : ammo.sprite, w.missileSpeed);
        }
        if (projectile != null && !ammo.returns && !w.returns) {
            game.inventory.consumeOne(projectile);
        }
        if (!innate && throwing && w.ammo == SELF && !w.returns) {
            game.inventory.consumeOne(weapon);
        }
        if (!innate && w.ammo == CHARGES && --weapon.quality == 0 && w.deleteDepleted) {
            game.inventory.consumeOne(weapon);
        }

        int bonus = w.lucky || ammo != null && ammo.lucky ? 3 : 0;
        if (!w.autoHit && (ammo == null || !ammo.autoHit)
                && !wins(die(30) - 1, skill(actor) + bonus, skill(target))) {
            combat.notice = actor.name + " misses " + target.name + ".";
            return true;
        }
        int points = innate ? Math.max(1, natural == null ? 1 : natural.damage) : w.damage;
        int type = w.damageType;
        int powers = w.weaponPowers;
        if (ammo != null) {
            points += ammo.damage;
            powers |= ammo.powers;
            if (ammo.type != 0) {
                type = ammo.type;
            }
        }
        int raw = points == 0 || w.noDamage ? 0 : die(points) + (type == Damage.LIGHTNING.id ? 0 : die(actor.strength / 3));
        if (w.weaponUsecode == 1657 && (info(target).monster == null || !info(target).monster.deathSafe)) {
            raw = 127;
        }
        if ((powers & DRAIN) != 0 && info(target).getShapeClass() == Shapes.ShapeClass.HUMAN) {
            raw = die(target.hp);
        }
        if (w.explodes || ammo != null && ammo.explodes) {
            for (Npc n : game.npcs) {
                splash(actor, target, n, raw, type);
            }
            for (Npc n : List.copyOf(combat.creatures)) {
                splash(actor, target, n, raw, type);
            }
        }
        int dealt = damage(actor, target, raw, type);
        int impact = w.num == 604 ? EffectBank.SPECIAL_HIT : w.hitSound >= 0 ? w.hitSound : EffectBank.HIT;
        game.sound.accept(dealt > 0 || powers != 0 ? impact : EffectBank.BLOCK);
        if (target.hp > 0 && (points == 0 || dealt > 0)) {
            apply(actor, target, powers);
        }
        return true;
    }

    private void splash(Npc source, Npc center, Npc n, int raw, int type) {
        if (n != center && combat.present(n) && CombatSystem.distance(center, n) <= 2
                && game.collision.clearShot(center, n)) {
            damage(source, n, raw / 2, type);
        }
    }

    int damage(Npc source, Npc n, int raw, int type) {
        if (!combat.present(n)) {
            return 0;
        }
        var m = info(n).monster;
        int armor = m == null ? 0 : m.armor;
        int immune = m == null ? 0 : m.immune;
        for (var item : n.contents) {
            if (item.inventorySlot < 0) {
                continue;
            }
            armor += Math.max(0, info(item).armor);
            immune |= info(item).armorImmunity;
        }
        int mask = 1 << type;
        boolean bypass = type == Damage.LIGHTNING.id || type == Damage.ETHEREAL.id || raw >= 127;
        int amount = Math.max(0, raw - (bypass ? 0 : die(armor)));
        if ((immune & mask) != 0) {
            amount = 0;
        } else if (m != null && (m.vulnerable & mask) != 0 && amount < 127) {
            amount *= 2;
        }
        if (m != null && m.cannotDie) {
            amount = Math.min(amount, n.hp - 1);
        }
        n.hp -= amount;
        if (amount > 0) {
            n.scriptFlags.clear(1);
        }
        if (game.members.contains(n)) {
            combat.partyChanged = true;
        }
        combat.notice = n.name + " takes " + amount + " damage (" + Math.max(0, n.hp) + " HP).";
        if (n.hp <= 0) {
            combat.defeated(source, n);
        }
        return amount;
    }

    private void apply(Npc actor, Npc n, int powers) {
        var m = info(n).monster;
        if (m != null) {
            powers &= ~m.powerImmunity;
        }
        if (powers == 0 || n.scriptFlags.get(9)) {
            return;
        }
        if ((powers & MAGEBANE) != 0) {
            n.mana = 0;
        }
        int[] flags = {1, 2, 3, 8, 7};
        for (int i = 0; i < flags.length; i++) {
            if ((powers & (1 << i)) == 0) {
                continue;
            }
            int resistance = i >= 3 ? n.strength : n.intelligence;
            if (!wins(die(30) - 1, Math.max(16, actor.intelligence), resistance)) {
                continue;
            }
            afflict(n, flags[i], actor);
        }
    }

    void afflict(Npc n, int flag) {
        afflict(n, flag, null);
    }

    void afflict(Npc n, int flag, Npc source) {
        n.scriptFlags.set(flag);
        durations.put(new Effect(n, flag), new TimedEffect(source, 30));
    }

    boolean tick() {
        boolean changed = false;
        var it = durations.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            var effect = entry.getKey();
            var n = effect.actor;
            var timed = entry.getValue();
            int left = timed.ticks - 1;
            if (left <= 0 || n.hp <= 0 || !n.scriptFlags.get(effect.flag)) {
                n.scriptFlags.clear(effect.flag);
                it.remove();
                changed = true;
            } else {
                entry.setValue(new TimedEffect(timed.source, left));
                if (effect.flag == 8 && left % 5 == 0 && combat.present(n)) {
                    var m = info(n).monster;
                    if (n.hp == 1 && m != null && m.cannotDie) {
                        continue;
                    }
                    n.hp--;
                    combat.partyChanged |= game.members.contains(n);
                    if (n.hp <= 0) {
                        combat.defeated(timed.source, n);
                    }
                    changed = true;
                }
            }
        }
        return changed;
    }
}
