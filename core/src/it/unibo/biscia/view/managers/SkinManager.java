package it.unibo.biscia.view.managers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Utility class for managing skins files.
 *
 */
public final class SkinManager {

    /**
     * Default skin.
     */
    public static final Asset<Skin> MAIN = new AssetImpl<>("skins/skin.json", "main",
            new Skin(new ArrayList<>(Arrays.asList(FontManager.ARCADE))));

    /**
     * A Skin asset info. NOTE: A Skin can be composed besides its json file, of
     * others resources too, in this case only FontManager.Font assets (maybe
     * generated runtime like bitmap fonts).
     */
    public static final class Skin {
        private final List<Asset<? extends FontManager.Font>> resources;

        private Skin(final List<Asset<? extends FontManager.Font>> resources) {
            this.resources = resources;
        }

        public List<Asset<? extends FontManager.Font>> getResources() {
            return Collections.unmodifiableList(resources);
        }
    }

    private SkinManager() {
    }

}
