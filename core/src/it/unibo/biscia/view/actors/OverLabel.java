package it.unibo.biscia.view.actors;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

/**
 * A Label that change it's style based on "over" style for the skin when mouse
 * enters and exit this actor.
 * 
 */
public class OverLabel extends Label implements StateActor<Boolean> {
    private final Skin skin;
    private boolean state;

    public OverLabel(final CharSequence text, final Skin skin) {
        super(text, skin);
        this.skin = skin;
        this.addListener(new ClickListener() {
            @Override
            public void enter(final InputEvent event, final float x, final float y, final int pointer,
                    final Actor fromActor) {
                trigger();
                super.enter(event, x, y, pointer, fromActor);
            }

            @Override
            public void exit(final InputEvent event, final float x, final float y, final int pointer,
                    final Actor toActor) {
                trigger();
                super.exit(event, x, y, pointer, toActor);
            }
        });
    }

    /**
     * Switch its state.
     */
    public void trigger() {
        this.setState(() -> state = !state);
    }

    @Override
    public final Boolean getCurrentState() {
        return this.state;
    }

    @Override
    public final void build(final Boolean state) {
        if (this.state) {
            this.setStyle(this.skin.get("over", LabelStyle.class));
        } else {
            this.setStyle(this.skin.get(LabelStyle.class));
        }
    }

}
