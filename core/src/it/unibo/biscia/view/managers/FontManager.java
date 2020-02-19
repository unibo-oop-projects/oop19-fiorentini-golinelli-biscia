package it.unibo.biscia.view.managers;

/**
 * Utility class for managing fonts files.
 *
 */
public final class FontManager implements Manager {

    /**
     * Font's paths.
     *
     */
    public static final class Fonts {
        /**
         * arcade font.
         */
        public static final String ARCADE = "assets/arcade.ttf";

        private Fonts() {
        }
    }

    private FontManager() {
    }

//    @Override
//    public <T> AssetLoaderParameters<T> getParams(final String fileName) {
//        FreeTypeFontLoaderParameter font = new FreeTypeFontLoaderParameter();
//        font.fontFileName = fileName;
//        font.fontParameters.size = 10;
//        return font;
//    }
}
