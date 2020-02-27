package it.unibo.biscia.view.utils;

import java.util.HashSet;
import java.util.Set;

/**
 * Implementation of {@link Listenable} and {@link State}.
 *
 * @param <T> The type of the Listener Note that it must be a {@link Listener}.
 * 
 * @see Listenable
 */
public abstract class StateListenable<T extends Listener> implements Listenable<T>, State<T> {

    private final Set<Listener> listeners;

    public StateListenable() {
        this.listeners = new HashSet<>();
    }

    /**
     * This method must be overriden by subclass to properly set its state but it
     * should ALWAYS call {@code super()} unless this class is useless.
     * {@inheritDoc}.
     * 
     */
    @Override
    public void setState(final T newStateValue) {
        this.update();
    }

    @Override
    public final void addListener(final T listener) {
        this.listeners.add(listener);
    }

    @Override
    public final void removeListener(final T listener) {
        this.listeners.remove(listener);
    }

    @Override
    public final void update() {
        this.listeners.stream().forEach(Listener::stateChanged);
    }

}
