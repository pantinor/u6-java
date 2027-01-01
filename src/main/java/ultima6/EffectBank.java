package ultima6;

import com.badlogic.gdx.Audio;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import utils.AdlibEffect;
import utils.PcmWave;

/** AdLib effects from the packaged FLEX archive. */
final class EffectBank implements AutoCloseable {
    static final int SWING = 2, HIT = 4, BLOCK = 5, SPECIAL_HIT = 37;
    private static final String FILE = "/audio/adlibsfx.dat";
    private final Map<Integer, Sound> sounds = new HashMap<>();
    private final Audio audio;
    private final GameAssets.FlexArchive bank;

    EffectBank(Audio audio, GameAssets.FlexArchive bank) {
        this.audio = audio;
        this.bank = bank;
    }

    static GameAssets.FlexArchive read() throws IOException {
        return new GameAssets.FlexArchive(ByteBuffer.wrap(GameAssets.read(FILE)));
    }

    static EffectBank open() {
        try {
            return new EffectBank(Gdx.audio, read());
        } catch (IOException | RuntimeException failure) {
            Gdx.app.log("Ultima6", "Optional " + FILE + " unavailable: " + failure.getMessage());
            return null;
        }
    }

    private Sound synthesize(int id, boolean loop) {
        var data = bank.member(id);
        if (data == null) return null;
        try {
            byte[] record = new byte[data.remaining()];
            data.get(record);
            byte[] pcm = loop ? AdlibEffect.renderLoop(record)
                    : id == 82 ? AdlibEffect.renderCall(record) : AdlibEffect.render(record);
            return pcm == null ? null : audio.newSound(new PcmWave(pcm, AdlibEffect.RATE));
        } catch (RuntimeException failure) {
            Gdx.app.error("Ultima6", "Cannot render effect " + id, failure);
            return null;
        }
    }

    Sound newAmbientEffect(int id) {
        return synthesize(id, false);
    }

    Sound newLoop(int id) {
        return synthesize(id, true);
    }

    private Sound load(int id) {
        if (!sounds.containsKey(id)) sounds.put(id, synthesize(id, false));
        return sounds.get(id);
    }

    void warmUp(GameData game) {
        for (int id : new int[]{SWING, HIT, BLOCK, SPECIAL_HIT}) load(id);
        for (var info : game.records) {
            if (info.attackSound >= 0) load(info.attackSound);
            if (info.monster != null && info.monster.attackSound >= 0) load(info.monster.attackSound);
        }
    }

    void play(int id, float volume) {
        if (volume <= 0 || id < 0) return;
        Sound sound = load(id);
        if (sound != null) sound.play(volume);
    }

    void stop() {
        for (Sound sound : sounds.values()) if (sound != null) sound.stop();
    }

    @Override
    public void close() {
        for (Sound sound : sounds.values()) if (sound != null) sound.dispose();
        sounds.clear();
    }
}
