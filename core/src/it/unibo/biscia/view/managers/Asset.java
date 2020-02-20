package it.unibo.biscia.view.managers;

/**
 * Interface for generic assets files.
 *
 * @param <T> The Type of the Asset
 */
//TODO: Maybe extract in package with interface
public interface Asset<T> {
    String getName();

    String getPath();

    T getInfo();
}
