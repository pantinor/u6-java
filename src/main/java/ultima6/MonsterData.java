package ultima6;

import java.io.IOException;
import java.util.List;
import ultima6.GameData.ShapeRecord;

final class MonsterData {

    private static final int SIZE = 25;
    static final int FLY = 1, SWIM = 2, WALK = 4, ETHEREAL = 8,
            NO_BODY = 16, GAZER = 32, START_INVISIBLE = 64, SEE_INVISIBLE = 128;
    final int strength, dexterity, intelligence, combat, alignment, movement;
    final int armor, damage, reach, vulnerable, immune, attackSound;
    final boolean splits, cannotDie, powerSafe, deathSafe, noBody, startsInvisible, silent, bloodless;
    final int category;
    final int traitScore, powerImmunity;
    final int equipment;
    byte[] loot;

    private MonsterData(byte[] data, int p) {
        strength = (data[p + 2] & 255) >> 2;
        dexterity = (data[p + 3] & 255) >> 2;
        intelligence = (data[p + 4] & 255) >> 2;
        combat = (data[p + 5] & 255) >> 2;
        alignment = data[p + 5] & 3;
        armor = (data[p + 6] & 255) >> 4;
        splits = (data[p + 6] & 1) != 0;
        cannotDie = (data[p + 6] & 2) != 0;
        powerSafe = (data[p + 6] & 4) != 0;
        deathSafe = (data[p + 6] & 8) != 0;
        reach = data[p + 8] & 15;
        damage = (data[p + 8] & 255) >> 4;
        movement = data[p + 9] & 255;

        noBody = (movement & NO_BODY) != 0;
        startsInvisible = (movement & START_INVISIBLE) != 0;
        silent = (data[p + 12] & 32) != 0;
        bloodless = (data[p + 12] & 64) != 0;
        category = data[p + 13] & 7;
        // Map the low stat bits to WEAPONS.DAT powers. Power-safe excludes poison.
        powerImmunity = (data[p + 2] & 3) | ((data[p + 3] & 1) << 2)
                | ((data[p + 3] & 2) << 3) | ((data[p + 4] & 1) << 3)
                | (powerSafe ? 0x17 : 0);
        traitScore = Integer.bitCount(data[p + 2] & 3) + Integer.bitCount(data[p + 3] & 3)
                + Integer.bitCount(data[p + 4] & 3) + (deathSafe ? 1 : 0)
                + (powerSafe ? 8 : 0) + (splits ? 2 : 0)
                + Integer.bitCount(movement & (FLY | SWIM))
                + 2 * Integer.bitCount(movement & (ETHEREAL | GAZER | SEE_INVISIBLE))
                + (startsInvisible ? 8 : 0) + (reach > 5 ? 2 : reach > 3 ? 1 : 0);

        vulnerable = data[p + 10] & 255;
        immune = data[p + 11] & 255;
        attackSound = data[p + 17] - 1;
        equipment = data[p + 14] & 255;
    }

    static void load(List<ShapeRecord> records) throws IOException {
        byte[] table = GameAssets.bytes("equip.dat");
        int count = table[0] & 255, header = 1;
        if (count == 255) {
            count = (table[1] & 255) | (table[2] & 255) << 8;
            header = 3;
        }
        if (table.length != header + count * 60) {
            throw new IOException("Invalid EQUIP.DAT length");
        }
        byte[] data = GameAssets.bytes("monsters.dat");
        if (data.length != 1 + (data[0] & 255) * SIZE) {
            throw new IOException("Invalid monsters.dat");
        }
        for (int p = 1; p < data.length; p += SIZE) {
            int id = (data[p] & 255) | (data[p + 1] & 255) << 8;
            MonsterData monster = new MonsterData(data, p);
            if (monster.equipment > 0 && monster.equipment <= count) {
                int pos = header + 60 * (monster.equipment - 1);
                monster.loot = java.util.Arrays.copyOfRange(table, pos, pos + 60);
            }
            records.get(id).monster = monster;
        }
    }
}
