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
     * Additional functions for internal use.
     *
     */
    interface CoreLevel extends Level {

        /**
         * Get a single cell on board.
         * 
         * @param col index of column
         * @param row index of row
         * @return a single cell at coordinate indicated
         */
        Cell getCell(int col, int row);

        /**
         * return the full sequences of cell of a column.
         * 
         * @return list of all cells grid
         */
        List<Cell> getCells();

        /**
         * return the cell to the side of passed cell.
         * 
         * @param col       column index of cell to start
         * @param row       row index of cell to start
         * @param direction side to request
         * @return cell at side indicated
         */
        Cell getSideCell(int col, int row, Direction direction);

        /**
         * return the cell to the side of passed cell.
         * 
         * @param cell      cell to start
         * @param direction side to request
         * @return cell at side indicated
         */
        Cell getSideCell(Cell cell, Direction direction);

        /**
         * for all Movable on entities perform move.
         * 
         * @return list of entities moved
         */
        List<Entity> performMovements();

        void setCardinal(int cardinal);

        List<Entity> entitiesOnCells(List<Cell> cells);

        List<Entity> entitiesOnCell(Cell cell);

        List<Cell> getOccupiedCells();

        List<Cell> getFreeCells();

        Cell getNewSnakePosition();

        List<Entity> getFoods();

        List<Entity> getWalls();

        List<Entity> getSnakes();

        void addEntity(Entity entity);

        void removeEntity(Entity entity);

        List<Cell> getFreeAreas(int width, int height);

        List<Cell> getFreeSquares(int side);

        boolean isFreeCell(Cell cell);

        boolean isFreeArea(Cell cell, int width, int height);

        boolean isFreeSide(Cell cell, Direction direction, int length);

        List<Cell> getArea(Cell cell, int width, int height);

    }

}
