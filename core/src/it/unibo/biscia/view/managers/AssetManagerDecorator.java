package it.unibo.biscia.view.managers;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGeneratorLoader;
import com.badlogic.gdx.graphics.g2d.freetype.FreetypeFontLoader;
import com.badlogic.gdx.graphics.g2d.freetype.FreetypeFontLoader.FreeTypeFontLoaderParameter;

/**
 * A decorator for the asset manager.
 *
 */
public final class AssetManagerDecorator extends AssetManager {

    public AssetManagerDecorator() {
        super();

        // set loaders for .ttf files (True Type fonts)
        FileHandleResolver resolver = new InternalFileHandleResolver();
        this.setLoader(FreeTypeFontGenerator.class, new FreeTypeFontGeneratorLoader(resolver));
        this.setLoader(BitmapFont.class, ".ttf", new FreetypeFontLoader(resolver));
    }

    /**
     * Builds font's parameters and loads it.
     * 
     * @param fontAsset The asset of type FontManager.Font
     */
    public void loadFont(final Asset<FontManager.Font> fontAsset) {
        FreeTypeFontLoaderParameter params = new FreeTypeFontLoaderParameter();
        params.fontFileName = fontAsset.getPath();
        params.fontParameters.size = fontAsset.getInfo().getSize();
        this.load(fontAsset.getName(), BitmapFont.class, params);
    }

}
