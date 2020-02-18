package it.unibo.biscia;

import it.unibo.biscia.view.screens.Loading;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.assets.AssetManager;

/**
 * ApplicationAdapter from libgdx.
 *
 */
public final class Biscia extends Game {

    /**
     * AssetManager for storing assets.
     */
    private final AssetManager manager;

    public Biscia() {
        this.manager = new AssetManager();
    }

    @Override
    public void create() {
        // switch to loading screeen
        this.setScreen(new Loading());
    }

    @Override
    public void dispose() {
        super.dispose();
    }

    public AssetManager getAssetManager() {
        return manager;
    }
}
