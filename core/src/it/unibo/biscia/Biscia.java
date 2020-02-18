package it.unibo.biscia;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.GL20;

/**
 * ApplicationAdapter from libgdx.
 *
 */
public final class Biscia extends Game {

    private final AssetManager manager;

    public Biscia() {
        this.manager = new AssetManager();
    }

    @Override
    public void create() {

    }

    @Override
    public void render() {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        super.render();
    }

    @Override
    public void dispose() {
        super.dispose();
    }

    public AssetManager getAssetManager() {
        return manager;
    }
}
