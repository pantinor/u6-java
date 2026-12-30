package ultima6;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.ScreenAdapter;

final class IntroScreen extends ScreenAdapter {
    private final Ultima6 app;
    private final GameData game;
    private final Intro intro = new Intro();

    IntroScreen(Ultima6 app, GameData game) {
        this.app = app;
        this.game = game;
        app.panel.narration(game.art, game.startMinute);
        showPage();
    }

    private void showPage() {
        Intro.Page page = intro.page();
        game.show(page);
        app.panel.setText(page.text);
        app.upload(game, false);
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Keys.ESCAPE)) {
            app.menu();
            return;
        }
        if (Gdx.input.isKeyJustPressed(Keys.SPACE) || Gdx.input.isKeyJustPressed(Keys.ENTER)) {
            if (!intro.advance()) {
                app.start(Ultima6.Start.CASTLE);
                return;
            }
            showPage();
        }
        app.drawWorld();
    }
}
