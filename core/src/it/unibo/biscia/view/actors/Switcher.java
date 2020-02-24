package it.unibo.biscia.view.actors;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

public class Switcher extends Group {
    private final List<String> values;
    // TODO: magari qui si può fare un iteratore che torna indietro
    private int i = 0;

    public <T extends Enum<T>> Switcher(final String labelText, final Class<T> values, final Skin skin) {
        this.values = Arrays.asList(values.getEnumConstants()).stream().map(e -> e.toString())
                .collect(Collectors.toList());
        OverLabel label = new OverLabel(labelText, skin);
        OverLabel labelSwitcher = new OverLabel(this.values.get(i), skin);
        this.addActor(label);
        this.addActor(labelSwitcher);
        labelSwitcher.setPosition(label.getWidth() + 30f, 0);
        this.setSize(label.getWidth() + labelSwitcher.getWidth() + 30f,
                Math.max(label.getWidth(), labelSwitcher.getWidth()));
        // TODO: non si sa perchè ma non prende gli input enter
        this.addListener(new InputListener() {
            @Override
            public void enter(final InputEvent event, final float x, final float y, final int pointer,
                    final Actor fromActor) {
            }
        });
    }
}
