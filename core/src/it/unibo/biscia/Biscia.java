package it.unibo.biscia;

import it.unibo.biscia.view.managers.AssetManagerDecorator;
import it.unibo.biscia.view.screens.Loading;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.assets.AssetManager;

/**
 * ApplicationAdapter from libgdx.
 *
 */
public final class Biscia extends Game {
    /**
     * Utility class containing costants for the game.
     * 
     */
    public static final class Constants {
        /**
         * The window title.
         */
        public static final String WINDOW_TITLE = "Biscia v: 1.0.0";

        /**
         * The window width.
         */
        public static final int WINDOW_WIDTH = 800;

        /**
         * The window height.
         */
        public static final int WINDOW_HEIGHT = 600;

        private Constants() {
        }
    }

    private final AssetManager manager;

    public Biscia() {
        this.manager = new AssetManagerDecorator();

    }

    @Override
    public void create() {
        // switch to loading screeen
        this.setScreen(new Loading());
    }

    @Override
    public void dispose() {
        this.manager.clear();
        super.dispose();
    }

    public AssetManager getAssetManager() {
        return manager;
    }
}
