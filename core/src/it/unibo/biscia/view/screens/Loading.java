package it.unibo.biscia.view.screens;

import it.unibo.biscia.view.managers.FontManager;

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

        loadingText = new Label("Loading..",
                new Label.LabelStyle(this.getManager().get(FontManager.ARCADE.getName()), Color.WHITE));
        // loadingText.setFontScale(0.5f);
        loadingText.setFillParent(true);
        loadingText.setAlignment(Align.center);
        this.getStage().addActor(loadingText);
    }

    @Override
    public void render(final float delta) {

        if (this.getManager().isLoaded(FontManager.ARCADE.getName())) {
            this.getStage().act();
            this.getStage().draw();

            // TODO: devi vedere bene come disposare gli elementi dellos tage prima di
            // ricrearne uno nuovo
            if (this.getManager().update()) {
                // this.dispose();
                this.getBiscia().setScreen(new MainMenu());
            }
        }
    }

    @Override
    public void hide() {
        System.out.println("hidato!");
        // this.dispose();
    }

}
