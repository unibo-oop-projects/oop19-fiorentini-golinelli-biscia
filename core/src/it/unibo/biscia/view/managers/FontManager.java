package it.unibo.biscia.view.managers;

/**
 * Utility class for managing fonts files.
 *
 */
public final class FontManager {

    /**
     * Font's paths.
     *
     */
    public enum Fonts {
        /**
         * arcade font.
         */
        ARCADE("fonts/arcade.ttf");

        private final String filePath;

        Fonts(final String filePath) {
            this.filePath = filePath;
        }

        public String getPath() {
            return filePath;
        }

        public String getName() {
            return this.name() + ".ttf";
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
