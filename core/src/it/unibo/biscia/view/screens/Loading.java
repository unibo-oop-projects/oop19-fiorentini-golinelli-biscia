package it.unibo.biscia.view.screens;

import it.unibo.biscia.Biscia;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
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

    }

    @Override
    public void render(final float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

    }

}
