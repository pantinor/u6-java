package ultima6;

final class UsecodeWorld {

    // Ultima6v1.2 global_flags.uc
    static final int ASKED_NYSTUL_ABOUT_BOOK = 1002, ASKED_NYSTUL_ABOUT_ORB = 1003;
    static final int ASKED_LB_ABOUT_ORB = 0xdd;
    private final GameData game;

    UsecodeWorld(GameData game) {
        this.game = game;
    }

    boolean flag(int id) {
        return game.globalFlags[id] != 0;
    }

    void setFlag(int id) {
        game.globalFlags[id] = 1;
    }

    Usecode.Session interact(NpcLoader.Npc npc, int minute) {
        return switch (npc.id) {
            case 148 -> new LordBritish(game, npc, minute);
            case 139 -> new Nystul(game, npc, minute);
            case 35 -> new Geoffrey(game, npc, minute);
            case 48 -> new Maldric(game, npc, minute);
            case 55 -> new Chuckles(game, npc, minute);
            case 6 -> new Sherry(game, npc, minute);
            default -> null;
        };
    }
}
