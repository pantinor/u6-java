package ultima6;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import java.util.List;
import java.util.function.IntFunction;

final class PartyOverview extends Table {

    private static final Color HEALTH = new Color(0x90c49aff);
    private static final Color LOW = new Color(0xff867aff);
    private static final Color MANA = new Color(0x89bde8ff);

    PartyOverview(Skin skin, List<NpcLoader.Npc> party, IntFunction<Texture> portrait) {
        boolean compact = party.size() > 4;
        for (int i = 0; i < party.size(); i++) {
            if (i > 0 && i % 2 == 0) {
                row();
            }
            NpcLoader.Npc actor = party.get(i);
            Table member = new Table();
            member.setUserObject(actor);
            member.setBackground(skin.newDrawable("white", new Color(0x32302cff)));
            member.pad(compact ? 5 : 12);
            Texture face = portrait.apply(actor.id);
            Image photo = face == null ? new Image() : new Image(face);
            photo.setScaling(Scaling.fit);
            member.add(photo).size(compact ? 50 : 72).padRight(12);
            Table info = new Table();
            Label name = GameFrame.headingLabel(skin, actor.name);
            name.setEllipsis(true);
            info.add(name).minWidth(0).growX().padBottom(4).row();
            Meter health = new Meter(skin, "HP", HEALTH);
            health.update(actor.hp, actor.strength, actor.hp * 3 <= actor.strength ? LOW : HEALTH);
            info.add(health).growX().row();
            Meter mana = new Meter(skin, "MP", MANA);
            mana.setVisible(actor.magic > 0);
            mana.update(actor.mana, actor.magic, MANA);
            info.add(mana).growX();
            member.add(info).growX().minWidth(0);
            add(member).growX().uniformX().minWidth(0).space(compact ? 5 : 12);
        }
        if (party.size() % 2 == 1) {
            add().growX().uniformX();
        }
    }

    private static final class Meter extends Table {

        final ProgressBar bar;
        final Label value;
        private int lastCurrent = Integer.MIN_VALUE, lastMaximum;

        Meter(Skin skin, String caption, Color color) {
            var style = new ProgressBar.ProgressBarStyle();
            style.background = skin.newDrawable("white", new Color(0x161614ff));
            style.knobBefore = skin.newDrawable("white");
            style.background.setMinHeight(6);
            style.knobBefore.setMinHeight(6);
            bar = new ProgressBar(0, 1, .001f, false, style);
            value = new Label("", skin, "section");
            value.setAlignment(Align.right);
            Label key = new Label(caption, skin, "section");
            key.setColor(color);
            add(key).width(24);
            add(bar).width(0).growX().pad(0, 4, 0, 8);
            add(value).size(48, 21);
        }

        void update(int current, int maximum, Color color) {
            if (current == lastCurrent && maximum == lastMaximum) {
                return;
            }
            lastCurrent = current;
            lastMaximum = maximum;
            bar.setColor(color);
            bar.setValue(current / (float) Math.max(1, maximum));
            value.setColor(color);
            value.setText(current + " / " + maximum);
        }
    }
}
