package ultima6;

import java.io.IOException;
import ultima6.GameData.ObjectEntry;

final class Travel {

    private final GameData game;
    private ObjectEntry vehicle;
    private final ObjectEntry[] stones = new ObjectEntry[8];
    private int wind;

    Travel(GameData game) {
        this.game = game;
    }

    boolean aboard() {
        return vehicle != null;
    }

    boolean flying() {
        return aboard() && balloon(vehicle);
    }

    boolean riding() {
        return aboard() && horse(vehicle);
    }

    boolean using(ObjectEntry item) {
        return vehicle == item;
    }

    private static boolean balloon(ObjectEntry o) {
        return o.shapeIndex == 1232 || o.shapeIndex == 1201 || o.shapeIndex == 1233;
    }

    static boolean horse(ObjectEntry o) {
        return o.shapeIndex == 727 || o.shapeIndex == 796;
    }

    private boolean water(int x, int y) {
        return NavigationMap.inside(x, y) && game.records.get(game.tileAt(x, y).shapeIndex).isWater()
                && game.collision.lowestBlockedLift(x, y, 0) < 0;
    }

    String board(ObjectEntry o) {
        if (aboard()) {
            return "Disembark first.";
        }
        if (!balloon(o) && !horse(o) && o.shapeIndex != 791 && o.shapeIndex != 1017 && o.shapeIndex != 1241) {
            return "You cannot board that.";
        }
        if (o.currentChunk == null && !balloon(o)) {
            return "Place it on the map first.";
        }
        if (!game.inventory.reachable(o)) {
            return "Out of reach.";
        }
        if (game.combat.threatened()) {
            return "It is unsafe to board.";
        }
        if (balloon(o)) {
            if (game.worldMap != WorldMap.BRITANNIA && game.worldMap != WorldMap.GARGOYLE) {
                return "The balloon needs open sky.";
            }
            if (o.shapeIndex == 1232 && o.owner == null) {
                String error = game.inventory.transfer(o, game.avatar, null);
                if (!error.isEmpty()) {
                    return error;
                }
            }
        } else if (!horse(o)) {
            int[] start = nearby(true);
            if (start == null) {
                return "Board from the water's edge.";
            }
            carry(start[0], start[1]);
        }
        vehicle = o;
        game.simulation.beforeRelocation();
        game.combat.relocated();
        if (flying()) {
            game.usecode.setFlag(Usecode.BALLOON_IS_FLYING);
        }
        return (flying() ? "The balloon rises. F turns the wind." : riding() ? "Mounted." : "You board a raft.")
                + " Move with arrows or WASD. B to disembark.";
    }

    private int[] nearby(boolean sea) {
        var a = game.avatar;
        for (int r = sea ? 1 : 0; r <= (sea ? 5 : 2); r++) {
            for (int y = a.y - r; y <= a.y + r; y++) {
                for (int x = a.x - r; x <= a.x + r; x++) {
                    if (!NavigationMap.inside(x, y) || Math.max(Math.abs(x - a.x), Math.abs(y - a.y)) != r) {
                        continue;
                    }
                    if (sea ? water(x, y) : game.collision.landing(a, x, y, 0) == 0
                            && !game.records.get(game.tileAt(x, y).shapeIndex).isWater()) {
                        return new int[]{x, y};
                    }
                }
            }
        }
        return null;
    }

    private void carry(int x, int y) {
        for (var member : game.members) {
            if (member.body == null) {
                game.place(member, x, y, 0);
            }
        }
    }

    boolean move(int x, int y) {
        if (!NavigationMap.inside(x, y) || !flying() && !water(x, y)) {
            return false;
        }
        carry(x, y);
        return true;
    }

