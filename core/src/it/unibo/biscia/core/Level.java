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
     * extends Level with changing possibility.
     *
     */
    interface LevelManaged extends Level {

        void setCardinal(int cardinal);

        /**
         * for all Movable on entities perform move.
         * 
         * @return list of entities moved
         */
        List<Entity> performMovements();

        Cell getCell(int col, int row);

        void addEntity(Entity entity);

        void removeEntity(Entity entity);
    }

    /**
     * rich a level with various information getters.
     *
     */
    interface LevelInformation extends LevelManaged {

        Cell getSideCell(int col, int row, Direction direction);

        List<Entity> entitiesOnCells(List<Cell> cells);

        List<Entity> entitiesOnCell(Cell cell);

        List<Cell> getOccupiedCells();

        List<Cell> getFreeCells();

        List<Cell> getFreeAreas(int width, int height);

        List<Cell> getFreeSquares(int side);

        List<Entity> getFood();

        List<Entity> getWalls();

        List<Entity> getSnakes();

    }
}
