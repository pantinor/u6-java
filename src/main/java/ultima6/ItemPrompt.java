package ultima6;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import java.util.function.Consumer;

final class ItemPrompt extends Table {

    private final TextField input;
    private final Consumer<String> done;
    private final String hint;

    ItemPrompt(ConversationPanel panel, String title, Texture image, String hint, Consumer<String> done) {
        var skin = panel.skin;
        this.done = done;
        this.hint = hint;
        setFillParent(true);
        setBackground(skin.newDrawable("white", new com.badlogic.gdx.graphics.Color(0x080706bb)));
        Table box = new Table();
        box.setBackground(skin.newDrawable("white", GameFrame.PANEL));
        box.pad(22);
        box.add(GameFrame.heading(skin, GameFrame.headingLabel(skin, title))).growX().padBottom(14).row();
        if (image != null) {
            box.add(new Image(image)).size(180).padBottom(12).row();
        }
        input = hint == null ? null : new TextField("", skin);
        if (input != null) {
            input.setName("item-input");
            input.setMaxLength(40);
            input.setMessageText(hint);
            box.add(input).height(46).growX().padBottom(12).row();
        }
        var buttons = new Table();
        buttons.defaults().size(160, 44).space(16);
        buttons.add(button(skin, image != null ? "Close" : hint == null ? "Yes" : "Accept", this::submit));
        if (image == null) {
            buttons.add(button(skin, hint == null ? "No" : "Cancel", this::cancel));
        }
        box.add(buttons);
        add(new Container<>(box).background(skin.newDrawable("white", GameFrame.BRASS)).pad(2).fill()).width(510);
        panel.stage.addActor(this);
        panel.stage.setKeyboardFocus(input);
    }

    private TextButton button(Skin skin, String text, Runnable action) {
        var button = new TextButton(text, skin);
        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                action.run();
            }
        });
        return button;
    }

    boolean question() {
        return hint == null;
    }

    void submit() {
        if (input != null && input.getText().isBlank()) {
            return;
        }
        finish(input == null ? "yes" : input.getText().strip());
    }

    void cancel() {
        finish(null);
    }

    private void finish(String value) {
        getStage().setKeyboardFocus(null);
        remove();
        done.accept(value);
    }
}
