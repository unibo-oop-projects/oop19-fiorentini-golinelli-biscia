package it.unibo.biscia.utils.fileIO.Settings;

import it.unibo.biscia.view.utils.Pair;

import java.util.List;
import java.util.Map;
import java.util.PrimitiveIterator.OfDouble;

/**
 * Getting and adding of the game's settings.
 *
 */
public interface SettingsIO {

    /**
     * Get all the settings.
     * 
     * @return A List {@link OfDouble} {@link Pair} containing the setting's name
     *         and value
     */
    List<Pair<String, ?>> getSettings();

    /**
     * Adds all the settings as a Map.
     * 
     * @param settings the Map {@code setting's name -> setting's value}
     */
    void addSettings(Map<String, ?> settings);

}
