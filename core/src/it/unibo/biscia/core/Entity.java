package it.unibo.biscia.core;

import java.util.List;

/**
 * Is an entity of board, wall or biscia.
 *
 */
public interface Entity {

    /**
     * Get the ordered list of cells that compose the entity.
     * @return a list of cells
     */
    List<Cell> getCells();

    /**
     * define the type of entity.
     * @return the type of entity
     */
    default EntityType getType() {
        if (this instanceof Snake) {
            return EntityType.BISCIA;
        }
        if (this instanceof Food) {
            return EntityType.FOOD;
        }
        return EntityType.WALL;
    }
}
