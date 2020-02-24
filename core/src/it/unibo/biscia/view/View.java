package it.unibo.biscia.view;

import it.unibo.biscia.core.Player;

import java.util.List;

/**
 * The View is the front-end fo the application. Every implementation of it,
 * should agree its contract or it's not a View implementation
 *
 */
public interface View {

    /**
     * @param players How many and who are the players playing
     */
    void setPlayers(List<Player> players);

}
