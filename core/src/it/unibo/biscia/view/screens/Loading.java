package it.unibo.biscia.view.screens;

import it.unibo.biscia.view.managers.FontManager;
import it.unibo.biscia.view.managers.SkinManager;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;

/**
 * This screen will load assets for the game.
 *
 */
public final class Loading extends AbstractScreen {
    private Label loadingText;

    public Loading() {
        this.getManager().loadFont(FontManager.ARCADE);
        // call finishLoading to BLOCK the application
        // this will load the font and then
        // progressively load everything else.
        this.getManager().finishLoading();

    }

    @Override
    public void show() {
        // here you can load everything else

        // loading the main skin with its assets
        this.getManager().loadSkin(SkinManager.MAIN);

        this.getManager().loadFont(FontManager.LOGO);

        loadingText = new Label("Loading..",
                new Label.LabelStyle(this.getManager().get(FontManager.ARCADE.getName()), Color.WHITE));
        loadingText.setFontScale(0.5f);
        loadingText.setFillParent(true);
        loadingText.setAlignment(Align.center);
        this.getStage().addActor(loadingText);
    }

    @Override
    public void render(final float delta) {
        // if the manager done loading assets
        if (this.getManager().update()) {
            this.getBiscia().setScreen(new MainMenu());
        }
    }
}
