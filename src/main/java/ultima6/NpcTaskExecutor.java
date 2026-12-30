package ultima6;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

final class NpcTaskExecutor implements AutoCloseable {

    static final class Request {

        final int npcId, startX, startY, startZ, goalX, goalY, tolerance;
        final boolean travel, follower;

        Request(NpcLoader.Npc npc, int x, int y, int tolerance, boolean travel, boolean follower) {
            npcId = npc.id;
            startX = npc.x;
            startY = npc.y;
            startZ = npc.z;
            goalX = x;
            goalY = y;
            this.tolerance = tolerance;
            this.travel = travel;
            this.follower = follower;
        }
    }

    static final class Result {

        final Request request;
        final List<NpcPathfinder.PathStep> path;

        Result(Request request, List<NpcPathfinder.PathStep> path) {
            this.request = request;
            this.path = path == null ? null : List.copyOf(path);
        }
    }

    private final ThreadPoolExecutor pool;
    private final Queue<Result> results = new ConcurrentLinkedQueue<>();

    NpcTaskExecutor() {
        int workers = 4;
        AtomicInteger ids = new AtomicInteger();
        pool = new ThreadPoolExecutor(workers, workers, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<>(256), job -> {
            Thread thread = new Thread(job, "npc-path-" + ids.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        });
        pool.allowCoreThreadTimeOut(true);
    }

    boolean submit(NavigationMap map, Request request) {
        try {
            pool.execute(() -> {
                List<NpcPathfinder.PathStep> path = null;
                try {
                    path = NpcPathfinder.calculate(map, request);
                } finally {
                    synchronized (NpcTaskExecutor.this) {
                        if (!pool.isShutdown()) {
                            results.offer(new Result(request, path));
                        }
                    }
                }
            });
            return true;
        } catch (RejectedExecutionException full) {
            return false;
        }
    }

    Result poll() {
        return results.poll();
    }

    @Override
    public synchronized void close() {
        pool.shutdownNow();
        results.clear();
    }
}
