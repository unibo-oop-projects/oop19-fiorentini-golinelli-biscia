package it.unibo.biscia.view.screens;

import it.unibo.biscia.view.managers.FontManager;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;

/**
 * The Main Menu Screen.
 *
 */
public class MainMenu extends AbstractScreen {

    private Label labelText1;
    private Label labelText2;
    private Table table;

    @Override
    public final void show() {
        labelText1 = new Label("MainMenu!",
                new Label.LabelStyle(this.getManager().get(FontManager.ARCADE.getName()), Color.WHITE));
        labelText1.setFontScale(0.5f);
        // labelText1.setFillParent(true);
        // labelText1.setAlignment(Align.center);

        labelText2 = new Label("Ciao!",
                new Label.LabelStyle(this.getManager().get(FontManager.ARCADE.getName()), Color.WHITE));
        labelText2.setFontScale(0.5f);
        // labelText2.setFillParent(true);
        // labelText2.setAlignment(Align.center);

        this.table = new Table();
        this.table.debugAll();
        this.table.setFillParent(true);
        this.table.add().expand();
        this.table.row();
        this.table.add(labelText1).expand();
        this.table.row();
        this.table.add(labelText2).expand();
        this.table.row();
        this.table.add().expand();
        this.getStage().addActor(this.table);
    }

    @Override
    public final void render(final float delta) {
    }

}
