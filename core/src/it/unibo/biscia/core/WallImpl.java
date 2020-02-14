package it.unibo.biscia.core;

import java.util.List;

/**
 * a most simple entity without attribute extra.
 *
 */
class WallImpl extends EntityAbstract implements Entity {

    /**
     * make a simple wall.
     * 
     * @param level the level over make the wall
     * @param cells the cells of entity
     */
    WallImpl(final Level.CoreLevel level, final List<Cell> cells) {
        super(level, cells);
    }

    /**
     * create a entity of length and direction indicated from start cell.
     * 
     * @param level     the level over make the wall
     * @param startCell first cell of etity
     * @param length    length of entity
     * @param direction direction to develop
     */
    WallImpl(final Level.CoreLevel level, final Cell startCell, final int length, final Direction direction) {
        super(level, startCell, length, direction);
    }

    @Override
    public EntityType getType() {
        return EntityType.WALL;
    }
}
