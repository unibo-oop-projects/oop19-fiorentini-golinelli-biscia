package it.unibo.biscia.view.screens;

import it.unibo.biscia.Biscia;
import it.unibo.biscia.view.managers.AssetManagerDecorator;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.scenes.scene2d.Stage;

/**
 * A screen to implement. Every Screen in the application will extend from this
 * class
 *
 */
public abstract class AbstractScreen extends ScreenAdapter {

    private final Biscia biscia;
    private final AssetManagerDecorator manager;
    private final Stage stage;

    protected AbstractScreen() {
        this.biscia = (Biscia) Gdx.app.getApplicationListener();
        this.manager = (AssetManagerDecorator) this.biscia.getAssetManager();
        this.stage = biscia.getStage();
    }

    public final Biscia getBiscia() {
        return biscia;
    }

    public final AssetManagerDecorator getManager() {
        return manager;
    }

    public final Stage getStage() {
        return stage;
    }

    // Here a screen must define the actors for better order
    @Override
    public abstract void show();

    @Override
    public abstract void render(float delta);

    @Override
    public final void hide() {
        // dispose is not automatically called.
        this.dispose();
    }

    @Override
    public final void dispose() {
        // clear the stage and release all his resources.
        this.stage.clear();
    };
}
