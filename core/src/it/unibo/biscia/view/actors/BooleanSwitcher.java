package it.unibo.biscia.view.actors;

import java.util.ArrayList;
import java.util.Arrays;

import com.badlogic.gdx.scenes.scene2d.ui.Skin;

public class BooleanSwitcher extends Switcher<Boolean> {

    public BooleanSwitcher(final String labelText, final Skin skin, final int padding) {
        super(labelText, new ArrayList<>(Arrays.asList(false, true)), skin, padding);
    }

}
