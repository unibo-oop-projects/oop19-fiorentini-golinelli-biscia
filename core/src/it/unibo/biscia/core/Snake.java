package it.unibo.biscia.core;

/**
 * The principal actors of game, any player have one.
 *
 */
interface Snake extends Entity, Directable, Movable, Eater {

    @Override
    default EntityType getType() {
        return EntityType.BISCIA; 
    }
}
