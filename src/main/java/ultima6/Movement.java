package ultima6;

import java.util.ArrayDeque;
import ultima6.NpcLoader.Npc;

/**
 * Player traversal and the individual steps taken by simulated actors.
 */
final class Movement {

    static final float STEP_SECONDS = .1f;
    private final GameData game;
    boolean relocated;
    private final ArrayDeque<Direction> path = new ArrayDeque<>();

    Movement(GameData game) {
        this.game = game;
    }

    boolean walkTo(int x, int y, int tolerance) {
        path.clear();
        var steps = NpcPathfinder.find(game, x, y, tolerance);
        if (steps == null) {
            return false;
        }
        path.addAll(steps);
        return true;
    }

    void cancel() {
        path.clear();
    }

    Direction nextStep() {
        return path.poll();
    }

    boolean move(int dx, int dy) {
        relocated = false;
        if (dx == 0 && dy == 0) {
            return false;
        }
        Direction direction = Direction.direction(dx, dy);
        int nx = game.avatar.x + direction.dx, ny = game.avatar.y + direction.dy;
        game.facing = direction.standingFrame();
        if (game.travel.aboard() && !game.travel.riding()) {
            return game.travel.move(nx, ny);
        }
        int lift = game.collision.step(game.avatar, game.avatar.x, game.avatar.y, game.avatar.z, direction, false);
        if (lift < 0) {
            stand();
            return false;
        }
        int followX = game.avatar.x, followY = game.avatar.y, oldZ = game.avatar.z;
        game.place(game.avatar, nx, ny, lift);
        if (game.travel.cross() || game.usecode.items.enterGate() || game.eggs.moved(followX, followY, oldZ)) {
            relocated = true;
            cancel();
            stand();
            return true;
        }
        game.simulation.follow(followX, followY);
        game.step = game.step == 1 ? 2 : 1;
        game.avatar.frameIndex = game.facing + game.step;
        return true;
    }

    void stand() {
        game.step = 0;
        game.avatar.frameIndex = game.facing;
    }

    /**
     * Relative directions and pose numbers use the same four banks as U7.
     */
    static final class Actor {

        private final GameData game;
        final Npc actor;
        private int phase;

        Actor(GameData game, Npc actor) {
            this.game = game;
            this.actor = actor;
        }

        boolean pose(int facing, int pose) {
            int old = actor.frameIndex;
            int index = facing + pose;
            if (index == old) {
                return false;
            }
            if (visible(index)) {
                actor.frameIndex = index;
            } else if (visible(facing)) {
                actor.frameIndex = facing;
            }
            return actor.frameIndex != old;
        }

        private boolean visible(int index) {
            for (int pixel : game.art.frame(actor.shapeIndex, index).pixels) {
                if (pixel != 0) {
                    return true;
                }
            }
            return false;
        }

        boolean stand() {
            phase = 0;
            return pose(actor.frameIndex & 48, 0);
        }

        boolean step(NpcPathfinder.PathStep next) {
            int dx = next.x - actor.x, dy = next.y - actor.y;
            if (Math.max(Math.abs(dx), Math.abs(dy)) != 1 || game.collision.lift(next.x, next.y, actor.z) != next.z) {
                return false;
            }
            return step(Direction.direction(dx, dy));
        }

        boolean step(Direction d) {
            int z = game.collision.step(actor, actor.x, actor.y, actor.z, d, false);
            if (z < 0 && game.collision.openForStep(actor, d)) {
                z = game.collision.step(actor, actor.x, actor.y, actor.z, d, false);
            }
            if (z < 0) {
                return false;
            }
            int x = actor.x + d.dx, y = actor.y + d.dy;
            game.place(actor, x, y, z);
            phase = phase == 1 ? 2 : 1;
            pose(d.standingFrame(), phase);
            return true;
        }
    }
}
