package it.unibo.biscia.view.actors;

import java.util.List;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

public abstract class Switcher<T> extends Group implements StateActor<T> {
    private final List<T> values;
    private int i = 0;
    private final OverLabel label;
    private final OverLabel labelSwitcher;

    protected Switcher(final String labelText, final List<T> values, final Skin skin) {
        this.values = values;
        this.label = new OverLabel(labelText, skin);
        labelSwitcher = new OverLabel(this.values.get(0).toString(), skin);
        int padding = 30;
        this.addActor(label);
        this.addActor(labelSwitcher);
        labelSwitcher.setPosition(label.getWidth() + padding, 0);
        this.setSize(label.getWidth() + labelSwitcher.getWidth() + padding,
                Math.max(label.getWidth(), labelSwitcher.getWidth()));
        this.addListener(new InputListener() {
            @Override
            public void enter(final InputEvent event, final float x, final float y, final int pointer,
                    final Actor fromActor) {
                label.setState();
                labelSwitcher.setState();
                super.enter(event, x, y, pointer, fromActor);
            }

            @Override
            public void exit(final InputEvent event, final float x, final float y, final int pointer,
                    final Actor toActor) {
                label.setState();
                labelSwitcher.setState();
                super.exit(event, x, y, pointer, toActor);
            }

            @Override
            public boolean keyDown(final InputEvent event, final int keycode) {
                if (keycode == Keys.LEFT) {
                    setState(() -> {
                        if (i > 0) {
                            i--;
                        }
                    });
                } else if (keycode == Keys.RIGHT) {
                    setState(() -> {
                        if (i < values.size() - 1) {
                            i++;
                        }
                    });
                }
                return true;
            }
        });
    }

    @Override
    public final T getCurrentState() {
        return this.values.get(i);
    }

    @Override
    public final void build(final T state) {
        labelSwitcher.setText(state.toString());
    }

}
