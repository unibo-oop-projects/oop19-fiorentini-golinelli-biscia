package it.unibo.biscia.view.screens;

import it.unibo.biscia.core.Entity;
import it.unibo.biscia.core.Level;
import it.unibo.biscia.core.Player;
import it.unibo.biscia.events.StateObserver;
import it.unibo.biscia.view.managers.SkinManager;

import java.util.List;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;

public class Game extends AbstractScreen implements StateObserver {

    private final Label label;
    private final Table table;

    public Game() {
        this.label = new Label("ciao!", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class));
        this.label.setAlignment(Align.center);
        this.table = new Table();
    }

    @Override
    public final void show() {
        this.table.debugAll();
        this.table.setFillParent(true);
        this.table.top();
        this.table.add(this.label).fill().expandX().top();
        this.getStage().addActor(table);
    }

    @Override
    public void render(final float delta) {

    }

    @Override
    public void gameOver() {
        // TODO Auto-generated method stub

    }

    @Override
    public void newLevel(final Level level) {
        // TODO Auto-generated method stub

    }

    @Override
    public void update(final List<Entity> entities) {
        // TODO Auto-generated method stub

    }

    @Override
    public void remove(final List<Entity> entities) {
        // TODO Auto-generated method stub

    }

    @Override
    public void add(final List<Entity> entities) {
        // TODO Auto-generated method stub

    }

    @Override
    public void updatePlayer(final Player player) {
        // TODO Auto-generated method stub

    }

    @Override
    public void gamePause() {
        // TODO Auto-generated method stub

    }

    @Override
    public void gameResume() {
        // TODO Auto-generated method stub

    }

}
