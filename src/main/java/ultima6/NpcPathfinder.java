package ultima6;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

final class NpcPathfinder {

    static final int MAX_NODES = 2048;
    private static final Direction[] DIRECTIONS = Direction.values();

    static final class Node {

        final int x, y, z, cost, estimate;
        final Node previous;

        Node(int x, int y, int z, int cost, int estimate, Node previous) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.cost = cost;
            this.estimate = estimate;
            this.previous = previous;
        }
    }

    static final class PathStep {

        final int x, y, z;

        PathStep(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    private interface Movement {

        int walkingLift(int x, int y, int z, Direction d);
    }

    static List<Direction> find(GameData game, int gx, int gy, int tolerance) {
        var avatar = game.avatar;
        var path = search(avatar.x, avatar.y, avatar.z, gx, gy, tolerance, MAX_NODES,
                game.collision.snapshot(avatar)::walkingLift);
        if (path == null) {
            return null;
        }
        List<Direction> directions = new ArrayList<>();
        int x = avatar.x, y = avatar.y;
        for (PathStep step : path) {
            directions.add(Direction.direction(step.x - x, step.y - y));
            x = step.x;
            y = step.y;
        }
        return directions;
    }

    static Direction pursuit(GameData game, NpcLoader.Npc actor, NpcLoader.Npc target) {
        var path = search(actor.x, actor.y, actor.z, target.x, target.y, 1, 256,
                game.collision.snapshot(actor)::walkingLift);
        if (path == null || path.isEmpty()) {
            return null;
        }
        return Direction.direction(path.getFirst().x - actor.x, path.getFirst().y - actor.y);
    }

    static List<PathStep> calculate(NavigationMap map, NpcTaskExecutor.Request r) {
        var path = search(r.startX, r.startY, r.startZ, r.goalX, r.goalY, r.tolerance,
                r.follower ? 256 : MAX_NODES, map::walkingLift);
        if (path == null && r.travel) {
            return search(r.startX, r.startY, r.startZ, r.goalX, r.goalY, 3, MAX_NODES, map::walkingLift);
        }
        return path;
    }

    private static List<PathStep> search(int sx, int sy, int sz, int gx, int gy, int tolerance,
            int limit, Movement movement) {
        PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingInt((Node n) -> n.cost + n.estimate)
                .thenComparingInt(n -> n.estimate).thenComparingInt(n -> n.y).thenComparingInt(n -> n.x));
        Map<Integer, Integer> costs = new HashMap<>();
        open.add(new Node(sx, sy, sz, 0, 0, null));
        costs.put((sz * GameData.SIZE + sy) * GameData.SIZE + sx, 0);
        for (int expanded = 0; !open.isEmpty() && expanded < limit; expanded++) {
            if ((expanded & 63) == 0 && Thread.currentThread().isInterrupted()) {
                return null;
            }
            Node n = open.remove();
            if (n.cost > costs.get((n.z * GameData.SIZE + n.y) * GameData.SIZE + n.x)) {
                continue;
            }
            if (Math.max(Math.abs(n.x - gx), Math.abs(n.y - gy)) <= tolerance) {
                List<PathStep> steps = new ArrayList<>();
                while (n.previous != null) {
                    steps.add(new PathStep(n.x, n.y, n.z));
                    n = n.previous;
                }
                Collections.reverse(steps);
                return steps;
            }
            for (Direction d : DIRECTIONS) {
                int x = n.x + d.dx, y = n.y + d.dy;
                int z = movement.walkingLift(n.x, n.y, n.z, d);
                if (z < 0) {
                    continue;
                }
                int key = (z * GameData.SIZE + y) * GameData.SIZE + x;
                int cost = n.cost + (d.dx == 0 || d.dy == 0 ? 10 : 14);
                if (cost >= costs.getOrDefault(key, Integer.MAX_VALUE)) {
                    continue;
                }
                costs.put(key, cost);
                int dx = Math.max(0, Math.abs(x - gx) - tolerance);
                int dy = Math.max(0, Math.abs(y - gy) - tolerance);
                open.add(new Node(x, y, z, cost, 10 * Math.max(dx, dy) + 4 * Math.min(dx, dy), n));
            }
        }
        return null;
    }
}
