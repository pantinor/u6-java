package ultima6;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import static org.testng.Assert.*;
import ultima6.GameData.ObjectEntry;
import ultima6.NpcLoader.Npc;

public class SimulationTest {
    private ShapeArchive art;

    @BeforeClass
    public void load() throws IOException {
        art = new ShapeArchive();
    }

    private final java.util.List<NpcSimulation> sessions = new java.util.ArrayList<>();

    @org.testng.annotations.AfterMethod
    public void closeSessions() {
        sessions.forEach(NpcSimulation::close);
        sessions.clear();
    }

    private static void finishPaths(NpcSimulation sim) throws InterruptedException {
        long deadline = System.nanoTime() + 5_000_000_000L;
        while (sim.hasPendingPaths()) {
            assertTrue(System.nanoTime() < deadline, "NPC planner timed out");
            Thread.sleep(1);
            sim.update(0, null);
        }
    }

    private GameData castle() throws IOException {
        // Test normal formation and schedules outside the opening battle.
        var game = GameDataLoader.load(art, WorldMap.BRITANNIA);
        game.inventory.castleStart();
        sessions.add(game.simulation);
        return game;
    }

    @Test
    public void schedulesWrapAndSkipWithoutSharingState() throws IOException {
        GameData game = castle();
        var sim = game.simulation;
        Npc king = game.npcs.get(148);
        assertEquals(NpcLoader.scheduleAt(king, 0).type, NpcSimulation.SLEEP);
        assertEquals(NpcLoader.scheduleAt(king, 719).type, NpcSimulation.SIT);
        assertEquals(NpcLoader.scheduleAt(king, 720).type, 26);
        sim.update(4.75f, null);
        assertEquals(sim.gameMinutes(), 540);
        sim.update(.25f, null);
        assertEquals(sim.gameMinutes(), 541);
        sim.advanceMinutes(719, true);
        assertTrue(king.scriptFlags.get(1));
        assertEquals(king.frameIndex & 15, 13);
        sim.advanceMinutes(720, true);
        assertEquals(sim.gameMinutes(), 1980);
        assertFalse(king.scriptFlags.get(1));
        assertEquals(king.schedule, NpcSimulation.SIT);
        assertEquals(king.frameIndex & 15, 10);
        assertEquals(castle().simulation.gameMinutes(), 540);
    }

    @Test
    public void noonWalkUsesTheCastleDoor() throws Exception {
        var g = castle();
        var sim = g.simulation;
        Npc king = g.npcs.get(148);
        Npc guard = g.npcs.get(35);
        sim.advanceMinutes(179, false);
        sim.update(5f, null);
        assertEquals(king.schedule, 26);
        assertEquals(guard.schedule, 26);
        assertEquals(g.npcs.get(139).schedule, NpcSimulation.LOITER);
        assertTrue(Math.abs(king.x - 936) <= 1 && Math.abs(king.y - 1062) <= 1);
        int steps = 0;
        for (int i = 0; i < 125; i++) {
            finishPaths(sim);
            int x = king.x, y = king.y;
            sim.update(.2f, null);
            if (king.x != x || king.y != y) steps++;
            assertTrue(Math.abs(king.x - x) <= 1 && Math.abs(king.y - y) <= 1);
            assertSame(king.currentChunk, g.chunkAt(king.x, king.y));
            assertFalse(king.x == guard.x && king.y == guard.y);
        }
        assertTrue(steps > 40);
        for (Npc n : new Npc[]{king, guard}) {
            var destination = NpcLoader.scheduleAt(n, sim.gameMinutes());
            assertTrue(Math.abs(n.x - destination.x) <= 3 && Math.abs(n.y - destination.y) <= 3, n.name);
        }
        assertTrue(g.chunkAt(956, 1098).objects.stream().anyMatch(o ->
                o.x == 956 && o.y == 1098 && g.records.get(o.shapeIndex).isDoor() && (o.frameIndex & 3) == 1));
    }

    @Test
    public void partyMembershipAndFollowing() throws Exception {
        var g = castle();
        var sim = g.simulation;
        Npc companion = g.members.get(1);
        var pack = companion.equipped(Equipment.Slot.BACKPACK);
        sim.dismiss(g.avatar);
        assertEquals(g.members.size(), 4);
        sim.dismiss(companion);
        assertEquals(g.members.size(), 3);
        assertTrue(sim.eligible(companion));
        assertFalse(sim.eligible(g.npcs.get(148)));
        sim.recruit(companion);
        sim.recruit(companion);
        assertEquals(g.members.size(), 4);
        assertSame(companion.equipped(Equipment.Slot.BACKPACK), pack);
        var movement = new Movement(g);
        assertTrue(movement.walkTo(936, 1087, 1));
        for (Direction d; (d = movement.nextStep()) != null;) {
            assertTrue(movement.move(d.dx, d.dy));
            var occupied = new HashSet<Integer>();
            for (var n : g.members) {
                assertTrue(occupied.add(n.y * GameData.SIZE + n.x));
                assertSame(n.currentChunk, g.chunkAt(n.x, n.y));
            }
        }
        movement.stand();
        for (int i = 0; i < 40; i++) {
            finishPaths(sim);
            sim.update(.2f, null);
        }
        for (var n : g.members) assertTrue(Math.max(Math.abs(n.x - g.avatar.x), Math.abs(n.y - g.avatar.y)) <= 6, n.name);
    }

