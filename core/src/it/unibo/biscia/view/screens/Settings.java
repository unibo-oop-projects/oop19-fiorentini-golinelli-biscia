package it.unibo.biscia.view.screens;

import it.unibo.biscia.core.Controller;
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

import com.badlogic.gdx.scenes.scene2d.ui.Table;

public class Settings extends AbstractScreen {
    private final OverLabel title;
    private final List<Pair<OverLabel, StateOverLabel<?>>> entries;
    private final Table table;
    private final int padding = 6;

    // TODO: aggiungere nome al player 2 quando si triggera
    public Settings() {
        this.title = new OverLabel("Settings", getSkin());
        this.entries = new ArrayList<>() {
            private static final long serialVersionUID = -5221265808457769819L;
            {
                this.add(new Pair<>(new OverLabel("players:", getSkin()),
                        new IntOverLabel(1, 2, Optional.empty(), getSkin())));
                this.add(new Pair<>(new OverLabel("name player1:", getSkin()),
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
        getBackLabel().setAction(() -> this.getBiscia().setScreen(new MainMenu()));
    }

    @Override
    public final void show() {
        this.table.debugAll();
        this.table.setFillParent(true);
        this.table.add(title).colspan(2);
        this.table.row();
        for (Pair<OverLabel, StateOverLabel<?>> p : this.entries) {
            this.table.add(p.getFirst()).left().pad(padding).fill();
            this.table.add(p.getSecond()).right().fill();
            this.getStage().addFocusableActor(p.getSecond());
            this.table.row();
        }
        // this.table.add(getBackLabel());
        // this.getStage().addFocusableActor(getBackLabel());
        this.table.validate();
        this.getStage().addActor(table);
        this.getStage().setFocusedActor(this.entries.get(0).getSecond());
        // this.getStage().setEscapeActor(getBackLabel());
    }
}
