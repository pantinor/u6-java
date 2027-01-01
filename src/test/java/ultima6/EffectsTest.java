package ultima6;

import com.badlogic.gdx.audio.Sound;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class EffectsTest {
    @Test
    public void bundledBankRendersTheVolumePreview() throws IOException {
        var bank = EffectBank.read();
        assertEquals(bank.count, 116);
        var swing = bank.required(EffectBank.SWING);
        byte[] record = new byte[swing.remaining()];
        swing.get(record);
        byte[] pcm = utils.AdlibEffect.render(record);
        assertNotNull(pcm);
        assertFalse(java.util.Arrays.equals(pcm, new byte[pcm.length]));
    }

    @Test
    public void actionsEmitSoundsOnlyAfterValidation() throws IOException {
        try (var game = GameDataLoader.load(new ShapeArchive(), WorldMap.BRITANNIA)) {
            game.inventory.castleStart();
            var heard = new ArrayList<Integer>();
            game.sound = heard::add;
            var a = game.avatar;
            var heal = new Magic.Cast(a, Magic.book(game), Magic.Spell.HEAL);
            heal.cast(game, a);
            assertTrue(heard.isEmpty());
            a.hp--;
            heal.cast(game, a);
            assertEquals(heard, List.of(64));
            heard.clear();
            var enemy = game.combat.spawn(a, 528, 0, 0, true);
            var sword = new GameData.ObjectEntry(604, 0);
            sword.quality = 1;
            a.contain(sword, Equipment.Slot.HAND.id);
            assertFalse(game.combat.resolver.attack(a, a));
            assertTrue(heard.isEmpty());
            assertTrue(game.combat.resolver.attack(a, enemy));
            assertEquals(heard, List.of(EffectBank.SWING, EffectBank.SPECIAL_HIT));
            heard.clear();
            var egg = new GameData.ObjectEntry(Shapes.EGG, 0);
            egg.egg = new GameData.EggData(3 | 0x100 | 16 | 1024, 100, 19, 0);
            game.register(egg);
            game.place(egg, a.x, a.y, a.z);
            game.eggs.moved(a.x - 2, a.y, a.z);
            game.eggs.moved(a.x - 2, a.y, a.z);
            assertEquals(heard, List.of(19));
        }
    }

    @Test
    public void nearbyGatesShareOneLoopAndMuteStopsIt() throws IOException {
        var calls = new ArrayList<String>();
        var gate = (Sound) Proxy.newProxyInstance(Sound.class.getClassLoader(), new Class<?>[]{Sound.class},
                (proxy, method, args) -> {
                    calls.add(method.getName());
                    return method.getReturnType() == long.class ? 7L : null;
                });
        try (var game = GameDataLoader.load(new ShapeArchive(), WorldMap.BRITANNIA);
                var mixer = new AmbientSounds(game, id -> id == 77 ? gate : null, id -> null, new Random(1))) {
            game.usecode.create(1113, 4, 15, 1, 0);
            game.usecode.create(1114, 4, 16, 1, 0);
            mixer.update(.2f, 1, 1, 0, 12, false, false, true, 1);
            mixer.update(.2f, 18, 1, 0, 12, false, false, true, .5f);
            assertEquals(calls, List.of("loop", "setPan"));
            mixer.update(.2f, 18, 1, 0, 12, false, false, true, 0);
            assertEquals(calls.getLast(), "stop");
            mixer.update(.2f, GameData.SIZE - 1, GameData.SIZE - 1, 0, 12, false, false, true, 1);
        }
        assertEquals(calls.getLast(), "dispose");
    }
}