    @Test
    public void workerUsesSnapshotAndMotionChecksLiveOccupancy() throws Exception {
        var game = castle();
        var king = game.npcs.get(148);
        var snapshot = game.collision.snapshot(king);
        for (int y = 1055; y <= 1102; y++) {
            for (int x = 930; x <= 960; x++) {
                for (Direction d : Direction.values()) {
                    assertEquals(snapshot.walkingLift(x, y, d) >= 0, game.collision.planStep(king, x, y, d),
                            x + "," + y + " " + d);
                }
            }
        }
        Direction free = Arrays.stream(Direction.values())
                .filter(d -> game.collision.canStep(king, king.x, king.y, d)).findFirst().orElseThrow();
        int x = king.x + free.dx, y = king.y + free.dy;
        var request = new NpcTaskExecutor.Request(king, x, y, 0, false, false);
        game.place(game.avatar, x, y, game.collision.lift(x, y));
        assertEquals(game.collision.snapshot(king).walkingLift(king.x, king.y, free), -1);
        var executor = new NpcTaskExecutor();
        try (executor) {
            assertTrue(executor.submit(snapshot, request));
            long deadline = System.nanoTime() + 5_000_000_000L;
            NpcTaskExecutor.Result result;
            while ((result = executor.poll()) == null) {
                assertTrue(System.nanoTime() < deadline, "Worker timed out");
                Thread.sleep(1);
            }
            assertSame(result.request, request);
            assertEquals(result.path.size(), 1);
            assertFalse(new Movement.Actor(game, king).step(result.path.get(0)));
            assertEquals(king.x, request.startX);
            assertEquals(king.y, request.startY);
        }
        assertFalse(executor.submit(snapshot, request));
        assertNull(executor.poll());
    }

    @Test
    public void relocationAndTimeSkipCancelOutstandingRequests() throws IOException {
        var game = castle();
        var sim = game.simulation;
        sim.advanceMinutes(180, false);
        sim.update(.2f, null);
        assertTrue(sim.hasPendingPaths());
        assertFalse(game.teleport(-1, -1));
        assertTrue(sim.hasPendingPaths());
        assertTrue(game.teleport(game.avatar.x, game.avatar.y));
        assertFalse(sim.hasPendingPaths());
        sim.update(.2f, null);
        assertTrue(sim.hasPendingPaths());
        sim.advanceMinutes(540, true);
        assertFalse(sim.hasPendingPaths());
        var king = game.npcs.get(148);
        int x = king.x, y = king.y;
        for (int i = 0; i < 10; i++) sim.update(.2f, null);
        assertEquals(king.x, x);
        assertEquals(king.y, y);
        assertTrue(king.scriptFlags.get(1));
        sim.close();
        assertFalse(sim.update(5, null));
        assertFalse(sim.hasPendingPaths());
    }

    @Test
    public void lightingAndRest() throws IOException {
        var g = castle();
        int[] pixels = new int[GameData.WIDTH * GameData.HEIGHT];
        g.renderer.render(pixels, false);
        int[] day = pixels.clone();
        int[] base = art.palettes[0].colors.clone();
        g.simulation.advanceMinutes(720, true);
        g.renderer.render(pixels, false);
        assertFalse(Arrays.equals(day, pixels));
        assertEquals(base, art.palettes[0].colors);
        assertEquals(U7MapRenderer.palette(23, 0), 2);
        assertEquals(U7MapRenderer.palette(23, 1), 11);
        assertEquals(U7MapRenderer.palette(23, 2), 12);
        var bed = new ObjectEntry(696, 0);
        g.register(bed);
        g.place(bed, g.avatar.x, g.avatar.y - 1, 0);
        g.avatar.hp = 5;
        g.avatar.food = 10;
        int portions = g.inventory.partyFood().size();
        assertEquals(new ItemInteraction(g).rest(bed), 60);
        assertEquals(g.simulation.gameMinutes(), 1320);
        assertTrue(g.avatar.hp >= 7);
        assertEquals(g.avatar.food, 13);
        assertTrue(g.inventory.partyFood().size() < portions);
    }

    @Test
    public void torchLightsNearbyTilesAndExpires() throws IOException {
        var g = castle();
        g.simulation.advanceMinutes(720, true);
        int[] pixels = new int[GameData.WIDTH * GameData.HEIGHT];
        g.renderer.render(pixels, false);
        int[] night = pixels.clone();
        var torch = new ObjectEntry(Shapes.LIT_TORCH, 0);
        g.register(torch);
        g.avatar.contain(torch, Equipment.Slot.HAND.id);
        g.renderer.render(pixels, false);
        assertFalse(Arrays.equals(pixels, night));
        assertEquals(pixels[0], night[0]);
        g.simulation.advanceMinutes(59, false);
        assertEquals(torch.quality, 1);
        g.simulation.advanceMinutes(1, false);
        assertEquals(torch.shapeIndex, 595);
        assertEquals(torch.quality, 255);
    }

    @Test
    public void recruitsAnAdditionalCompanionAndRestoresDailyRoutine() throws IOException {
        var g = castle();
        var jaana = g.npcs.get(5);
        assertTrue(g.simulation.eligible(jaana));
        g.simulation.recruit(jaana);
        assertFalse(g.members.contains(jaana));
        assertTrue(g.teleport(jaana.x, jaana.y));
        g.simulation.recruit(jaana);
        assertTrue(g.members.contains(jaana));
        g.simulation.advanceMinutes(180, true);
        assertEquals(jaana.schedule, NpcSimulation.FOLLOW);
        g.simulation.dismiss(jaana);
        assertFalse(g.members.contains(jaana));
        assertEquals(jaana.schedule, NpcLoader.scheduleAt(jaana, 720).type);
    }
}
