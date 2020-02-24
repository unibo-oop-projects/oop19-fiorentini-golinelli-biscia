package it.unibo.biscia.view.screens;

import it.unibo.biscia.view.managers.SkinManager;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;

public class Game extends AbstractScreen {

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
        this.table.add(this.label).fill().expandX();
        this.getStage().addActor(table);
    }

    @Override
    public void render(final float delta) {

    }

}
