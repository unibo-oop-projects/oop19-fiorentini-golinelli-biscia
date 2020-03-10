package it.unibo.biscia.view.actors;

import it.unibo.biscia.core.Level;
import it.unibo.biscia.utils.Pair;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ScalingViewport;

public class GameView {
    private final Stage gameStage;
    private final EntityCrew entityCrew;
    private Pair<Float, Float> position;

    public GameView() {
        OrthographicCamera camera = new OrthographicCamera();
        camera.setToOrtho(true, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        this.gameStage = new Stage(
                new ScalingViewport(Scaling.stretch, Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), camera));
        this.entityCrew = new EntityCrew();
        this.gameStage.addActor(entityCrew);
        this.position = new Pair<>(0f, 0f);
    }

    public final Stage getStage() {
        return this.gameStage;
    }

    public final EntityCrew getEntityCrew() {
        return this.entityCrew;
    }

    public final void setPosition(final float x, final float y) {
        this.position = new Pair<>(x, y);
        this.gameStage.getRoot().moveBy(x, y);
    }

    public final void newLevel(final Level level) {
        this.entityCrew.reset((Gdx.graphics.getWidth() - position.getFirst()) / level.getCols(),
                (Gdx.graphics.getHeight() - position.getSecond()) / level.getRows(), level.getEntities());
    }

}
