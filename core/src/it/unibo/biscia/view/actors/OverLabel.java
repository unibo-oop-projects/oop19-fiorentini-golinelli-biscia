package it.unibo.biscia.view.actors;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

/**
 * A Label that change it's style based on "over" style fo the skin when mouse
 * enters and exit this actor.
 *
 */
public class OverLabel extends Label {

    public OverLabel(final CharSequence text, final Skin skin) {
        super(text, skin);
        this.addListener(new ClickListener() {
            @Override
            public void enter(final InputEvent event, final float x, final float y, final int pointer,
                    final Actor fromActor) {
                setStyle(skin.get("over", LabelStyle.class));
                super.enter(event, x, y, pointer, fromActor);
            }

            @Override
            public void exit(final InputEvent event, final float x, final float y, final int pointer,
                    final Actor toActor) {
                setStyle(skin.get(LabelStyle.class));
                super.exit(event, x, y, pointer, toActor);
            }
        });
    }

}
