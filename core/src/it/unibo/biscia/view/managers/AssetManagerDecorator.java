package it.unibo.biscia.view.managers;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGeneratorLoader;
import com.badlogic.gdx.graphics.g2d.freetype.FreetypeFontLoader;

public final class AssetManagerDecorator extends AssetManager {

    public AssetManagerDecorator() {
        super();

        // set loaders for .ttf files (True Type fonts)
        FileHandleResolver resolver = new InternalFileHandleResolver();
        this.setLoader(FreeTypeFontGenerator.class, new FreeTypeFontGeneratorLoader(resolver));
        this.setLoader(BitmapFont.class, ".ttf", new FreetypeFontLoader(resolver));
    }

//    @Override
//    public synchronized <T> void load(final String fileName, final Class<T> type) {
//        AssetLoaderParameters<T> params = null;
//        if (type.equals(BitmapFont.class)) {
//            params = FontManager.getParams(fileName));
//        }
//        this.load(Gdx.files.internal(fileName).name(), type, params);
//    }

}
