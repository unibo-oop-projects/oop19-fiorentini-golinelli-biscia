package it.unibo.biscia.view.screens;

import it.unibo.biscia.core.Controller;
import it.unibo.biscia.view.actors.BooleanSwitcher;
import it.unibo.biscia.view.actors.EnumSwitcher;
import it.unibo.biscia.view.actors.OverLabel;
import it.unibo.biscia.view.managers.FontManager;
import it.unibo.biscia.view.managers.SkinManager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;

import de.golfgl.gdx.controllers.ControllerMenuStage;

public class Settings extends AbstractScreen {

    private final ControllerMenuStage stage;
    private final Label title;
    private final OverLabel label;
    private final EnumSwitcher<Controller.Speed> s;
    private final BooleanSwitcher b;
    private final Table table;

    public Settings() {
        this.stage = new ControllerMenuStage(this.getStage().getViewport());
        Gdx.input.setInputProcessor(this.stage);
        this.title = new Label("Settings", new LabelStyle() {
            {
                this.font = getManager().get(FontManager.ARCADE.getName(), BitmapFont.class);
                this.fontColor = Color.LIGHT_GRAY;
            }
        });
        this.label = new OverLabel("label", getManager().get(SkinManager.MAIN.getPath(), Skin.class));
        this.table = new Table();

        s = new EnumSwitcher<>("ciao", Controller.Speed.class, getManager().get(SkinManager.MAIN.getPath(), Skin.class),
                30);
        b = new BooleanSwitcher("boolean", getManager().get(SkinManager.MAIN.getPath(), Skin.class), 30);
    }

    @Override
    public final void show() {
        this.table.debugAll();
        this.table.setFillParent(true);
        this.table.add(title);
        this.table.row();
        this.table.add(label);
        this.table.row();
        this.table.add(s);
        this.table.row();
        this.table.add(b);
        this.table.row();
        this.stage.addFocusableActor(title);
        this.stage.addFocusableActor(label);
        this.stage.addFocusableActor(s);
        this.stage.addFocusableActor(b);
        this.table.validate();
        this.stage.addActor(table);
        this.stage.setFocusedActor(title);
    }

    @Override
    public final void render(final float delta) {
        this.stage.act();
        this.stage.draw();
    }

    @Override
    public final void dispose() {
        this.stage.clear();
        this.stage.dispose();
        super.dispose();
    }

}
