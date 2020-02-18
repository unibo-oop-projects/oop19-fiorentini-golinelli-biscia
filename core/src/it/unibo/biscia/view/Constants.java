package it.unibo.biscia.view;

/**
 * Utility class containing costants for the game.
 * 
 */
public final class Constants {
    /**
     * The window title.
     */
    public static final String WINDOW_TITLE = "Biscia v: 1.0.0";

    /**
     * The window width.
     */
    public static final int WINDOW_WIDTH = 800;

    /**
     * The window height.
     */
    public static final int WINDOW_HEIGHT = 600;

    /**
     * Fonts.
     *
     */
    public enum Fonts {
        /**
         * Arcade default font.
         */
        ARCADE("assets/fonts/arcade.ttf");

        private final String fontPath;

        Fonts(final String fontPath) {
            this.fontPath = fontPath;
        }

        @Override
        public String toString() {
            return fontPath;
        }
    }

    private Constants() {
    }
}
