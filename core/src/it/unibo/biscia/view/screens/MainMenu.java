package it.unibo.biscia.view.screens;

import it.unibo.biscia.view.managers.FontManager;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;

public class MainMenu extends AbstractScreen {

    private Label labelText;

    @Override
    public final void show() {
        labelText = new Label("MainMenu!",
                new Label.LabelStyle(this.getManager().get(FontManager.ARCADE.getName()), Color.WHITE));
        labelText.setFontScale(0.5f);
        labelText.setFillParent(true);
        labelText.setAlignment(Align.center);
        this.getStage().addActor(labelText);
    }

    @Override
    public final void render(final float delta) {
        this.getStage().act();
        this.getStage().draw();
    }

    @Override
    public void dispose() {
        // TODO Auto-generated method stub

    }

}
