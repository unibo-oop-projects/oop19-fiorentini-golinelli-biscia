package it.unibo.biscia.core;
/**
 * for request of moving.
 *
 */
interface Movable {
    /**
     * calling for move object.
     * @return true if movement is performed
     */
    boolean move();

    /**
     * get the direction for next movement.
     * @return the direction to move at next move
     */
    Direction getDirection(); 
}
