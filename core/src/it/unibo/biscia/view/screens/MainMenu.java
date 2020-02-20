package it.unibo.biscia.view.screens;

import it.unibo.biscia.view.managers.SkinManager;

import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;

/**
 * The Main Menu Screen.
 *
 */
public class MainMenu extends AbstractScreen {

    private TextButton button1;
    private TextButton button2;
    private Table table;

    @Override
    public final void show() {
        button1 = new TextButton("mainMenu!", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class));

        button2 = new TextButton("mainMenu!", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class));

        // TODO: aggiungere il button operable per comandare i pulsanti da tastiera

        this.table = new Table();
        this.table.debugAll();
        this.table.setFillParent(true);
        this.table.add().expand();
        this.table.row();
        this.table.add(button1).expand();
        this.table.row();
        this.table.add(button2).expand();
        this.table.row();
        this.table.add().expand();
        this.getStage().addActor(this.table);
    }

    @Override
    public final void render(final float delta) {
    }

}
