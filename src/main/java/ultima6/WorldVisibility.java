package ultima6;

import java.util.Arrays;
import static ultima6.GameData.*;

/** U7 roof cutoff and dungeon masking, projected into the software viewport. */
final class WorldVisibility {
    static final int NO_CUTOFF = Integer.MAX_VALUE;
    private final GameData game;
    private int cutoff = NO_CUTOFF, dungeon;

    WorldVisibility(GameData game) { this.game = game; }

    void update(boolean showRoofs) {
        var a = game.avatar;
        int blocked = game.collision.lowestBlockedLift(a.x, a.y, a.z + NavigationMap.HEIGHT);
        cutoff = showRoofs || blocked < 0 ? NO_CUTOFF : blocked;
        int ceiling = game.collision.dungeonLiftAt(a.x, a.y);
        dungeon = ceiling > a.z && ceiling >= cutoff ? ceiling : 0;
    }

    int getCutoffLift() { return cutoff; }

    boolean isMasked(int px, int py) {
        if (dungeon == 0) return false;
        int x = game.avatar.x + Math.floorDiv(px - WIDTH / 2 + 4 + dungeon * 4, 8);
        int y = game.avatar.y + Math.floorDiv(py - HEIGHT / 2 + 4 + dungeon * 4, 8);
        return game.collision.dungeonLiftAt(x, y) == 0;
    }

    void mask(int[] pixels) {
        if (dungeon == 0) return;
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH;) {
                int end = Math.min(WIDTH, x + 8 - ((x - WIDTH / 2 + 4 + dungeon * 4) & 7));
                if (isMasked(x, y)) Arrays.fill(pixels, y * WIDTH + x, y * WIDTH + end, 0x000000ff);
                x = end;
            }
        }
    }
}
