package ultima6;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.utils.Disposable;

final class GameAudio implements Disposable {

    private Preferences settings;
    private Music music;
    private String track;
    private EffectBank effects;
    private AmbientSounds ambient;
    private WorldMap currentMap;
    private int musicPercent = 55, effectsPercent = 80;

    void load() {
        settings = Gdx.app.getPreferences("ultima6-audio");
        setVolume(true, settings.getInteger("music", musicPercent));
        setVolume(false, settings.getInteger("effects", effectsPercent));
        if (Gdx.audio == null) {
            return;
        }
        effects = EffectBank.open();
    }

    int volume(boolean musicChannel) {
        return musicChannel ? musicPercent : effectsPercent;
    }

    void setVolume(boolean musicChannel, int percent) {
        int value = Math.clamp(percent, 0, 100);
        if (musicChannel) {
            musicPercent = value;
            if (music != null) {
                music.setVolume(value / 100f);
            }
        } else {
            effectsPercent = value;
            if (value == 0) {
                if (ambient != null) {
                    ambient.stop();
                }
                if (effects != null) {
                    effects.stop();
                }
            }
        }
    }

    void save() {
        settings.putInteger("music", musicPercent).putInteger("effects", effectsPercent).flush();
    }

    void note(int key) {
        if (effects != null) {
            effects.note(key, effectsPercent / 100f);
        }
    }

    void preview() {
        if (effects != null) {
            effects.play(EffectBank.SWING, effectsPercent / 100f);
        }
    }

    void enter(GameData game) {
        if (effects == null) {
            return;
        }
        effects.warmUp(game);
        ambient = new AmbientSounds(game, effects);
        currentMap = game.worldMap;
        game.sound = id -> effects.play(id, effectsPercent / 100f);
    }

    void update(GameData game, float delta) {
        if (ambient == null || effectsPercent == 0) {
            return;
        }
        if (currentMap != game.worldMap) {
            ambient.stop();
            currentMap = game.worldMap;
        }
        var a = game.avatar;
        boolean indoors = game.collision.lowestBlockedLift(a.x, a.y, a.z + NavigationMap.HEIGHT) >= 0;
        boolean dungeon = currentMap == WorldMap.DUNGEONS_1 || currentMap == WorldMap.DUNGEONS_2;
        ambient.update(delta, a.x, a.y, a.z, game.simulation.gameMinutes() / 60 % 24, indoors,
                dungeon, musicPercent > 0 && music != null && music.isPlaying(), effectsPercent / 100f);
    }

    void leave(GameData game) {
        game.sound = id -> {
        };
        if (ambient != null) {
            ambient.close();
        }
        ambient = null;
        if (effects != null) {
            effects.stop();
        }
    }

    void playMusic(String name) {
        if (Gdx.audio == null) {
            return;
        }
        if (music != null && name.equals(track) && music.isPlaying()) {
            return;
        }
        stopMusic();
        try {
            music = Gdx.audio.newMusic(Gdx.files.classpath("music/" + name + ".ogg"));
            track = name;
            music.setLooping(true);
            music.setVolume(musicPercent / 100f);
            music.play();
        } catch (RuntimeException failure) {
            stopMusic();
            Gdx.app.error("Ultima6", "Unable to play " + name, failure);
        }
    }

    private void stopMusic() {
        if (music != null) {
            music.dispose();
            music = null;
        }
    }

    @Override
    public void dispose() {
        stopMusic();
        if (effects != null) {
            effects.close();
        }
    }
}
