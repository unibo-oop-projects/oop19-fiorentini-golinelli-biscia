package it.unibo.biscia.view.screens;

import it.unibo.biscia.Biscia;
import it.unibo.biscia.view.managers.AssetManagerDecorator;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.scenes.scene2d.Stage;

public abstract class AbstractScreen extends ScreenAdapter {

    private final Biscia biscia;
    private final AssetManagerDecorator manager;
    private final Stage stage;

    protected AbstractScreen() {
        this.stage = new Stage();
        this.biscia = (Biscia) Gdx.app.getApplicationListener();
        this.manager = (AssetManagerDecorator) this.biscia.getAssetManager();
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

    @Override
    public abstract void show();

    @Override
    public abstract void render(float delta);

    public final void clearStage() {
        System.out.println("ciao!");
        this.stage.clear();
    }

    @Override
    public final void dispose() {
        this.stage.dispose();
    };
}
