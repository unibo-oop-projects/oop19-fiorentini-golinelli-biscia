package it.unibo.biscia.view.managers;

/**
 * Utility class for managing fonts files.
 *
 */
public final class FontManager {

    /**
     * Arcade font
     */
    public static final Asset<Font> ARCADE = new AssetImpl<>("fonts/arcade.ttf", "arcade_default");

    private final class Font {
        private final int size;

        Font(final int size) {
            this.size = size;
        }

        public int getSize() {
            return size;
        }
    }

    private FontManager() {
    }
}
