package it.unibo.biscia.view.managers;

public class AssetImpl<T> implements Asset<T> {

    private final String path;
    private final String name;

    protected AssetImpl(final String path, final String name) {
        this.path = path;
        this.name = name + path.substring(path.lastIndexOf('.') + 1);
    }

    @Override
    public final String getName() {
        return this.name;
    }

    @Override
    public final String getPath() {
        return this.path;
    }

}
