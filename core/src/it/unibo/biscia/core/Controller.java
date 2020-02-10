package it.unibo.biscia.core;

import it.unibo.biscia.events.ActionObserver;
import it.unibo.biscia.events.StateSubject;

import java.util.List;

/**
 * this interface from core to external boundary (view).
 *
 */
public interface Controller extends ActionObserver, StateSubject {
    /**
     * possibles speed for game.
     *
     */
    enum Speed {
        STATIC, VERY_SLOW, SLOW, NORMAL, FAST, VERY_FAST, MAX;
    }

    /**
     * list of player of game.
     * 
     * @return list of playero on game
     */
    List<Player> getPlayers();

    /**
     * start the game, first action notify pause and newlevel to StateObservers.
     */
    void start();
}
