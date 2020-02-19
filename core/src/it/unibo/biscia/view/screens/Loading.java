package it.unibo.biscia.view.screens;

import it.unibo.biscia.Biscia;
import it.unibo.biscia.view.managers.AssetManagerDecorator;
import it.unibo.biscia.view.managers.FontManager;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;

/**
 * This screen will load assets for the game.
 *
 */
public final class Loading extends ScreenAdapter {

    private final Stage stage;
    private final AssetManagerDecorator manager;
    private final Biscia biscia;
    private Label loadingText;

    public Loading() {
        this.stage = new Stage();
        this.biscia = (Biscia) Gdx.app.getApplicationListener();
        this.manager = (AssetManagerDecorator) this.biscia.getAssetManager();
        this.manager.loadFont(FontManager.ARCADE);
        // call finishLoading to BLOCK the application
        // this will load the font and then
        // progressively load everything else.
        this.manager.finishLoading();
    }

    @Override
    public void show() {
        // here you can load everything else

        loadingText = new Label("Loading..",
                new Label.LabelStyle(this.manager.get(FontManager.ARCADE.getName()), Color.WHITE));
        loadingText.setFontScale(0.5f);
        loadingText.setFillParent(true);
        loadingText.setAlignment(Align.center);
        this.stage.addActor(loadingText);
    }

    @Override
    public void render(final float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (this.manager.isLoaded(FontManager.ARCADE.getName())) {
            this.stage.act();
            this.stage.draw();

            if (this.manager.update()) {
                System.out.println("finto!");
                loadingText.addAction(Actions.sequence(Actions.fadeOut(1f), Actions.run(() -> Gdx.app.getApplicationListener().)));
            }
        }
    }

    @Override
    public void dispose() {
        System.out.println("ciao!");
    }

}
