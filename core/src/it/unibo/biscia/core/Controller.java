package it.unibo.biscia.core;

import java.util.List;

import it.unibo.biscia.events.ActionObserver;
import it.unibo.biscia.events.StateSubject;
/**
 * this interface from core to external boundary (view).
 *
 */
public interface Controller extends ActionObserver, StateSubject {
    /**
     * max speed of game.
     */
    int MAX_SPEED = 100;

    /**
     * min speed of game.
     */
    int MIN_SPEED = 0;

    /**
     * list of player of game.
     * @return list of playero on game
     */
    List<Player> getPlayers();

    /**
     * start the game, first action notify pause and newlevel to StateObservers. 
     */
    void start();
}
