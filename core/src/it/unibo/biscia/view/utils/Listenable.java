package it.unibo.biscia.view.utils;

/**
 * Been able to be listened by a {@link listener} of type T.
 *
 * @param <T> The type of listeners accepted.
 */
public interface Listenable<T extends Listener> {

    /**
     * Add a listener of type T to this listenable.
     * 
     * @param listener the listener instance.
     */
    void addListener(T listener);

    /**
     * Remove a specific instance of a listener from the set of listeners.
     * 
     * @param listener The reference of the listener to be removed.
     */
    void removeListener(T listener);

    /**
     * Update all listeners.
     * 
     */
    void update();

}
