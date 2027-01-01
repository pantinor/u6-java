package ultima6;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.ProgressBar;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import java.util.List;
import java.util.StringJoiner;
import java.util.function.IntFunction;
import ultima6.NpcLoader.Npc;

final class StatsDialog extends Dialog {

    private static final String[] MODES = {"Nearest", "Weakest", "Strongest", "Berserk", "Protect",
        "Defend", "Flank", "Flee", "Random", "Manual"};

    private static int[] properties(Npc n) {
        return new int[]{n.strength, n.dexterity, n.intelligence, n.hp, n.combat, n.mana, n.magic,
            n.level, n.experience, n.food};
    }

    static String advancement(Npc member) {
        if (member.level >= Progression.MAX_LEVEL) {
            return "Max level";
        }
        return Progression.ready(member) ? "Visit shrine"
                : (Progression.nextLevelXp(member.level) - member.experience) + " XP needed";
    }

    private static final int CAPTION_WIDTH = 144, MAX_COLUMN_WIDTH = 150, COLUMN_GAP = 2;
    private static final Color GOLD = new Color(0xffd679ff);
    private static final Color HEALTH = new Color(0xa9e7acff);
    private static final Color LOW = new Color(0xff867aff);
    private static final Color MANA = new Color(0x9cd6ffff);
    private static final String[] ROWS = {"Strength", "Dexterity", "Intelligence", "Combat", "Magic",
        "Health", "Mana", "Experience", "Level", "Advancement", "Food", "Conditions"};

