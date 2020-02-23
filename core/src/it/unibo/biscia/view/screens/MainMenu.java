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

    private ControllerMenuStage stage;
    private TextButton button1;
    private TextButton button2;
    private TextButton button3;
    private TextButton button4;
    private TextButton button5;
    private static final int PADDING = 6;
    private Table table;

    // TODO: cosi va tutto però se clicchi su continue mentre new è selezionato
    // prende lo stesso, questò è perchè il listener è della tabella
    // dovresti estendere questa classe a COntrollerMenuStage e così puoi overiddire
    // il metodo TouchDown e over così non prende più il mouse e poi
    // così puoi overridere anche il dispose per elimanre il listener e chiudere
    // anche lo stage
    private ClickListener clickListener = new ClickListener() {
        @Override
        public void clicked(final InputEvent event, final float x, final float y) {
            if (stage.getFocusedActor().equals(button1)) {
                System.out.println("ciao!");
            }
        }
    };

    // disabling mouse events
    private InputAdapter inputAdapter = new InputAdapter() {
        @Override
        public boolean touchDown(final int screenX, final int screenY, final int pointer, final int button) {
            return true;
        }

        @Override
        public boolean touchUp(final int screenX, final int screenY, final int pointer, final int button) {
            return true;
        }

        public boolean touchDragged(final int screenX, final int screenY, final int pointer) {
            return true;
        }

        public boolean mouseMoved(final int screenX, final int screenY) {
            return true;
        }

        public boolean scrolled(final int amount) {
            return true;
        }
    };

    public MainMenu() {
        this.stage = new ControllerMenuStage(this.getStage().getViewport());

        // disabling mouse events
        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(inputAdapter);
        multiplexer.addProcessor(stage);
        Gdx.input.setInputProcessor(multiplexer);

        button1 = new TextButton("New Game", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class));
        button2 = new TextButton("Continue", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class));
        button3 = new TextButton("Settings", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class));
        button4 = new TextButton("Leaderboard", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class));
        button5 = new TextButton("Credits", this.getManager().get(SkinManager.MAIN.getPath(), Skin.class));
        this.table = new Table();
    }

    @Override
    public final void show() {
        // button1.getLabel().setFontScale(0.5f);
        button2.setDisabled(true);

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
        this.table.addListener(this.clickListener);

        this.stage.addFocusableActors(new Array<Actor>(new Actor[] { button1, button3, button4, button5 }));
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
        this.stage.dispose();
        super.dispose();
    }

}
