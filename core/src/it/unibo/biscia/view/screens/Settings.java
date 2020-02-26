package it.unibo.biscia.view.screens;

import it.unibo.biscia.core.Controller;
import it.unibo.biscia.view.actors.ActionOverLabel;
import it.unibo.biscia.view.actors.BooleanOverLabel;
import it.unibo.biscia.view.actors.EnumerableOverLabel;
import it.unibo.biscia.view.actors.IntOverLabel;
import it.unibo.biscia.view.actors.OverLabel;
import it.unibo.biscia.view.actors.StateOverLabel;
import it.unibo.biscia.view.actors.WritableOverLabel;
import it.unibo.biscia.view.utils.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;

public class Settings extends AbstractScreen {
    private final OverLabel titleLabel;
    private final List<Pair<OverLabel, StateOverLabel<?>>> entries;
    private final ActionOverLabel saveLabel;
    private final Table table;
    private final int padding = 6;
    // TODO: sarebbe più bello se ci fosse un listenr da attacare
    private final InputListener inputListener = new InputListener() {
        boolean b = true;

        public boolean keyDown(final InputEvent event, final int keycode) {
            build(b);
            b = !b;

            return false;
        };
    };

    // TODO: aggiungere nome al player 2 quando si triggera
    public Settings() {
        this.titleLabel = new OverLabel("Settings", getSkin());
        this.entries = new ArrayList<>() {
            private static final long serialVersionUID = -5221265808457769819L;
            {
                this.add(new Pair<>(new OverLabel("players:", getSkin()),
                        new IntOverLabel(1, 2, Optional.empty(), getSkin())));
                this.add(new Pair<>(new OverLabel("name player1:", getSkin()),
                        new WritableOverLabel(Optional.empty(), 3, getSkin())));
                this.add(new Pair<>(new OverLabel("name player2:", getSkin()),
                        new WritableOverLabel(Optional.empty(), 3, getSkin())));
                this.add(new Pair<>(new OverLabel("initial speed:", getSkin()),
                        new EnumerableOverLabel<Controller.Speed>(Controller.Speed.class, Optional.empty(),
                                getSkin())));
                this.add(new Pair<>(new OverLabel("incrementing speed:", getSkin()),
                        new BooleanOverLabel(Optional.empty(), getSkin())));
                this.add(new Pair<>(new OverLabel("Music:", getSkin()),
                        new BooleanOverLabel(Optional.empty(), getSkin())));
                this.add(new Pair<>(new OverLabel("Sounds:", getSkin()),
                        new BooleanOverLabel(Optional.empty(), getSkin())));
            }
        };
        this.table = new Table();
        this.saveLabel = new ActionOverLabel("<- save and go back", getSkin(), () -> {
            System.out.println("salvato");
            getBiscia().setScreen(new MainMenu());
        });
        getStage().addListener(inputListener);
    }

    @Override
    public final void show() {
        this.table.debugAll();
        this.table.setFillParent(true);
        entries.stream().map(p -> p.getSecond()).forEach(a -> getStage().addFocusableActor(a));
        this.getStage().addFocusableActor(saveLabel);
        this.getStage().addActor(table);
        this.build(false);
        this.getStage().setFocusedActor(this.entries.get(0).getSecond());
    }

    private void build(final boolean addP2) {
        this.table.reset();
        this.table.add(titleLabel).colspan(2);
        this.table.row();
        for (Pair<OverLabel, StateOverLabel<?>> p : this.entries) {
            if (addP2 || !p.equals(entries.get(2))) {
                this.table.add(p.getFirst()).left().pad(padding).fill().uniform();
                this.table.add(p.getSecond()).right().fill().uniform();
                p.getSecond().setAlignment(Align.right);
                this.getStage().addFocusableActor(p.getSecond());
                this.table.row();
            }
        }
        this.table.add(saveLabel).colspan(2).fill().pad(padding);
        this.table.validate();
    }
}
