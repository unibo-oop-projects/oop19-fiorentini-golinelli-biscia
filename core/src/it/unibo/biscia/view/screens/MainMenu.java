package it.unibo.biscia.view.screens;

import it.unibo.biscia.view.managers.FontManager;
import it.unibo.biscia.view.managers.SkinManager;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;

/**
 * The Main Menu Screen.
 *
 */
public class MainMenu extends AbstractScreen {

    private TextButton textButton;
    private Label labelText2;
    private Table table;

    @Override
    public final void show() {
        textButton = new TextButton("mainMenu!", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class));
        InputEvent event = new InputEvent();
        event.setType(InputEvent.Type.enter);
        event.setPointer(-1);
        textButton.fire(event);
        labelText2 = new Label("Ciao!",
                new Label.LabelStyle(this.getManager().get(FontManager.ARCADE.getName()), Color.WHITE));
        labelText2.setFontScale(0.5f);

        this.table = new Table();
        this.table.debugAll();
        this.table.setFillParent(true);
        this.table.add().expand();
        this.table.row();
        this.table.add(textButton).expand();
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
