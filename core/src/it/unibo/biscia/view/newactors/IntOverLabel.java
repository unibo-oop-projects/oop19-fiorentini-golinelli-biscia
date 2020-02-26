package it.unibo.biscia.view.newactors;

import java.util.Optional;

import com.badlogic.gdx.scenes.scene2d.ui.Skin;

/**
 * Implementation of {@link SwitchableStateOverLabel} for Integer State.
 *
 */
public class IntOverLabel extends SwitchableStateOverLabel<Integer> {
    private final int minValue;
    private final int maxValue;

    public IntOverLabel(final int minValue, final int maxValue, final Optional<Integer> initialData, final Skin skin) {
        super(initialData.isEmpty() ? minValue : initialData.get(), skin);
        if (minValue > maxValue
                || (initialData.isPresent() && (initialData.get() < minValue || initialData.get() > maxValue))) {
            throw new IllegalStateException();
        }
        this.minValue = minValue;
        this.maxValue = maxValue;
    }

    @Override
    public final void setPrevious() {
        if (getCurrentStateValue() > minValue) {
            setState(getCurrentStateValue() - 1);
        }
    }

    @Override
    public final void setNext() {
        if (getCurrentStateValue() < maxValue) {
            setState(getCurrentStateValue() + 1);
        }
    }

}
