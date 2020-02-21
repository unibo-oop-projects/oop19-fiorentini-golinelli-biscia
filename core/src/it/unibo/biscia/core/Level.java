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
    int MIN_COLS = 80;
    /**
     * min number of rows.
     */
    int MIN_ROWS = 50;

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
     * Get a single cell on board.
     * 
     * @param col index of column
     * @param row index of row
     * @return a single cell at coordinate indicated
     */
    Cell getCell(int col, int row);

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
     * Additional functions for internal use.
     *
     */
    interface LevelManaged extends Level {

        void setCardinal(int cardinal);

        /**
         * return the full sequences of cells.
         * 
         * @return list of all cells grid
         */
        List<Cell> getCells();

        List<Cell> getArea(Cell cell, int width, int height);

        void addEntity(Entity entity);

        void removeEntity(Entity entity);

    }

    /**
     * read various information from level.
     *
     */
    interface LevelAnalyzer {

        List<Entity.EntityManaged.Eatable> getEatables();

        List<Entity.EntityManaged.Eater> getEater();

        List<Entity.EntityManaged.Movable> getMovables();

        List<Entity.EntityManaged.Movable.Directable> getDirectables();

        List<Entity.EntityManaged.Trimmable> getTrimmables();

        List<Entity> getEntityOfType(EntityType entityType);

        List<Cell> getOccupiedCells();

        List<Entity> entitiesOnCell(Cell cell);

        List<Entity> entitiesOnCells(List<Cell> cells);

        List<Cell> getFreeCells();

        List<Cell> getFreeAreas(int width, int height);

        List<Cell> getFreeSquares(int side);

        boolean isFreeCell(Cell cell);

        boolean isFreeArea(Cell cell, int width, int height);

        boolean isFreeSide(Cell cell, Direction direction, int length);

        Cell getNewSnakePosition();
    }

}
