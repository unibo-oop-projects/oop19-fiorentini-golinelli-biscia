package it.unibo.biscia.core;

/**
 * is a player of game.
 *
 */
public interface Player {
    /**
     * the initial number of lives of a player.
     */
    int INITIAL_LIVES = 3;
    /**
     * the name.
     * 
     * @return the name of player
     */
    String getName();

    /**
     * actual points.
     * 
     * @return value of actual points
     */
    int getPoints();

    /**
     * remaining lives of player.
     * 
     * @return number of lives
     */
    int getLives();

    /**
     * get the entity represent snake of player.
     * 
     * @return the snake associated to a player
     */
    Entity getEntity();
}
