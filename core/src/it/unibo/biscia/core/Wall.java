package it.unibo.biscia.core;

/**
 * only for defintion of wall type of entity, none to add to interface.
 *
 */
interface Wall extends Entity {

    @Override
    default EntityType getType() {
        return EntityType.WALL;
    }
}