    String disembark() {
        if (!aboard()) {
            return "You are on foot.";
        }
        if (riding()) {
            vehicle = null;
            return "You dismount.";
        }
        var land = nearby(false);
        var a = game.avatar;
        int x = a.x, y = a.y;
        if (land == null || !game.land(land[0], land[1], 0)) {
            return "Move closer to clear land.";
        }
        if (!flying()) {
            if (vehicle.shapeIndex == 1241) {
                game.collision.remove(vehicle);
                game.place(vehicle, x, y, 0);
                game.collision.index(vehicle);
            } else {
                game.usecode.create(1241, 0, x, y, 0).temporary = true;
            }
        }
        vehicle = null;
        game.usecode.clearFlag(Usecode.BALLOON_IS_FLYING);
        return "The party disembarks.";
    }

    void leave() {
        vehicle = null;
        game.usecode.clearFlag(Usecode.BALLOON_IS_FLYING);
    }

    String turnWind() {
        wind = (wind + 1) % 4;
        return "The wind blows " + new String[]{"north", "east", "south", "west"}[wind] + ".";
    }

    float stepTime(Direction d) {
        if (riding()) {
            return .06f;
        }
        if (!flying()) {
            return Movement.STEP_SECONDS;
        }
        int tailwind = switch (wind) {
            case 0 ->
                -d.dy;
            case 1 ->
                d.dx;
            case 2 ->
                d.dy;
            default ->
                -d.dx;
        };
        return .10f - tailwind * .04f;
    }

    int picture() {
        return flying() ? 1201 : riding() ? 727 : 1241;
    }

    String bury(ObjectEntry stone, int x, int y) {
        var a = game.avatar;
        if (game.worldMap != WorldMap.BRITANNIA || !NavigationMap.inside(x, y) || a.z != 0
                || Math.max(Math.abs(a.x - x), Math.abs(a.y - y)) > 1 || game.collision.landing(a, x, y, 0) != 0
                || stone.shapeIndex != Shapes.MOONSTONE || stone.frameIndex < 0 || stone.frameIndex >= stones.length
                || !game.usecode.items.carried(stone)) {
            return "Choose nearby open ground in Britannia.";
        }
        if (placed(stones[stone.frameIndex])) {
            return "That stone is already buried.";
        }
        String error = game.inventory.drop(stone, x, y);
        if (!error.isEmpty()) {
            return error;
        }
        stones[stone.frameIndex] = stone;
        game.collision.index(stone);
        return "Moonstone buried. Walk onto an active gate to travel. Pick up the stone to remove it.";
    }

    boolean buried(ObjectEntry item) {
        return item.shapeIndex == Shapes.MOONSTONE && item.frameIndex >= 0 && item.frameIndex < stones.length
                && stones[item.frameIndex] == item;
    }

    private boolean placed(ObjectEntry stone) {
        return stone != null && !stone.hidden && stone.currentChunk != null && game.worldMap == WorldMap.BRITANNIA
                && stone.currentChunk == game.chunkAt(stone.x, stone.y);
    }

    void taken(ObjectEntry item) {
        for (int i = 0; i < stones.length; i++) {
            if (stones[i] == item) {
                stones[i] = null;
            }
        }
    }

    ObjectEntry activeGate() {
        int phase = game.simulation.gameMinutes() / 180 % 8;
        return placed(stones[phase]) ? stones[phase] : null;
    }

    boolean cross() {
        var from = activeGate();
        if (from == null || from.x != game.avatar.x || from.y != game.avatar.y || from.z != game.avatar.z) {
            return false;
        }
        int to = game.simulation.gameMinutes() / 120;
        for (int i = 0; i < 8; i++) {
            var dest = stones[(to + i) % 8];
            if (dest != from && placed(dest) && game.teleport(dest.x, dest.y)) {
                game.sound.accept(43);
                return true;
            }
        }
        return false;
    }

    void saveState(WorldSave save) throws IOException {
        vehicle = save.ref(vehicle);
        wind = save.count(wind, 3);
        for (int i = 0; i < stones.length; i++) {
            stones[i] = save.ref(stones[i]);
            if (placed(stones[i])) {
                game.collision.index(stones[i]);
            }
        }
    }
}
