package ultima6;

import ultima6.NpcLoader.Npc;

/**
 * Relative directions and pose numbers use the same four banks as U7.
 */
final class ActorMotion {

    private final GameData game;
    final Npc actor;
    private int phase;

    ActorMotion(GameData game, Npc actor) {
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
