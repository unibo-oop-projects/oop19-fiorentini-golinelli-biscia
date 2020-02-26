package it.unibo.biscia.view.screens;

import it.unibo.biscia.view.actors.ActionOverLabel;
import it.unibo.biscia.view.managers.FontManager;
import it.unibo.biscia.view.utils.RandomColor;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;;

/**
 * The Main Menu Screen.
 *
 */
public class MainMenu extends AbstractScreen {
    private Label logo;
    private final List<ActionOverLabel> buttons;
    private final int padding = 6;
    private Table table;

    public MainMenu() {
        this.buttons = new ArrayList<>();
        this.logo = new Label("Biscia", new LabelStyle() {
            {
                this.font = getManager().get(FontManager.LOGO.getName(), BitmapFont.class);
                this.fontColor = RandomColor.light();
            }
        });
        this.logo.setAlignment(Align.center);

        buttons.add(new ActionOverLabel("New Game", this.getSkin(), () -> getBiscia().setScreen(new Game())));
        buttons.add(new ActionOverLabel("Continue", this.getSkin(), null));
        buttons.add(new ActionOverLabel("Settings", this.getSkin(), () -> getBiscia().setScreen(new Settings())));
        buttons.add(new ActionOverLabel("Leaderboard", this.getSkin(), null));
        buttons.add(new ActionOverLabel("Credits", this.getSkin(), null));
        buttons.add(new ActionOverLabel("Quit", this.getSkin(), () -> Gdx.app.exit()));
        this.table = new Table();
    }

    @Override
    public final void show() {

        this.table.setFillParent(true);
        this.table.add(this.logo).fill().pad(padding);
        this.table.row();
        for (int i = 0; i < buttons.size(); i++) {
            this.table.add(buttons.get(i)).pad(padding);
            if (i == 0 || i == 2 || i == 5) {
                this.getStage().addFocusableActor(buttons.get(i));
            }
            if (i != buttons.size() - 1) {
                this.table.row();
            }
        }
        this.getStage().addActor(this.table);
        this.table.validate();
        this.getStage().setFocusedActor(buttons.get(0));
        this.getStage().setEscapeActor(this.buttons.get(this.buttons.size() - 1));
    }
}
