package ultima6;

import java.util.ArrayDeque;

final class PlayerMovement {

    static final float STEP_SECONDS = .1f;
    private final GameData game;
    boolean relocated;
    private final ArrayDeque<Direction> path = new ArrayDeque<>();

    PlayerMovement(GameData game) {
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
        int lift = game.collision.step(game.avatar, game.avatar.x, game.avatar.y, game.avatar.z, direction, false);
        if (lift < 0) {
            stand();
            return false;
        }
        int followX = game.avatar.x, followY = game.avatar.y, oldZ = game.avatar.z;
        game.place(game.avatar, nx, ny, lift);
        if (game.eggs.moved(followX, followY, oldZ)) {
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

}
