package it.unibo.biscia.view.screens;

import it.unibo.biscia.view.managers.SkinManager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Array;

import de.golfgl.gdx.controllers.ControllerMenuStage;;

/**
 * The Main Menu Screen.
 *
 */
public class MainMenu extends AbstractScreen {

    // a stage made for menu with keyboard handle: if you type the Key ENTER the
    // stage will fire a click event on the button highlithed.
    private ControllerMenuStage stage;
    private TextButton button1;
    private TextButton button2;
    private TextButton button3;
    private TextButton button4;
    private TextButton button5;
    private TextButton button6;
    private static final int PADDING = 6;
    private Table table;
    // A click listener for handle click events fired from the stage.
    private ClickListener clickListener = new ClickListener() {
        @Override
        public void clicked(final InputEvent event, final float x, final float y) {
            if (stage.getFocusedActor().equals(button1)) {
                System.out.println("ciao!");
            }
        }
    };
    // This is an InputAdapter that handle only mouse events but it really does
    // nothing with them.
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

        // disabling mouse events
        InputMultiplexer multiplexer = new InputMultiplexer();
        // inputAdapter will handle only mouse events and it will forward the others to
        // the next input processor
        multiplexer.addProcessor(inputAdapter);
        // stage also implements input processor
        multiplexer.addProcessor(stage);
        Gdx.input.setInputProcessor(multiplexer);

        button1 = new TextButton("New Game", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class));
        button2 = new TextButton("Continue", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class));
        button3 = new TextButton("Settings", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class));
        button4 = new TextButton("Leaderboard", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class));
        button5 = new TextButton("Credits", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class));
        button6 = new TextButton("Quit", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class));
        this.table = new Table();
    }

    @Override
    public final void show() {
        button2.setDisabled(true);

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
        this.table.row();
        this.table.add(button6).fill().pad(PADDING);
        // add the click listener to handle click events made by the stage
        this.stage.addListener(this.clickListener);

        this.stage.addFocusableActors(new Array<>(new Actor[] { button1, button3, button4, button5, button6 }));
        this.stage.addActor(this.table);
        this.table.validate();
        this.stage.setFocusedActor(button1);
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
