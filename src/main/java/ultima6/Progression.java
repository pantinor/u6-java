package ultima6;

import java.util.ArrayDeque;
import ultima6.NpcLoader.Npc;

final class Progression {

    static final int MAX_XP = 999_999, MAX_LEVEL = 8, MAX_ATTRIBUTE = 30;
    private final GameData game;
    private final ArrayDeque<String> notices = new ArrayDeque<>();
    private float remaining;

    Progression(GameData game) {
        this.game = game;
    }

    // Only the starting roster derives an attained level from XP.
    static int startingLevel(int xp) {
        int level = 1;
        while (level < MAX_LEVEL && xp >= nextLevelXp(level)) {
            level++;
        }
        return level;
    }

    static int nextLevelXp(int level) {
        if (level < 1 || level >= MAX_LEVEL) {
            throw new IllegalArgumentException("No next level after " + level);
        }
        return (100 << (level - 1)) + 1;
    }

    static boolean ready(Npc member) {
        return member.level < MAX_LEVEL && member.experience >= nextLevelXp(member.level);
    }

    int award(Npc member, int amount) {
        if (amount <= 0 || !game.members.contains(member) || member.experience >= MAX_XP) {
            return 0;
        }
        boolean wasReady = ready(member);
        int gained = Math.min(amount, MAX_XP - member.experience);
        member.experience += gained;
        String message = member.name + "  +" + gained + " XP";
        if (!wasReady && ready(member)) {
            message += "    Ready to meditate at a shrine";
        }
        notices.addLast(message);
        return gained;
    }

    String notice(float delta) {
        if (notices.isEmpty()) {
            return "";
        }
        if (remaining <= 0) {
            remaining = 3;
        }
        String text = notices.getFirst();
        remaining -= delta;
        if (remaining <= 0) {
            notices.removeFirst();
        }
        return text;
    }

    int killReward(Npc victim) {
        return switch (victim.shapeIndex) {
            case 154, 445, 446 ->
                20; // mages
            case 160, 381, 1194 ->
                26; // hydras
            case 226, 274, 473, 480 ->
                35; // winged Gargoyles
            case 259, 462, 463 ->
                18;
            case 299, 317, 337 ->
                13; // ghosts
            case 394, 720, 806, 946 ->
                39; // guards
            case 491 ->
                5;
            case 492 ->
                19;
            case 493 ->
                11;
            case 499 ->
                20;
            case 501 ->
                26;
            case 504 ->
                73;
            case 505 ->
                30;
            case 511 ->
                13;
            case 513 ->
                10;
            case 514 ->
                18;
            case 517 ->
                11;
            case 523 ->
                9;
            case 524 ->
                27;
            case 525 ->
                36;
            case 528 ->
                14;
            case 529 ->
                8;
            case 530 ->
                6;
            case 533, 861 ->
                16;
            case 534 ->
                25;
            case 537 ->
                11;
            case 661 ->
                28;
            case 706, 1197 ->
                15;
            case 805 ->
                55;
            case 865 ->
                10;
            case 475, 883 ->
                26;
            case 884 ->
                16;
            case 1174 ->
                13;
            case 1226 ->
                91;
            default -> {
                var monster = game.records.get(victim.shapeIndex).monster;
                int damage = monster == null ? 0 : monster.damage;
                yield Math.max(1, (2 * victim.strength + victim.dexterity + victim.intelligence + damage) / 4);
            }
        };
    }

    static void initializeMagic(Npc n) {
        if (n.magic != 0) {
            return;
        }
        n.magic = switch (n.id) {
            case 0 ->
                2 * n.intelligence;
            case 5 ->
                n.intelligence; // Jaana
            case 1, 27, 87 ->
                n.intelligence / 2; // bards and entertainers
            default ->
                0;
        };
        n.mana = n.magic;
    }

    static boolean advance(Npc n, UsecodeItems.Virtue virtue) {
        if (n.hp <= 0 || !ready(n)
                || n.strength + virtue.str > MAX_ATTRIBUTE || n.dexterity + virtue.dex > MAX_ATTRIBUTE
                || n.intelligence + virtue.intel > MAX_ATTRIBUTE) {
            return false;
        }
        n.level++;
        n.strength += virtue.str;
        n.dexterity += virtue.dex;
        n.intelligence += virtue.intel;
        n.hp += virtue.str;
        if (n.magic > 0) {
            int bonus = switch (n.id) {
                case 0 ->
                    2 * virtue.intel;
                case 1, 27, 87 ->
                    n.intelligence / 2 - (n.intelligence - virtue.intel) / 2;
                default ->
                    virtue.intel;
            };
            n.magic += bonus;
            n.mana += bonus;
        }
        return true;
    }
}
