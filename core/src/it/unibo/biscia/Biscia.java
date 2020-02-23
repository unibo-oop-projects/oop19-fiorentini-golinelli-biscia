package it.unibo.biscia;

import it.unibo.biscia.view.managers.AssetManagerDecorator;
import it.unibo.biscia.view.screens.Loading;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Stage;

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

    private final AssetManagerDecorator manager;
    private Stage stage;

    public Biscia() {
        this.manager = new AssetManagerDecorator();
    }

    @Override
    public void create() {
        // can't make it final because Stage initialization needs to be inside Create
        // method.
        this.stage = new Stage();
        // switch to loading screeen
        this.setScreen(new Loading());
    }

    @Override
    public void render() {
        // clears the screen
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        // refresh the stage
        this.getStage().act();
        this.getStage().draw();
        // call the screen render method
        super.render();
    }

    @Override
    public void dispose() {
        super.dispose();
        this.manager.dispose();
        this.stage.dispose();
    }

    public AssetManager getAssetManager() {
        return manager;
    }

    public Stage getStage() {
        return stage;
    }
}