    StatsDialog(Skin skin, GameData world, IntFunction<Texture> portrait, Runnable close) {
        super("", skin, "dialog");
        setName("party-stats");
        setMovable(false);
        setModal(true);
        addListener(new ClickListener(-1) {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                for (Actor a = event.getTarget(); a != null && a != StatsDialog.this; a = a.getParent()) {
                    if (a instanceof SelectBox || a instanceof CheckBox || a instanceof TextButton) {
                        return;
                    }
                }
                close.run();
            }
        });
        getTitleTable().setVisible(false);
        setBackground(skin.newDrawable("white", new Color(0x262522ff)));
        pad(16, 24, 18, 24);
        rebuild(skin, world, portrait, 0);
    }

    private void rebuild(Skin skin, GameData world, IntFunction<Texture> portrait, int eaten) {
        Table body = getContentTable();
        body.clearChildren();
        Table top = new Table();
        Label title = new Label("Party Stats", skin, "default-24");
        title.setColor(GOLD);
        List<Npc> party = world.members;
        int portions = world.inventory.partyFood().size();
        boolean hasFood = portions > 0;
        top.add(title).expandX().left();
        SelectBox<String> guard = new SelectBox<>(skin, "default-16");
        guard.setName("stats-guard");
        String[] names = new String[party.size()];
        int guarded = 0;
        for (int i = 0; i < party.size(); i++) {
            names[i] = party.get(i).name;
            if (party.get(i).guarded) {
                guarded = i;
            }
        }
        guard.setItems(names);
        guard.setSelectedIndex(guarded);
        guard.addListener(change(() -> party.forEach(m -> m.guarded = m == party.get(guard.getSelectedIndex()))));
        top.add(new Label("Combat preferences are saved for this session.", skin, "default-14")).padRight(24);
        top.add(new Label("Protect mode guards", skin)).padRight(8);
        top.add(guard).width(150).height(28);
        body.add(top).growX().padBottom(12).row();

        Table grid = new Table();
        grid.top();
        grid.add().width(CAPTION_WIDTH);
        var barStyle = new ProgressBar.ProgressBarStyle();
        barStyle.background = skin.newDrawable("white", new Color(0x181714ff));
        barStyle.knobBefore = skin.newDrawable("white", GOLD);
        barStyle.background.setMinHeight(6);
        barStyle.knobBefore.setMinHeight(6);
        ProgressBar[] bars = new ProgressBar[party.size()];
        Label[][] columns = new Label[party.size()][ROWS.length];
        for (int i = 0; i < party.size(); i++) {
            Npc member = party.get(i);
            Table header = new Table();
            header.setBackground(skin.newDrawable("white", new Color(0x383631ff)));
            Texture face = portrait.apply(member.id);
            Image image = face == null ? new Image() : new Image(face);
            image.setName("stats-portrait-" + i);
            image.setScaling(Scaling.fit);
            header.add(image).size(84).padTop(8).row();
            Label name = new Label(member.name, skin, "section");
            name.setName("stats-name-" + i);
            name.setColor(GOLD);
            header.add(name).pad(6, 4, 8, 4).row();
            if (i > 0) {
                TextButton dismiss = new TextButton("Dismiss", skin);
                dismiss.setName("stats-dismiss-" + member.id);
                dismiss.setDisabled(member.hp <= 0);
                dismiss.addListener(change(() -> {
                    world.simulation.dismiss(member);
                    rebuild(skin, world, portrait, 0);
                    validate();
                }));
                header.add(dismiss).width(94).height(28).padBottom(6);
            } else if (party.size() > 1) {
                header.add().height(34);
            }
            grid.add(header).minWidth(98).uniformX().growX().padLeft(COLUMN_GAP);
            for (int r = 0; r < ROWS.length; r++) {
                Label label = new Label("", skin, "section");
                label.setName("stats-" + ROWS[r] + "-" + i);
                label.setAlignment(Align.center);
                columns[i][r] = label;
            }
            int[] stats = properties(member);
            populate(member, stats, columns[i]);
            int xp = stats[8];
            int level = member.level;
            boolean maxLevel = level >= Progression.MAX_LEVEL;
            int base = level == 1 || maxLevel ? 0 : Progression.nextLevelXp(level - 1);
            int next = maxLevel ? Progression.nextLevelXp(level - 1) : Progression.nextLevelXp(level);
            ProgressBar bar = new ProgressBar(base, next, 1, false, barStyle);
            bar.setName("stats-xp-" + i);
            bar.setValue(Math.min(next, xp));
            bars[i] = bar;
            columns[i][7].setText(maxLevel || Progression.ready(member)
                    ? Integer.toString(xp) : xp + " / " + next);
        }
        grid.row();
        grid.add(new Label("Attack mode", skin)).left().padLeft(8);
        for (Npc member : party) {
            SelectBox<String> modes = new SelectBox<>(skin, "default-16");
            modes.setName("stats-mode-" + member.id);
            modes.setItems(MODES);
            int mode = member.attackMode;
            modes.setSelectedIndex(mode >= 0 && mode < MODES.length ? mode : 0);
            modes.addListener(change(() -> member.attackMode = modes.getSelectedIndex()));
            grid.add(modes).width(0).growX().height(28).padLeft(COLUMN_GAP).padTop(3);
        }
        grid.row();
        grid.add(new Label("Auto aid", skin)).left().padLeft(8);
        for (Npc member : party) {
            CheckBox aid = new CheckBox("", skin, "default-16");
            aid.setName("stats-aid-" + member.id);
            aid.setChecked(member.autoAid);
            aid.addListener(change(() -> member.autoAid = aid.isChecked()));
            grid.add(aid).height(26).padLeft(COLUMN_GAP);
        }
        grid.row();
        for (int row = 0; row < ROWS.length; row++) {
            boolean group = row == 0 || row == 5 || row == 7 || row == 10;
            if (group) {
                grid.add(new Image(skin.newDrawable("white", new Color(0x896d40ff))))
                        .colspan(party.size() + 1).height(1).growX().padTop(row == 0 ? 0 : 6).row();
            }
            Label caption = new Label(ROWS[row], skin);
            caption.setColor(GOLD);
            if (row == 10) {
                Table foodInfo = new Table();
                foodInfo.add(caption).left().row();
                Label stock = new Label(portions + " left" + (eaten > 0 ? " · " + eaten + " eaten" : ""), skin, "default-14");
                stock.setName("stats-food-stock");
                foodInfo.add(stock).left();
                grid.add(foodInfo).left().padLeft(8);
            } else {
                grid.add(caption).left().padLeft(8);
            }
            var shade = skin.newDrawable("white", new Color(row % 2 == 0 ? 0x353430ff : 0x302f2bff));
            for (int i = 0; i < columns.length; i++) {
                Label value = columns[i][row];
                if (row == 10) {
                    Npc member = party.get(i);
                    boolean full = properties(member)[9] >= 31;
                    TextButton eat = new TextButton(full ? "Full" : hasFood ? "Eat to Full" : "No food", skin);
                    eat.setName("stats-eat-" + member.id);
                    eat.setDisabled(full || !hasFood || !(member.hp > 0));
                    eat.addListener(change(() -> {
                        int used = world.inventory.eatToFull(member);
                        rebuild(skin, world, portrait, used);
                        validate();
                    }));
                    Table food = new Table();
                    food.setBackground(shade);
                    food.add(value).padTop(2).row();
                    food.add(eat).width(94).height(26).padBottom(3);
                    grid.add(food).grow().padLeft(COLUMN_GAP);
                    continue;
                }
                if (row == 7) {
                    Table xpCell = new Table();
                    xpCell.setBackground(shade);
                    xpCell.add(value).padBottom(4).row();
                    xpCell.add(bars[i]).width(0).growX().height(6).padLeft(8).padRight(8);
                    grid.add(xpCell).grow().padLeft(COLUMN_GAP).minHeight(44);
                    continue;
                }
                Label.LabelStyle style = new Label.LabelStyle(value.getStyle());
                style.background = shade;
                value.setStyle(style);
                grid.add(value).grow().minHeight(value.getPrefHeight() + 7).padLeft(COLUMN_GAP);
            }
            grid.row();
        }
        ScrollPane pane = new ScrollPane(grid, skin);
        pane.setName("stats-grid");
        pane.setFadeScrollBars(false);
        pane.setOverscroll(false, false);
        body.add(pane).grow().minSize(0).maxWidth(CAPTION_WIDTH + party.size() * (MAX_COLUMN_WIDTH + COLUMN_GAP));
    }

    private static ChangeListener change(Runnable update) {
        return new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                update.run();
            }
        };
    }

    void fit(Stage stage) {
        setBounds(0, 0, stage.getWidth(), stage.getHeight());
        validate();
    }

    private static void populate(Npc member, int[] p, Label[] values) {
        long[] words = member.scriptFlags.toLongArray();
        long flags = words.length == 0 ? 0 : words[0];
        boolean asleep = (flags & 1L << 1) != 0, charmed = (flags & 1L << 2) != 0;
        boolean cursed = (flags & 1L << 3) != 0, paralyzed = (flags & 1L << 7) != 0;
        boolean dead = member.body != null || member.hp < -member.strength / 3;

        int[] attributes = {p[0], p[1], p[2], p[4]};
        for (int i = 0; i < attributes.length; i++) {
            int value = attributes[i];
            if ((i != 0 && dead) || ((i == 1 || i == 3) && (asleep || paralyzed || p[3] <= 0))) {
                value = i == 1 ? 0 : 1;
            } else {
                if (i != 0 && (charmed || asleep)) {
                    value--;
                }
                if ((flags & 1L << 12) != 0) {
                    value += Math.min(value, 15);
                }
                if (cursed) {
                    value -= 3;
                }
            }
            values[i].setText(Integer.toString(value));
        }
        values[4].setText(Integer.toString(p[6]));
        values[5].setText(p[3] + " / " + p[0]);
        values[5].setColor(p[3] * 3 <= p[0] ? LOW : HEALTH);
        values[6].setText(p[5] + " / " + p[6]);
        values[8].setText(Integer.toString(p[7]));
        values[9].setText(advancement(member));
        if (Progression.ready(member)) {
            values[9].setColor(GOLD);
        }
        StringJoiner status = new StringJoiner("\n");
        if (dead) {
            status.add("Dead");
        } else if (p[3] <= 0) {
            status.add("Unconscious");
        }
        if (asleep) {
            status.add("Asleep");
        }
        if ((flags & 1L << 8) != 0) {
            status.add("Poisoned");
        }
        if (charmed) {
            status.add("Charmed");
        }
        if (p[9] <= 9) {
            status.add(p[9] == 0 ? "Starving" : p[9] < 5 ? "Very hungry" : "Hungry");
        }
        if ((flags & 1L << 9) != 0) {
            status.add("Protected");
        }
        if (cursed) {
            status.add("Cursed");
        }
        if (paralyzed) {
            status.add("Paralyzed");
        }
        if (ObjectUse.invisible(member)) {
            status.add("Invisible");
        }
        if (member.scriptFlags.get(10)) {
            status.add("X-ray");
        }
        if (ObjectUse.wearing(member, 1247)) {
            status.add("Storm cloak");
        }
        if ((flags & 1L << 12) != 0) {
            status.add("Might");
        }

        values[6].setColor(MANA);
        values[10].setText(p[9] + " / 31");
        if (p[9] <= 9) {
            values[10].setColor(LOW);
        }
        values[11].setText(status.length() == 0 ? "None" : status.toString());
    }
}
