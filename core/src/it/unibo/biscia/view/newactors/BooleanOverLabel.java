package it.unibo.biscia.view.newactors;

import java.util.Optional;

import com.badlogic.gdx.scenes.scene2d.ui.Skin;

/**
 * Implementation of {@link SwitchableStateOverLabel} for Boolean State.
 *
 */
public class BooleanOverLabel extends SwitchableStateOverLabel<Boolean> {

    /**
     * @param initialData inital label's text
     * @param skin        {@link Skin}'s label style
     */
    public BooleanOverLabel(final Optional<Boolean> initialData, final Skin skin) {
        super(initialData.isEmpty() ? false : initialData.get(), skin);
    }

    @Override
    public final void setPrevious() {
        this.setNext();
    }

    @Override
    public final void setNext() {
        this.setState(!this.getCurrentStateValue());
    }

}
