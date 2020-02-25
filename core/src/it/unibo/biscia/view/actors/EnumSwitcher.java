package it.unibo.biscia.view.actors;

import java.util.Arrays;
import java.util.stream.Collectors;

import com.badlogic.gdx.scenes.scene2d.ui.Skin;

public class EnumSwitcher<T extends Enum<T>> extends Switcher<T> {

    public EnumSwitcher(final String labelText, final Class<T> classValues, final Skin skin, final int padding) {
        super(labelText, Arrays.asList(classValues.getEnumConstants()).stream().collect(Collectors.toList()), skin,
                padding);
    }
}
