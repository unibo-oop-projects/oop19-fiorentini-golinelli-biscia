package it.unibo.biscia.view.actors;

/**
 * An Actor that can change its state upon setState calls.
 * 
 * @param <T> The type of the value of the state.
 */
public interface StateActor<T> {

    /**
     * Set its state based on r and rebuilds itself based on the current state.
     * 
     * @param r How this Actor should update its state
     */
    default void setState(final Runnable r) {
        r.run();
        this.build(this.getCurrentState());
    }

    /**
     * @return The current value of type T of its state.
     */
    T getCurrentState();

    /**
     * How the Actor should build itself based on a possible values of its state.
     * 
     * @param state A value of its state.
     */
    void build(T state);

}
