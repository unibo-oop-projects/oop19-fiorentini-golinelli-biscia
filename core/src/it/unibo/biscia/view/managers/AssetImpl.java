package it.unibo.biscia.view.managers;

public class AssetImpl<T> implements Asset<T> {

    private final String path;
    private final String name;
    private final T info;

    protected AssetImpl(final String path, final String name, final T info) {
        this.path = path;
        this.name = name + path.substring(path.lastIndexOf('.') + 1);
        this.info = info;
    }

    @Override
    public final String getName() {
        return this.name;
    }

    @Override
    public final String getPath() {
        return this.path;
    }

    @Override
    public final T getInfo() {
        return info;
    }

}
