package it.unibo.biscia.core;

/**
 * extend player with methods for setting points and lives.
 *
 */
interface CorePlayer extends Player {
    /**
     * decrease lives.
     */
    void dead();

    /**
     * increment points.
     * 
     * @param points points to add
     */
    void addPoints(int points);

    /**
     * set the snake to player.
     * 
     * @param snake the snake
     */
    void setSnake(Snake snake);

    /**
     * return the snake assigned to player.
     * 
     * @return the snake
     */
    Snake getSnake();
}
