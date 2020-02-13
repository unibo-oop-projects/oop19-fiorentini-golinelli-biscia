package it.unibo.biscia.core;

import java.util.List;

/**
 * Add level and elements (wall, biscia and food) to a grid.
 *
 */
public interface Level {
    /**
     * min number of columns.
     */
    int MIN_COLS = 40;
    /**
     * min number of rows.
     */
    int MIN_ROWS = 30;

    /**
     * the number of current level.
     * 
     * @return a integer
     */
    int getCardinal();

    /**
     * Getting a set of elements on board.
     * 
     * @return the entities contained on board
     */
    List<Entity> getEntities();

    /**
     * Get the numbers of columns on board.
     * 
     * @return a number positive
     */
    int getCols();

    /**
     * Get the numbers of rows on board.
     * 
     * @return a number positive
     */
    int getRows();

    /**
     * extends Level with changing possibility end information utilities.
     *
     */
    interface LevelManaged extends Level {
        /**
         * for all Movable on entities perform move.
         * 
         * @return list of entities moved
         */
        List<Entity> performMovements();

        Cell getCell(int col, int row);

        default Cell getSideCell(final int col, final int row, final Direction direction) {
            return this.getCell(col + direction.getStepCol(), row + direction.getStepRow());
        }

        void addEntity(Entity entity);

        void removeEntity(Entity entity);
    }
}
