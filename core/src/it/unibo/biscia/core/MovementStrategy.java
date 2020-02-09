package it.unibo.biscia.core;

import java.util.List;

/**
 * describe a functional interface for strategy of movement of entities.
 */
@FunctionalInterface
interface MovementStrategy {

    /**
     * perform a movement on list of cells.
     * 
     * @param grid      space available for movement
     * @param cells     list of cells to move
     * @param direction direction of movement
     * @return the new list of cells moved
     */
    List<Cell> move(CoreLevel grid, List<Cell> cells, Direction direction);
}
