package it.unibo.biscia.view.managers;

/**
 * Interface for generic assets files.
 *
 * @param <T>
 */
public interface Asset<T> {
    String getName();

    String getPath();

    T getInfo();
}
