package it.unibo.biscia.core;

/**
 * The principal actors of game, any player have one.
 *
 */
interface Snake extends Entity, Directable, Movable, Eater {
    int POINTS_FOR_DEAD = -1000;

    @Override
    default EntityType getType() {
        return EntityType.BISCIA;
    }

    /**
     * the natural direction of head (from body to head).
     * 
     * @return e direction
     */
    Direction getNaturalDirection();
}
