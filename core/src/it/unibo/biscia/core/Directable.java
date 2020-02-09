package it.unibo.biscia.core;

/**
 * for object with a direction changeable.
 *
 */
interface Directable {
    /**
     * called for set new direction on object.
     * @param direction new direction to set
     */
    void setDirection(Direction direction);
}
