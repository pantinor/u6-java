package ultima6;

import java.io.IOException;
import java.nio.ByteBuffer;
import ultima6.GameAssets.FlexArchive;
import ultima6.GameData.*;

final class GameDataLoader {

    private final GameData game;
    private final IregReader reader;

    private GameDataLoader(GameData game, IregReader reader) {
        this.game = game;
        this.reader = reader;
    }

    static GameData newGame(ShapeArchive art, boolean house) throws IOException {
        GameData game = load(art, house ? WorldMap.DUNGEONS_1 : WorldMap.BRITANNIA);
        if (!house) {
            game.inventory.castleStart();
            game.eggs.arrived();
            game.combat.beginOpening();
            game.awaitingFirstMove = game.combat.openingBattle();
        }
        return game;
    }

    static GameData load(ShapeArchive art, WorldMap map) throws IOException {
        GameData game = new GameData(art, NpcLoader.create(map), map);
        try {
            loadArea(game);
            NpcLoader.populate(game);
            game.simulation.start();
            return game;
        } catch (IOException | RuntimeException failure) {
            game.close();
            throw failure;
        }
    }

    static void loadArea(GameData game) throws IOException {
        GameDataLoader loader = new GameDataLoader(game, new IregReader(game.records));
        FlexArchive archive = GameAssets.flex(game.worldMap.archive);
        loader.loadRegions(archive, true);
        loader.loadObjects(archive);
    }

    static ByteBuffer mapChunks(FlexArchive archive, WorldMap world) throws IOException {
        if (archive.count != WorldMap.ENTRY_COUNT) {
            throw new IOException("Expected U7MAP, 144 IFIX and 144 IREG slots in " + world.archive);
        }
        ByteBuffer map = archive.required(0);
        if (map.remaining() != 73728) {
            throw new IOException("Invalid U7MAP size");
        }
        return map;
    }

    static void loadTerrain(GameData game) throws IOException {
        new GameDataLoader(game, null).loadRegions(GameAssets.flex(game.worldMap.archive), false);
    }

    private void loadRegions(FlexArchive archive, boolean populate) throws IOException {
        ByteBuffer map = mapChunks(archive, game.worldMap);
        for (int id = 0; id < WorldMap.REGIONS; id++) {
            Region region = new Region(id);
            game.regions[id / 12][id % 12] = region;
            for (int i = 0; i < 256; i++) {
                int chunk = map.getChar();
                if (chunk >= game.art.terrain.length) {
                    throw new IOException("Invalid chunk " + chunk);
                }
                Chunk placed = new Chunk(id, i, chunk, game.art.terrain[chunk]);
                region.chunks[i / 16][i % 16] = placed;
                if (!populate) {
                    continue;
                }
                for (int index : game.art.terrainObjects[chunk]) {
                    Shape tile = placed.shapes[index];
                    ObjectEntry terrain = new ObjectEntry(tile.shapeIndex, tile.frameIndex);
                    terrain.fixed = true;
                    game.register(terrain);
                    game.place(terrain, id % 12 * 256 + i % 16 * 16 + index % 16,
                            id / 12 * 256 + i / 16 * 16 + index / 16, 0);
                }
            }
        }
    }

    private void loadObjects(FlexArchive archive) throws IOException {
        for (int region = 0; region < WorldMap.REGIONS; region++) {
            ByteBuffer fixed = archive.member(WorldMap.IFIX_START + region);
            if (fixed != null) {
                readFixedObjects(region, new FlexArchive(fixed));
            } else if (game.worldMap == WorldMap.BRITANNIA) {
                throw new IOException("Missing Britannia IFIX " + Integer.toHexString(region));
            }
            ByteBuffer dynamic = archive.required(WorldMap.IREG_START + region);
            for (ObjectEntry item : reader.readRegion(dynamic)) {
                add(region, item);
            }
        }
    }

    private void readFixedObjects(int region, FlexArchive archive) throws IOException {
        boolean extended = archive.version == 0xcc01;
        if (archive.count != 256) {
            throw new IOException("Invalid IFIX directory");
        }
        for (int i = 0; i < 256; i++) {
            ByteBuffer data = archive.member(i);
            if (data == null) {
                continue;
            }
            if (data.remaining() % (extended ? 5 : 4) != 0) {
                throw new IOException("Truncated IFIX record");
            }
            while (data.hasRemaining()) {
                int xy = data.get() & 255, z = data.get() & 15;
                int packed = data.getChar();
                ObjectEntry item = new ObjectEntry(extended ? packed : packed & 1023,
                        extended ? data.get() & 255 : packed >>> 10);
                item.fixed = true;
                item.x = i % 16 * 16 + (xy >> 4);
                item.y = i / 16 * 16 + (xy & 15);
                item.z = z;
                add(region, item);
            }
        }
    }

    private void add(int region, ObjectEntry item) throws IOException {
        if (item.shapeIndex >= game.records.size()) {
            throw new IOException("Invalid object shape " + item.shapeIndex);
        }
        game.register(item);
        game.place(item, region % 12 * 256 + item.x, region / 12 * 256 + item.y, item.z);
        game.collision.index(item);
    }
}
