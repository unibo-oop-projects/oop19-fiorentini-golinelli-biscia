package it.unibo.biscia.view.screens;

import it.unibo.biscia.Biscia;
import it.unibo.biscia.view.managers.FontManager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreetypeFontLoader.FreeTypeFontLoaderParameter;
import com.badlogic.gdx.scenes.scene2d.Stage;

/**
 * This screen will load assets for the game.
 *
 */
public final class Loading extends ScreenAdapter {

    private final Stage stage;
    private final Biscia biscia;

    public Loading() {
        this.stage = new Stage();
        this.biscia = (Biscia) Gdx.app.getApplicationListener();

        FreeTypeFontLoaderParameter font = new FreeTypeFontLoaderParameter();
        font.fontFileName = FontManager.Fonts.ARCADE.name();
        font.fontParameters.size = 10;
        this.biscia.getAssetManager().load(FontManager.Fonts.ARCADE.toString(), BitmapFont.class, font);

        // call finishLoading to BLOCK the application
        // this will load the font and then
        // progressively load everything else.
        this.biscia.getAssetManager().finishLoading();
    }

    @Override
    public void show() {
        // here you can load everything else
    }

    @Override
    public void render(final float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

    }

}
