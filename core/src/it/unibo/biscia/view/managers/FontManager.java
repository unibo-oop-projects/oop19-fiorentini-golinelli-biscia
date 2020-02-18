package it.unibo.biscia.view.managers;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGeneratorLoader;
import com.badlogic.gdx.graphics.g2d.freetype.FreetypeFontLoader;
import com.badlogic.gdx.graphics.g2d.freetype.FreetypeFontLoader.FreeTypeFontLoaderParameter;

/**
 * Utility class for managing fonts files.
 *
 */
public final class FontManager {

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

    public static void loadFont(final AssetManager manager, final String fontPath, final String fontName,
            final int size) {
        // set loaders for .ttf files (True Type fonts)
        manager.setLoader(FreeTypeFontGenerator.class,
                new FreeTypeFontGeneratorLoader(new InternalFileHandleResolver()));
        manager.setLoader(BitmapFont.class, ".ttf", new FreetypeFontLoader(new InternalFileHandleResolver()));
        // font configurations
        FreeTypeFontLoaderParameter mySmallFont = new FreeTypeFontLoaderParameter();
        mySmallFont.fontFileName = "arial.ttf";
        mySmallFont.fontParameters.size = 10;
        // loads the font
        manager.load("arial.ttf", BitmapFont.class, mySmallFont);
    }

    private FontManager() {
    }
}
