package it.unibo.biscia.view.actors;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;

public class Text extends Actor {

    private final String text;
    private final BitmapFont font;

    public Text(final String text, final BitmapFont font) {
        this.text = text;
        this.font = font;
    }

    @Override
    public final void draw(final Batch batch, final float parentAlpha) {
        font.draw(batch, text, 0, 0);
    }

}
