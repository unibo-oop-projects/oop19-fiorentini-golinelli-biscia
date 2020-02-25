package it.unibo.biscia.view.screens;

import it.unibo.biscia.view.managers.FontManager;
import it.unibo.biscia.view.managers.SkinManager;
import it.unibo.biscia.view.utils.RandomColor;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;

import de.golfgl.gdx.controllers.ControllerMenuStage;;

/**
 * The Main Menu Screen.
 *
 */
public class MainMenu extends AbstractScreen {

    // a stage made for menu with keyboard handle: if you type the Key ENTER the
    // stage will fire a click event on the button highlithed.
    private ControllerMenuStage stage;
    private Label logo;
    private final List<Actor> buttons;
    private static final int PADDING = 6;
    private Table table;
    // A click listener for handle click events fired from the stage.
    private ClickListener clickListener = new ClickListener() {
        @Override
        public void clicked(final InputEvent event, final float x, final float y) {
            if (stage.getFocusedActor().equals(buttons.get(0))) {
                getBiscia().setScreen(new Game());
            }
            if (stage.getFocusedActor().equals(buttons.get(2))) {
                getBiscia().setScreen(new Settings());
            }
            System.out.println("You have clicked: \"" + ((TextButton) stage.getFocusedActor()).getText() + "\" button");
        }
    };
    // This is an InputAdapter that handle only mouse events but it really does
    // nothing with them.
    // TODO: questo puoi metterlo all'inizio così tutti gli screen non possono avere
    // il touch
    private InputAdapter inputAdapter = new InputAdapter() {
        @Override
        public boolean touchDown(final int screenX, final int screenY, final int pointer, final int button) {
            return true;
        }

        @Override
        public boolean touchUp(final int screenX, final int screenY, final int pointer, final int button) {
            return true;
        }

        @Override
        public boolean touchDragged(final int screenX, final int screenY, final int pointer) {
            return true;
        }

        @Override
        public boolean mouseMoved(final int screenX, final int screenY) {
            return true;
        }

        @Override
        public boolean scrolled(final int amount) {
            return true;
        }
    };

    public MainMenu() {
        this.stage = new ControllerMenuStage(this.getStage().getViewport());
        this.buttons = new ArrayList<>();
        this.logo = new Label("Biscia", new LabelStyle() {
            {
                this.font = getManager().get(FontManager.LOGO.getName(), BitmapFont.class);
                this.fontColor = RandomColor.light();
            }
        });
        this.logo.setAlignment(Align.center);

        // disabling mouse events
        InputMultiplexer multiplexer = new InputMultiplexer();
        // inputAdapter will handle only mouse events and it will forward the others to
        // the next input processor
        multiplexer.addProcessor(inputAdapter);
        // stage also implements input processor
        multiplexer.addProcessor(stage);
        Gdx.input.setInputProcessor(multiplexer);

        buttons.add(new TextButton("New Game", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class)));
        buttons.add(new TextButton("Continue", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class)));
        buttons.add(new TextButton("Settings", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class)));
        buttons.add(new TextButton("Leaderboard", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class)));
        buttons.add(new TextButton("Credits", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class)));
        buttons.add(new TextButton("Quit", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class)));
        this.table = new Table();
    }

    @Override
    public final void show() {
        // TO: basta che metti questo not touchable e non devi preoccuparti dell'input!
        ((TextButton) buttons.get(1)).setDisabled(true);

        this.table.setFillParent(true);
        this.table.add(this.logo).fill().pad(PADDING);
        this.table.row();
        for (int i = 0; i < buttons.size(); i++) {
            this.table.add(buttons.get(i)).fill().pad(PADDING);
            if (i != 1) {
                this.stage.addFocusableActor(buttons.get(i));
            }
            if (i != buttons.size() - 1) {
                this.table.row();
            }
        }
        // add the click listener to handle click events made by the stage
        this.stage.addListener(this.clickListener);
        this.stage.addActor(this.table);
        this.table.validate();
        this.stage.setFocusedActor(buttons.get(0));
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
