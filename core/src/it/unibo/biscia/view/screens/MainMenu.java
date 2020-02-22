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
    private TextButton button3;
    private TextButton button4;
    private TextButton button5;
    private static final int PADDING = 6;
    private Table table;

    @Override
    public final void show() {
        button1 = new TextButton("New Game", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class));
        button2 = new TextButton("Continue", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class));
        button3 = new TextButton("Settings", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class));
        button4 = new TextButton("Leaderboard", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class));
        button5 = new TextButton("Credits", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class));
        // button1.getLabel().setFontScale(0.5f);
        // button2.setDisabled(true);
        this.table = new Table();
        this.table.debugAll();
        this.table.setFillParent(true);
        this.table.add(button1).fill().pad(PADDING);
        this.table.row();
        this.table.add(button2).fill().pad(PADDING);
        this.table.row();
        this.table.add(button3).fill().pad(PADDING);
        this.table.row();
        this.table.add(button4).fill().pad(PADDING);
        this.table.row();
        this.table.add(button5).fill().pad(PADDING);
        this.getStage().addActor(this.table);
    }

    @Override
    public final void render(final float delta) {
    }

}
